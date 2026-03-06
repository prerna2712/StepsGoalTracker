package com.stepsgoaltracker.data.model

data class StreakInfo(
    val currentStreak: Int,
    val longestStreak: Int,
    val totalDaysWithGoal: Int,
    val lastUpdated: String
)
