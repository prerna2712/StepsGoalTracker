package com.stepsgoaltracker

import android.app.Application
import com.stepsgoaltracker.worker.StepsSyncWorker

class StepsGoalTrackerApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        StepsSyncWorker.schedulePeriodicSync(this)
    }
}
