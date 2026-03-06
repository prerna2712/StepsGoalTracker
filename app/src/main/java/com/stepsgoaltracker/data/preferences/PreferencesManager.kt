package com.stepsgoaltracker.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class PreferencesManager(private val context: Context) {
    
    companion object {
        private val FITBIT_ACCESS_TOKEN = stringPreferencesKey("fitbit_access_token")
        private val FITBIT_REFRESH_TOKEN = stringPreferencesKey("fitbit_refresh_token")
        private val FITBIT_USER_ID = stringPreferencesKey("fitbit_user_id")
        private val TOKEN_EXPIRY = stringPreferencesKey("token_expiry")
        private val IS_FITBIT_CONNECTED = booleanPreferencesKey("is_fitbit_connected")
    }
    
    suspend fun saveFitbitTokens(accessToken: String, refreshToken: String, expiresIn: Long) {
        context.dataStore.edit { preferences ->
            preferences[FITBIT_ACCESS_TOKEN] = accessToken
            preferences[FITBIT_REFRESH_TOKEN] = refreshToken
            preferences[TOKEN_EXPIRY] = (System.currentTimeMillis() + (expiresIn * 1000)).toString()
            preferences[IS_FITBIT_CONNECTED] = true
        }
    }
    
    suspend fun saveFitbitUserId(userId: String) {
        context.dataStore.edit { preferences ->
            preferences[FITBIT_USER_ID] = userId
        }
    }
    
    val accessToken: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[FITBIT_ACCESS_TOKEN]
    }
    
    val refreshToken: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[FITBIT_REFRESH_TOKEN]
    }
    
    val userId: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[FITBIT_USER_ID]
    }
    
    val isFitbitConnected: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[IS_FITBIT_CONNECTED] ?: false
    }
    
    suspend fun clearFitbitData() {
        context.dataStore.edit { preferences ->
            preferences.remove(FITBIT_ACCESS_TOKEN)
            preferences.remove(FITBIT_REFRESH_TOKEN)
            preferences.remove(FITBIT_USER_ID)
            preferences.remove(TOKEN_EXPIRY)
            preferences[IS_FITBIT_CONNECTED] = false
        }
    }
}
