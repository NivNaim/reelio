package com.example.reelio.ui.review

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.reelio.data.repository.ReviewRepository
import com.example.reelio.model.Review
import kotlinx.coroutines.launch

class AddEditReviewViewModel : ViewModel() {

    private val reviewRepository = ReviewRepository()

    private val _saveState = MutableLiveData<SaveState>()
    val saveState: LiveData<SaveState> = _saveState

    private val _existingReview = MutableLiveData<Review?>()
    val existingReview: LiveData<Review?> = _existingReview

    fun loadExistingReview(reviewId: String) {
        if (reviewId.isBlank()) return
        viewModelScope.launch {
            try {
                _existingReview.value = reviewRepository.getReviewById(reviewId)
            } catch (_: Exception) {}
        }
    }

    fun saveReview(
        reviewId: String?,
        movieId: Int,
        movieName: String,
        movieYear: String,
        reviewText: String,
        rating: Float,
        imageUri: Uri?
    ) {
        if (reviewText.isBlank()) {
            _saveState.value = SaveState.Error("Please write a review")
            return
        }
        if (rating == 0f) {
            _saveState.value = SaveState.Error("Please select a rating")
            return
        }

        _saveState.value = SaveState.Loading
        viewModelScope.launch {
            try {
                if (reviewId.isNullOrBlank()) {
                    // Create new
                    reviewRepository.createReview(
                        movieId, movieName, movieYear, reviewText, rating, imageUri
                    )
                } else {
                    // Update existing
                    val existing = _existingReview.value
                        ?: throw Exception("Review not found")
                    reviewRepository.updateReview(existing, reviewText, rating, imageUri)
                }
                _saveState.value = SaveState.Success
            } catch (e: Exception) {
                _saveState.value = SaveState.Error(e.message ?: "Failed to save review")
            }
        }
    }

    sealed class SaveState {
        object Loading : SaveState()
        object Success : SaveState()
        data class Error(val message: String) : SaveState()
    }
}
