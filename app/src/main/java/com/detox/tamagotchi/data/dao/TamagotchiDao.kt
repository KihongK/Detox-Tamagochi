package com.detox.tamagotchi.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.detox.tamagotchi.data.entity.TamagotchiEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TamagotchiDao {
    @Query("SELECT * FROM tamagotchi WHERE id = 1")
    fun getTamagotchi(): Flow<TamagotchiEntity?>

    @Query("SELECT * FROM tamagotchi WHERE id = 1")
    suspend fun getTamagotchiSync(): TamagotchiEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: TamagotchiEntity)

    @Query("UPDATE tamagotchi SET hp = :hp, exp = :exp, level = :level, lastHpZeroTimestamp = :lastHpZeroTimestamp, lastLowHpTimestamp = :lastLowHpTimestamp, lastCheckTimestamp = :lastCheckTimestamp, updatedAt = :updatedAt WHERE id = 1")
    suspend fun updateHpAndExp(
        hp: Int,
        exp: Long,
        level: Int,
        lastHpZeroTimestamp: Long?,
        lastLowHpTimestamp: Long?,
        lastCheckTimestamp: Long,
        updatedAt: Long
    )

    @Query("UPDATE tamagotchi SET exp = exp + :amount, level = 1 + CAST((exp + :amount) / :expPerLevel AS INTEGER), lastCheckTimestamp = :updatedAt, updatedAt = :updatedAt WHERE id = 1")
    suspend fun addExp(amount: Int, expPerLevel: Int, updatedAt: Long)

    @Query("UPDATE tamagotchi SET evolutionStage = :stage, hp = :hp, updatedAt = :updatedAt WHERE id = 1")
    suspend fun updateEvolutionStage(stage: String, hp: Int, updatedAt: Long)
}
