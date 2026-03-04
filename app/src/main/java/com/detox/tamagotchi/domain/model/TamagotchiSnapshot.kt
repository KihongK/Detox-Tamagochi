package com.detox.tamagotchi.domain.model

/**
 * Lightweight snapshot of Tamagotchi state for external surfaces
 * (widgets, notifications, broadcasts). Avoids exposing full entity.
 */
data class TamagotchiSnapshot(
    val name: String,
    val hp: Int,
    val maxHp: Int,
    val exp: Long,
    val level: Int,
    val evolutionStage: EvolutionStage,
    val screenOffMinutesToday: Long,
    val negativeAppMinutesToday: Long,
    val netPoints: Int,
    val isServiceRunning: Boolean,
    val currentNegativeApp: String? = null,
    val currentNegativeAppLabel: String? = null,
    val activityCategory: ActivityCategory = ActivityCategory.PEACEFUL,
    val spriteResId: Int = 0
)
