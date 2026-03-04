package com.detox.tamagotchi.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "negative_apps")
data class NegativeAppEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val addedAt: Long
)
