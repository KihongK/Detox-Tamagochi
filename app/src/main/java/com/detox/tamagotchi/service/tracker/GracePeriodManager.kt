package com.detox.tamagotchi.service.tracker

import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GracePeriodManager @Inject constructor() {

    companion object {
        private const val GRACE_PERIOD_MS = 5 * 60 * 1000L // 5 minutes
    }

    private val graceExpiry = ConcurrentHashMap<String, Long>()

    fun isInGracePeriod(packageName: String): Boolean {
        val expiry = graceExpiry[packageName] ?: return false
        if (System.currentTimeMillis() < expiry) return true
        graceExpiry.remove(packageName)
        return false
    }

    fun startGracePeriod(packageName: String) {
        graceExpiry[packageName] = System.currentTimeMillis() + GRACE_PERIOD_MS
    }

    fun clearGracePeriod(packageName: String) {
        graceExpiry.remove(packageName)
    }
}
