package com.stis.learninghub.ui.enrollments

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.stis.learninghub.data.api.RetrofitClient
import com.stis.learninghub.data.model.EnrollmentRequest
import com.stis.learninghub.data.model.EnrollmentResponse
import com.stis.learninghub.data.model.UploadPaymentRequest
import com.stis.learninghub.data.repository.EnrollmentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class EnrollmentState {
    object Idle : EnrollmentState()
    object Loading : EnrollmentState()
    data class Success(val enrollments: List<EnrollmentResponse>) : EnrollmentState()
    data class EnrollSuccess(val enrollment: EnrollmentResponse) : EnrollmentState()
    data class Error(val message: String) : EnrollmentState()
}

class EnrollmentViewModel(
    private val repository: EnrollmentRepository
) : ViewModel() {
    
    private val _enrollmentState = MutableStateFlow<EnrollmentState>(EnrollmentState.Idle)
    val enrollmentState: StateFlow<EnrollmentState> = _enrollmentState
    
    fun enrollCourse(courseId: Long) {
        viewModelScope.launch {
            _enrollmentState.value = EnrollmentState.Loading
            val request = EnrollmentRequest(courseId)
            val result = repository.enrollCourse(request)
            
            result.onSuccess { enrollment ->
                _enrollmentState.value = EnrollmentState.EnrollSuccess(enrollment)
            }.onFailure { exception ->
                _enrollmentState.value = EnrollmentState.Error(exception.message ?: "Gagal mendaftar")
            }
        }
    }
    
    fun getMyEnrollments() {
        viewModelScope.launch {
            try {
                _enrollmentState.value = EnrollmentState.Loading
                val result = repository.getMyEnrollments()
                
                result.onSuccess { enrollments ->
                    _enrollmentState.value = EnrollmentState.Success(enrollments)
                }.onFailure { exception ->
                    _enrollmentState.value = EnrollmentState.Error(exception.message ?: "Gagal memuat enrollments")
                }
            } catch (e: Exception) {
                _enrollmentState.value = EnrollmentState.Error("Error tidak terduga: ${e.message}")
            }
        }
    }
    
    fun uploadPaymentProof(enrollmentId: Long, paymentProofUrl: String) {
        viewModelScope.launch {
            _enrollmentState.value = EnrollmentState.Loading
            val request = UploadPaymentRequest(paymentProofUrl)
            val result = repository.uploadPaymentProof(enrollmentId, request)
            
            result.onSuccess { enrollment ->
                _enrollmentState.value = EnrollmentState.EnrollSuccess(enrollment)
            }.onFailure { exception ->
                _enrollmentState.value = EnrollmentState.Error(exception.message ?: "Gagal upload bukti pembayaran")
            }
        }
    }
}

class EnrollmentViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EnrollmentViewModel::class.java)) {
            val apiService = RetrofitClient.getInstance(context)
            val repository = EnrollmentRepository(apiService)
            @Suppress("UNCHECKED_CAST")
            return EnrollmentViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
