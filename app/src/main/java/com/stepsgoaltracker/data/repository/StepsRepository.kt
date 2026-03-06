package com.stepsgoaltracker.data.repository

import android.content.Context
import com.stepsgoaltracker.data.local.StepsDatabase
import com.stepsgoaltracker.data.model.DailySteps
import com.stepsgoaltracker.data.model.StreakInfo
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class StepsRepository(context: Context) {
    
    private val stepsDao = StepsDatabase.getDatabase(context).stepsDao()
    
    suspend fun saveDailySteps(dailySteps: DailySteps) {
        stepsDao.insertDailySteps(dailySteps)
    }
    
    suspend fun getDailySteps(date: LocalDate): DailySteps? {
        return stepsDao.getDailySteps(date.toString())
    }
    
    fun getRecentDays(limit: Int = 30): Flow<List<DailySteps>> {
        return stepsDao.getRecentDays(limit)
    }
    
    suspend fun calculateStreakInfo(): StreakInfo {
        val allDays = stepsDao.getAllDays().sortedByDescending { it.date }
        
        if (allDays.isEmpty()) {
            return StreakInfo(
                currentStreak = 0,
                longestStreak = 0,
                totalDaysWithGoal = 0,
                lastUpdated = LocalDate.now().toString()
            )
        }
        
        var currentStreak = 0
        var longestStreak = 0
        var tempStreak = 0
        val totalDaysWithGoal = stepsDao.getTotalGoalAchievedDays()
        
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)
        
        var checkDate = today
        var foundToday = false
        
        for (day in allDays) {
            val dayDate = LocalDate.parse(day.date)
            
            if (dayDate == today && day.goalAchieved) {
                foundToday = true
                currentStreak++
                tempStreak++
                checkDate = yesterday
            } else if (dayDate == yesterday && !foundToday && day.goalAchieved) {
                currentStreak++
                tempStreak++
                checkDate = yesterday.minusDays(1)
            } else if (dayDate == checkDate && day.goalAchieved) {
                currentStreak++
                tempStreak++
                checkDate = checkDate.minusDays(1)
            } else if (dayDate < checkDate) {
                break
            }
        }
        
        tempStreak = 0
        for (day in allDays) {
            if (day.goalAchieved) {
                tempStreak++
                if (tempStreak > longestStreak) {
                    longestStreak = tempStreak
                }
            } else {
                tempStreak = 0
            }
        }
        
        return StreakInfo(
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            totalDaysWithGoal = totalDaysWithGoal,
            lastUpdated = today.toString()
        )
    }
}
