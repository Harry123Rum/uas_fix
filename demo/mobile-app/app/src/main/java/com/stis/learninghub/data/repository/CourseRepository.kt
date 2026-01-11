package com.stis.learninghub.data.repository

import com.stis.learninghub.data.api.ApiService
import com.stis.learninghub.data.model.CourseResponse
import com.stis.learninghub.data.model.CourseSessionResponse

class CourseRepository(private val apiService: ApiService) {
    
    suspend fun getAllCourses(): Result<List<CourseResponse>> {
        return try {
            val response = apiService.getAllCourses()
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getPopularCourses(): Result<List<CourseResponse>> {
        return try {
            val response = apiService.getPopularCourses()
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getCourseDetail(id: Long): Result<CourseResponse> {
        return try {
            val response = apiService.getCourseDetail(id)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getCourseSessions(id: Long): Result<List<CourseSessionResponse>> {
        return try {
            val response = apiService.getCourseSessions(id)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getTutorCourses(): Result<List<CourseResponse>> {
        return try {
            val response = apiService.getMyCourses()
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
