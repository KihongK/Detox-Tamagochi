package com.detox.tamagotchi.domain.model

enum class EvolutionStage(val requiredExp: Long, val requiredLevel: Int) {
    EGG(0, 1),
    BABY(500, 5),
    ADULT(2000, 15);

    fun next(): EvolutionStage? = when (this) {
        EGG -> BABY
        BABY -> ADULT
        ADULT -> null
    }

    fun previous(): EvolutionStage? = when (this) {
        EGG -> null
        BABY -> EGG
        ADULT -> BABY
    }
}
