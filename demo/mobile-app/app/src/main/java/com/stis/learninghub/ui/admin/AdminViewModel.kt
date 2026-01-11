package com.stis.learninghub.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stis.learninghub.data.model.EnrollmentResponse
import com.stis.learninghub.data.model.UserResponse
import com.stis.learninghub.data.repository.AdminRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AdminViewModel(private val adminRepository: AdminRepository) : ViewModel() {
    
    // ==================== TUTOR APPROVAL STATE ====================
    
    private val _tutorApprovalState = MutableStateFlow<TutorApprovalState>(TutorApprovalState.Idle)
    val tutorApprovalState: StateFlow<TutorApprovalState> = _tutorApprovalState.asStateFlow()
    
    sealed class TutorApprovalState {
        object Idle : TutorApprovalState()
        object Loading : TutorApprovalState()
        data class Success(val tutors: List<UserResponse>) : TutorApprovalState()
        data class Error(val message: String) : TutorApprovalState()
        data class ActionSuccess(val message: String) : TutorApprovalState()
    }
    
    fun getPendingTutors() {
        viewModelScope.launch {
            _tutorApprovalState.value = TutorApprovalState.Loading
            val result = adminRepository.getPendingTutors()
            _tutorApprovalState.value = if (result.isSuccess) {
                TutorApprovalState.Success(result.getOrNull() ?: emptyList())
            } else {
                TutorApprovalState.Error(result.exceptionOrNull()?.message ?: "Gagal memuat data")
            }
        }
    }
    
    fun approveTutor(tutorId: Long) {
        viewModelScope.launch {
            _tutorApprovalState.value = TutorApprovalState.Loading
            val result = adminRepository.approveTutor(tutorId)
            if (result.isSuccess) {
                _tutorApprovalState.value = TutorApprovalState.ActionSuccess("Tutor berhasil disetujui")
                // Reload pending tutors
                getPendingTutors()
            } else {
                _tutorApprovalState.value = TutorApprovalState.Error(
                    result.exceptionOrNull()?.message ?: "Gagal menyetujui tutor"
                )
            }
        }
    }
    
    fun rejectTutor(tutorId: Long) {
        viewModelScope.launch {
            _tutorApprovalState.value = TutorApprovalState.Loading
            val result = adminRepository.rejectTutor(tutorId)
            if (result.isSuccess) {
                _tutorApprovalState.value = TutorApprovalState.ActionSuccess("Tutor berhasil ditolak")
                // Reload pending tutors
                getPendingTutors()
            } else {
                _tutorApprovalState.value = TutorApprovalState.Error(
                    result.exceptionOrNull()?.message ?: "Gagal menolak tutor"
                )
            }
        }
    }
    
    // ==================== PAYMENT VERIFICATION STATE ====================
    
    private val _paymentState = MutableStateFlow<PaymentState>(PaymentState.Idle)
    val paymentState: StateFlow<PaymentState> = _paymentState.asStateFlow()
    
    sealed class PaymentState {
        object Idle : PaymentState()
        object Loading : PaymentState()
        data class Success(val enrollments: List<EnrollmentResponse>) : PaymentState()
        data class Error(val message: String) : PaymentState()
        data class ActionSuccess(val message: String) : PaymentState()
    }
    
    fun getPendingEnrollments() {
        viewModelScope.launch {
            _paymentState.value = PaymentState.Loading
            val result = adminRepository.getPendingEnrollments()
            _paymentState.value = if (result.isSuccess) {
                PaymentState.Success(result.getOrNull() ?: emptyList())
            } else {
                PaymentState.Error(result.exceptionOrNull()?.message ?: "Gagal memuat data")
            }
        }
    }
    
    fun verifyPayment(enrollmentId: Long) {
        viewModelScope.launch {
            _paymentState.value = PaymentState.Loading
            val result = adminRepository.verifyPayment(enrollmentId, "VERIFIED")
            if (result.isSuccess) {
                _paymentState.value = PaymentState.ActionSuccess("Pembayaran berhasil diverifikasi")
                // Reload pending enrollments
                getPendingEnrollments()
            } else {
                _paymentState.value = PaymentState.Error(
                    result.exceptionOrNull()?.message ?: "Gagal memverifikasi pembayaran"
                )
            }
        }
    }
    
    fun rejectPayment(enrollmentId: Long) {
        viewModelScope.launch {
            _paymentState.value = PaymentState.Loading
            val result = adminRepository.verifyPayment(enrollmentId, "REJECTED")
            if (result.isSuccess) {
                _paymentState.value = PaymentState.ActionSuccess("Pembayaran berhasil ditolak")
                // Reload pending enrollments
                getPendingEnrollments()
            } else {
                _paymentState.value = PaymentState.Error(
                    result.exceptionOrNull()?.message ?: "Gagal menolak pembayaran"
                )
            }
        }
    }
    
    // ==================== USER MANAGEMENT STATE ====================
    
    private val _userManagementState = MutableStateFlow<UserManagementState>(UserManagementState.Idle)
    val userManagementState: StateFlow<UserManagementState> = _userManagementState.asStateFlow()
    
    sealed class UserManagementState {
        object Idle : UserManagementState()
        object Loading : UserManagementState()
        data class Success(val users: List<UserResponse>) : UserManagementState()
        data class Error(val message: String) : UserManagementState()
    }
    
    fun getAllUsers() {
        viewModelScope.launch {
            _userManagementState.value = UserManagementState.Loading
            val result = adminRepository.getAllUsers()
            _userManagementState.value = if (result.isSuccess) {
                UserManagementState.Success(result.getOrNull() ?: emptyList())
            } else {
                UserManagementState.Error(result.exceptionOrNull()?.message ?: "Gagal memuat data")
            }
        }
    }
    
    fun resetTutorApprovalState() {
        _tutorApprovalState.value = TutorApprovalState.Idle
    }
    
    fun resetPaymentState() {
        _paymentState.value = PaymentState.Idle
    }
}
