package com.stis.learninghub.data.repository

import com.google.gson.Gson
import com.stis.learninghub.data.api.ApiService
import com.stis.learninghub.data.model.*
import retrofit2.HttpException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class AuthRepository(private val apiService: ApiService) {
    
    private val gson = Gson()
    
    suspend fun register(request: RegisterRequest): Result<AuthResponse> {
        return try {
            val response = apiService.register(request)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorMessage = parseErrorMessage(e)
            Result.failure(Exception(errorMessage))
        } catch (e: ConnectException) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: SocketTimeoutException) {
            Result.failure(Exception("Koneksi timeout. Silakan coba lagi."))
        } catch (e: UnknownHostException) {
            Result.failure(Exception("Server tidak ditemukan. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Registrasi gagal"))
        }
    }
    
    suspend fun login(request: LoginRequest): Result<AuthResponse> {
        return try {
            val response = apiService.login(request)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorMessage = parseErrorMessage(e)
            Result.failure(Exception(errorMessage))
        } catch (e: ConnectException) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: SocketTimeoutException) {
            Result.failure(Exception("Koneksi timeout. Silakan coba lagi."))
        } catch (e: UnknownHostException) {
            Result.failure(Exception("Server tidak ditemukan. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Login gagal"))
        }
    }
    
    private fun parseErrorMessage(exception: HttpException): String {
        return try {
            val errorBody = exception.response()?.errorBody()?.string()
            if (errorBody != null) {
                val errorResponse = gson.fromJson(errorBody, ApiResponse::class.java)
                errorResponse.message ?: getDefaultErrorMessage(exception.code())
            } else {
                getDefaultErrorMessage(exception.code())
            }
        } catch (e: Exception) {
            getDefaultErrorMessage(exception.code())
        }
    }
    
    private fun getDefaultErrorMessage(code: Int): String {
        return when (code) {
            400 -> "Data yang dikirim tidak valid"
            401 -> "Username atau password salah"
            403 -> "Akses ditolak"
            404 -> "Data tidak ditemukan"
            500 -> "Terjadi kesalahan pada server"
            else -> "Terjadi kesalahan (Kode: $code)"
        }
    }
    
    suspend fun getProfile(): Result<UserResponse> {
        return try {
            val response = apiService.getProfile()
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorMessage = parseErrorMessage(e)
            Result.failure(Exception(errorMessage))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal mengambil profil"))
        }
    }
    
    suspend fun updateProfile(request: UpdateProfileRequest): Result<UserResponse> {
        return try {
            val response = apiService.updateProfile(request)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorMessage = parseErrorMessage(e)
            Result.failure(Exception(errorMessage))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal update profil"))
        }
    }
    
    suspend fun changePassword(request: ChangePasswordRequest): Result<String> {
        return try {
            val response = apiService.changePassword(request)
            if (response.success) {
                Result.success(response.message)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorMessage = parseErrorMessage(e)
            Result.failure(Exception(errorMessage))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal mengubah password"))
        }
    }
    
    suspend fun deleteAccount(): Result<String> {
        return try {
            val response = apiService.deleteAccount()
            if (response.success) {
                Result.success(response.message)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorMessage = parseErrorMessage(e)
            Result.failure(Exception(errorMessage))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal menghapus akun"))
        }
    }
}
