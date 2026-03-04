package com.detox.tamagotchi.domain

import com.detox.tamagotchi.data.DetoxDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataStoreGameBalanceProvider @Inject constructor(
    private val dataStore: DetoxDataStore
) : GameBalanceProvider {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // Stored as positive absolute values; negativeAppPenaltyPerMinute returned as negative
    private var _screenOffPointsPerMinute: Int = GameBalanceConfig.SCREEN_OFF_POINTS_PER_MINUTE
    // Store penalty as positive (e.g. 3), expose as negative (e.g. -3)
    private var _negativePenaltyAbs: Int = -GameBalanceConfig.NEGATIVE_APP_PENALTY_PER_MINUTE
    private var _maxHp: Int = GameBalanceConfig.MAX_HP
    private var _hpRegenPerPositivePoints: Int = GameBalanceConfig.HP_REGEN_PER_POSITIVE_POINTS
    private var _hpDamagePerNegativePoints: Int = GameBalanceConfig.HP_DAMAGE_PER_NEGATIVE_POINTS
    private var _criticalHpThreshold: Int = GameBalanceConfig.CRITICAL_HP_THRESHOLD
    private var _continuousAlertMinutes: Long = GameBalanceConfig.CONTINUOUS_ALERT_MINUTES
    private var _cumulativeAlertMinutes: Long = GameBalanceConfig.CUMULATIVE_ALERT_MINUTES
    private var _checkIntervalMs: Long = GameBalanceConfig.CHECK_INTERVAL_MS

    init {
        scope.launch {
            dataStore.screenOffPointsFlow.collect { _screenOffPointsPerMinute = it }
        }
        scope.launch {
            dataStore.negativePenaltyFlow.collect { _negativePenaltyAbs = it }
        }
        scope.launch {
            dataStore.hpRegenThresholdFlow.collect { _hpRegenPerPositivePoints = it }
        }
        scope.launch {
            dataStore.hpDamageThresholdFlow.collect { _hpDamagePerNegativePoints = it }
        }
        scope.launch {
            dataStore.continuousAlertFlow.collect { _continuousAlertMinutes = it.toLong() }
        }
        scope.launch {
            dataStore.cumulativeAlertFlow.collect { _cumulativeAlertMinutes = it.toLong() }
        }
    }

    override val screenOffPointsPerMinute: Int get() = _screenOffPointsPerMinute
    // Return negative so CalculatePointsUseCase gets e.g. -3
    override val negativeAppPenaltyPerMinute: Int get() = -_negativePenaltyAbs
    override val maxHp: Int get() = _maxHp
    override val hpRegenPerPositivePoints: Int get() = _hpRegenPerPositivePoints
    override val hpDamagePerNegativePoints: Int get() = _hpDamagePerNegativePoints
    override val criticalHpThreshold: Int get() = _criticalHpThreshold
    override val continuousAlertMinutes: Long get() = _continuousAlertMinutes
    override val cumulativeAlertMinutes: Long get() = _cumulativeAlertMinutes
    override val checkIntervalMs: Long get() = _checkIntervalMs

    suspend fun updateScreenOffPoints(value: Int) {
        _screenOffPointsPerMinute = value
        dataStore.setScreenOffPoints(value)
    }

    suspend fun updateNegativePenalty(value: Int) {
        _negativePenaltyAbs = value
        dataStore.setNegativePenalty(value)
    }

    suspend fun updateHpRegenThreshold(value: Int) {
        _hpRegenPerPositivePoints = value
        dataStore.setHpRegenThreshold(value)
    }

    suspend fun updateHpDamageThreshold(value: Int) {
        _hpDamagePerNegativePoints = value
        dataStore.setHpDamageThreshold(value)
    }

    suspend fun updateContinuousAlert(value: Int) {
        _continuousAlertMinutes = value.toLong()
        dataStore.setContinuousAlert(value)
    }

    suspend fun updateCumulativeAlert(value: Int) {
        _cumulativeAlertMinutes = value.toLong()
        dataStore.setCumulativeAlert(value)
    }

    suspend fun resetToDefaults() {
        updateScreenOffPoints(GameBalanceConfig.SCREEN_OFF_POINTS_PER_MINUTE)
        updateNegativePenalty(-GameBalanceConfig.NEGATIVE_APP_PENALTY_PER_MINUTE)
        updateHpRegenThreshold(GameBalanceConfig.HP_REGEN_PER_POSITIVE_POINTS)
        updateHpDamageThreshold(GameBalanceConfig.HP_DAMAGE_PER_NEGATIVE_POINTS)
        updateContinuousAlert(GameBalanceConfig.CONTINUOUS_ALERT_MINUTES.toInt())
        updateCumulativeAlert(GameBalanceConfig.CUMULATIVE_ALERT_MINUTES.toInt())
    }
}
