package com.detox.tamagotchi.service.tracker

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import com.detox.tamagotchi.data.repository.NegativeAppRepository
import com.detox.tamagotchi.domain.model.ActivityCategory
import com.detox.tamagotchi.notification.NotificationHelper
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ForegroundAppMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val usageStatsManager: UsageStatsManager,
    private val appCategoryClassifier: AppCategoryClassifier,
    private val negativeAppRepository: NegativeAppRepository,
    private val notificationHelper: NotificationHelper
) {

    interface OnActivityCategoryChangedListener {
        fun onCategoryChanged(category: ActivityCategory, packageName: String?, appLabel: String?)
    }

    companion object {
        private const val POLL_INTERVAL_MS = 15 * 1000L // 15 seconds
        private const val LOOK_BACK_MS = POLL_INTERVAL_MS * 2
    }

    private var pollingJob: Job? = null
    private var listener: OnActivityCategoryChangedListener? = null

    @Volatile private var currentCategory: ActivityCategory = ActivityCategory.PEACEFUL
    @Volatile private var currentApp: String? = null
    @Volatile private var currentAppLabel: String? = null
    @Volatile private var isScreenOn: Boolean = true

    fun setListener(listener: OnActivityCategoryChangedListener) {
        this.listener = listener
    }

    fun getCurrentCategory(): ActivityCategory = currentCategory
    fun getCurrentApp(): String? = currentApp
    fun getCurrentAppLabel(): String? = currentAppLabel

    fun start(scope: CoroutineScope) {
        pollingJob = scope.launch(Dispatchers.IO) {
            while (isActive) {
                delay(POLL_INTERVAL_MS)
                if (isScreenOn) {
                    detectAndNotify()
                }
            }
        }
    }

    fun stop() {
        pollingJob?.cancel()
        pollingJob = null
        currentApp = null
        currentAppLabel = null
        currentCategory = ActivityCategory.PEACEFUL
    }

    fun setScreenState(isScreenOn: Boolean) {
        this.isScreenOn = isScreenOn
        if (!isScreenOn) {
            val prevCategory = currentCategory
            currentCategory = ActivityCategory.SLEEPING
            currentApp = null
            currentAppLabel = null
            if (prevCategory != ActivityCategory.SLEEPING) {
                listener?.onCategoryChanged(ActivityCategory.SLEEPING, null, null)
            }
        } else {
            // Screen turned on: immediately detect current app
            pollingJob?.let {
                // Detection will happen on the next poll cycle; trigger inline
            }
        }
    }

    private suspend fun detectAndNotify() {
        val foregroundPackage = getCurrentForegroundApp() ?: return

        val newCategory = appCategoryClassifier.classify(foregroundPackage)
        val newLabel = resolveAppLabel(foregroundPackage)

        val categoryChanged = newCategory != currentCategory || foregroundPackage != currentApp

        currentApp = foregroundPackage
        currentAppLabel = newLabel

        if (categoryChanged) {
            currentCategory = newCategory
            listener?.onCategoryChanged(newCategory, foregroundPackage, newLabel)

            // Fire event notification for negative apps (preserve NegativeAppDetector behavior)
            if (newCategory == ActivityCategory.DANGER) {
                fireNegativeAppNotification(foregroundPackage, newLabel)
            }
        }
    }

    private fun getCurrentForegroundApp(): String? {
        val now = System.currentTimeMillis()
        val begin = now - LOOK_BACK_MS

        return try {
            val events = usageStatsManager.queryEvents(begin, now)
            val event = UsageEvents.Event()
            var lastResumedPackage: String? = null

            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                    lastResumedPackage = event.packageName
                }
            }
            lastResumedPackage
        } catch (e: Exception) {
            null
        }
    }

    private fun resolveAppLabel(packageName: String): String {
        return try {
            val pm = context.packageManager
            pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
        } catch (e: Exception) {
            packageName
        }
    }

    private fun fireNegativeAppNotification(packageName: String, appLabel: String) {
        // Delegate to NotificationHelper for negative app event notifications
        // NotificationHelper already has channel setup; use a simple transient notification
        try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            val channelId = "detox_events"
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                val channel = android.app.NotificationChannel(
                    channelId,
                    context.getString(com.detox.tamagotchi.R.string.event_channel_name),
                    android.app.NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(com.detox.tamagotchi.R.string.event_channel_description)
                    enableVibration(true)
                }
                nm.createNotificationChannel(channel)
            }
            val notification = androidx.core.app.NotificationCompat.Builder(context, channelId)
                .setSmallIcon(com.detox.tamagotchi.R.drawable.ic_egg)
                .setContentTitle(context.getString(com.detox.tamagotchi.R.string.event_app_detected_title))
                .setContentText(context.getString(com.detox.tamagotchi.R.string.event_app_detected_text, appLabel))
                .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()
            nm.notify(1003, notification)
        } catch (e: SecurityException) {
            // Notification permission not granted
        }
    }
}
