package com.detox.tamagotchi.data.repository

import com.detox.tamagotchi.data.entity.AchievementEntity
import com.detox.tamagotchi.data.entity.EvolutionHistoryEntity
import kotlinx.coroutines.flow.Flow

interface CollectionRepository {
    fun getEvolutionHistory(): Flow<List<EvolutionHistoryEntity>>
    fun getAchievements(): Flow<List<AchievementEntity>>
    suspend fun recordEvolution(entity: EvolutionHistoryEntity)
    suspend fun unlockAchievement(entity: AchievementEntity)
    suspend fun getEvolutionCount(): Int
    suspend fun getAchievementCount(): Int
}
