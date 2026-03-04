package com.detox.tamagotchi.ui.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.detox.tamagotchi.data.entity.AchievementEntity
import com.detox.tamagotchi.data.entity.EvolutionHistoryEntity
import com.detox.tamagotchi.data.repository.CollectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class CollectionViewModel @Inject constructor(
    private val collectionRepository: CollectionRepository
) : ViewModel() {

    val evolutionHistory: StateFlow<List<EvolutionHistoryEntity>> =
        collectionRepository.getEvolutionHistory()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    val achievements: StateFlow<List<AchievementEntity>> =
        collectionRepository.getAchievements()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    val totalEvolutions: StateFlow<Int> =
        collectionRepository.getEvolutionHistory()
            .map { list -> list.count { it.isEvolution } }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = 0
            )

    val achievementCount: StateFlow<Int> =
        collectionRepository.getAchievements()
            .map { it.size }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = 0
            )
}
