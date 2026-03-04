package com.detox.tamagotchi.domain.model

data class UsageSummary(
    val screenOffMinutes: Long,
    val negativeAppMinutes: Long,
    val netPoints: Int
)
