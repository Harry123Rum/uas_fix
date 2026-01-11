package com.stis.learninghub.data.repository

import com.stis.learninghub.data.api.ApiService
import com.stis.learninghub.data.model.*

class EnrollmentRepository(private val apiService: ApiService) {
    
    suspend fun enrollCourse(request: EnrollmentRequest): Result<EnrollmentResponse> {
        return try {
            val response = apiService.enrollCourse(request)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: retrofit2.HttpException) {
            // Parse error body for detailed message
            val errorBody = e.response()?.errorBody()?.string()
            val errorMessage = try {
                val gson = com.google.gson.Gson()
                val apiError = gson.fromJson(errorBody, ApiResponse::class.java)
                apiError.message
            } catch (ex: Exception) {
                "HTTP ${e.code()}: ${e.message()}"
            }
            Result.failure(Exception(errorMessage))
        } catch (e: Exception) {
            Result.failure(Exception("Network error: ${e.message}"))
        }
    }
    
    suspend fun getMyEnrollments(): Result<List<EnrollmentResponse>> {
        return try {
            val response = apiService.getMyEnrollments()
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "Gagal memuat enrollments"))
            }
        } catch (e: retrofit2.HttpException) {
            val errorMessage = when (e.code()) {
                401 -> "Token tidak valid atau sudah expired. Silakan login kembali."
                403 -> "Anda tidak memiliki akses. Fitur ini khusus untuk Mahasiswa."
                404 -> "Endpoint tidak ditemukan"
                500 -> "Server error. Silakan coba lagi nanti."
                else -> try {
                    val errorBody = e.response()?.errorBody()?.string()
                    val gson = com.google.gson.Gson()
                    val apiError = gson.fromJson(errorBody, ApiResponse::class.java)
                    apiError.message
                } catch (ex: Exception) {
                    "HTTP ${e.code()}: ${e.message()}"
                }
            }
            Result.failure(Exception(errorMessage))
        } catch (e: java.net.ConnectException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan backend sudah berjalan."))
        } catch (e: java.net.SocketTimeoutException) {
            Result.failure(Exception("Request timeout. Periksa koneksi internet Anda."))
        } catch (e: java.net.UnknownHostException) {
            Result.failure(Exception("Server tidak ditemukan. Periksa BASE_URL di RetrofitClient."))
        } catch (e: Exception) {
            Result.failure(Exception("Network error: ${e.message}"))
        }
    }
    
    suspend fun uploadPaymentProof(enrollmentId: Long, request: UploadPaymentRequest): Result<EnrollmentResponse> {
        return try {
            val response = apiService.uploadPaymentProof(enrollmentId, request)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: retrofit2.HttpException) {
            val errorMessage = try {
                val errorBody = e.response()?.errorBody()?.string()
                val gson = com.google.gson.Gson()
                val apiError = gson.fromJson(errorBody, ApiResponse::class.java)
                apiError.message
            } catch (ex: Exception) {
                "HTTP ${e.code()}: ${e.message()}"
            }
            Result.failure(Exception(errorMessage))
        } catch (e: Exception) {
            Result.failure(Exception("Network error: ${e.message}"))
        }
    }
    
    suspend fun checkEnrollment(courseId: Long): Result<Boolean> {
        return try {
            val response = apiService.checkEnrollment(courseId)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.success(false) // Default to not enrolled on error
            }
        } catch (e: Exception) {
            Result.success(false) // Default to not enrolled on error
        }
    }
}
