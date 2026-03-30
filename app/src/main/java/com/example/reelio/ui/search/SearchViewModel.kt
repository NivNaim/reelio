package com.example.reelio.ui.search

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.reelio.data.repository.MovieRepository
import com.example.reelio.model.TmdbMovie
import kotlinx.coroutines.launch

class SearchViewModel : ViewModel() {

    private val movieRepository = MovieRepository()

    private val _movies = MutableLiveData<List<TmdbMovie>>()
    val movies: LiveData<List<TmdbMovie>> = _movies

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        loadPopular()
    }

    private fun loadPopular() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                _movies.value = movieRepository.getPopularMovies()
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun search(query: String) {
        if (query.isBlank()) {
            loadPopular()
            return
        }
        _isLoading.value = true
        viewModelScope.launch {
            try {
                _movies.value = movieRepository.searchMovies(query)
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
}
