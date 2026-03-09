package com.detox.tamagotchi.ui.settings

import android.app.AppOpsManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import android.provider.Settings
import com.detox.tamagotchi.service.DetoxAccessibilityService
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.detox.tamagotchi.data.DetoxDataStore
import com.detox.tamagotchi.data.repository.TamagotchiRepository
import com.detox.tamagotchi.data.entity.TamagotchiEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val dataStore: DetoxDataStore,
    private val tamagotchiRepository: TamagotchiRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _hasUsageStatsPermission = MutableStateFlow(false)
    val hasUsageStatsPermission: StateFlow<Boolean> = _hasUsageStatsPermission.asStateFlow()

    private val _hasNotificationPermission = MutableStateFlow(false)
    val hasNotificationPermission: StateFlow<Boolean> = _hasNotificationPermission.asStateFlow()

    private val _hasAccessibilityPermission = MutableStateFlow(false)
    val hasAccessibilityPermission: StateFlow<Boolean> = _hasAccessibilityPermission.asStateFlow()

    val autoStart: StateFlow<Boolean> = dataStore.autoStartFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    private val _tamagotchiName = MutableStateFlow("Tama")
    val tamagotchiName: StateFlow<String> = _tamagotchiName.asStateFlow()

    init {
        checkPermissions()
        viewModelScope.launch {
            tamagotchiRepository.getTamagotchi().collect { entity ->
                entity?.let { _tamagotchiName.value = it.name }
            }
        }
    }

    fun checkPermissions() {
        _hasUsageStatsPermission.value = checkUsageStatsPermission()
        _hasNotificationPermission.value = checkNotificationPermission()
        _hasAccessibilityPermission.value = checkAccessibilityPermission()
    }

    fun setAutoStart(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.setAutoStart(enabled)
        }
    }

    fun saveTamagotchiName(name: String) {
        viewModelScope.launch {
            val entity = tamagotchiRepository.getTamagotchiSync() ?: return@launch
            tamagotchiRepository.upsert(entity.copy(name = name))
            _tamagotchiName.value = name
        }
    }

    private fun checkUsageStatsPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    private fun checkNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun checkAccessibilityPermission(): Boolean {
        val service = "${context.packageName}/${DetoxAccessibilityService::class.java.canonicalName}"
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabledServices.contains(service)
    }
}
