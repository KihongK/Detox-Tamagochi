package com.detox.tamagotchi.domain.usecase

import com.detox.tamagotchi.data.repository.TamagotchiRepository
import com.detox.tamagotchi.domain.GameBalanceConfig
import com.detox.tamagotchi.domain.model.EvolutionStage
import com.detox.tamagotchi.domain.util.Clock
import javax.inject.Inject

enum class EvolutionEvent {
    NONE, EVOLVE, DEVOLVE
}

class CheckEvolutionUseCase @Inject constructor(
    private val tamagotchiRepository: TamagotchiRepository,
    private val clock: Clock
) {
    suspend operator fun invoke(currentHp: Int, currentExp: Long, currentLevel: Int): EvolutionEvent {
        val entity = tamagotchiRepository.getTamagotchiSync() ?: return EvolutionEvent.NONE
        val currentStage = EvolutionStage.valueOf(entity.evolutionStage)
        val now = clock.now()

        // Check devolution first
        val devolutionEvent = checkDevolution(currentStage, entity.lastHpZeroTimestamp, entity.lastLowHpTimestamp, now)
        if (devolutionEvent == EvolutionEvent.DEVOLVE) {
            val previousStage = currentStage.previous() ?: return EvolutionEvent.NONE
            tamagotchiRepository.updateEvolutionStage(
                stage = previousStage.name,
                hp = GameBalanceConfig.HP_AFTER_DEVOLUTION,
                updatedAt = now
            )
            return EvolutionEvent.DEVOLVE
        }

        // Check evolution
        val nextStage = currentStage.next() ?: return EvolutionEvent.NONE
        if (currentExp >= nextStage.requiredExp && currentLevel >= nextStage.requiredLevel) {
            tamagotchiRepository.updateEvolutionStage(
                stage = nextStage.name,
                hp = currentHp,
                updatedAt = now
            )
            return EvolutionEvent.EVOLVE
        }

        return EvolutionEvent.NONE
    }

    private fun checkDevolution(
        stage: EvolutionStage,
        lastHpZeroTimestamp: Long?,
        lastLowHpTimestamp: Long?,
        now: Long
    ): EvolutionEvent {
        val hoursMs = 3_600_000L

        return when (stage) {
            EvolutionStage.BABY -> {
                if (lastHpZeroTimestamp != null &&
                    (now - lastHpZeroTimestamp) >= GameBalanceConfig.DEVOLUTION_HP_ZERO_HOURS * hoursMs
                ) {
                    EvolutionEvent.DEVOLVE
                } else {
                    EvolutionEvent.NONE
                }
            }
            EvolutionStage.ADULT -> {
                if (lastLowHpTimestamp != null &&
                    (now - lastLowHpTimestamp) >= GameBalanceConfig.DEVOLUTION_LOW_HP_HOURS * hoursMs
                ) {
                    EvolutionEvent.DEVOLVE
                } else {
                    EvolutionEvent.NONE
                }
            }
            EvolutionStage.EGG -> EvolutionEvent.NONE
        }
    }
}
