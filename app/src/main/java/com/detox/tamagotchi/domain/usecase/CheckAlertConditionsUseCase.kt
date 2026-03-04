package com.detox.tamagotchi.domain.usecase

import com.detox.tamagotchi.data.repository.UsageRepository
import com.detox.tamagotchi.domain.GameBalanceProvider
import com.detox.tamagotchi.domain.util.Clock
import java.util.Calendar
import javax.inject.Inject

enum class AlertLevel {
    NONE, WARNING, STRONG_WARNING
}

class CheckAlertConditionsUseCase @Inject constructor(
    private val usageRepository: UsageRepository,
    private val clock: Clock,
    private val balanceProvider: GameBalanceProvider
) {
    suspend operator fun invoke(): AlertLevel {
        val now = clock.now()
        val startOfDay = getStartOfDay(now)

        // Check cumulative threshold first (higher priority)
        val cumulativeMinutes = usageRepository.getTodayNegativeUsageMinutes(startOfDay)
        if (cumulativeMinutes >= balanceProvider.cumulativeAlertMinutes) {
            return AlertLevel.STRONG_WARNING
        }

        // Check continuous threshold
        val alertMs = balanceProvider.continuousAlertMinutes * 60 * 1000
        val alertAgo = now - alertMs
        val recentRecord = usageRepository.getLastNegativeRecord(alertAgo)
        if (recentRecord != null && recentRecord.usageDurationMs >= alertMs) {
            return AlertLevel.WARNING
        }

        return AlertLevel.NONE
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
