package com.example.farmerdegital.uiscreen.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.farmerdegital.R
import com.example.farmerdegital.data.local.TokenManager
import com.example.farmerdegital.data.models.User
import com.example.farmerdegital.data.remote.AuthApiService
import com.example.farmerdegital.data.remote.RetrofitClient
import com.example.farmerdegital.data.repository.AuthRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState

    data class Success(
        val message: String,
        val isSignup: Boolean = false
    ) : AuthUiState

    data class Error(val message: String) : AuthUiState
}

sealed interface UserProfileUiState {
    data object Loading : UserProfileUiState
    data class Success(val user: User) : UserProfileUiState
    data class Error(val message: String) : UserProfileUiState
}

class AuthViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application)

    private val repository = AuthRepositoryImpl(
        tokenManager = tokenManager
    )

    // ប្រើ Retrofit client ដូច AuthRepositoryImpl ដើម្បីបង្កើត UserApiService
    private val userApiService: AuthApiService.UserApiService by lazy {
        // កែ RetrofitClient.instance ឱ្យត្រូវតាមឈ្មោះ Retrofit object/builder ក្នុង project របស់អ្នក
        RetrofitClient.retrofit.create(AuthApiService.UserApiService::class.java)
    }

    private val _uiState =
        MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> =
        _uiState.asStateFlow()

    private val _userState =
        MutableStateFlow<UserProfileUiState>(UserProfileUiState.Loading)
    val userState: StateFlow<UserProfileUiState> =
        _userState.asStateFlow()

    private fun msg(resId: Int, vararg args: Any): String =
        getApplication<Application>().getString(resId, *args)

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            repository.login(username, password)
                .onSuccess { res ->
                    _uiState.value = AuthUiState.Success(
                        message = res.message ?: msg(R.string.auth_login_success),
                        isSignup = false
                    )
                }
                .onFailure { err ->
                    _uiState.value = AuthUiState.Error(
                        err.message ?: msg(R.string.auth_login_error)
                    )
                }
        }
    }

    fun signup(username: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            repository.signup(username, email, password)
                .onSuccess { res ->
                    _uiState.value = AuthUiState.Success(
                        message = res.message ?: msg(R.string.auth_signup_success),
                        isSignup = true
                    )
                }
                .onFailure { err ->
                    _uiState.value = AuthUiState.Error(
                        err.message ?: msg(R.string.auth_signup_error)
                    )
                }
        }
    }

    fun sendForgotPasswordOtp(email: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            repository.sendOtp(email)
                .onSuccess { res ->
                    _uiState.value = AuthUiState.Success(
                        message = res.message ?: msg(R.string.auth_otp_sent),
                        isSignup = false
                    )
                }
                .onFailure { err ->
                    _uiState.value = AuthUiState.Error(
                        err.message ?: msg(R.string.auth_otp_send_error)
                    )
                }
        }
    }

    fun verifyOtp(email: String, otp: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            repository.verifyOtp(email, otp)
                .onSuccess { res ->
                    _uiState.value = AuthUiState.Success(
                        message = res.message ?: msg(R.string.auth_otp_verified),
                        isSignup = false
                    )
                }
                .onFailure { err ->
                    _uiState.value = AuthUiState.Error(
                        err.message ?: msg(R.string.auth_otp_invalid)
                    )
                }
        }
    }

    fun fetchUserProfile(accessToken: String? = null) {
        viewModelScope.launch {
            _userState.value = UserProfileUiState.Loading
            try {
                val rawToken = accessToken ?: tokenManager.getAccessToken()
                val bearerToken = rawToken
                    ?.takeIf { it.isNotBlank() }
                    ?.let { if (it.startsWith("Bearer ")) it else "Bearer $it" }

                val user = userApiService.getCurrentUser(bearerToken)
                _userState.value = UserProfileUiState.Success(user)
            } catch (e: Exception) {
                _userState.value = UserProfileUiState.Error(
                    e.localizedMessage ?: msg(R.string.auth_profile_load_error)
                )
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

    // ===================Logout  Clea  Token===================
    fun logout(onCleared: () -> Unit = {}) {
        viewModelScope.launch {
            tokenManager.clearTokens()
            onCleared()
        }
    }
}
