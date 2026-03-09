package com.detox.tamagotchi.service

import android.app.NotificationManager
import android.content.Intent
import androidx.lifecycle.lifecycleScope
import com.detox.tamagotchi.data.DetoxDataStore
import com.detox.tamagotchi.data.dao.DetoxSessionDao
import com.detox.tamagotchi.data.dao.TamagotchiDao
import com.detox.tamagotchi.data.dao.UsageRecordDao
import com.detox.tamagotchi.data.entity.DetoxSessionEntity
import com.detox.tamagotchi.data.entity.UsageRecordEntity
import com.detox.tamagotchi.data.repository.NegativeAppRepository
import com.detox.tamagotchi.domain.GameBalanceConfig
import com.detox.tamagotchi.domain.model.EvolutionStage
import com.detox.tamagotchi.domain.model.TamagotchiSnapshot
import com.detox.tamagotchi.domain.usecase.AlertLevel
import com.detox.tamagotchi.domain.usecase.CalculatePointsUseCase
import com.detox.tamagotchi.domain.usecase.CheckAlertConditionsUseCase
import com.detox.tamagotchi.domain.usecase.RecoverMissedPeriodsUseCase
import com.detox.tamagotchi.domain.usecase.UpdateTamagotchiUseCase
import com.detox.tamagotchi.domain.model.ActivityCategory
import com.detox.tamagotchi.domain.model.SpriteResolver
import com.detox.tamagotchi.notification.NotificationHelper
import com.detox.tamagotchi.service.tracker.ForegroundAppMonitor
import com.detox.tamagotchi.service.tracker.NegativeAppDetector
import com.detox.tamagotchi.service.tracker.ScreenStateMonitor
import com.detox.tamagotchi.service.tracker.UsageStatsTracker
import com.detox.tamagotchi.widget.WidgetUpdateHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@AndroidEntryPoint
class DetoxForegroundService : androidx.lifecycle.LifecycleService() {

    @Inject lateinit var usageStatsTracker: UsageStatsTracker
    @Inject lateinit var screenStateMonitor: ScreenStateMonitor
    @Inject lateinit var calculatePointsUseCase: CalculatePointsUseCase
    @Inject lateinit var updateTamagotchiUseCase: UpdateTamagotchiUseCase
    @Inject lateinit var checkAlertConditionsUseCase: CheckAlertConditionsUseCase
    @Inject lateinit var recoverMissedPeriodsUseCase: RecoverMissedPeriodsUseCase
    @Inject lateinit var negativeAppRepository: NegativeAppRepository
    @Inject lateinit var detoxDataStore: DetoxDataStore
    @Inject lateinit var notificationHelper: NotificationHelper
    @Inject lateinit var negativeAppDetector: NegativeAppDetector
    @Inject lateinit var foregroundAppMonitor: ForegroundAppMonitor
    @Inject lateinit var tamagotchiDao: TamagotchiDao
    @Inject lateinit var usageRecordDao: UsageRecordDao
    @Inject lateinit var detoxSessionDao: DetoxSessionDao

    private val notificationManager by lazy {
        getSystemService(NOTIFICATION_SERVICE) as NotificationManager
    }

    // Warning notification cooldown: only show same alert level once per 30 minutes
    private var lastWarningLevel: AlertLevel = AlertLevel.NONE
    private var lastWarningTimeMs: Long = 0L
    private companion object {
        const val WARNING_COOLDOWN_MS = 30 * 60 * 1000L // 30 minutes
    }

    override fun onCreate() {
        super.onCreate()

        notificationHelper.createChannels()
        startForeground(NotificationHelper.NOTIFICATION_ID_FOREGROUND, notificationHelper.buildFallbackNotification("Detox monitoring active..."))
        screenStateMonitor.register(this)

        negativeAppDetector.start(
            scope = lifecycleScope,
            onNegativeAppDetected = { packageName ->
                // Fast polling already engaged inside detector
            },
            onNegativeAppLeft = {
                // Slow polling resumes inside detector
            }
        )

        foregroundAppMonitor.setListener(object : ForegroundAppMonitor.OnActivityCategoryChangedListener {
            override fun onCategoryChanged(category: ActivityCategory, packageName: String?, appLabel: String?) {
                lifecycleScope.launch {
                    val snapshot = buildRealtimeSnapshot(category) ?: return@launch
                    notificationManager.notify(NotificationHelper.NOTIFICATION_ID_FOREGROUND, notificationHelper.buildLiveUpdateNotification(snapshot))
                }
            }
        })
        foregroundAppMonitor.start(lifecycleScope)

        screenStateMonitor.setOnScreenStateChangedListener { isScreenOn ->
            foregroundAppMonitor.setScreenState(isScreenOn)
        }

        lifecycleScope.launch {
            // Immediately show live notification with current data
            val initialSnapshot = buildRealtimeSnapshot(foregroundAppMonitor.getCurrentCategory())
            if (initialSnapshot != null) {
                notificationManager.notify(NotificationHelper.NOTIFICATION_ID_FOREGROUND, notificationHelper.buildLiveUpdateNotification(initialSnapshot))
            }

            // Recover any missed periods since last service run
            recoverMissedPeriodsUseCase(
                getUsageStatsSince = { begin, end ->
                    usageStatsTracker.getUsageStatsSince(begin, end)
                },
                getNegativePackages = {
                    negativeAppRepository.getAllNegativePackages()
                }
            )

            // Main polling loop
            while (isActive) {
                delay(GameBalanceConfig.CHECK_INTERVAL_MS)
                runCheckCycle()
            }
        }
    }

