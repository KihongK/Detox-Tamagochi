package com.detox.tamagotchi.service

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class ServiceControllerImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : ServiceController {

    override fun start(context: Context) {
        val intent = Intent(context, DetoxForegroundService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }

    override fun stop(context: Context) {
        val intent = Intent(context, DetoxForegroundService::class.java)
        context.stopService(intent)
    }

    @Suppress("DEPRECATION")
    override fun isServiceRunning(context: Context): Boolean {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        return activityManager.getRunningServices(Int.MAX_VALUE)
            .any { it.service.className == DetoxForegroundService::class.java.name }
    }
}
