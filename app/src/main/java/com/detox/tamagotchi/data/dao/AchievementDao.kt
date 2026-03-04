package com.detox.tamagotchi.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.detox.tamagotchi.data.entity.AchievementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AchievementDao {

    @Query("SELECT * FROM achievements ORDER BY unlockedAt DESC")
    fun getAll(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entity: AchievementEntity)

    @Query("SELECT COUNT(*) > 0 FROM achievements WHERE achievementId = :achievementId")
    suspend fun exists(achievementId: String): Boolean

    @Query("SELECT COUNT(*) FROM achievements")
    suspend fun getCount(): Int
}
