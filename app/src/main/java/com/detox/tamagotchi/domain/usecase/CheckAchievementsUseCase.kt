package com.detox.tamagotchi.domain.usecase

import com.detox.tamagotchi.data.dao.AchievementDao
import com.detox.tamagotchi.data.entity.AchievementEntity
import com.detox.tamagotchi.data.repository.CollectionRepository
import com.detox.tamagotchi.domain.model.AchievementType
import com.detox.tamagotchi.domain.model.EvolutionStage
import com.detox.tamagotchi.domain.util.Clock
import javax.inject.Inject

data class AchievementCheckParams(
    val currentStage: EvolutionStage,
    val streakDays: Int,
    val dailyScreenOffMinutes: Long,
    val dailyNegativeAppMinutes: Long
)

class CheckAchievementsUseCase @Inject constructor(
    private val collectionRepository: CollectionRepository,
    private val achievementDao: AchievementDao,
    private val clock: Clock
) {
    suspend operator fun invoke(params: AchievementCheckParams) {
        val now = clock.now()
        val evolutionCount = collectionRepository.getEvolutionCount()

        checkAndUnlock(
            type = AchievementType.FIRST_EVOLUTION,
            condition = evolutionCount >= 1,
            title = "First Evolution",
            description = "Evolved your Tamagotchi for the first time",
            now = now
        )

        checkAndUnlock(
            type = AchievementType.ADULT_STAGE,
            condition = params.currentStage == EvolutionStage.ADULT,
            title = "Full Grown",
            description = "Reached the Adult stage",
            now = now
        )

        checkAndUnlock(
            type = AchievementType.STREAK_3DAY,
            condition = params.streakDays >= 3,
            title = "3-Day Streak",
            description = "Maintained positive net points for 3 days",
            now = now
        )

        checkAndUnlock(
            type = AchievementType.STREAK_7DAY,
            condition = params.streakDays >= 7,
            title = "Week Warrior",
            description = "Maintained positive net points for 7 days",
            now = now
        )

        checkAndUnlock(
            type = AchievementType.SCREEN_OFF_1H,
            condition = params.dailyScreenOffMinutes >= 60,
            title = "Hour of Peace",
            description = "Accumulated 1 hour of screen-off time in a day",
            now = now
        )

        checkAndUnlock(
            type = AchievementType.SCREEN_OFF_3H,
            condition = params.dailyScreenOffMinutes >= 180,
            title = "Digital Detox Pro",
            description = "Accumulated 3 hours of screen-off time in a day",
            now = now
        )

        checkAndUnlock(
            type = AchievementType.ZERO_NEGATIVE,
            condition = params.dailyNegativeAppMinutes == 0L,
            title = "Clean Day",
            description = "No stimulating app usage for an entire day",
            now = now
        )
    }

    private suspend fun checkAndUnlock(
        type: AchievementType,
        condition: Boolean,
        title: String,
        description: String,
        now: Long
    ) {
        if (!condition) return
        if (achievementDao.exists(type.id)) return
        collectionRepository.unlockAchievement(
            AchievementEntity(
                achievementId = type.id,
                unlockedAt = now,
                title = title,
                description = description
            )
        )
    }
}
