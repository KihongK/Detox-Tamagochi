package com.detox.tamagotchi.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.detox.tamagotchi.data.entity.EvolutionHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EvolutionHistoryDao {

    @Query("SELECT * FROM evolution_history ORDER BY timestamp DESC")
    fun getAll(): Flow<List<EvolutionHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: EvolutionHistoryEntity)

    @Query("SELECT COUNT(*) FROM evolution_history WHERE isEvolution = 1")
    suspend fun getEvolutionCount(): Int
}
