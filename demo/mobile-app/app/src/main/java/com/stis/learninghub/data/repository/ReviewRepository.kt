package com.stis.learninghub.data.repository

import com.stis.learninghub.data.api.ApiService
import com.stis.learninghub.data.model.CreateReviewRequest
import com.stis.learninghub.data.model.ReviewResponse

class ReviewRepository(private val apiService: ApiService) {
    
    suspend fun createReview(request: CreateReviewRequest): Result<ReviewResponse> {
        return try {
            val response = apiService.createReview(request)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getCourseReviews(courseId: Long): Result<List<ReviewResponse>> {
        return try {
            val response = apiService.getCourseReviews(courseId)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getSessionReviews(sessionId: Long): Result<List<ReviewResponse>> {
        return try {
            val response = apiService.getSessionReviews(sessionId)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getMyReviews(): Result<List<ReviewResponse>> {
        return try {
            val response = apiService.getMyReviews()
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
