package com.detox.tamagotchi.data.repository

import com.detox.tamagotchi.data.entity.UsageRecordEntity
import kotlinx.coroutines.flow.Flow

interface UsageRepository {
    suspend fun insertRecord(record: UsageRecordEntity)
    fun getTodayRecords(startOfDay: Long): Flow<List<UsageRecordEntity>>
    suspend fun getTodayNegativeUsageMinutes(startOfDay: Long): Long
    suspend fun getTodayNegativeUsageMs(startOfDay: Long): Long
    suspend fun getLastNegativeRecord(since: Long): UsageRecordEntity?
}
