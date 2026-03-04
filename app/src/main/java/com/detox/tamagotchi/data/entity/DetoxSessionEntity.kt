package com.detox.tamagotchi.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "detox_sessions")
data class DetoxSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startTime: Long,
    val endTime: Long?,
    val screenOffDurationMs: Long,
    val pointsEarned: Int,
    val recordedAt: Long
)
