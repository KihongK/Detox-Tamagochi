package com.detox.tamagotchi.domain.usecase

import com.detox.tamagotchi.data.repository.TamagotchiRepository
import com.detox.tamagotchi.domain.GameBalanceConfig
import javax.inject.Inject

class RewardNegativeAppAvoidanceUseCase @Inject constructor(
    private val tamagotchiRepository: TamagotchiRepository
) {
    suspend operator fun invoke() {
        tamagotchiRepository.addExp(
            amount = GameBalanceConfig.NEGATIVE_APP_AVOIDANCE_REWARD,
            expPerLevel = GameBalanceConfig.EXP_PER_LEVEL.toInt(),
            updatedAt = System.currentTimeMillis()
        )
    }
}
