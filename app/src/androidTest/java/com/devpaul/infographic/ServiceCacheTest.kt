package com.devpaul.infographic

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.devpaul.core_data.cache.ServiceCacheDatabase
import com.devpaul.core_data.cache.ServiceCacheEngine
import com.devpaul.core_data.cache.ServiceRetryException
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

class ServiceCacheTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val databaseName = "service-cache-instrumented.db"
    private lateinit var database: ServiceCacheDatabase
    private lateinit var engine: ServiceCacheEngine
    private val clock = TestClock()
    data class Value(val label: String)

    private class TestClock : Clock() {
        var time = Instant.parse("2026-12-14T04:59:00Z").toEpochMilli()
        override fun getZone(): ZoneId = ZoneOffset.UTC
        override fun withZone(zone: ZoneId): Clock = this
        override fun instant(): Instant = Instant.ofEpochMilli(time)
    }

    @Before fun open() {
        context.deleteDatabase(databaseName)
        reopen()
    }

    private fun reopen() {
        database = Room.databaseBuilder(context, ServiceCacheDatabase::class.java, databaseName).build()
        engine = ServiceCacheEngine(database.entries(), clock)
    }

    @After fun close() {
        database.close()
        context.deleteDatabase(databaseName)
    }

    @Test fun homeRefreshesOncePerPeruvianDayAndSurvivesReopening() = runBlocking {
        var calls = 0
        suspend fun get() = engine.load("home:dollar", Value::class.java, daily = true) { Value("${++calls}") }
        assertEquals("1", get().label)
        repeat(10) { assertEquals("1", get().label) }
        database.close()
        reopen()
        assertEquals("1", get().label)
        assertEquals(1, calls)
        clock.time += 60_000L // Midnight in Peru, not UTC.
        assertEquals("2", get().label)
        assertEquals(2, calls)
    }

    @Test fun newsQuotaIsIndependentPerCountryAndProviderAndPersists() = runBlocking {
        var calls = 0
        suspend fun read(country: String, provider: String = "google") =
            engine.load("news:$provider:$country", Value::class.java,
                source = "$provider:$country", refresh = true) { Value("${++calls}") }
        repeat(3) { read("pe") }
        database.close()
        reopen()
        repeat(2) { read("pe") } // Persisted attempts still leave two requests available.
        assertEquals(5, calls)
        read("pe") // Cached fallback, no sixth request for Peru.
        assertEquals(5, calls)
        assertTrue(engine.statuses.value.getValue("news:google:pe").retryAt != null)
        read("mx")
        read("ar")
        assertEquals(7, calls)
        repeat(4) { read("mx") }
        read("mx") // Mexico now has its own limit.
        assertEquals(11, calls)
        read("pe", "reddit")
        read("pe", "delta")
        assertEquals(13, calls)
        clock.time += 3_600_000L
        read("pe")
        assertEquals(14, calls)
    }

    @Test fun failedRequestsConsumeQuotaButNeverReplaceSavedData() = runBlocking {
        engine.load("news:google:pe", Value::class.java, source = "google") { Value("saved") }
        repeat(4) {
            val value = engine.load("news:google:pe", Value::class.java, source = "google", refresh = true) {
                error("offline")
            }
            assertEquals("saved", value.label)
        }
        var called = false
        val value = engine.load("news:google:pe", Value::class.java, source = "google", refresh = true) {
            called = true; Value("unexpected")
        }
        assertEquals("saved", value.label)
        assertTrue(!called)
        assertTrue(engine.statuses.value.getValue("news:google:pe").retryAt != null)
    }

    @Test fun simultaneousRequestsShareOneNetworkResult() = runBlocking {
        var calls = 0
        coroutineScope {
            (1..12).map {
                async {
                    engine.load("home:uit", Value::class.java, daily = true) {
                        calls++; delay(100); Value("saved")
                    }
                }
            }.awaitAll()
        }
        assertEquals(1, calls)
    }

    @Test fun homeFailureCanRetryAfterCooldownAndKeepsYesterdayData() = runBlocking {
        engine.load("home:uit", Value::class.java, daily = true) { Value("yesterday") }
        clock.time += 86_400_000L
        assertEquals("yesterday", engine.load("home:uit", Value::class.java, daily = true) { error("offline") }.label)
        var calls = 0
        engine.load("home:uit", Value::class.java, daily = true) { calls++; Value("today") }
        assertEquals(0, calls)
        clock.time += 30_001L
        assertEquals("today", engine.load("home:uit", Value::class.java, daily = true) { calls++; Value("today") }.label)
        assertEquals(1, calls)
    }

    @Test fun freshNewsSwitchingDoesNotFetchUntilTwentyMinutes() = runBlocking {
        var calls = 0
        suspend fun read() = engine.load("news:reddit:pe", Value::class.java, source = "reddit") { calls++; Value("news") }
        read(); repeat(5) { read() }
        assertEquals(1, calls)
        clock.time += 20 * 60_000L
        read()
        assertEquals(2, calls)
    }

    @Test fun savedDataCanBeReadBeforeAnyRefreshStarts() = runBlocking {
        engine.load("home:sections", Value::class.java, daily = true) { Value("saved") }
        database.close()
        reopen()
        clock.time += 86_400_000L
        assertEquals("saved", engine.peek("home:sections", Value::class.java)?.label)
        assertEquals(0, database.entries().attempts("other", 0).size)
    }
}
