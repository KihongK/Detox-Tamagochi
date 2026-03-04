package com.detox.tamagotchi.domain.usecase

import com.detox.tamagotchi.data.entity.TamagotchiEntity
import com.detox.tamagotchi.data.repository.TamagotchiRepository
import com.detox.tamagotchi.domain.GameBalanceConfig
import com.detox.tamagotchi.domain.model.EvolutionStage
import com.detox.tamagotchi.domain.util.Clock
import javax.inject.Inject

class InitializeTamagotchiUseCase @Inject constructor(
    private val tamagotchiRepository: TamagotchiRepository,
    private val clock: Clock
) {
    suspend operator fun invoke(name: String = "Tama") {
        val existing = tamagotchiRepository.getTamagotchiSync()
        if (existing != null) return

        val now = clock.now()
        tamagotchiRepository.upsert(
            TamagotchiEntity(
                id = 1,
                name = name,
                hp = GameBalanceConfig.MAX_HP,
                exp = 0L,
                level = 1,
                evolutionStage = EvolutionStage.EGG.name,
                lastHpZeroTimestamp = null,
                lastLowHpTimestamp = null,
                lastCheckTimestamp = 0L,
                createdAt = now,
                updatedAt = now
            )
        )
    }
}
