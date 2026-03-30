package com.example.reelio.ui.auth

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.reelio.data.repository.UserRepository
import com.example.reelio.model.UserProfile
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val userRepository = UserRepository()

    private val _authState = MutableLiveData<AuthState>()
    val authState: LiveData<AuthState> = _authState

    val isLoggedIn: Boolean get() = userRepository.isLoggedIn()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("יש למלא את כל השדות")
            return
        }
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val profile = userRepository.login(email, password)
                _authState.value = AuthState.Success(profile)
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "שגיאה בהתחברות")
            }
        }
    }

    fun register(name: String, email: String, password: String, confirmPassword: String, photoUri: Uri?) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("יש למלא את כל השדות")
            return
        }
        if (password != confirmPassword) {
            _authState.value = AuthState.Error("הסיסמאות אינן תואמות")
            return
        }
        if (password.length < 6) {
            _authState.value = AuthState.Error("הסיסמה חייבת להכיל לפחות 6 תווים")
            return
        }
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val profile = userRepository.register(name, email, password, photoUri)
                _authState.value = AuthState.Success(profile)
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "שגיאה ברישום")
            }
        }
    }

    sealed class AuthState {
        object Loading : AuthState()
        data class Success(val profile: UserProfile) : AuthState()
        data class Error(val message: String) : AuthState()
    }
}
