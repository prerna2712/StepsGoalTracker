package com.stepsgoaltracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.stepsgoaltracker.data.model.DailySteps
import kotlinx.coroutines.flow.Flow

@Dao
interface StepsDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailySteps(dailySteps: DailySteps)
    
    @Query("SELECT * FROM daily_steps WHERE date = :date")
    suspend fun getDailySteps(date: String): DailySteps?
    
    @Query("SELECT * FROM daily_steps ORDER BY date DESC LIMIT :limit")
    fun getRecentDays(limit: Int = 30): Flow<List<DailySteps>>
    
    @Query("SELECT * FROM daily_steps WHERE goalAchieved = 1 ORDER BY date DESC")
    fun getAllGoalAchievedDays(): Flow<List<DailySteps>>
    
    @Query("SELECT COUNT(*) FROM daily_steps WHERE goalAchieved = 1")
    suspend fun getTotalGoalAchievedDays(): Int
    
    @Query("SELECT * FROM daily_steps ORDER BY date DESC")
    suspend fun getAllDays(): List<DailySteps>
    
    @Query("SELECT * FROM daily_steps WHERE date >= :startDate ORDER BY date ASC")
    suspend fun getDaysSince(startDate: String): List<DailySteps>
    
    @Query("DELETE FROM daily_steps")
    suspend fun deleteAll()
}
