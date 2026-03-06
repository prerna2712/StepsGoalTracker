package com.stepsgoaltracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "daily_steps")
data class DailySteps(
    @PrimaryKey
    val date: String,
    val steps: Int,
    val goalAchieved: Boolean,
    val syncedAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val GOAL_STEPS = 10000
        
        fun create(date: LocalDate, steps: Int): DailySteps {
            return DailySteps(
                date = date.toString(),
                steps = steps,
                goalAchieved = steps >= GOAL_STEPS
            )
        }
    }
}
