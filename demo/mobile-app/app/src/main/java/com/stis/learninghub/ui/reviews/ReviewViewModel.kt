package com.stis.learninghub.ui.reviews

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.stis.learninghub.data.api.RetrofitClient
import com.stis.learninghub.data.model.CreateReviewRequest
import com.stis.learninghub.data.model.ReviewResponse
import com.stis.learninghub.data.repository.ReviewRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class ReviewState {
    object Idle : ReviewState()
    object Loading : ReviewState()
    data class Success(val message: String) : ReviewState()
    data class Error(val message: String) : ReviewState()
}

class ReviewViewModel(
    private val repository: ReviewRepository
) : ViewModel() {
    
    private val _reviewState = MutableStateFlow<ReviewState>(ReviewState.Idle)
    val reviewState: StateFlow<ReviewState> = _reviewState
    
    fun createReview(sessionId: Long, rating: Int, comment: String) {
        viewModelScope.launch {
            _reviewState.value = ReviewState.Loading
            val request = CreateReviewRequest(sessionId, rating, comment)
            val result = repository.createReview(request)
            
            result.onSuccess {
                _reviewState.value = ReviewState.Success("Review berhasil dibuat")
            }.onFailure { exception ->
                _reviewState.value = ReviewState.Error(exception.message ?: "Gagal membuat review")
            }
        }
    }
}

class ReviewViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ReviewViewModel::class.java)) {
            val apiService = RetrofitClient.getInstance(context)
            val repository = ReviewRepository(apiService)
            @Suppress("UNCHECKED_CAST")
            return ReviewViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
