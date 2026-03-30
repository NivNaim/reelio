package com.example.reelio.ui.feed

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.reelio.data.repository.ReviewRepository
import com.example.reelio.model.Review
import kotlinx.coroutines.launch

class FeedViewModel : ViewModel() {

    private val reviewRepository = ReviewRepository()

    val reviews: LiveData<List<Review>> = reviewRepository.getAllReviewsFlow().asLiveData()

    private val _isRefreshing = MutableLiveData(false)
    val isRefreshing: LiveData<Boolean> = _isRefreshing

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        refreshReviews()
    }

    fun refreshReviews() {
        _isRefreshing.value = true
        viewModelScope.launch {
            try {
                reviewRepository.refreshAllReviews()
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isRefreshing.value = false
            }
        }
    }
}
