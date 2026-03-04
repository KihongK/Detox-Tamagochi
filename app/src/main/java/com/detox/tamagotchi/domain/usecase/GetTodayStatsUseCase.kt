package com.detox.tamagotchi.domain.usecase

import com.detox.tamagotchi.data.dao.DetoxSessionDao
import com.detox.tamagotchi.data.repository.UsageRepository
import com.detox.tamagotchi.domain.GameBalanceConfig
import com.detox.tamagotchi.domain.model.UsageSummary
import com.detox.tamagotchi.domain.util.Clock
import java.util.Calendar
import javax.inject.Inject

class GetTodayStatsUseCase @Inject constructor(
    private val usageRepository: UsageRepository,
    private val detoxSessionDao: DetoxSessionDao,
    private val clock: Clock
) {
    suspend operator fun invoke(): UsageSummary {
        val startOfDay = getStartOfDay(clock.now())

        val screenOffMinutes = detoxSessionDao.getTodayScreenOffMinutes(startOfDay)
        val negativeAppMinutes = usageRepository.getTodayNegativeUsageMinutes(startOfDay)

        val positivePoints = (screenOffMinutes * GameBalanceConfig.SCREEN_OFF_POINTS_PER_MINUTE).toInt()
        val negativePoints = (negativeAppMinutes * GameBalanceConfig.NEGATIVE_APP_PENALTY_PER_MINUTE).toInt()

        return UsageSummary(
            screenOffMinutes = screenOffMinutes,
            negativeAppMinutes = negativeAppMinutes,
            netPoints = positivePoints + negativePoints
        )
    }

    private fun getStartOfDay(timestamp: Long): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }
}
