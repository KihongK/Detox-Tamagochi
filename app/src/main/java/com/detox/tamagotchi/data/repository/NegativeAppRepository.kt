package com.detox.tamagotchi.data.repository

import com.detox.tamagotchi.data.entity.NegativeAppEntity
import kotlinx.coroutines.flow.Flow

interface NegativeAppRepository {
    fun getAll(): Flow<List<NegativeAppEntity>>
    suspend fun getAllSync(): List<NegativeAppEntity>
    suspend fun insert(app: NegativeAppEntity)
    suspend fun delete(packageName: String)
    suspend fun isNegativeApp(packageName: String): Boolean
    suspend fun getAllNegativePackages(): Set<String>
    suspend fun clearAll()
}
