package com.detox.tamagotchi.data.repository

import com.detox.tamagotchi.data.entity.TamagotchiEntity
import kotlinx.coroutines.flow.Flow

interface TamagotchiRepository {
    fun getTamagotchi(): Flow<TamagotchiEntity?>
    suspend fun getTamagotchiSync(): TamagotchiEntity?
    suspend fun upsert(entity: TamagotchiEntity)
    suspend fun updateHpAndExp(
        hp: Int,
        exp: Long,
        level: Int,
        lastHpZeroTimestamp: Long?,
        lastLowHpTimestamp: Long?,
        lastCheckTimestamp: Long,
        updatedAt: Long
    )
    suspend fun addExp(amount: Int, expPerLevel: Int, updatedAt: Long)
    suspend fun updateEvolutionStage(stage: String, hp: Int, updatedAt: Long)
}
