package com.detox.tamagotchi.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.detox.tamagotchi.domain.DataStoreGameBalanceProvider
import com.detox.tamagotchi.domain.GameBalanceConfig
import com.detox.tamagotchi.domain.GameBalanceProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GameBalanceViewModel @Inject constructor(
    private val balanceProvider: GameBalanceProvider
) : ViewModel() {

    private val provider get() = balanceProvider as? DataStoreGameBalanceProvider

    private val _screenOffPoints = MutableStateFlow(GameBalanceConfig.SCREEN_OFF_POINTS_PER_MINUTE)
    val screenOffPoints: StateFlow<Int> = _screenOffPoints.asStateFlow()

    private val _negativePenalty = MutableStateFlow(-GameBalanceConfig.NEGATIVE_APP_PENALTY_PER_MINUTE)
    val negativePenalty: StateFlow<Int> = _negativePenalty.asStateFlow()

    private val _hpRegenThreshold = MutableStateFlow(GameBalanceConfig.HP_REGEN_PER_POSITIVE_POINTS)
    val hpRegenThreshold: StateFlow<Int> = _hpRegenThreshold.asStateFlow()

    private val _hpDamageThreshold = MutableStateFlow(GameBalanceConfig.HP_DAMAGE_PER_NEGATIVE_POINTS)
    val hpDamageThreshold: StateFlow<Int> = _hpDamageThreshold.asStateFlow()

    private val _continuousAlert = MutableStateFlow(GameBalanceConfig.CONTINUOUS_ALERT_MINUTES.toInt())
    val continuousAlert: StateFlow<Int> = _continuousAlert.asStateFlow()

    private val _cumulativeAlert = MutableStateFlow(GameBalanceConfig.CUMULATIVE_ALERT_MINUTES.toInt())
    val cumulativeAlert: StateFlow<Int> = _cumulativeAlert.asStateFlow()

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    init {
        _screenOffPoints.value = balanceProvider.screenOffPointsPerMinute
        _negativePenalty.value = -balanceProvider.negativeAppPenaltyPerMinute
        _hpRegenThreshold.value = balanceProvider.hpRegenPerPositivePoints
        _hpDamageThreshold.value = balanceProvider.hpDamagePerNegativePoints
        _continuousAlert.value = balanceProvider.continuousAlertMinutes.toInt()
        _cumulativeAlert.value = balanceProvider.cumulativeAlertMinutes.toInt()
    }

    fun updateScreenOffPoints(value: Int) { _screenOffPoints.value = value }
    fun updateNegativePenalty(value: Int) { _negativePenalty.value = value }
    fun updateHpRegenThreshold(value: Int) { _hpRegenThreshold.value = value }
    fun updateHpDamageThreshold(value: Int) { _hpDamageThreshold.value = value }
    fun updateContinuousAlert(value: Int) { _continuousAlert.value = value }
    fun updateCumulativeAlert(value: Int) { _cumulativeAlert.value = value }

    fun saveSettings() {
        viewModelScope.launch {
            provider?.updateScreenOffPoints(_screenOffPoints.value)
            provider?.updateNegativePenalty(_negativePenalty.value)
            provider?.updateHpRegenThreshold(_hpRegenThreshold.value)
            provider?.updateHpDamageThreshold(_hpDamageThreshold.value)
            provider?.updateContinuousAlert(_continuousAlert.value)
            provider?.updateCumulativeAlert(_cumulativeAlert.value)
            _saved.value = true
        }
    }

    fun resetToDefaults() {
        _screenOffPoints.value = GameBalanceConfig.SCREEN_OFF_POINTS_PER_MINUTE
        _negativePenalty.value = -GameBalanceConfig.NEGATIVE_APP_PENALTY_PER_MINUTE
        _hpRegenThreshold.value = GameBalanceConfig.HP_REGEN_PER_POSITIVE_POINTS
        _hpDamageThreshold.value = GameBalanceConfig.HP_DAMAGE_PER_NEGATIVE_POINTS
        _continuousAlert.value = GameBalanceConfig.CONTINUOUS_ALERT_MINUTES.toInt()
        _cumulativeAlert.value = GameBalanceConfig.CUMULATIVE_ALERT_MINUTES.toInt()
    }

    fun clearSaved() { _saved.value = false }
}
