package com.detox.tamagotchi.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.detox.tamagotchi.MainActivity
import com.detox.tamagotchi.R
import com.detox.tamagotchi.domain.model.ActivityCategory
import com.detox.tamagotchi.domain.model.EvolutionStage
import com.detox.tamagotchi.domain.model.TamagotchiSnapshot
import com.detox.tamagotchi.domain.usecase.AlertLevel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        const val CHANNEL_FOREGROUND = "detox_foreground"
        const val CHANNEL_WARNINGS = "detox_warnings"
        const val NOTIFICATION_ID_FOREGROUND = 1001
        const val NOTIFICATION_ID_WARNING = 1002
    }

    // Bitmap cache for largeIcon to avoid repeated allocation
    private var cachedLargeIcon: Bitmap? = null
    private var cachedLargeIconResId: Int = 0

    fun createChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val foregroundChannel = NotificationChannel(
                CHANNEL_FOREGROUND,
                context.getString(R.string.foreground_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = context.getString(R.string.foreground_channel_description)
                setSound(null, null)
                enableVibration(false)
            }

            val warningChannel = NotificationChannel(
                CHANNEL_WARNINGS,
                context.getString(R.string.warning_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.warning_channel_description)
                enableVibration(true)
            }

            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(foregroundChannel)
            notificationManager.createNotificationChannel(warningChannel)
        }
    }

    /**
     * Live Update ProgressStyle notification with HP bar, character sprite, and status info.
     */
    fun buildLiveUpdateNotification(snapshot: TamagotchiSnapshot): Notification {
        val contentIntent = buildContentIntent()
        val hpPercent = if (snapshot.maxHp > 0) {
            (snapshot.hp * 100) / snapshot.maxHp
        } else {
            0
        }

        val contentText = if (snapshot.currentNegativeAppLabel != null) {
            val appName = snapshot.currentNegativeAppLabel.let { label ->
                if (label.contains('.')) label.substringAfterLast('.') else label
            }
            "${snapshot.activityCategory.displayName} - $appName"
        } else {
            "${snapshot.activityCategory.displayName} 활동 중"
        }

        return NotificationCompat.Builder(context, CHANNEL_FOREGROUND)
            .setSmallIcon(getStatusSmallIcon(snapshot.activityCategory))
            .setLargeIcon(getLargeIconBitmap(snapshot))
            .setContentTitle("${snapshot.name} Lv.${snapshot.level}")
            .setContentText(contentText)
            .setProgress(100, hpPercent, false)
            .setSubText("HP ${hpPercent}%")
            .setOngoing(true)
            .setRequestPromotedOngoing(true)
            .setContentIntent(contentIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    /**
     * Simple fallback notification before snapshot is available (e.g. service cold start).
     */
    fun buildFallbackNotification(statusText: String): Notification {
        val contentIntent = buildContentIntent()
        return NotificationCompat.Builder(context, CHANNEL_FOREGROUND)
            .setSmallIcon(R.drawable.ic_status_happy)
            .setContentTitle(context.getString(R.string.app_name))
            .setContentText(statusText)
            .setContentIntent(contentIntent)
            .setProgress(100, 0, true)
            .setSubText("HP ---%")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setRequestPromotedOngoing(true)
            .build()
    }

    fun showWarningNotification(alertLevel: AlertLevel) {
        val (title, text) = when (alertLevel) {
            AlertLevel.WARNING -> Pair(
                context.getString(R.string.warning_15min_title),
                context.getString(R.string.warning_15min_text)
            )
            AlertLevel.STRONG_WARNING -> Pair(
                context.getString(R.string.warning_30min_title),
                context.getString(R.string.warning_30min_text)
            )
            AlertLevel.NONE -> return
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_WARNINGS)
            .setSmallIcon(R.drawable.ic_egg)
            .setContentTitle(title)
            .setContentText(text)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        with(NotificationManagerCompat.from(context)) {
            notify(NOTIFICATION_ID_WARNING, notification)
        }
    }

    // --- Private helpers ---

    private fun getStatusSmallIcon(category: ActivityCategory): Int = when (category) {
        ActivityCategory.SLEEPING -> R.drawable.ic_status_sleeping
        ActivityCategory.PEACEFUL -> R.drawable.ic_status_happy
        ActivityCategory.SNS -> R.drawable.ic_status_happy
        ActivityCategory.VIDEO -> R.drawable.ic_status_sad
        ActivityCategory.GAME -> R.drawable.ic_status_sad
        ActivityCategory.DANGER -> R.drawable.ic_status_danger
    }

    private fun getStageIcon(stage: EvolutionStage): Int = when (stage) {
        EvolutionStage.EGG -> R.drawable.ic_egg
        EvolutionStage.BABY -> R.drawable.ic_baby
        EvolutionStage.ADULT -> R.drawable.ic_adult
    }

    private fun getLargeIconBitmap(snapshot: TamagotchiSnapshot): Bitmap {
        val resId = if (snapshot.spriteResId != 0) snapshot.spriteResId
                    else getStageIcon(snapshot.evolutionStage)
        return getCachedLargeIcon(resId)
    }

    private fun getCachedLargeIcon(@DrawableRes resId: Int): Bitmap {
        cachedLargeIcon?.takeIf { resId == cachedLargeIconResId }?.let { return it }
        cachedLargeIcon?.recycle()
        val bitmap = vectorToBitmap(resId)
        cachedLargeIcon = bitmap
        cachedLargeIconResId = resId
        return bitmap
    }

    private fun vectorToBitmap(@DrawableRes resId: Int, sizeDp: Int = 64): Bitmap {
        val drawable = ContextCompat.getDrawable(context, resId)!!
        val sizePx = (sizeDp * context.resources.displayMetrics.density).toInt()
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, sizePx, sizePx)
        drawable.draw(canvas)
        return bitmap
    }

    private fun buildContentIntent(): PendingIntent = PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        },
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private fun getNotificationManager(): NotificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
}
