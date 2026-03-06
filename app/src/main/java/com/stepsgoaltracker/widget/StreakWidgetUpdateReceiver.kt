package com.stepsgoaltracker.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class StreakWidgetUpdateReceiver : BroadcastReceiver() {
    
    private val coroutineScope = MainScope()
    
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "com.stepsgoaltracker.UPDATE_WIDGET") {
            coroutineScope.launch {
                StreakWidget().updateAll(context)
            }
        }
    }
}
