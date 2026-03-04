package com.detox.tamagotchi.service.tracker

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class UsageStatsTracker @Inject constructor(
    @ApplicationContext private val context: Context,
    private val usageStatsManager: UsageStatsManager
) {
    /**
     * Queries foreground usage per package between [begin] and [end] using event-based API.
     * Returns a map of packageName -> foreground duration in milliseconds.
     * Returns empty map if PACKAGE_USAGE_STATS permission is not granted.
     */
    fun getUsageStatsSince(begin: Long, end: Long): Map<String, Long> {
        if (!hasUsageStatsPermission()) return emptyMap()

        val result = mutableMapOf<String, Long>()
        val resumeTimestamps = mutableMapOf<String, Long>()

        val events = usageStatsManager.queryEvents(begin, end)
        val event = UsageEvents.Event()

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            val pkg = event.packageName ?: continue

            when (event.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> {
                    resumeTimestamps[pkg] = event.timeStamp
                }
                UsageEvents.Event.ACTIVITY_PAUSED -> {
                    val resumeTime = resumeTimestamps.remove(pkg) ?: continue
                    val duration = event.timeStamp - resumeTime
                    if (duration > 0) {
                        result[pkg] = (result[pkg] ?: 0L) + duration
                    }
                }
            }
        }

        // Handle apps still in foreground at query end
        for ((pkg, resumeTime) in resumeTimestamps) {
            val duration = end - resumeTime
            if (duration > 0) {
                result[pkg] = (result[pkg] ?: 0L) + duration
            }
        }

        return result
    }

    private fun hasUsageStatsPermission(): Boolean {
        return try {
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as android.app.AppOpsManager
            val mode = appOps.checkOpNoThrow(
                android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                context.packageName
            )
            mode == android.app.AppOpsManager.MODE_ALLOWED
        } catch (e: Exception) {
            false
        }
    }
}
