package com.stis.learninghub.data.repository

import com.google.gson.Gson
import com.stis.learninghub.data.api.ApiService
import com.stis.learninghub.data.model.*
import retrofit2.HttpException

class AdminRepository(private val apiService: ApiService) {
    
    private val gson = Gson()
    
    // ==================== TUTOR MANAGEMENT ====================
    
    suspend fun getPendingTutors(): Result<List<UserResponse>> {
        return try {
            val response = apiService.getPendingTutors()
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorMessage = parseErrorMessage(e)
            Result.failure(Exception(errorMessage))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal mengambil data tutor"))
        }
    }
    
    suspend fun approveTutor(tutorId: Long): Result<UserResponse> {
        return try {
            val response = apiService.approveTutor(tutorId)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorMessage = parseErrorMessage(e)
            Result.failure(Exception(errorMessage))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal menyetujui tutor"))
        }
    }
    
    suspend fun rejectTutor(tutorId: Long): Result<UserResponse> {
        return try {
            val response = apiService.rejectTutor(tutorId)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorMessage = parseErrorMessage(e)
            Result.failure(Exception(errorMessage))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal menolak tutor"))
        }
    }
    
    // ==================== PAYMENT VERIFICATION ====================
    
    suspend fun getPendingEnrollments(): Result<List<EnrollmentResponse>> {
        return try {
            val response = apiService.getPendingEnrollments()
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorMessage = parseErrorMessage(e)
            Result.failure(Exception(errorMessage))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal mengambil data pembayaran"))
        }
    }
    
    suspend fun verifyPayment(enrollmentId: Long, status: String): Result<EnrollmentResponse> {
        return try {
            val request = VerifyPaymentRequest(status)
            val response = apiService.verifyPayment(enrollmentId, request)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorMessage = parseErrorMessage(e)
            Result.failure(Exception(errorMessage))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal memverifikasi pembayaran"))
        }
    }
    
    // ==================== USER MANAGEMENT ====================
    
    suspend fun getAllUsers(): Result<List<UserResponse>> {
        return try {
            val response = apiService.getAllUsers()
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorMessage = parseErrorMessage(e)
            Result.failure(Exception(errorMessage))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal mengambil data pengguna"))
        }
    }
    
    // ==================== COURSE MANAGEMENT ====================
    
    suspend fun createCourse(request: CreateCourseRequest): Result<CourseResponse> {
        return try {
            val response = apiService.createCourse(request)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorMessage = parseErrorMessage(e)
            Result.failure(Exception(errorMessage))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal membuat kelas"))
        }
    }
    
    suspend fun getAllCoursesAdmin(): Result<List<CourseResponse>> {
        return try {
            val response = apiService.getAllCoursesAdmin()
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorMessage = parseErrorMessage(e)
            Result.failure(Exception(errorMessage))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal mengambil data kelas"))
        }
    }
    
    suspend fun getCourseDetailAdmin(courseId: Long): Result<CourseResponse> {
        return try {
            val response = apiService.getCourseDetailAdmin(courseId)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorMessage = parseErrorMessage(e)
            Result.failure(Exception(errorMessage))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal mengambil detail kelas"))
        }
    }
    
    suspend fun updateCourse(courseId: Long, request: UpdateCourseRequest): Result<CourseResponse> {
        return try {
            val response = apiService.updateCourse(courseId, request)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorMessage = parseErrorMessage(e)
            Result.failure(Exception(errorMessage))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal memperbarui kelas"))
        }
    }
    
    suspend fun deleteCourse(courseId: Long): Result<Unit> {
        return try {
            val response = apiService.deleteCourse(courseId)
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorMessage = parseErrorMessage(e)
            Result.failure(Exception(errorMessage))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal menghapus kelas"))
        }
    }
    
    // ==================== SESSION MANAGEMENT ====================
    
    suspend fun getCourseSessionsAdmin(courseId: Long): Result<List<CourseSessionResponse>> {
        return try {
            val response = apiService.getCourseSessionsAdmin(courseId)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorMessage = parseErrorMessage(e)
            Result.failure(Exception(errorMessage))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal mengambil data sesi"))
        }
    }
    
    suspend fun createSession(courseId: Long, request: CreateSessionRequest): Result<CourseSessionResponse> {
        return try {
            val response = apiService.createSession(courseId, request)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorMessage = parseErrorMessage(e)
            Result.failure(Exception(errorMessage))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal membuat sesi"))
        }
    }
    
    suspend fun updateSession(sessionId: Long, request: UpdateSessionRequest): Result<CourseSessionResponse> {
        return try {
            val response = apiService.updateSession(sessionId, request)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorMessage = parseErrorMessage(e)
            Result.failure(Exception(errorMessage))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal memperbarui sesi"))
        }
    }
    
    suspend fun deleteSession(sessionId: Long): Result<Unit> {
        return try {
            val response = apiService.deleteSession(sessionId)
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: HttpException) {
            val errorMessage = parseErrorMessage(e)
            Result.failure(Exception(errorMessage))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal menghapus sesi"))
        }
    }
    
    // ==================== ERROR HANDLING ====================
    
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
            401 -> "Sesi Anda telah berakhir. Silakan login kembali"
            403 -> "Anda tidak memiliki akses ke fitur ini"
            404 -> "Data tidak ditemukan"
            500 -> "Terjadi kesalahan pada server"
            else -> "Terjadi kesalahan (Kode: $code)"
        }
    }
}
