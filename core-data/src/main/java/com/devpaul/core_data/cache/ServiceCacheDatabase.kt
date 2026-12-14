package com.devpaul.core_data.cache

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase

@Entity(tableName = "service_cache")
data class ServiceCacheEntry(@PrimaryKey val key: String, val json: String, val updatedAt: Long)

@Entity(tableName = "service_attempts")
data class ServiceAttempt(@PrimaryKey(autoGenerate = true) val id: Long = 0, val source: String, val at: Long)

@Dao
interface ServiceCacheDao {
    @Query("SELECT * FROM service_cache WHERE `key` = :key")
    suspend fun read(key: String): ServiceCacheEntry?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(entry: ServiceCacheEntry)
    @Insert
    suspend fun attempt(attempt: ServiceAttempt)
    @Query("SELECT at FROM service_attempts WHERE source = :source AND at > :since ORDER BY at")
    suspend fun attempts(source: String, since: Long): List<Long>
    @Query("DELETE FROM service_attempts WHERE at <= :before")
    suspend fun pruneAttempts(before: Long)
}

@Database(entities = [ServiceCacheEntry::class, ServiceAttempt::class], version = 1, exportSchema = true)
abstract class ServiceCacheDatabase : RoomDatabase() {
    abstract fun entries(): ServiceCacheDao
}
