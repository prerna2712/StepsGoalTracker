package com.stepsgoaltracker.worker

import android.content.Context
import android.content.Intent
import androidx.work.*
import com.stepsgoaltracker.data.model.DailySteps
import com.stepsgoaltracker.data.repository.FitbitRepository
import com.stepsgoaltracker.data.repository.StepsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.util.concurrent.TimeUnit

class StepsSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    private val fitbitRepository = FitbitRepository(context)
    private val stepsRepository = StepsRepository(context)
    
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val today = LocalDate.now()
            
            val result = fitbitRepository.getStepsForDate(today)
            
            result.onSuccess { steps ->
                val dailySteps = DailySteps.create(today, steps)
                stepsRepository.saveDailySteps(dailySteps)
                
                val intent = Intent("com.stepsgoaltracker.UPDATE_WIDGET")
                applicationContext.sendBroadcast(intent)
                
                return@withContext Result.success()
            }.onFailure {
                return@withContext Result.retry()
            }
            
            Result.failure()
        } catch (e: Exception) {
            Result.retry()
        }
    }
    
    companion object {
        private const val WORK_NAME = "steps_sync_work"
        
        fun schedulePeriodicSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            
            val syncRequest = PeriodicWorkRequestBuilder<StepsSyncWorker>(
                6, TimeUnit.HOURS
            )
                .setConstraints(constraints)
                .setInitialDelay(1, TimeUnit.HOURS)
                .build()
            
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                syncRequest
            )
        }
        
        fun scheduleImmediateSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            
            val syncRequest = OneTimeWorkRequestBuilder<StepsSyncWorker>()
                .setConstraints(constraints)
                .build()
            
            WorkManager.getInstance(context).enqueue(syncRequest)
        }
        
        suspend fun syncStepsData(
            context: Context,
            fitbitRepository: FitbitRepository,
            stepsRepository: StepsRepository
        ) {
            val today = LocalDate.now()
            
            val result = fitbitRepository.getStepsForDate(today)
            result.onSuccess { steps ->
                val dailySteps = DailySteps.create(today, steps)
                stepsRepository.saveDailySteps(dailySteps)
                
                val intent = Intent("com.stepsgoaltracker.UPDATE_WIDGET")
                context.sendBroadcast(intent)
            }
        }
    }
}
