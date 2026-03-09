package com.detox.tamagotchi.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.detox.tamagotchi.data.entity.NegativeAppEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NegativeAppDao {
    @Query("SELECT * FROM negative_apps ORDER BY appName ASC")
    fun getAll(): Flow<List<NegativeAppEntity>>

    @Query("SELECT * FROM negative_apps")
    suspend fun getAllSync(): List<NegativeAppEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(app: NegativeAppEntity)

    @Query("DELETE FROM negative_apps WHERE packageName = :packageName")
    suspend fun delete(packageName: String)

    @Query("SELECT EXISTS(SELECT 1 FROM negative_apps WHERE packageName = :packageName)")
    suspend fun isNegativeApp(packageName: String): Boolean

    @Query("DELETE FROM negative_apps")
    suspend fun clearAll()
}
