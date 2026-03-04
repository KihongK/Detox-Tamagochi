package com.detox.tamagotchi.data.repository

import com.detox.tamagotchi.data.dao.AchievementDao
import com.detox.tamagotchi.data.dao.EvolutionHistoryDao
import com.detox.tamagotchi.data.entity.AchievementEntity
import com.detox.tamagotchi.data.entity.EvolutionHistoryEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CollectionRepositoryImpl @Inject constructor(
    private val evolutionHistoryDao: EvolutionHistoryDao,
    private val achievementDao: AchievementDao
) : CollectionRepository {

    override fun getEvolutionHistory(): Flow<List<EvolutionHistoryEntity>> =
        evolutionHistoryDao.getAll()

    override fun getAchievements(): Flow<List<AchievementEntity>> =
        achievementDao.getAll()

    override suspend fun recordEvolution(entity: EvolutionHistoryEntity) =
        evolutionHistoryDao.insert(entity)

    override suspend fun unlockAchievement(entity: AchievementEntity) =
        achievementDao.insert(entity)

    override suspend fun getEvolutionCount(): Int =
        evolutionHistoryDao.getEvolutionCount()

    override suspend fun getAchievementCount(): Int =
        achievementDao.getCount()
}
