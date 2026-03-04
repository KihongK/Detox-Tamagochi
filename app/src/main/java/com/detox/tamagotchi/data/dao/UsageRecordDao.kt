package com.detox.tamagotchi.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.detox.tamagotchi.data.entity.UsageRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsageRecordDao {
    @Insert
    suspend fun insert(record: UsageRecordEntity)

    @Query("SELECT * FROM usage_records WHERE recordedAt >= :startOfDay ORDER BY recordedAt DESC")
    fun getTodayRecords(startOfDay: Long): Flow<List<UsageRecordEntity>>

    @Query("SELECT COALESCE(SUM(usageDurationMs), 0) / 60000 FROM usage_records WHERE isNegativeApp = 1 AND recordedAt >= :startOfDay")
    suspend fun getTodayNegativeUsageMinutes(startOfDay: Long): Long

    @Query("SELECT COALESCE(SUM(usageDurationMs), 0) FROM usage_records WHERE isNegativeApp = 1 AND recordedAt >= :startOfDay")
    suspend fun getTodayNegativeUsageMs(startOfDay: Long): Long

    @Query("SELECT * FROM usage_records WHERE isNegativeApp = 1 AND recordedAt >= :since ORDER BY recordedAt DESC LIMIT 1")
    suspend fun getLastNegativeRecord(since: Long): UsageRecordEntity?
}
