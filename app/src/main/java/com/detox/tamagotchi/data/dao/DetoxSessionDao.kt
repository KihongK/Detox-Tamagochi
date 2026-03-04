package com.detox.tamagotchi.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.detox.tamagotchi.data.entity.DetoxSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DetoxSessionDao {
    @Insert
    suspend fun insert(session: DetoxSessionEntity)

    @Query("SELECT * FROM detox_sessions WHERE recordedAt >= :startOfDay ORDER BY startTime DESC")
    fun getTodaySessions(startOfDay: Long): Flow<List<DetoxSessionEntity>>

    @Query("SELECT * FROM detox_sessions WHERE endTime IS NULL ORDER BY startTime DESC LIMIT 1")
    suspend fun getActiveSession(): DetoxSessionEntity?

    @Query("SELECT COALESCE(SUM(screenOffDurationMs), 0) / 60000 FROM detox_sessions WHERE recordedAt >= :startOfDay")
    suspend fun getTodayScreenOffMinutes(startOfDay: Long): Long
}
