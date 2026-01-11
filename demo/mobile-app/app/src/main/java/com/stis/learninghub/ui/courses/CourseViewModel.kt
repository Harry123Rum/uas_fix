package com.stis.learninghub.ui.courses

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.stis.learninghub.data.api.RetrofitClient
import com.stis.learninghub.data.model.CourseResponse
import com.stis.learninghub.data.model.CourseSessionResponse
import com.stis.learninghub.data.model.ReviewResponse
import com.stis.learninghub.data.repository.CourseRepository
import com.stis.learninghub.data.repository.ReviewRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class CourseState {
    object Idle : CourseState()
    object Loading : CourseState()
    data class Success(val courses: List<CourseResponse>) : CourseState()
    data class DetailSuccess(val course: CourseResponse) : CourseState()
    data class SessionsSuccess(val sessions: List<CourseSessionResponse>) : CourseState()
    data class ReviewsSuccess(val reviews: List<ReviewResponse>) : CourseState()
    data class Error(val message: String) : CourseState()
}

class CourseViewModel(
    private val courseRepository: CourseRepository,
    private val reviewRepository: ReviewRepository
) : ViewModel() {
    
    private val _courseState = MutableStateFlow<CourseState>(CourseState.Idle)
    val courseState: StateFlow<CourseState> = _courseState
    
    // Tutor Courses State
    private val _tutorCoursesState = MutableStateFlow<TutorCoursesState>(TutorCoursesState.Idle)
    val tutorCoursesState: StateFlow<TutorCoursesState> = _tutorCoursesState
    
    sealed class TutorCoursesState {
        object Idle : TutorCoursesState()
        object Loading : TutorCoursesState()
        data class Success(val courses: List<CourseResponse>) : TutorCoursesState()
        data class Error(val message: String) : TutorCoursesState()
    }
    
    fun getAllCourses() {
        viewModelScope.launch {
            _courseState.value = CourseState.Loading
            val result = courseRepository.getAllCourses()
            
            result.onSuccess { courses ->
                _courseState.value = CourseState.Success(courses)
            }.onFailure { exception ->
                _courseState.value = CourseState.Error(exception.message ?: "Gagal memuat courses")
            }
        }
    }
    
    fun getCourseDetail(id: Long) {
        viewModelScope.launch {
            _courseState.value = CourseState.Loading
            val result = courseRepository.getCourseDetail(id)
            
            result.onSuccess { course ->
                _courseState.value = CourseState.DetailSuccess(course)
            }.onFailure { exception ->
                _courseState.value = CourseState.Error(exception.message ?: "Gagal memuat detail course")
            }
        }
    }
    
    fun getCourseSessions(id: Long) {
        viewModelScope.launch {
            val result = courseRepository.getCourseSessions(id)
            
            result.onSuccess { sessions ->
                _courseState.value = CourseState.SessionsSuccess(sessions)
            }.onFailure { exception ->
                _courseState.value = CourseState.Error(exception.message ?: "Gagal memuat sessions")
            }
        }
    }
    
    fun getCourseReviews(courseId: Long) {
        viewModelScope.launch {
            val result = reviewRepository.getCourseReviews(courseId)
            
            result.onSuccess { reviews ->
                _courseState.value = CourseState.ReviewsSuccess(reviews)
            }.onFailure { exception ->
                _courseState.value = CourseState.Error(exception.message ?: "Gagal memuat reviews")
            }
        }
    }
    
    // Get current user's reviews (for tracking)
    suspend fun getMyReviews(): Result<List<ReviewResponse>> {
        return reviewRepository.getMyReviews()
    }
    
    fun getTutorCourses() {
        viewModelScope.launch {
            _tutorCoursesState.value = TutorCoursesState.Loading
            val result = courseRepository.getTutorCourses()
            
            result.onSuccess { courses ->
                _tutorCoursesState.value = TutorCoursesState.Success(courses)
            }.onFailure { exception ->
                _tutorCoursesState.value = TutorCoursesState.Error(
                    exception.message ?: "Gagal memuat courses"
                )
            }
        }
    }
}

class CourseViewModelFactory(
    private val courseRepository: CourseRepository,
    private val reviewRepository: ReviewRepository
) : ViewModelProvider.Factory {
    
    // Secondary constructor for backward compatibility
    constructor(context: Context) : this(
        CourseRepository(RetrofitClient.getInstance(context)),
        ReviewRepository(RetrofitClient.getInstance(context))
    )
    
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CourseViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CourseViewModel(courseRepository, reviewRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
