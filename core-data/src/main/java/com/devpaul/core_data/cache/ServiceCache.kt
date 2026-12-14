package com.devpaul.core_data.cache

import android.content.Context
import androidx.room.Room
import com.devpaul.core_data.BuildConfig
import com.devpaul.core_data.DefaultOutput
import com.devpaul.core_domain.entity.Defaults
import com.devpaul.core_domain.entity.Output
import com.google.gson.Gson
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.koin.core.annotation.Single

data class CacheStatus(val updatedAt: Long?, val stale: Boolean = false, val retryAt: Long? = null)
class ServiceRetryException(val retryAt: Long) : Exception("Service refresh is temporarily limited")
private class RemoteOutputException(val failure: Output.Failure<Defaults<String>>) : Exception()

/** Public service data is shared on this installation, independently of the signed-in account. */
@Single
class ServiceCache(context: Context) {
    private val database = Room.databaseBuilder(context.applicationContext,
        ServiceCacheDatabase::class.java, "public_services_${BuildConfig.ENVIRONMENT}.db").build()
    private val engine = ServiceCacheEngine(database.entries())
    val statuses = engine.statuses

    suspend fun <T : Any> peek(key: String, type: Class<T>): T? = engine.peek(key, type)

    suspend fun <T : Any> daily(key: String, type: Class<T>, fetch: suspend () -> T): T =
        engine.load(key, type, daily = true, fetch = fetch)

    suspend fun <T : Any> news(key: String, source: String, type: Class<T>, refresh: Boolean, fetch: suspend () -> T): T =
        engine.load(key, type, source = source, refresh = refresh, fetch = fetch)

    suspend fun <T : Any> dailyOutput(key: String, type: Class<T>, fetch: suspend () -> DefaultOutput<T>): DefaultOutput<T> =
        output { daily(key, type) { unwrap(fetch()) } }

    suspend fun <T : Any> newsOutput(key: String, source: String, type: Class<T>, refresh: Boolean,
        fetch: suspend () -> DefaultOutput<T>): DefaultOutput<T> =
        output { news(key, source, type, refresh) { unwrap(fetch()) } }

    private fun <T> unwrap(result: DefaultOutput<T>): T = when (result) {
        is Output.Success -> result.data
        is Output.Failure -> throw RemoteOutputException(result)
    }

    private suspend fun <T> output(block: suspend () -> T): DefaultOutput<T> = try {
        Output.Success(block())
    } catch (error: CancellationException) {
        throw error
    } catch (error: RemoteOutputException) {
        error.failure
    } catch (error: Exception) {
        Output.Failure(Defaults.UnknownError(0, error))
    }
}

/** One singleton engine serializes requests per Home key or news provider/country, including quota reservation. */
class ServiceCacheEngine(private val dao: ServiceCacheDao, private val clock: Clock = Clock.systemUTC()) {
    private val gson = Gson()
    private val locks = ConcurrentHashMap<String, Mutex>()
    private val generations = ConcurrentHashMap<String, Long>()
    private val mutableStatuses = MutableStateFlow<Map<String, CacheStatus>>(emptyMap())
    val statuses = mutableStatuses.asStateFlow()
    private val peru = ZoneId.of("America/Lima")

    suspend fun <T : Any> peek(key: String, type: Class<T>): T? {
        val entry = dao.read(key) ?: return null
        val value = runCatching { gson.fromJson(entry.json, type) }.getOrNull() ?: return null
        status(key, CacheStatus(entry.updatedAt))
        return value
    }

    suspend fun <T : Any> load(key: String, type: Class<T>, daily: Boolean = false,
        source: String? = null, refresh: Boolean = false, fetch: suspend () -> T): T {
        val generation = generations[key] ?: 0L
        return locks.getOrPut(source ?: key) { Mutex() }.withLock {
            val now = clock.millis()
            val entry = dao.read(key)
            val cached = entry?.let { runCatching { gson.fromJson(it.json, type) }.getOrNull() }
            val fresh = entry != null && entry.updatedAt <= now && if (daily) {
                Instant.ofEpochMilli(entry.updatedAt).atZone(peru).toLocalDate() ==
                    Instant.ofEpochMilli(now).atZone(peru).toLocalDate()
            } else now - entry.updatedAt < 20 * 60_000L
            if (cached != null && ((fresh && !refresh) || (generations[key] ?: 0L) > generation)) {
                status(key, CacheStatus(entry.updatedAt))
                return@withLock cached
            }
            val attempts = dao.attempts(source ?: key, now - if (daily) 30_000L else 3_600_000L)
            val retryAt = if (daily) attempts.lastOrNull()?.plus(30_000L)
                else if (attempts.size >= NEWS_REQUESTS_PER_HOUR) {
                    attempts[attempts.size - NEWS_REQUESTS_PER_HOUR] + 3_600_000L
                } else null
            if (retryAt != null && retryAt > now) {
                status(key, CacheStatus(entry?.updatedAt, stale = !fresh, retryAt = retryAt))
                return@withLock cached ?: throw ServiceRetryException(retryAt)
            }
            dao.pruneAttempts(now - 3_600_000L)
            dao.attempt(ServiceAttempt(source = source ?: key, at = now))
            try {
                val result = fetch()
                val savedAt = clock.millis()
                dao.save(ServiceCacheEntry(key, gson.toJson(result), savedAt))
                generations[key] = (generations[key] ?: 0L) + 1
                status(key, CacheStatus(savedAt))
                result
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                status(key, CacheStatus(entry?.updatedAt, stale = true))
                cached ?: throw error
            }
        }
    }

    private fun status(key: String, status: CacheStatus) {
        synchronized(mutableStatuses) { mutableStatuses.value = mutableStatuses.value + (key to status) }
    }

    private companion object {
        const val NEWS_REQUESTS_PER_HOUR = 5
    }
}
