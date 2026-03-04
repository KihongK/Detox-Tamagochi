package com.detox.tamagotchi.di

import android.content.Context
import androidx.room.Room
import com.detox.tamagotchi.data.DetoxDatabase
import com.detox.tamagotchi.data.dao.AchievementDao
import com.detox.tamagotchi.data.dao.DetoxSessionDao
import com.detox.tamagotchi.data.dao.EvolutionHistoryDao
import com.detox.tamagotchi.data.dao.NegativeAppDao
import com.detox.tamagotchi.data.dao.TamagotchiDao
import com.detox.tamagotchi.data.dao.UsageRecordDao
import com.detox.tamagotchi.data.repository.CollectionRepository
import com.detox.tamagotchi.data.repository.CollectionRepositoryImpl
import com.detox.tamagotchi.data.repository.NegativeAppRepository
import com.detox.tamagotchi.data.repository.NegativeAppRepositoryImpl
import com.detox.tamagotchi.data.repository.TamagotchiRepository
import com.detox.tamagotchi.data.repository.TamagotchiRepositoryImpl
import com.detox.tamagotchi.data.repository.UsageRepository
import com.detox.tamagotchi.data.repository.UsageRepositoryImpl
import com.detox.tamagotchi.domain.util.Clock
import com.detox.tamagotchi.domain.util.SystemClock
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): DetoxDatabase =
        Room.databaseBuilder(
            context,
            DetoxDatabase::class.java,
            "detox_tamagotchi.db"
        ).fallbackToDestructiveMigration().build()

    @Provides
    fun provideTamagotchiDao(db: DetoxDatabase): TamagotchiDao = db.tamagotchiDao()

    @Provides
    fun provideUsageRecordDao(db: DetoxDatabase): UsageRecordDao = db.usageRecordDao()

    @Provides
    fun provideNegativeAppDao(db: DetoxDatabase): NegativeAppDao = db.negativeAppDao()

    @Provides
    fun provideDetoxSessionDao(db: DetoxDatabase): DetoxSessionDao = db.detoxSessionDao()

    @Provides
    fun provideEvolutionHistoryDao(db: DetoxDatabase): EvolutionHistoryDao = db.evolutionHistoryDao()

    @Provides
    fun provideAchievementDao(db: DetoxDatabase): AchievementDao = db.achievementDao()

    @Provides
    @Singleton
    fun provideClock(): Clock = SystemClock()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTamagotchiRepository(impl: TamagotchiRepositoryImpl): TamagotchiRepository

    @Binds
    @Singleton
    abstract fun bindUsageRepository(impl: UsageRepositoryImpl): UsageRepository

    @Binds
    @Singleton
    abstract fun bindNegativeAppRepository(impl: NegativeAppRepositoryImpl): NegativeAppRepository

    @Binds
    @Singleton
    abstract fun bindCollectionRepository(impl: CollectionRepositoryImpl): CollectionRepository
}
