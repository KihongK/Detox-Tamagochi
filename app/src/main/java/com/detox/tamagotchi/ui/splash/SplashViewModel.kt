package com.detox.tamagotchi.ui.splash

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.detox.tamagotchi.data.repository.NegativeAppRepository
import com.detox.tamagotchi.data.repository.TamagotchiRepository
import com.detox.tamagotchi.domain.model.ActivityCategory
import com.detox.tamagotchi.domain.model.EvolutionStage
import com.detox.tamagotchi.domain.model.SpriteResolver
import com.detox.tamagotchi.service.DetoxAccessibilityService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class SplashUiState(
    val loadingMessage: String = "초기화 중...",
    val progress: Float = 0f,
    val isLoading: Boolean = true,
    val needsPermissions: Boolean = false,
    val hasUsageStatsPermission: Boolean = false,
    val hasNotificationPermission: Boolean = false,
    val hasAccessibilityPermission: Boolean = false,
    val allPermissionsGranted: Boolean = false,
    val isReady: Boolean = false
)

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val tamagotchiRepository: TamagotchiRepository,
    private val negativeAppRepository: NegativeAppRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(SplashUiState())
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    fun startLoading() {
        viewModelScope.launch {
            // Step 1: Load tamagotchi data
            updateState("캐릭터 데이터 로딩...", 0.1f)
            withContext(Dispatchers.IO) {
                tamagotchiRepository.getTamagotchiSync()
            }

            // Step 2: Preload sprite resources
            updateState("캐릭터 에셋 로딩...", 0.3f)
            withContext(Dispatchers.IO) {
                preloadSprites()
            }

            // Step 3: Load installed app list
            updateState("설치된 앱 목록 조회...", 0.5f)
            withContext(Dispatchers.IO) {
                negativeAppRepository.getAllSync()
            }

            // Step 4: Load negative app list
            updateState("자극 앱 설정 로딩...", 0.7f)
            withContext(Dispatchers.IO) {
                negativeAppRepository.getAllNegativePackages()
            }

            // Step 5: Check permissions
            updateState("권한 확인 중...", 0.9f)
            delay(300)
            checkPermissions()

            updateState("준비 완료!", 1.0f)
            delay(200)

            val state = _uiState.value
            if (state.allPermissionsGranted) {
                _uiState.value = state.copy(isLoading = false, isReady = true)
            } else {
                _uiState.value = state.copy(isLoading = false, needsPermissions = true)
            }
        }
    }

    fun checkPermissions() {
        val usageStats = checkUsageStatsPermission()
        val notification = checkNotificationPermission()
        val accessibility = checkAccessibilityPermission()
        val allGranted = usageStats && notification && accessibility

        _uiState.value = _uiState.value.copy(
            hasUsageStatsPermission = usageStats,
            hasNotificationPermission = notification,
            hasAccessibilityPermission = accessibility,
            allPermissionsGranted = allGranted
        )
    }

    fun onAllPermissionsGranted() {
        _uiState.value = _uiState.value.copy(
            needsPermissions = false,
            allPermissionsGranted = true,
            isReady = true
        )
    }

    private fun preloadSprites() {
        for (stage in EvolutionStage.entries) {
            for (category in ActivityCategory.entries) {
                SpriteResolver.resolve(stage, category)
            }
        }
    }

    private fun updateState(message: String, progress: Float) {
        _uiState.value = _uiState.value.copy(
            loadingMessage = message,
            progress = progress
        )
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
