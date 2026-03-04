package com.detox.tamagotchi.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.widget.RemoteViews
import com.detox.tamagotchi.R
import com.detox.tamagotchi.domain.model.EvolutionStage
import com.detox.tamagotchi.domain.model.TamagotchiSnapshot

object WidgetUpdateHelper {

    fun updateWidgets(context: Context, snapshot: TamagotchiSnapshot) {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val widgetIds = appWidgetManager.getAppWidgetIds(
            ComponentName(context, DetoxWidgetProvider::class.java)
        )
        if (widgetIds.isEmpty()) return

        val views = buildRemoteViews(context, snapshot)
        appWidgetManager.updateAppWidget(widgetIds, views)
    }

    fun buildRemoteViews(context: Context, snapshot: TamagotchiSnapshot): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_detox)

        // Stage icon
        val iconRes = when (snapshot.evolutionStage) {
            EvolutionStage.EGG -> R.drawable.ic_egg
            EvolutionStage.BABY -> R.drawable.ic_baby
            EvolutionStage.ADULT -> R.drawable.ic_adult
        }
        views.setImageViewResource(R.id.widget_stage_icon, iconRes)

        // Name and level
        views.setTextViewText(R.id.widget_name, snapshot.name)
        views.setTextViewText(
            R.id.widget_level,
            context.getString(R.string.widget_level, snapshot.level)
        )

        // HP bar
        val hpPercent = if (snapshot.maxHp > 0) {
            (snapshot.hp * 100) / snapshot.maxHp
        } else 0
        views.setProgressBar(R.id.widget_hp_bar, 100, hpPercent, false)
        views.setTextViewText(
            R.id.widget_hp_text,
            context.getString(R.string.widget_hp, snapshot.hp, snapshot.maxHp)
        )

        // Stats
        val screenOffText = formatMinutes(context, snapshot.screenOffMinutesToday)
        val negativeAppText = formatMinutes(context, snapshot.negativeAppMinutesToday)
        views.setTextViewText(
            R.id.widget_screen_off,
            context.getString(R.string.widget_screen_off, screenOffText)
        )
        views.setTextViewText(
            R.id.widget_negative_app,
            context.getString(R.string.widget_negative_app, negativeAppText)
        )

        return views
    }

    private fun formatMinutes(context: Context, totalMinutes: Long): String {
        return if (totalMinutes >= 60) {
            val hours = totalMinutes / 60
            val mins = totalMinutes % 60
            context.getString(R.string.hours_minutes_format, hours, mins)
        } else {
            context.getString(R.string.minutes_format, totalMinutes)
        }
    }
}
