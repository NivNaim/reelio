package com.example.reelio.ui.moviedetail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.reelio.data.repository.MovieRepository
import com.example.reelio.model.TmdbMovieDetail
import kotlinx.coroutines.launch

class MovieDetailViewModel : ViewModel() {

    private val movieRepository = MovieRepository()

    private val _movieDetail = MutableLiveData<TmdbMovieDetail?>()
    val movieDetail: LiveData<TmdbMovieDetail?> = _movieDetail

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadMovie(movieId: Int) {
        if (movieId == 0) return
        _isLoading.value = true
        viewModelScope.launch {
            try {
                _movieDetail.value = movieRepository.getMovieDetails(movieId)
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
}
