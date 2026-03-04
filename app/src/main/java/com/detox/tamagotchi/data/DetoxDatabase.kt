package com.detox.tamagotchi.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.detox.tamagotchi.data.converter.Converters
import com.detox.tamagotchi.data.dao.AchievementDao
import com.detox.tamagotchi.data.dao.DetoxSessionDao
import com.detox.tamagotchi.data.dao.EvolutionHistoryDao
import com.detox.tamagotchi.data.dao.NegativeAppDao
import com.detox.tamagotchi.data.dao.TamagotchiDao
import com.detox.tamagotchi.data.dao.UsageRecordDao
import com.detox.tamagotchi.data.entity.AchievementEntity
import com.detox.tamagotchi.data.entity.DetoxSessionEntity
import com.detox.tamagotchi.data.entity.EvolutionHistoryEntity
import com.detox.tamagotchi.data.entity.NegativeAppEntity
import com.detox.tamagotchi.data.entity.TamagotchiEntity
import com.detox.tamagotchi.data.entity.UsageRecordEntity

@Database(
    entities = [
        TamagotchiEntity::class,
        UsageRecordEntity::class,
        NegativeAppEntity::class,
        DetoxSessionEntity::class,
        EvolutionHistoryEntity::class,
        AchievementEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class DetoxDatabase : RoomDatabase() {
    abstract fun tamagotchiDao(): TamagotchiDao
    abstract fun usageRecordDao(): UsageRecordDao
    abstract fun negativeAppDao(): NegativeAppDao
    abstract fun detoxSessionDao(): DetoxSessionDao
    abstract fun evolutionHistoryDao(): EvolutionHistoryDao
    abstract fun achievementDao(): AchievementDao
}
