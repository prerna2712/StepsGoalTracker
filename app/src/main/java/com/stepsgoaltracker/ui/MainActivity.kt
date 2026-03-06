package com.stepsgoaltracker.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.stepsgoaltracker.data.model.DailySteps
import com.stepsgoaltracker.data.model.StreakInfo
import com.stepsgoaltracker.data.preferences.PreferencesManager
import com.stepsgoaltracker.data.repository.FitbitRepository
import com.stepsgoaltracker.data.repository.StepsRepository
import com.stepsgoaltracker.ui.theme.StepsGoalTrackerTheme
import com.stepsgoaltracker.worker.StepsSyncWorker
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    
    private lateinit var preferencesManager: PreferencesManager
    private lateinit var stepsRepository: StepsRepository
    private lateinit var fitbitRepository: FitbitRepository
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        preferencesManager = PreferencesManager(this)
        stepsRepository = StepsRepository(this)
        fitbitRepository = FitbitRepository(this)
        
        setContent {
            StepsGoalTrackerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()
                }
            }
        }
    }
    
    @Composable
    fun MainScreen() {
        var isConnected by remember { mutableStateOf(false) }
        var streakInfo by remember { mutableStateOf<StreakInfo?>(null) }
        var recentDays by remember { mutableStateOf<List<DailySteps>>(emptyList()) }
        var isLoading by remember { mutableStateOf(false) }
        
        LaunchedEffect(Unit) {
            isConnected = preferencesManager.isFitbitConnected.first()
            if (isConnected) {
                loadData()
            }
        }
        
        suspend fun loadData() {
            streakInfo = stepsRepository.calculateStreakInfo()
            stepsRepository.getRecentDays(7).collect { days ->
                recentDays = days
            }
        }
        
        fun syncSteps() {
            lifecycleScope.launch {
                isLoading = true
                StepsSyncWorker.syncStepsData(
                    applicationContext,
                    fitbitRepository,
                    stepsRepository
                )
                loadData()
                isLoading = false
            }
        }
        
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Steps Goal Tracker") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!isConnected) {
                    ConnectFitbitView(
                        onConnectClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(FitbitAuthActivity.getAuthUrl()))
                            startActivity(intent)
                        }
                    )
                } else {
                    streakInfo?.let { info ->
                        StreakCard(streakInfo = info)
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Button(
                            onClick = { syncSteps() },
                            enabled = !isLoading,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isLoading) "Syncing..." else "Sync Steps")
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Text(
                            text = "Recent Activity",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        LazyColumn {
                            items(recentDays) { day ->
                                DayCard(day)
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        OutlinedButton(
                            onClick = {
                                lifecycleScope.launch {
                                    fitbitRepository.disconnectFitbit()
                                    isConnected = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Disconnect Fitbit")
                        }
                    }
                }
            }
        }
    }
    
    @Composable
    fun ConnectFitbitView(onConnectClick: () -> Unit) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "🔥",
                fontSize = 72.sp
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Track Your Streak",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Connect your Fitbit to start tracking your 10,000 steps daily streak",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = onConnectClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
            ) {
                Text("Connect Fitbit")
            }
        }
    }
    
    @Composable
    fun StreakCard(streakInfo: StreakInfo) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🔥",
                    fontSize = 64.sp
                )
                
                Text(
                    text = "${streakInfo.currentStreak}",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                
                Text(
                    text = "Day Streak",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatItem("Longest", "${streakInfo.longestStreak}")
                    StatItem("Total Days", "${streakInfo.totalDaysWithGoal}")
                }
            }
        }
    }
    
    @Composable
    fun StatItem(label: String, value: String) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
    
    @Composable
    fun DayCard(day: DailySteps) {
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = formatDate(day.date),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${day.steps} steps",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Text(
                    text = if (day.goalAchieved) "✅" else "❌",
                    fontSize = 24.sp
                )
            }
        }
    }
    
    private fun formatDate(dateString: String): String {
        val date = LocalDate.parse(dateString)
        val today = LocalDate.now()
        
        return when {
            date == today -> "Today"
            date == today.minusDays(1) -> "Yesterday"
            else -> date.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
        }
    }
}
