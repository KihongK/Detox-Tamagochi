package com.detox.tamagotchi.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.detox.tamagotchi.data.repository.NegativeAppRepository
import com.detox.tamagotchi.data.repository.TamagotchiRepository
import com.detox.tamagotchi.domain.model.EvolutionStage
import com.detox.tamagotchi.service.tracker.GracePeriodManager
import com.detox.tamagotchi.ui.overlay.NegativeAppConfirmationActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

@AndroidEntryPoint
class DetoxAccessibilityService : AccessibilityService() {

    @Inject lateinit var negativeAppRepository: NegativeAppRepository
    @Inject lateinit var gracePeriodManager: GracePeriodManager
    @Inject lateinit var tamagotchiRepository: TamagotchiRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile private var isReady = false

    // Dedup: skip if overlay was launched for same package within window
    private val lastOverlayLaunchTime = ConcurrentHashMap<String, Long>()
    private val pendingPackages = ConcurrentHashMap.newKeySet<String>()

    companion object {
        private const val TAG = "DetoxAccessibility"
        private const val DEDUP_WINDOW_MS = 1000L
        private val SKIP_PACKAGES = setOf(
            "com.android.systemui",
            "com.android.settings",
            "com.android.launcher",
            "com.android.launcher3",
            "com.google.android.apps.nexuslauncher",
            "com.sec.android.app.launcher",
            "com.miui.home",
            "com.huawei.android.launcher",
            // IME / keyboard packages
            "com.google.android.inputmethod.latin",
            "com.google.android.inputmethod.korean",
            "com.samsung.android.honeyboard",
            "com.touchtype.swiftkey",
            "com.swiftkey.swiftkeyapp",
            "com.nuance.swype.input",
            // Notification shade / system
            "android"
        )
        // Full class names that are definitely not Activities
        private val SKIP_CLASS_NAMES = setOf(
            "android.widget.PopupWindow",
            "android.app.Dialog",
            "android.app.AlertDialog",
            "androidx.appcompat.app.AlertDialog",
            "com.google.android.material.bottomsheet.BottomSheetDialog",
            "android.widget.Toast",
            "android.inputmethodservice.InputMethodService",
            "android.widget.AutoCompleteTextView"
        )
        // Class name suffixes that indicate non-Activity windows
        private val SKIP_CLASS_SUFFIXES = setOf(
            "Dialog",
            "DialogFragment",
            "BottomSheetDialog",
            "PopupWindow",
            "Toast",
            "Panel",
            "Popup",
            "InputMethodService"
        )
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        isReady = true
        Log.d(TAG, "Accessibility service connected and ready")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!isReady) {
            Log.d(TAG, "Service not ready, ignoring event")
            return
        }
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val packageName = event.packageName?.toString() ?: return
        Log.d(TAG, "EVENT received: pkg=$packageName class=${event.className}")

        // CRITICAL: Skip own app to prevent infinite loop
        if (packageName == applicationContext.packageName) return

        // Skip system UI, launchers, and IME
        if (packageName in SKIP_PACKAGES || packageName.contains("launcher")) return

        // Filter by className: skip popups, dialogs, toasts, and non-Activity windows
        val className = event.className?.toString() ?: return
        if (className.isEmpty()) return
        if (className in SKIP_CLASS_NAMES) {
            Log.d(TAG, "Skipping non-Activity class (exact match): $className")
            return
        }
        val simpleClassName = className.substringAfterLast('.')
        if (SKIP_CLASS_SUFFIXES.any { simpleClassName.endsWith(it) }) {
            Log.d(TAG, "Skipping non-Activity class (suffix match): $className")
            return
        }
        // Only proceed if the window looks like an Activity (class name ends with "Activity"
        // or contains "Activity" as a word boundary, e.g. "MainActivity", "FeedActivity$Inner")
        if (!simpleClassName.contains("Activity")) {
            Log.d(TAG, "Skipping non-Activity class (no Activity in name): $className")
            return
        }

        // Time-based dedup: skip if overlay was just launched for this package
        val now = System.currentTimeMillis()
        val lastLaunch = lastOverlayLaunchTime[packageName] ?: 0L
        if (now - lastLaunch < DEDUP_WINDOW_MS) return

        Log.d(TAG, "Window changed to: $packageName, checking if negative app...")

        // Prevent concurrent coroutines from launching duplicate overlays
        if (!pendingPackages.add(packageName)) return

        serviceScope.launch {
            try {
                val isNegative = negativeAppRepository.isNegativeApp(packageName)
                Log.d(TAG, "isNegativeApp($packageName) = $isNegative")
                if (!isNegative) return@launch

                if (gracePeriodManager.isInGracePeriod(packageName)) {
                    Log.d(TAG, "$packageName is in grace period, skipping overlay")
                    return@launch
                }

                // Fetch evolution stage for sprite
                val entity = tamagotchiRepository.getTamagotchiSync()
                val evolutionStage = try {
                    entity?.evolutionStage ?: EvolutionStage.EGG.name
                } catch (e: Exception) {
                    EvolutionStage.EGG.name
                }

                // Resolve app label
                val appLabel = try {
                    val pm = applicationContext.packageManager
                    pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
                } catch (e: Exception) {
                    packageName
                }

                // Record launch time for dedup
                lastOverlayLaunchTime[packageName] = System.currentTimeMillis()

                Log.d(TAG, "Launching confirmation overlay for $packageName ($appLabel)")
                val intent = Intent(applicationContext, NegativeAppConfirmationActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    putExtra(NegativeAppConfirmationActivity.EXTRA_PACKAGE_NAME, packageName)
                    putExtra(NegativeAppConfirmationActivity.EXTRA_EVOLUTION_STAGE, evolutionStage)
                    putExtra(NegativeAppConfirmationActivity.EXTRA_APP_LABEL, appLabel)
                }
                applicationContext.startActivity(intent)
            } catch (e: Exception) {
                Log.e(TAG, "Error processing event for $packageName", e)
            } finally {
                pendingPackages.remove(packageName)
            }
        }
    }

    override fun onInterrupt() {
        // no-op
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}
