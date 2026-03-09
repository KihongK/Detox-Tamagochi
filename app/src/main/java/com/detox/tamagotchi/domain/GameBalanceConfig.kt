package com.detox.tamagotchi.domain

object GameBalanceConfig {
    // === TEST MODE: 극적인 효과 ===
    // Points — 보상 크고 페널티도 강함
    const val SCREEN_OFF_POINTS_PER_MINUTE = 10
    const val NEGATIVE_APP_PENALTY_PER_MINUTE = -15

    // HP — 회복/대미지 극대화
    const val MAX_HP = 100
    const val HP_REGEN_PER_POSITIVE_POINTS = 25
    const val HP_DAMAGE_PER_NEGATIVE_POINTS = 20
    const val CRITICAL_HP_THRESHOLD = 30

    // Evolution — 빠른 성장, 빠른 퇴화
    const val EXP_PER_LEVEL = 20L
    const val DEVOLUTION_HP_ZERO_HOURS = 1L
    const val DEVOLUTION_LOW_HP_HOURS = 2L
    const val DEVOLUTION_LOW_HP_THRESHOLD = 30
    const val HP_AFTER_DEVOLUTION = 30

    // Alerts — 빠르게 경고
    const val CONTINUOUS_ALERT_MINUTES = 3L
    const val CUMULATIVE_ALERT_MINUTES = 5L

    // Polling — 30초마다 체크 (테스트용)
    const val CHECK_INTERVAL_MS = 30 * 1000L

    // App Block — 부정 앱 차단 확인 시 보상
    const val NEGATIVE_APP_AVOIDANCE_REWARD = 5
}
