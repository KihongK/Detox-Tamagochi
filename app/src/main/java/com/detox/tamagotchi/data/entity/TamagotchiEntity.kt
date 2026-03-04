package com.detox.tamagotchi.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tamagotchi")
data class TamagotchiEntity(
    @PrimaryKey val id: Long = 1,
    val name: String,
    val hp: Int,
    val exp: Long,
    val level: Int,
    val evolutionStage: String,
    val lastHpZeroTimestamp: Long?,
    val lastLowHpTimestamp: Long?,
    val lastCheckTimestamp: Long,
    val createdAt: Long,
    val updatedAt: Long
)
