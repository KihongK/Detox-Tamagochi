package com.detox.tamagotchi.domain.usecase

import com.detox.tamagotchi.data.dao.DetoxSessionDao
import com.detox.tamagotchi.data.dao.UsageRecordDao
import com.detox.tamagotchi.data.entity.DetoxSessionEntity
import com.detox.tamagotchi.data.entity.UsageRecordEntity
import com.detox.tamagotchi.data.repository.TamagotchiRepository
import com.detox.tamagotchi.domain.GameBalanceConfig
import com.detox.tamagotchi.domain.util.Clock
import javax.inject.Inject

class RecoverMissedPeriodsUseCase @Inject constructor(
    private val tamagotchiRepository: TamagotchiRepository,
    private val calculatePointsUseCase: CalculatePointsUseCase,
    private val updateTamagotchiUseCase: UpdateTamagotchiUseCase,
    private val detoxSessionDao: DetoxSessionDao,
    private val usageRecordDao: UsageRecordDao,
    private val clock: Clock
) {
    /**
     * Called on service onCreate before the 5-minute loop begins.
     * Recovers missed periods by querying usage data for the gap.
     *
     * @param getUsageStatsSince function that queries UsageStatsTracker for missed period usage.
     *        Returns a map of packageName to foreground time in ms.
     * @param getNegativePackages function returning set of negative app package names.
     */
    suspend operator fun invoke(
        getUsageStatsSince: suspend (begin: Long, end: Long) -> Map<String, Long>,
        getNegativePackages: suspend () -> Set<String>
    ) {
        val entity = tamagotchiRepository.getTamagotchiSync() ?: return
        val now = clock.now()
        val lastCheck = entity.lastCheckTimestamp

        if (lastCheck <= 0L) return
        val gap = now - lastCheck
        if (gap < GameBalanceConfig.CHECK_INTERVAL_MS) return

        val usageMap = getUsageStatsSince(lastCheck, now)
        val negativePackages = getNegativePackages()

        val negativeAppMs = usageMap
            .filter { it.key in negativePackages }
            .values
            .sum()
        val negativeAppMinutes = negativeAppMs / 60_000L

        // Screen-off time = total gap minus total foreground time
        val totalForegroundMs = usageMap.values.sum()
        val screenOffMs = (gap - totalForegroundMs).coerceAtLeast(0)
        val screenOffMinutes = screenOffMs / 60_000L

        val pointResult = calculatePointsUseCase(screenOffMinutes, negativeAppMinutes)
        updateTamagotchiUseCase(pointResult)

        if (screenOffMs > 0) {
            detoxSessionDao.insert(
                DetoxSessionEntity(
                    startTime = lastCheck,
                    endTime = now,
                    screenOffDurationMs = screenOffMs,
                    pointsEarned = pointResult.positivePoints,
                    recordedAt = now
                )
            )
        }

        val negativeUsageEntries = usageMap.filter { it.key in negativePackages }
        for ((pkg, durationMs) in negativeUsageEntries) {
            if (durationMs > 0) {
                usageRecordDao.insert(
                    UsageRecordEntity(
                        packageName = pkg,
                        appName = pkg.substringAfterLast('.'),
                        usageDurationMs = durationMs,
                        isNegativeApp = true,
                        pointsApplied = 0,
                        recordedAt = now
                    )
                )
            }
        }
    }
}
