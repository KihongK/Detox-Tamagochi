package com.detox.tamagotchi.domain

interface GameBalanceProvider {
    // Points
    val screenOffPointsPerMinute: Int
    val negativeAppPenaltyPerMinute: Int
    // HP
    val maxHp: Int
    val hpRegenPerPositivePoints: Int
    val hpDamagePerNegativePoints: Int
    val criticalHpThreshold: Int
    // Alerts
    val continuousAlertMinutes: Long
    val cumulativeAlertMinutes: Long
    // Polling
    val checkIntervalMs: Long
}
