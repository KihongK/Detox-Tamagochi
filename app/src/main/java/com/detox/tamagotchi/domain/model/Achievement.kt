package com.detox.tamagotchi.domain.model

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val unlockedAt: Long
)

enum class AchievementType(val id: String) {
    FIRST_EVOLUTION("first_evolution"),
    ADULT_STAGE("adult_stage"),
    STREAK_3DAY("streak_3day"),
    STREAK_7DAY("streak_7day"),
    SCREEN_OFF_1H("screen_off_1h"),
    SCREEN_OFF_3H("screen_off_3h"),
    ZERO_NEGATIVE("zero_negative")
}
