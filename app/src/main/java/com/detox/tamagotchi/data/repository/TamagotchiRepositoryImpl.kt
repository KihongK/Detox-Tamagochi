package com.detox.tamagotchi.data.repository

import com.detox.tamagotchi.data.dao.TamagotchiDao
import com.detox.tamagotchi.data.entity.TamagotchiEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TamagotchiRepositoryImpl @Inject constructor(
    private val tamagotchiDao: TamagotchiDao
) : TamagotchiRepository {

    override fun getTamagotchi(): Flow<TamagotchiEntity?> =
        tamagotchiDao.getTamagotchi()

    override suspend fun getTamagotchiSync(): TamagotchiEntity? =
        tamagotchiDao.getTamagotchiSync()

    override suspend fun upsert(entity: TamagotchiEntity) =
        tamagotchiDao.upsert(entity)

    override suspend fun updateHpAndExp(
        hp: Int,
        exp: Long,
        level: Int,
        lastHpZeroTimestamp: Long?,
        lastLowHpTimestamp: Long?,
        lastCheckTimestamp: Long,
        updatedAt: Long
    ) = tamagotchiDao.updateHpAndExp(hp, exp, level, lastHpZeroTimestamp, lastLowHpTimestamp, lastCheckTimestamp, updatedAt)

    override suspend fun addExp(amount: Int, expPerLevel: Int, updatedAt: Long) =
        tamagotchiDao.addExp(amount, expPerLevel, updatedAt)

    override suspend fun updateEvolutionStage(stage: String, hp: Int, updatedAt: Long) =
        tamagotchiDao.updateEvolutionStage(stage, hp, updatedAt)
}
