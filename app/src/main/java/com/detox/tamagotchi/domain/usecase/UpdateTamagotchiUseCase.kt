package com.detox.tamagotchi.domain.usecase

import com.detox.tamagotchi.data.repository.TamagotchiRepository
import com.detox.tamagotchi.domain.GameBalanceConfig
import com.detox.tamagotchi.domain.GameBalanceProvider
import com.detox.tamagotchi.domain.model.PointResult
import com.detox.tamagotchi.domain.util.Clock
import javax.inject.Inject

class UpdateTamagotchiUseCase @Inject constructor(
    private val tamagotchiRepository: TamagotchiRepository,
    private val checkEvolutionUseCase: CheckEvolutionUseCase,
    private val clock: Clock,
    private val balanceProvider: GameBalanceProvider
) {
    suspend operator fun invoke(pointResult: PointResult) {
        val entity = tamagotchiRepository.getTamagotchiSync() ?: return
        val now = clock.now()

        val newHp = (entity.hp + pointResult.hpChange).coerceIn(0, balanceProvider.maxHp)
        val newExp = entity.exp + pointResult.expGain
        val newLevel = 1 + (newExp / GameBalanceConfig.EXP_PER_LEVEL).toInt()

        // Track HP zero timestamp for BABY devolution
        val newLastHpZeroTimestamp = when {
            newHp == 0 && entity.lastHpZeroTimestamp == null -> now
            newHp > 0 -> null
            else -> entity.lastHpZeroTimestamp
        }

        // Track low HP timestamp for ADULT devolution
        val newLastLowHpTimestamp = when {
            newHp < GameBalanceConfig.DEVOLUTION_LOW_HP_THRESHOLD && entity.lastLowHpTimestamp == null -> now
            newHp >= GameBalanceConfig.DEVOLUTION_LOW_HP_THRESHOLD -> null
            else -> entity.lastLowHpTimestamp
        }

        tamagotchiRepository.updateHpAndExp(
            hp = newHp,
            exp = newExp,
            level = newLevel,
            lastHpZeroTimestamp = newLastHpZeroTimestamp,
            lastLowHpTimestamp = newLastLowHpTimestamp,
            lastCheckTimestamp = now,
            updatedAt = now
        )

        // Check evolution/devolution after updating stats
        checkEvolutionUseCase(newHp, newExp, newLevel)
    }
}
