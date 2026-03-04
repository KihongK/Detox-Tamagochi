package com.detox.tamagotchi.domain.model

enum class ActivityCategory(
    val displayName: String,
    val emoji: String,
    val priority: Int
) {
    SLEEPING("자는 중", "😴", 0),
    PEACEFUL("평화로움", "😊", 1),
    SNS("SNS", "📱", 2),
    VIDEO("영상 시청", "📺", 3),
    GAME("게임", "🎮", 4),
    DANGER("위험", "☠️", 5)
}