    private suspend fun runCheckCycle() {
        val now = System.currentTimeMillis()
        val begin = now - GameBalanceConfig.CHECK_INTERVAL_MS

        val usageMap = usageStatsTracker.getUsageStatsSince(begin, now)
        val screenOffMs = screenStateMonitor.getScreenOffDurationSinceLastCheck()

        val negativePackages = negativeAppRepository.getAllNegativePackages()
        val negativeAppMs = usageMap
            .filter { it.key in negativePackages }
            .values
            .sum()
        val negativeAppMinutes = negativeAppMs / 60_000L
        val screenOffMinutes = screenOffMs / 60_000L

        val pointResult = calculatePointsUseCase(screenOffMinutes, negativeAppMinutes)
        updateTamagotchiUseCase(pointResult)

        // Persist screen-off session to DB
        if (screenOffMs > 0) {
            detoxSessionDao.insert(
                DetoxSessionEntity(
                    startTime = begin,
                    endTime = now,
                    screenOffDurationMs = screenOffMs,
                    pointsEarned = pointResult.positivePoints,
                    recordedAt = now
                )
            )
        }

        // Persist negative app usage records to DB
        val negativeUsageEntries = usageMap.filter { it.key in negativePackages }
        for ((pkg, durationMs) in negativeUsageEntries) {
            if (durationMs > 0) {
                usageRecordDao.insert(
                    UsageRecordEntity(
                        packageName = pkg,
                        appName = pkg.substringAfterLast('.'),
                        usageDurationMs = durationMs,
                        isNegativeApp = true,
                        pointsApplied = 0,
                        recordedAt = now
                    )
                )
            }
        }

        val alertLevel = checkAlertConditionsUseCase()

        // Build snapshot for widget + rich notification (reads accumulated totals from DB)
        val snapshot = buildSnapshot()

        // Update widget
        if (snapshot != null) {
            WidgetUpdateHelper.updateWidgets(applicationContext, snapshot)
            notificationManager.notify(NotificationHelper.NOTIFICATION_ID_FOREGROUND, notificationHelper.buildLiveUpdateNotification(snapshot))
        } else {
            val statusText = when (alertLevel) {
                AlertLevel.STRONG_WARNING -> "Warning: Heavy negative app usage today!"
                AlertLevel.WARNING -> "Caution: Extended negative app session detected."
                AlertLevel.NONE -> "Detox monitoring active..."
            }
            notificationManager.notify(NotificationHelper.NOTIFICATION_ID_FOREGROUND, notificationHelper.buildFallbackNotification(statusText))
        }

        if (alertLevel != AlertLevel.NONE) {
            val now = System.currentTimeMillis()
            val shouldShow = alertLevel != lastWarningLevel || (now - lastWarningTimeMs >= WARNING_COOLDOWN_MS)
            if (shouldShow) {
                notificationHelper.showWarningNotification(alertLevel)
                lastWarningLevel = alertLevel
                lastWarningTimeMs = now
            }
        }
    }

    private suspend fun buildSnapshot(): TamagotchiSnapshot? {
        return buildSnapshotBase(
            category = foregroundAppMonitor.getCurrentCategory(),
            negativeApp = negativeAppDetector.getCurrentApp(),
            negativeAppLabel = negativeAppDetector.getCurrentAppLabel()
        )
    }

    private suspend fun buildRealtimeSnapshot(category: ActivityCategory): TamagotchiSnapshot? {
        return buildSnapshotBase(
            category = category,
            negativeApp = foregroundAppMonitor.getCurrentApp(),
            negativeAppLabel = foregroundAppMonitor.getCurrentAppLabel()
        )
    }

    private suspend fun buildSnapshotBase(
        category: ActivityCategory,
        negativeApp: String? = null,
        negativeAppLabel: String? = null
    ): TamagotchiSnapshot? {
        val entity = tamagotchiDao.getTamagotchiSync() ?: return null
        val startOfDay = getStartOfDayMillis()
        val negativeMinutesToday = usageRecordDao.getTodayNegativeUsageMinutes(startOfDay)
        val screenOffMinutesToday = detoxSessionDao.getTodayScreenOffMinutes(startOfDay)
        val stage = try {
            EvolutionStage.valueOf(entity.evolutionStage)
        } catch (e: IllegalArgumentException) {
            EvolutionStage.EGG
        }
        val netPoints = calculateDailyNetPoints(screenOffMinutesToday, negativeMinutesToday)
        return TamagotchiSnapshot(
            name = entity.name,
            hp = entity.hp,
            maxHp = GameBalanceConfig.MAX_HP,
            exp = entity.exp,
            level = entity.level,
            evolutionStage = stage,
            screenOffMinutesToday = screenOffMinutesToday,
            negativeAppMinutesToday = negativeMinutesToday,
            netPoints = netPoints,
            isServiceRunning = true,
            currentNegativeApp = negativeApp,
            currentNegativeAppLabel = negativeAppLabel,
            activityCategory = category,
            spriteResId = SpriteResolver.resolve(stage, category)
        )
    }

    private fun calculateDailyNetPoints(screenOffMinutes: Long, negativeAppMinutes: Long): Int {
        val positive = (screenOffMinutes * GameBalanceConfig.SCREEN_OFF_POINTS_PER_MINUTE).toInt()
        val negative = (negativeAppMinutes * GameBalanceConfig.NEGATIVE_APP_PENALTY_PER_MINUTE).toInt()
        return positive + negative
    }

    private fun getStartOfDayMillis(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        lifecycleScope.launch {
            detoxDataStore.setServiceRunning(true)
        }
        return START_STICKY
    }

    override fun onDestroy() {
        negativeAppDetector.stop()
        foregroundAppMonitor.stop()
        screenStateMonitor.unregister(this)
        lifecycleScope.launch {
            detoxDataStore.setServiceRunning(false)
        }
        super.onDestroy()
    }
}
