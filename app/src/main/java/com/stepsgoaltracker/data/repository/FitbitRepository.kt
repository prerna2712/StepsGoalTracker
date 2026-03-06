package com.stepsgoaltracker.data.repository

import android.content.Context
import com.stepsgoaltracker.BuildConfig
import com.stepsgoaltracker.data.preferences.PreferencesManager
import com.stepsgoaltracker.data.remote.RetrofitClient
import com.stepsgoaltracker.data.remote.model.FitbitActivityResponse
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class FitbitRepository(context: Context) {
    
    private val apiService = RetrofitClient.fitbitApiService
    private val preferencesManager = PreferencesManager(context)
    
    suspend fun exchangeCodeForToken(code: String): Result<String> {
        return try {
            val response = apiService.getAccessToken(
                clientId = BuildConfig.FITBIT_CLIENT_ID,
                code = code,
                redirectUri = BuildConfig.FITBIT_REDIRECT_URI
            )
            
            if (response.isSuccessful && response.body() != null) {
                val tokenResponse = response.body()!!
                preferencesManager.saveFitbitTokens(
                    accessToken = tokenResponse.accessToken,
                    refreshToken = tokenResponse.refreshToken,
                    expiresIn = tokenResponse.expiresIn
                )
                preferencesManager.saveFitbitUserId(tokenResponse.userId)
                Result.success(tokenResponse.userId)
            } else {
                Result.failure(Exception("Failed to get access token: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun refreshToken(): Result<Unit> {
        return try {
            val refreshToken = preferencesManager.refreshToken.first()
                ?: return Result.failure(Exception("No refresh token available"))
            
            val response = apiService.refreshAccessToken(
                refreshToken = refreshToken,
                clientId = BuildConfig.FITBIT_CLIENT_ID
            )
            
            if (response.isSuccessful && response.body() != null) {
                val tokenResponse = response.body()!!
                preferencesManager.saveFitbitTokens(
                    accessToken = tokenResponse.accessToken,
                    refreshToken = tokenResponse.refreshToken,
                    expiresIn = tokenResponse.expiresIn
                )
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to refresh token: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getStepsForDate(date: LocalDate): Result<Int> {
        return try {
            val accessToken = preferencesManager.accessToken.first()
                ?: return Result.failure(Exception("Not authenticated"))
            
            val response = apiService.getActivityForDate(
                authorization = "Bearer $accessToken",
                date = date.toString()
            )
            
            if (response.isSuccessful && response.body() != null) {
                val steps = response.body()!!.summary.steps
                Result.success(steps)
            } else if (response.code() == 401) {
                refreshToken()
                val retryToken = preferencesManager.accessToken.first()
                    ?: return Result.failure(Exception("Failed to refresh token"))
                
                val retryResponse = apiService.getActivityForDate(
                    authorization = "Bearer $retryToken",
                    date = date.toString()
                )
                
                if (retryResponse.isSuccessful && retryResponse.body() != null) {
                    Result.success(retryResponse.body()!!.summary.steps)
                } else {
                    Result.failure(Exception("Failed to get steps: ${retryResponse.code()}"))
                }
            } else {
                Result.failure(Exception("Failed to get steps: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getUserProfile(): Result<String> {
        return try {
            val accessToken = preferencesManager.accessToken.first()
                ?: return Result.failure(Exception("Not authenticated"))
            
            val response = apiService.getUserProfile(
                authorization = "Bearer $accessToken"
            )
            
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.user.displayName)
            } else {
                Result.failure(Exception("Failed to get profile: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun disconnectFitbit() {
        preferencesManager.clearFitbitData()
    }
}
