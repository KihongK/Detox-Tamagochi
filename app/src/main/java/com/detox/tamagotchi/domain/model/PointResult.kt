package com.detox.tamagotchi.domain.model

data class PointResult(
    val positivePoints: Int,
    val negativePoints: Int,
    val netPoints: Int,
    val hpChange: Int,
    val expGain: Long
)
