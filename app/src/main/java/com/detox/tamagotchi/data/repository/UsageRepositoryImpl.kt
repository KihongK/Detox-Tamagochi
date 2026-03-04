package com.detox.tamagotchi.data.repository

import com.detox.tamagotchi.data.dao.UsageRecordDao
import com.detox.tamagotchi.data.entity.UsageRecordEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UsageRepositoryImpl @Inject constructor(
    private val usageRecordDao: UsageRecordDao
) : UsageRepository {

    override suspend fun insertRecord(record: UsageRecordEntity) =
        usageRecordDao.insert(record)

    override fun getTodayRecords(startOfDay: Long): Flow<List<UsageRecordEntity>> =
        usageRecordDao.getTodayRecords(startOfDay)

    override suspend fun getTodayNegativeUsageMinutes(startOfDay: Long): Long =
        usageRecordDao.getTodayNegativeUsageMinutes(startOfDay)

    override suspend fun getTodayNegativeUsageMs(startOfDay: Long): Long =
        usageRecordDao.getTodayNegativeUsageMs(startOfDay)

    override suspend fun getLastNegativeRecord(since: Long): UsageRecordEntity? =
        usageRecordDao.getLastNegativeRecord(since)
}
