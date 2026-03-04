package com.detox.tamagotchi.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usage_records")
data class UsageRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String,
    val appName: String,
    val usageDurationMs: Long,
    val isNegativeApp: Boolean,
    val pointsApplied: Int,
    val recordedAt: Long
)
