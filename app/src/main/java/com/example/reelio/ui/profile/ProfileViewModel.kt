package com.example.reelio.ui.profile

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.reelio.data.repository.UserRepository
import com.example.reelio.model.UserProfile
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {

    private val userRepository = UserRepository()

    val profile: LiveData<UserProfile?> = userRepository.getCurrentProfileFlow().asLiveData()

    private val _updateState = MutableLiveData<UpdateState?>()
    val updateState: LiveData<UpdateState?> = _updateState

    init {
        refreshProfile()
    }

    private fun refreshProfile() {
        viewModelScope.launch {
            try {
                userRepository.getCurrentProfile()
            } catch (_: Exception) {}
        }
    }

    fun updateProfile(name: String, photoUri: Uri?) {
        if (name.isBlank()) {
            _updateState.value = UpdateState.Error("Please enter a name")
            return
        }
        _updateState.value = UpdateState.Loading
        viewModelScope.launch {
            try {
                userRepository.updateProfile(name, photoUri)
                _updateState.value = UpdateState.Success
            } catch (e: Exception) {
                _updateState.value = UpdateState.Error(e.message ?: "Failed to update profile")
            }
        }
    }

    fun logout() {
        userRepository.logout()
    }

    fun clearUpdateState() {
        _updateState.value = null
    }

    sealed class UpdateState {
        object Loading : UpdateState()
        object Success : UpdateState()
        data class Error(val message: String) : UpdateState()
    }
}
