package com.detox.tamagotchi.domain.usecase

import com.detox.tamagotchi.domain.GameBalanceProvider
import com.detox.tamagotchi.domain.model.PointResult
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.floor

class CalculatePointsUseCase @Inject constructor(
    private val balanceProvider: GameBalanceProvider
) {

    operator fun invoke(screenOffMinutes: Long, negativeAppMinutes: Long): PointResult {
        val positivePoints = (screenOffMinutes * balanceProvider.screenOffPointsPerMinute).toInt()
        val negativePoints = (negativeAppMinutes * balanceProvider.negativeAppPenaltyPerMinute).toInt()
        val netPoints = positivePoints + negativePoints

        val hpRegen = floor(positivePoints.toDouble() / balanceProvider.hpRegenPerPositivePoints).toInt()
        val hpDamage = floor(abs(negativePoints.toDouble()) / balanceProvider.hpDamagePerNegativePoints).toInt()
        val hpChange = hpRegen - hpDamage

        val expGain = if (netPoints > 0) netPoints.toLong() else 0L

        return PointResult(
            positivePoints = positivePoints,
            negativePoints = negativePoints,
            netPoints = netPoints,
            hpChange = hpChange,
            expGain = expGain
        )
    }
}
