package com.stis.learninghub.data.model

import com.google.gson.annotations.SerializedName

// Generic API Response wrapper
data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: T?
)

// Auth Models
data class LoginRequest(
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String
)

data class RegisterRequest(
    @SerializedName("username") val username: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("fullName") val fullName: String,
    @SerializedName("phoneNumber") val phoneNumber: String,
    @SerializedName("role") val role: String,
    @SerializedName("nim") val nim: String? = null,
    @SerializedName("expertise") val expertise: String? = null
)

data class AuthResponse(
    @SerializedName("token") val token: String,
    @SerializedName("username") val username: String,
    @SerializedName("email") val email: String,
    @SerializedName("fullName") val fullName: String,
    @SerializedName("role") val role: String,
    @SerializedName("id") val id: Long
)

data class UpdateProfileRequest(
    @SerializedName("fullName") val fullName: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("phoneNumber") val phoneNumber: String?,
    @SerializedName("nim") val nim: String? = null,
    @SerializedName("expertise") val expertise: String? = null
)

data class ChangePasswordRequest(
    @SerializedName("oldPassword") val oldPassword: String,
    @SerializedName("newPassword") val newPassword: String
)

// User Model
data class UserResponse(
    @SerializedName("id") val id: Long,
    @SerializedName("username") val username: String,
    @SerializedName("email") val email: String,
    @SerializedName("fullName") val fullName: String,
    @SerializedName("phoneNumber") val phoneNumber: String?,
    @SerializedName("role") val role: String,
    @SerializedName("status") val status: String,
    @SerializedName("nim") val nim: String?,
    @SerializedName("expertise") val expertise: String?,
    @SerializedName("tutorStatus") val tutorStatus: String?
)

// Course Models
data class CourseResponse(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String?,
    @SerializedName("price") val price: Double,
    @SerializedName("semester") val semester: String?,
    @SerializedName("status") val status: String,
    @SerializedName("totalSessions") val totalSessions: Int,
    @SerializedName("enrolledStudents") val enrolledStudents: Int,
    @SerializedName("maxStudents") val maxStudents: Int,
    @SerializedName("tutor") val tutor: TutorInfo?
)

data class TutorInfo(
    @SerializedName("id") val id: Long,
    @SerializedName("fullName") val fullName: String,
    @SerializedName("expertise") val expertise: String?
)

// Course Session Models
data class CourseSessionResponse(
    @SerializedName("id") val id: Long,
    @SerializedName("sessionNumber") val sessionNumber: Int,
    @SerializedName("scheduledDate") val scheduledDate: String,
    @SerializedName("topic") val topic: String?,
    @SerializedName("materialLink") val materialLink: String?,
    @SerializedName("recordingLink") val recordingLink: String?,
    @SerializedName("status") val status: String
)

// Enrollment Models
data class EnrollmentRequest(
    @SerializedName("courseId") val courseId: Long
)

data class UploadPaymentRequest(
    @SerializedName("paymentProofUrl") val paymentProofUrl: String
)

data class EnrollmentResponse(
    @SerializedName("id") val id: Long,
    @SerializedName("courseId") val courseId: Long?,
    @SerializedName("courseName") val courseName: String?,
    @SerializedName("tutorName") val tutorName: String?,
    @SerializedName("amount") val amount: Double,
    @SerializedName("paymentStatus") val paymentStatus: String,
    @SerializedName("paymentProofUrl") val paymentProofUrl: String?,
    @SerializedName("rejectionReason") val rejectionReason: String?,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("verifiedAt") val verifiedAt: String?
)

// Review Models
data class CreateReviewRequest(
    @SerializedName("sessionId") val sessionId: Long,
    @SerializedName("rating") val rating: Int,
    @SerializedName("comment") val comment: String?
)

data class ReviewResponse(
    @SerializedName("id") val id: Long,
    @SerializedName("sessionId") val sessionId: Long, // For tracking reviewed sessions
    @SerializedName("studentName") val studentName: String,
    @SerializedName("sessionNumber") val sessionNumber: Int,
    @SerializedName("sessionTopic") val sessionTopic: String?,
    @SerializedName("rating") val rating: Int,
    @SerializedName("comment") val comment: String?,
    @SerializedName("status") val status: String,
    @SerializedName("createdAt") val createdAt: String
)

data class StudentInfo(
    @SerializedName("fullName") val fullName: String,
    @SerializedName("nim") val nim: String?
)

data class SessionInfo(
    @SerializedName("id") val id: Long,
    @SerializedName("sessionNumber") val sessionNumber: Int,
    @SerializedName("topic") val topic: String?
)

// Admin Models
data class VerifyPaymentRequest(
    @SerializedName("status") val status: String, // "VERIFIED" or "REJECTED"
    @SerializedName("rejectionReason") val rejectionReason: String? = null
)

data class CreateCourseRequest(
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String,
    @SerializedName("price") val price: Double,
    @SerializedName("semester") val semester: String,
    @SerializedName("totalSessions") val totalSessions: Int,
    @SerializedName("maxStudents") val maxStudents: Int,
    @SerializedName("tutorId") val tutorId: Long
)

data class UpdateCourseRequest(
    @SerializedName("name") val name: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("price") val price: Double?,
    @SerializedName("semester") val semester: String?,
    @SerializedName("maxStudents") val maxStudents: Int?,
    @SerializedName("tutorId") val tutorId: Long?,
    @SerializedName("status") val status: String?
)

data class CreateSessionRequest(
    @SerializedName("sessionNumber") val sessionNumber: Int,
    @SerializedName("topic") val topic: String,
    @SerializedName("scheduledDate") val scheduledDate: String,
    @SerializedName("materialLink") val materialLink: String?,
    @SerializedName("recordingLink") val recordingLink: String?
)

data class UpdateSessionRequest(
    @SerializedName("topic") val topic: String?,
    @SerializedName("scheduledDate") val scheduledDate: String?,
    @SerializedName("materialLink") val materialLink: String?,
    @SerializedName("recordingLink") val recordingLink: String?
)

