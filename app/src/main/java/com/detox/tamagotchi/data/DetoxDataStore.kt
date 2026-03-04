package com.detox.tamagotchi.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.detox.tamagotchi.domain.GameBalanceConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "detox_prefs")

@Singleton
class DetoxDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val KEY_SERVICE_RUNNING = booleanPreferencesKey("service_running")
        val KEY_AUTO_START = booleanPreferencesKey("auto_start")
        val KEY_SCREEN_OFF_POINTS = intPreferencesKey("balance_screen_off_points")
        val KEY_NEGATIVE_PENALTY = intPreferencesKey("balance_negative_penalty")
        val KEY_HP_REGEN_THRESHOLD = intPreferencesKey("balance_hp_regen")
        val KEY_HP_DAMAGE_THRESHOLD = intPreferencesKey("balance_hp_damage")
        val KEY_CONTINUOUS_ALERT = intPreferencesKey("balance_continuous_alert")
        val KEY_CUMULATIVE_ALERT = intPreferencesKey("balance_cumulative_alert")
    }

    val serviceRunningFlow: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[KEY_SERVICE_RUNNING] ?: false }

    val autoStartFlow: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[KEY_AUTO_START] ?: false }

    suspend fun setServiceRunning(running: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_SERVICE_RUNNING] = running
        }
    }

    suspend fun setAutoStart(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_AUTO_START] = enabled
        }
    }

    val screenOffPointsFlow: Flow<Int> = context.dataStore.data
        .map { prefs -> prefs[KEY_SCREEN_OFF_POINTS] ?: GameBalanceConfig.SCREEN_OFF_POINTS_PER_MINUTE }

    val negativePenaltyFlow: Flow<Int> = context.dataStore.data
        .map { prefs -> prefs[KEY_NEGATIVE_PENALTY] ?: -GameBalanceConfig.NEGATIVE_APP_PENALTY_PER_MINUTE }

    val hpRegenThresholdFlow: Flow<Int> = context.dataStore.data
        .map { prefs -> prefs[KEY_HP_REGEN_THRESHOLD] ?: GameBalanceConfig.HP_REGEN_PER_POSITIVE_POINTS }

    val hpDamageThresholdFlow: Flow<Int> = context.dataStore.data
        .map { prefs -> prefs[KEY_HP_DAMAGE_THRESHOLD] ?: GameBalanceConfig.HP_DAMAGE_PER_NEGATIVE_POINTS }

    val continuousAlertFlow: Flow<Int> = context.dataStore.data
        .map { prefs -> prefs[KEY_CONTINUOUS_ALERT] ?: GameBalanceConfig.CONTINUOUS_ALERT_MINUTES.toInt() }

    val cumulativeAlertFlow: Flow<Int> = context.dataStore.data
        .map { prefs -> prefs[KEY_CUMULATIVE_ALERT] ?: GameBalanceConfig.CUMULATIVE_ALERT_MINUTES.toInt() }

    suspend fun setScreenOffPoints(value: Int) {
        context.dataStore.edit { prefs -> prefs[KEY_SCREEN_OFF_POINTS] = value }
    }

    suspend fun setNegativePenalty(value: Int) {
        context.dataStore.edit { prefs -> prefs[KEY_NEGATIVE_PENALTY] = value }
    }

    suspend fun setHpRegenThreshold(value: Int) {
        context.dataStore.edit { prefs -> prefs[KEY_HP_REGEN_THRESHOLD] = value }
    }

    suspend fun setHpDamageThreshold(value: Int) {
        context.dataStore.edit { prefs -> prefs[KEY_HP_DAMAGE_THRESHOLD] = value }
    }

    suspend fun setContinuousAlert(value: Int) {
        context.dataStore.edit { prefs -> prefs[KEY_CONTINUOUS_ALERT] = value }
    }

    suspend fun setCumulativeAlert(value: Int) {
        context.dataStore.edit { prefs -> prefs[KEY_CUMULATIVE_ALERT] = value }
    }
}
