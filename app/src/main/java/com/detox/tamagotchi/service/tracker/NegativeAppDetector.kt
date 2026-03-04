package com.detox.tamagotchi.service.tracker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.detox.tamagotchi.R
import com.detox.tamagotchi.data.repository.NegativeAppRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

class NegativeAppDetector @Inject constructor(
    @ApplicationContext private val context: Context,
    private val usageStatsManager: UsageStatsManager,
    private val negativeAppRepository: NegativeAppRepository
) {
    companion object {
        private const val POLL_INTERVAL_NORMAL_MS = 5 * 60 * 1000L   // 5 minutes
        private const val POLL_INTERVAL_FAST_MS = 15 * 1000L          // 15 seconds
        private const val CHANNEL_EVENTS = "detox_events"
        private const val NOTIFICATION_ID_EVENT = 1003
    }

    private var pollingJob: Job? = null
    private var currentlyDetectedApp: String? = null
    private var currentlyDetectedAppLabel: String? = null

    fun getCurrentApp(): String? = currentlyDetectedApp
    fun getCurrentAppLabel(): String? = currentlyDetectedAppLabel

    fun start(scope: CoroutineScope, onNegativeAppDetected: (String) -> Unit, onNegativeAppLeft: () -> Unit) {
        createEventChannel()
        pollingJob = scope.launch(Dispatchers.IO) {
            var fastPolling = false
            while (isActive) {
                val interval = if (fastPolling) POLL_INTERVAL_FAST_MS else POLL_INTERVAL_NORMAL_MS
                delay(interval)

                val negativePackages = negativeAppRepository.getAllSync().map { it.packageName }.toSet()
                val foregroundApp = getCurrentForegroundApp()

                if (foregroundApp != null && foregroundApp in negativePackages) {
                    if (currentlyDetectedApp != foregroundApp) {
                        currentlyDetectedApp = foregroundApp
                        currentlyDetectedAppLabel = resolveAppLabel(foregroundApp)
                        fireEventNotification(foregroundApp)
                        onNegativeAppDetected(foregroundApp)
                    }
                    fastPolling = true
                } else {
                    if (currentlyDetectedApp != null) {
                        currentlyDetectedApp = null
                        currentlyDetectedAppLabel = null
                        onNegativeAppLeft()
                    }
                    fastPolling = false
                }
            }
        }
    }

    fun stop() {
        pollingJob?.cancel()
        pollingJob = null
        currentlyDetectedApp = null
        currentlyDetectedAppLabel = null
    }

    private fun resolveAppLabel(packageName: String): String {
        return try {
            val pm = context.packageManager
            pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
        } catch (e: Exception) {
            packageName
        }
    }

    private fun getCurrentForegroundApp(): String? {
        val now = System.currentTimeMillis()
        val begin = now - POLL_INTERVAL_FAST_MS * 2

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

    private fun createEventChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_EVENTS,
                context.getString(R.string.event_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.event_channel_description)
                enableVibration(true)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun fireEventNotification(packageName: String) {
        val appLabel = try {
            val pm = context.packageManager
            pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
        } catch (e: Exception) {
            packageName
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_EVENTS)
            .setSmallIcon(R.drawable.ic_egg)
            .setContentTitle(context.getString(R.string.event_app_detected_title))
            .setContentText(context.getString(R.string.event_app_detected_text, appLabel))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_EVENT, notification)
        } catch (e: SecurityException) {
            // Notification permission not granted
        }
    }
}
