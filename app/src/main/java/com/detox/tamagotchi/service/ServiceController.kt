package com.detox.tamagotchi.service

import android.content.Context

interface ServiceController {
    fun start(context: Context)
    fun stop(context: Context)
    fun isServiceRunning(context: Context): Boolean
}
