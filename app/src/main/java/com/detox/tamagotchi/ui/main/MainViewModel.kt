package com.detox.tamagotchi.ui.main

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.detox.tamagotchi.data.DetoxDataStore
import com.detox.tamagotchi.data.entity.TamagotchiEntity
import com.detox.tamagotchi.data.repository.TamagotchiRepository
import com.detox.tamagotchi.domain.model.EvolutionStage
import com.detox.tamagotchi.domain.model.TamagotchiState
import com.detox.tamagotchi.domain.model.UsageSummary
import com.detox.tamagotchi.domain.usecase.GetTodayStatsUseCase
import com.detox.tamagotchi.domain.usecase.InitializeTamagotchiUseCase
import com.detox.tamagotchi.service.ServiceController
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val tamagotchiRepository: TamagotchiRepository,
    private val getTodayStatsUseCase: GetTodayStatsUseCase,
    private val initializeTamagotchiUseCase: InitializeTamagotchiUseCase,
    private val serviceController: ServiceController,
    private val dataStore: DetoxDataStore,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val tamagotchiState: StateFlow<TamagotchiState?> = tamagotchiRepository.getTamagotchi()
        .map { entity -> entity?.toTamagotchiState() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    private val _todayStats = MutableStateFlow(UsageSummary(0L, 0L, 0))
    val todayStats: StateFlow<UsageSummary> = _todayStats.asStateFlow()

    val serviceRunning: StateFlow<Boolean> = dataStore.serviceRunningFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    init {
        viewModelScope.launch {
            initializeTamagotchiUseCase()
            refreshTodayStats()

            // Auto-restart service if it was previously running
            val wasRunning = dataStore.serviceRunningFlow.first()
            if (wasRunning && !serviceController.isServiceRunning(context)) {
                serviceController.start(context)
            }
        }
    }

    fun refreshTodayStats() {
        viewModelScope.launch {
            _todayStats.value = getTodayStatsUseCase()
        }
    }

    fun startService() {
        serviceController.start(context)
    }

    fun stopService() {
        serviceController.stop(context)
    }

    private fun TamagotchiEntity.toTamagotchiState(): TamagotchiState {
        val stage = try {
            EvolutionStage.valueOf(evolutionStage)
        } catch (e: IllegalArgumentException) {
            EvolutionStage.EGG
        }
        return TamagotchiState(
            name = name,
            hp = hp,
            exp = exp,
            level = level,
            evolutionStage = stage,
            lastHpZeroTimestamp = lastHpZeroTimestamp,
            lastLowHpTimestamp = lastLowHpTimestamp,
            lastCheckTimestamp = lastCheckTimestamp
        )
    }
}
