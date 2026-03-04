package com.detox.tamagotchi.di

import com.detox.tamagotchi.domain.DataStoreGameBalanceProvider
import com.detox.tamagotchi.domain.GameBalanceProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BalanceModule {
    @Binds
    @Singleton
    abstract fun bindGameBalanceProvider(impl: DataStoreGameBalanceProvider): GameBalanceProvider
}
