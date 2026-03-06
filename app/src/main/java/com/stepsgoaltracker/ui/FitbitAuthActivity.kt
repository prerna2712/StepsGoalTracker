package com.stepsgoaltracker.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.stepsgoaltracker.BuildConfig
import com.stepsgoaltracker.data.repository.FitbitRepository
import kotlinx.coroutines.launch

class FitbitAuthActivity : AppCompatActivity() {
    
    private lateinit var fitbitRepository: FitbitRepository
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        fitbitRepository = FitbitRepository(this)
        
        val uri = intent.data
        if (uri != null && uri.scheme == "stepsgoaltracker") {
            handleAuthCallback(uri)
        } else {
            finish()
        }
    }
    
    private fun handleAuthCallback(uri: Uri) {
        val code = uri.getQueryParameter("code")
        
        if (code != null) {
            lifecycleScope.launch {
                val result = fitbitRepository.exchangeCodeForToken(code)
                
                result.onSuccess {
                    Toast.makeText(
                        this@FitbitAuthActivity,
                        "Successfully connected to Fitbit!",
                        Toast.LENGTH_SHORT
                    ).show()
                    
                    val intent = Intent(this@FitbitAuthActivity, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                    startActivity(intent)
                    finish()
                }.onFailure { error ->
                    Toast.makeText(
                        this@FitbitAuthActivity,
                        "Failed to connect: ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                }
            }
        } else {
            val error = uri.getQueryParameter("error")
            Toast.makeText(
                this,
                "Authentication failed: $error",
                Toast.LENGTH_LONG
            ).show()
            finish()
        }
    }
    
    companion object {
        fun getAuthUrl(): String {
            val clientId = BuildConfig.FITBIT_CLIENT_ID
            val redirectUri = BuildConfig.FITBIT_REDIRECT_URI
            val scope = "activity"
            
            return "https://www.fitbit.com/oauth2/authorize?" +
                    "response_type=code&" +
                    "client_id=$clientId&" +
                    "redirect_uri=$redirectUri&" +
                    "scope=$scope&" +
                    "expires_in=31536000"
        }
    }
}
