package com.example.farmerdegital.uiscreen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.farmerdegital.data.repository.AuthRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Success(val message: String, val isSignup: Boolean = false) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel(
    private val repository: AuthRepositoryImpl = AuthRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            repository.login(username, password)
                .onSuccess { res ->
                    _uiState.value = AuthUiState.Success(
                        message = res.message ?: "ចូលប្រើប្រាស់ជោគជ័យ",
                        isSignup = false
                    )
                }
                .onFailure { err ->
                    _uiState.value = AuthUiState.Error(err.message ?: "មានបញ្ហាក្នុងការ Login")
                }
        }
    }

    fun signup(username: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            repository.signup(username, email, password)
                .onSuccess { res ->
                    _uiState.value = AuthUiState.Success(
                        message = res.message ?: "ចុះឈ្មោះជោគជ័យ",
                        isSignup = true
                    )
                }
                .onFailure { err ->
                    _uiState.value = AuthUiState.Error(err.message ?: "មានបញ្ហាក្នុងការ Signup")
                }
        }
    }

    fun clearError() {
        if (_uiState.value is AuthUiState.Error) {
            _uiState.value = AuthUiState.Idle
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}