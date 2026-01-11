package com.stis.learninghub.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

class TokenManager(private val context: Context) {
    
    companion object {
        private val TOKEN_KEY = stringPreferencesKey("jwt_token")
        private val USERNAME_KEY = stringPreferencesKey("username")
        private val ROLE_KEY = stringPreferencesKey("role")
        private val USER_ID_KEY = stringPreferencesKey("user_id")
        private val EMAIL_KEY = stringPreferencesKey("email")
        private val FULL_NAME_KEY = stringPreferencesKey("full_name")
    }
    
    // Cache untuk menghindari blocking main thread
    private var cachedToken: String? = null
    private var cachedUsername: String? = null
    private var cachedRole: String? = null
    private var cachedUserId: Long? = null
    
    // Flag to track if cache is loaded from init
    private var cacheLoaded = false
    
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    // Removed init block to prevent race condition
    // Cache will be loaded lazily on first access
    
    suspend fun saveAuthData(
        token: String,
        username: String,
        role: String,
        userId: Long,
        email: String,
        fullName: String
    ) {
        // Update cache
        cachedToken = token
        cachedUsername = username
        cachedRole = role
        cachedUserId = userId
        
        // Save to DataStore
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
            prefs[USERNAME_KEY] = username
            prefs[ROLE_KEY] = role
            prefs[USER_ID_KEY] = userId.toString()
            prefs[EMAIL_KEY] = email
            prefs[FULL_NAME_KEY] = fullName
        }
    }
    
    fun getToken(): String? {
        // Return dari cache dulu, fallback ke blocking read
        return cachedToken ?: runBlocking {
            try {
                context.dataStore.data.first()[TOKEN_KEY].also { cachedToken = it }
            } catch (e: Exception) {
                null
            }
        }
    }
    
    fun getUsername(): String? {
        return cachedUsername ?: runBlocking {
            try {
                context.dataStore.data.first()[USERNAME_KEY].also { cachedUsername = it }
            } catch (e: Exception) {
                null
            }
        }
    }
    
    fun getRole(): String? {
        return cachedRole ?: runBlocking {
            try {
                context.dataStore.data.first()[ROLE_KEY].also { cachedRole = it }
            } catch (e: Exception) {
                null
            }
        }
    }
    
    fun getUserId(): Long? {
        return cachedUserId ?: runBlocking {
            try {
                context.dataStore.data.first()[USER_ID_KEY]?.toLongOrNull().also { cachedUserId = it }
            } catch (e: Exception) {
                null
            }
        }
    }
    
    fun getEmail(): String? = runBlocking {
        try {
            context.dataStore.data.first()[EMAIL_KEY]
        } catch (e: Exception) {
            null
        }
    }
    
    fun getFullName(): String? = runBlocking {
        try {
            context.dataStore.data.first()[FULL_NAME_KEY]
        } catch (e: Exception) {
            null
        }
    }
    
    suspend fun clearAuthData() {
        // Clear cache
        cachedToken = null
        cachedUsername = null
        cachedRole = null
        cachedUserId = null
        
        // Clear DataStore
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }
    
    fun isLoggedIn(): Boolean {
        return getToken() != null
    }
    
    val tokenFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[TOKEN_KEY]
    }
}
