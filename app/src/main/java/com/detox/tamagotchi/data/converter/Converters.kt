package com.detox.tamagotchi.data.converter

import androidx.room.TypeConverter
import com.detox.tamagotchi.domain.model.EvolutionStage

class Converters {
    @TypeConverter
    fun fromEvolutionStage(stage: EvolutionStage): String = stage.name

    @TypeConverter
    fun toEvolutionStage(value: String): EvolutionStage = EvolutionStage.valueOf(value)
}
