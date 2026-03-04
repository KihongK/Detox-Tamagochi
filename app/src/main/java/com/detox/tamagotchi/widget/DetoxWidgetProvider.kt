package com.detox.tamagotchi.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import com.detox.tamagotchi.data.DetoxDatabase
import com.detox.tamagotchi.data.dao.TamagotchiDao
import com.detox.tamagotchi.data.dao.UsageRecordDao
import com.detox.tamagotchi.domain.GameBalanceConfig
import com.detox.tamagotchi.domain.model.EvolutionStage
import com.detox.tamagotchi.domain.model.TamagotchiSnapshot
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DetoxWidgetProvider : AppWidgetProvider() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface WidgetEntryPoint {
        fun tamagotchiDao(): TamagotchiDao
        fun usageRecordDao(): UsageRecordDao
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val appContext = context.applicationContext
        val entryPoint = EntryPointAccessors.fromApplication(
            appContext,
            WidgetEntryPoint::class.java
        )

        val goAsync = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val tamagotchiDao = entryPoint.tamagotchiDao()
                val usageRecordDao = entryPoint.usageRecordDao()

                val entity = tamagotchiDao.getTamagotchiSync()
                if (entity != null) {
                    val startOfDay = getStartOfDayMillis()
                    val negativeMinutes = usageRecordDao.getTodayNegativeUsageMinutes(startOfDay)

                    val snapshot = TamagotchiSnapshot(
                        name = entity.name,
                        hp = entity.hp,
                        maxHp = GameBalanceConfig.MAX_HP,
                        exp = entity.exp,
                        level = entity.level,
                        evolutionStage = try {
                            EvolutionStage.valueOf(entity.evolutionStage)
                        } catch (e: IllegalArgumentException) {
                            EvolutionStage.EGG
                        },
                        screenOffMinutesToday = 0L,
                        negativeAppMinutesToday = negativeMinutes,
                        netPoints = 0,
                        isServiceRunning = false
                    )

                    val views = WidgetUpdateHelper.buildRemoteViews(appContext, snapshot)
                    appWidgetManager.updateAppWidget(appWidgetIds, views)
                }
            } finally {
                goAsync.finish()
            }
        }
    }

    private fun getStartOfDayMillis(): Long {
        val cal = java.util.Calendar.getInstance()
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
