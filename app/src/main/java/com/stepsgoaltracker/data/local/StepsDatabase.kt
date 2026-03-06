package com.stepsgoaltracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.stepsgoaltracker.data.model.DailySteps

@Database(entities = [DailySteps::class], version = 1, exportSchema = false)
abstract class StepsDatabase : RoomDatabase() {
    
    abstract fun stepsDao(): StepsDao
    
    companion object {
        @Volatile
        private var INSTANCE: StepsDatabase? = null
        
        fun getDatabase(context: Context): StepsDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StepsDatabase::class.java,
                    "steps_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
