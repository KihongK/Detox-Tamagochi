package com.detox.tamagotchi.domain.model

import com.detox.tamagotchi.domain.GameBalanceConfig

data class TamagotchiState(
    val name: String,
    val hp: Int,
    val exp: Long,
    val level: Int,
    val evolutionStage: EvolutionStage,
    val lastHpZeroTimestamp: Long?,
    val lastLowHpTimestamp: Long?,
    val lastCheckTimestamp: Long
) {
    val isHealthy: Boolean get() = hp > GameBalanceConfig.CRITICAL_HP_THRESHOLD
    val isCritical: Boolean get() = hp <= GameBalanceConfig.CRITICAL_HP_THRESHOLD && hp > 0
    val isDead: Boolean get() = hp == 0
    val healthPercentage: Float get() = hp.toFloat() / GameBalanceConfig.MAX_HP
}
