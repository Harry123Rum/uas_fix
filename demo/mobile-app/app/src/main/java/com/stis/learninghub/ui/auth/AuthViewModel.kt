package com.stis.learninghub.ui.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.stis.learninghub.data.api.RetrofitClient
import com.stis.learninghub.data.model.*
import com.stis.learninghub.data.repository.AuthRepository
import com.stis.learninghub.utils.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val message: String, val role: String? = null) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(
    private val repository: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModel() {
    
    private val _loginState = MutableStateFlow<AuthState>(AuthState.Idle)
    val loginState: StateFlow<AuthState> = _loginState
    
    private val _registerState = MutableStateFlow<AuthState>(AuthState.Idle)
    val registerState: StateFlow<AuthState> = _registerState
    
    private val _profileState = MutableStateFlow<ProfileState>(ProfileState.Idle)
    val profileState: StateFlow<ProfileState> = _profileState
    
    fun login(username: String, password: String) {
        viewModelScope.launch {
            _loginState.value = AuthState.Loading
            val request = LoginRequest(username, password)
            val result = repository.login(request)
            
            result.onSuccess { authResponse ->
                // Reset Retrofit instance to clear old token cache
                RetrofitClient.resetInstance()
                
                // Save token and user data
                tokenManager.saveAuthData(
                    token = authResponse.token,
                    username = authResponse.username,
                    role = authResponse.role,
                    userId = authResponse.id,
                    email = authResponse.email,
                    fullName = authResponse.fullName
                )
                _loginState.value = AuthState.Success("Login berhasil")
            }.onFailure { exception ->
                _loginState.value = AuthState.Error(exception.message ?: "Login gagal")
            }
        }
    }
    
    fun register(request: RegisterRequest) {
        viewModelScope.launch {
            _registerState.value = AuthState.Loading
            val result = repository.register(request)
            
            result.onSuccess { authResponse ->
                // Only save token for MAHASISWA (auto login)
                // TUTOR needs admin approval, so don't save token
                if (authResponse.role == "MAHASISWA") {
                    // Reset Retrofit instance to clear old token cache
                    RetrofitClient.resetInstance()
                    
                    tokenManager.saveAuthData(
                        token = authResponse.token,
                        username = authResponse.username,
                        role = authResponse.role,
                        userId = authResponse.id,
                        email = authResponse.email,
                        fullName = authResponse.fullName
                    )
                }
                _registerState.value = AuthState.Success(
                    message = "Registrasi berhasil",
                    role = authResponse.role
                )
            }.onFailure { exception ->
                _registerState.value = AuthState.Error(exception.message ?: "Registrasi gagal")
            }
        }
    }
    
    fun getProfile() {
        viewModelScope.launch {
            _profileState.value = ProfileState.Loading
            val result = repository.getProfile()
            
            result.onSuccess { profile ->
                _profileState.value = ProfileState.Success(profile)
            }.onFailure { exception ->
                _profileState.value = ProfileState.Error(exception.message ?: "Gagal mengambil profil")
            }
        }
    }
    
    fun updateProfile(request: UpdateProfileRequest) {
        viewModelScope.launch {
            _profileState.value = ProfileState.Loading
            val result = repository.updateProfile(request)
            
            result.onSuccess { profile ->
                _profileState.value = ProfileState.Updated(profile)
            }.onFailure { exception ->
                _profileState.value = ProfileState.Error(exception.message ?: "Gagal update profil")
            }
        }
    }
    
    fun changePassword(oldPassword: String, newPassword: String) {
        viewModelScope.launch {
            _profileState.value = ProfileState.Loading
            val request = ChangePasswordRequest(oldPassword, newPassword)
            val result = repository.changePassword(request)
            
            result.onSuccess { message ->
                _profileState.value = ProfileState.PasswordChanged(message)
            }.onFailure { exception ->
                _profileState.value = ProfileState.Error(exception.message ?: "Gagal ubah password")
            }
        }
    }
    
    suspend fun logout() {
        tokenManager.clearAuthData()
        RetrofitClient.resetInstance()
    }
}

sealed class ProfileState {
    object Idle : ProfileState()
    object Loading : ProfileState()
    data class Success(val profile: UserResponse) : ProfileState()
    data class Updated(val profile: UserResponse) : ProfileState()
    data class PasswordChanged(val message: String) : ProfileState()
    data class Error(val message: String) : ProfileState()
}

class AuthViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            val apiService = RetrofitClient.getInstance(context)
            val repository = AuthRepository(apiService)
            val tokenManager = TokenManager(context)
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(repository, tokenManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
