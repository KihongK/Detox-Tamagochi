package com.detox.tamagotchi.service.tracker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import javax.inject.Inject

class ScreenStateMonitor @Inject constructor() : BroadcastReceiver() {

    private var screenOffStart: Long? = null
    private var accumulatedScreenOffMs: Long = 0L
    private var onScreenStateChangedListener: ((isScreenOn: Boolean) -> Unit)? = null

    fun setOnScreenStateChangedListener(listener: (isScreenOn: Boolean) -> Unit) {
        onScreenStateChangedListener = listener
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_SCREEN_OFF -> {
                screenOffStart = System.currentTimeMillis()
                onScreenStateChangedListener?.invoke(false)
            }
            Intent.ACTION_SCREEN_ON -> {
                val offStart = screenOffStart
                if (offStart != null) {
                    val duration = System.currentTimeMillis() - offStart
                    if (duration > 0) {
                        accumulatedScreenOffMs += duration
                    }
                    screenOffStart = null
                }
                onScreenStateChangedListener?.invoke(true)
            }
        }
    }

    /**
     * Returns cumulative screen-off duration since last call, then resets the counter.
     */
    @Synchronized
    fun getScreenOffDurationSinceLastCheck(): Long {
        // If screen is currently off, accumulate the ongoing duration
        val offStart = screenOffStart
        val now = System.currentTimeMillis()
        if (offStart != null) {
            val ongoing = now - offStart
            if (ongoing > 0) {
                accumulatedScreenOffMs += ongoing
            }
            screenOffStart = now // reset ongoing start
        }
        val total = accumulatedScreenOffMs
        accumulatedScreenOffMs = 0L
        return total
    }

    fun register(context: Context) {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        }
        context.registerReceiver(this, filter)
    }

    fun unregister(context: Context) {
        try {
            context.unregisterReceiver(this)
        } catch (e: IllegalArgumentException) {
            // Receiver was not registered
        }
    }
}
