package com.example.bau_cua.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bau_cua.core.data.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state: StateFlow<AuthState> = _state.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _state.value = AuthState.Error("Email và mật khẩu không được để trống")
            return
        }

        viewModelScope.launch {
            _state.value = AuthState.Loading
            try {
                authRepository.login(email, password)
                _state.value = AuthState.Success
            } catch (e: Exception) {
                _state.value = AuthState.Error(e.message ?: "Login failed")
            }
        }
    }

    fun register(username: String, email: String, password: String, confirmPass: String) {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            _state.value = AuthState.Error("Vui lòng điền đầy đủ thông tin")
            return
        }
        
        if (password != confirmPass) {
            _state.value = AuthState.Error("Mật khẩu xác nhận không khớp")
            return
        }

        viewModelScope.launch {
            _state.value = AuthState.Loading
            try {
                authRepository.register(username, email, password)
                _state.value = AuthState.Success
            } catch (e: Exception) {
                _state.value = AuthState.Error(e.message ?: "Registration failed")
            }
        }
    }

    fun resetState() {
        _state.value = AuthState.Idle
    }
}
