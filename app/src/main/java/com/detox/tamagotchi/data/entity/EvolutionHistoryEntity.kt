package com.detox.tamagotchi.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "evolution_history")
data class EvolutionHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fromStage: String,
    val toStage: String,
    val isEvolution: Boolean, // true=evolution, false=devolution
    val timestamp: Long,
    val hpAtTime: Int,
    val levelAtTime: Int
)
