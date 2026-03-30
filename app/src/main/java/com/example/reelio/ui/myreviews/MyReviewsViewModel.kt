package com.example.reelio.ui.myreviews

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.reelio.data.repository.ReviewRepository
import com.example.reelio.model.Review
import kotlinx.coroutines.launch

class MyReviewsViewModel : ViewModel() {

    private val reviewRepository = ReviewRepository()

    val myReviews: LiveData<List<Review>> = reviewRepository.getMyReviewsFlow().asLiveData()

    private val _deleteState = MutableLiveData<DeleteState?>()
    val deleteState: LiveData<DeleteState?> = _deleteState

    fun deleteReview(review: Review) {
        viewModelScope.launch {
            try {
                reviewRepository.deleteReview(review)
                _deleteState.value = DeleteState.Success
            } catch (e: Exception) {
                _deleteState.value = DeleteState.Error(e.message ?: "Failed to delete review")
            }
        }
    }

    fun clearDeleteState() {
        _deleteState.value = null
    }

    sealed class DeleteState {
        object Success : DeleteState()
        data class Error(val message: String) : DeleteState()
    }
}
