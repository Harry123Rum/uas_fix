package com.stis.learninghub.data.api

import com.stis.learninghub.data.model.*
import retrofit2.http.*

interface ApiService {
    
    // ==================== AUTHENTICATION ====================
    
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): ApiResponse<AuthResponse>
    
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<AuthResponse>
    
    @GET("auth/profile")
    suspend fun getProfile(): ApiResponse<UserResponse>
    
    @PUT("auth/profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): ApiResponse<UserResponse>
    
    @PUT("auth/change-password")
    suspend fun changePassword(@Body request: ChangePasswordRequest): ApiResponse<Void>
    
    @DELETE("auth/account")
    suspend fun deleteAccount(): ApiResponse<Void>
    
    // ==================== COURSES ====================
    
    @GET("courses/public/all")
    suspend fun getAllCourses(): ApiResponse<List<CourseResponse>>
    
    @GET("courses/public/popular")
    suspend fun getPopularCourses(): ApiResponse<List<CourseResponse>>
    
    @GET("courses/public/{id}")
    suspend fun getCourseDetail(@Path("id") id: Long): ApiResponse<CourseResponse>
    
    @GET("courses/{id}/sessions")
    suspend fun getCourseSessions(@Path("id") id: Long): ApiResponse<List<CourseSessionResponse>>
    
    @GET("courses/tutor/my-courses")
    suspend fun getMyCourses(): ApiResponse<List<CourseResponse>>
    
    // ==================== ENROLLMENTS ====================
    
    @POST("enrollments")
    suspend fun enrollCourse(@Body request: EnrollmentRequest): ApiResponse<EnrollmentResponse>
    
    @GET("enrollments/my")
    suspend fun getMyEnrollments(): ApiResponse<List<EnrollmentResponse>>
    
    @GET("enrollments/check/{courseId}")
    suspend fun checkEnrollment(@Path("courseId") courseId: Long): ApiResponse<Boolean>
    
    @PUT("enrollments/{id}/payment")
    suspend fun uploadPaymentProof(
        @Path("id") id: Long,
        @Body request: UploadPaymentRequest
    ): ApiResponse<EnrollmentResponse>
    
    @GET("enrollments/pending")
    suspend fun getPendingPayments(): ApiResponse<List<EnrollmentResponse>>
    
    // ==================== REVIEWS ====================
    
    @POST("reviews")
    suspend fun createReview(@Body request: CreateReviewRequest): ApiResponse<ReviewResponse>
    
    @GET("reviews/course/{courseId}")
    suspend fun getCourseReviews(@Path("courseId") courseId: Long): ApiResponse<List<ReviewResponse>>
    
    @GET("reviews/session/{sessionId}")
    suspend fun getSessionReviews(@Path("sessionId") sessionId: Long): ApiResponse<List<ReviewResponse>>
    
    @GET("reviews/my-reviews")
    suspend fun getMyReviews(): ApiResponse<List<ReviewResponse>>
    
    // ==================== ADMIN - TUTOR MANAGEMENT ====================
    
    @GET("admin/tutors/pending")
    suspend fun getPendingTutors(): ApiResponse<List<UserResponse>>
    
    @PUT("admin/tutors/{id}/approve")
    suspend fun approveTutor(@Path("id") id: Long): ApiResponse<UserResponse>
    
    @PUT("admin/tutors/{id}/reject")
    suspend fun rejectTutor(@Path("id") id: Long): ApiResponse<UserResponse>
    
    // ==================== ADMIN - PAYMENT VERIFICATION ====================
    
    @GET("enrollments/pending")
    suspend fun getPendingEnrollments(): ApiResponse<List<EnrollmentResponse>>
    
    @PUT("enrollments/{id}/verify")
    suspend fun verifyPayment(
        @Path("id") id: Long,
        @Body request: VerifyPaymentRequest
    ): ApiResponse<EnrollmentResponse>
    
    // ==================== ADMIN - USER MANAGEMENT ====================
    
    @GET("admin/users")
    suspend fun getAllUsers(): ApiResponse<List<UserResponse>>
    
    // ==================== ADMIN - COURSE MANAGEMENT ====================
    
    @POST("admin/courses")
    suspend fun createCourse(@Body request: CreateCourseRequest): ApiResponse<CourseResponse>
    
    @GET("admin/courses")
    suspend fun getAllCoursesAdmin(): ApiResponse<List<CourseResponse>>
    
    @GET("admin/courses/{id}")
    suspend fun getCourseDetailAdmin(@Path("id") id: Long): ApiResponse<CourseResponse>
    
    @PUT("admin/courses/{id}")
    suspend fun updateCourse(
        @Path("id") id: Long,
        @Body request: UpdateCourseRequest
    ): ApiResponse<CourseResponse>
    
    @DELETE("admin/courses/{id}")
    suspend fun deleteCourse(@Path("id") id: Long): ApiResponse<Void>
    
    // ==================== ADMIN - SESSION MANAGEMENT ====================
    
    @GET("admin/courses/{courseId}/sessions")
    suspend fun getCourseSessionsAdmin(@Path("courseId") courseId: Long): ApiResponse<List<CourseSessionResponse>>
    
    @POST("admin/courses/{courseId}/sessions")
    suspend fun createSession(
        @Path("courseId") courseId: Long,
        @Body request: CreateSessionRequest
    ): ApiResponse<CourseSessionResponse>
    
    @PUT("admin/sessions/{sessionId}")
    suspend fun updateSession(
        @Path("sessionId") sessionId: Long,
        @Body request: UpdateSessionRequest
    ): ApiResponse<CourseSessionResponse>
    
    @DELETE("admin/sessions/{sessionId}")
    suspend fun deleteSession(@Path("sessionId") sessionId: Long): ApiResponse<Void>
}
