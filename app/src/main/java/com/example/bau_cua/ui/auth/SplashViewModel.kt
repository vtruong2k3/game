package com.example.bau_cua.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bau_cua.core.datastore.PreferencesStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class SplashState {
    object Loading : SplashState()
    object NavigateToLogin : SplashState()
    object NavigateToHome : SplashState()
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val preferencesStore: PreferencesStore
) : ViewModel() {

    private val _state = MutableStateFlow<SplashState>(SplashState.Loading)
    val state: StateFlow<SplashState> = _state.asStateFlow()

    init {
        checkAuthStatus()
    }

    private fun checkAuthStatus() {
        viewModelScope.launch {
            // Artificial delay to show logo
            delay(1500)
            
            val token = preferencesStore.accessToken.first()
            if (token.isNullOrEmpty()) {
                _state.value = SplashState.NavigateToLogin
            } else {
                _state.value = SplashState.NavigateToHome
            }
        }
    }
}
