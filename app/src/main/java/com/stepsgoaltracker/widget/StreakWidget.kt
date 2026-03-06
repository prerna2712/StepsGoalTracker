package com.stepsgoaltracker.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.clickable
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.stepsgoaltracker.data.repository.StepsRepository
import com.stepsgoaltracker.ui.MainActivity

class StreakWidget : GlanceAppWidget() {
    
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val stepsRepository = StepsRepository(context)
        val streakInfo = stepsRepository.calculateStreakInfo()
        
        provideContent {
            StreakWidgetContent(
                currentStreak = streakInfo.currentStreak,
                longestStreak = streakInfo.longestStreak,
                context = context
            )
        }
    }
    
    @Composable
    private fun StreakWidgetContent(
        currentStreak: Int,
        longestStreak: Int,
        context: Context
    ) {
        val intent = Intent(context, MainActivity::class.java)
        
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ColorProvider(day = androidx.compose.ui.graphics.Color(0xFFFFE5DD), night = androidx.compose.ui.graphics.Color(0xFF3A3A3A)))
                .padding(16.dp)
                .cornerRadius(16.dp)
                .clickable(actionStartActivity(intent)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = GlanceModifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🔥",
                    style = TextStyle(
                        fontSize = 48.sp
                    )
                )
                
                Spacer(modifier = GlanceModifier.height(8.dp))
                
                Text(
                    text = "$currentStreak",
                    style = TextStyle(
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = ColorProvider(day = androidx.compose.ui.graphics.Color(0xFFFF6B35), night = androidx.compose.ui.graphics.Color(0xFFFF6B35))
                    )
                )
                
                Text(
                    text = "Day Streak",
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = ColorProvider(day = androidx.compose.ui.graphics.Color(0xFF666666), night = androidx.compose.ui.graphics.Color(0xFFCCCCCC))
                    )
                )
                
                Spacer(modifier = GlanceModifier.height(12.dp))
                
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$longestStreak",
                            style = TextStyle(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Best",
                            style = TextStyle(
                                fontSize = 10.sp,
                                color = ColorProvider(day = androidx.compose.ui.graphics.Color(0xFF666666), night = androidx.compose.ui.graphics.Color(0xFFCCCCCC))
                            )
                        )
                    }
                }
            }
        }
    }
}
