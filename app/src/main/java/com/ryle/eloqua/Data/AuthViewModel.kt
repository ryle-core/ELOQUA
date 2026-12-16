package com.ryle.eloqua.Data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow("")
    val errorMessage: StateFlow<String> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow("")
    val successMessage: StateFlow<String> = _successMessage.asStateFlow()

    private val _authenticatedUser = MutableStateFlow<FirebaseUser?>(null)
    val authenticatedUser: StateFlow<FirebaseUser?> =
        _authenticatedUser.asStateFlow()

    private val _isAuthenticated = MutableStateFlow(
        authRepository.isLoggedIn()
    )
    val isAuthenticated: StateFlow<Boolean> =
        _isAuthenticated.asStateFlow()

    fun register(
        name: String,
        email: String,
        password: String
    ) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _errorMessage.value = "Please complete all fields."
            return
        }

        _isLoading.value = true
        _errorMessage.value = ""
        _successMessage.value = ""

        authRepository.register(name, email, password) { result ->
            _isLoading.value = false

            result.fold(
                onSuccess = { user ->
                    _authenticatedUser.value = user
                    _isAuthenticated.value = true
                    _successMessage.value = "Account created successfully."
                },
                onFailure = { error ->
                    _errorMessage.value =
                        error.message ?: "Registration failed."
                }
            )
        }
    }

    fun login(
        email: String,
        password: String
    ) {
        if (email.isBlank() || password.isBlank()) {
            _errorMessage.value = "Please enter your email and password."
            return
        }

        _isLoading.value = true
        _errorMessage.value = ""
        _successMessage.value = ""

        authRepository.login(email, password) { result ->
            _isLoading.value = false

            result.fold(
                onSuccess = { user ->
                    _authenticatedUser.value = user
                    _isAuthenticated.value = true
                    _successMessage.value = "Welcome back!"
                },
                onFailure = { error ->
                    _errorMessage.value = error.message ?: "Login failed."
                }
            )
        }
    }

    fun sendPasswordReset(email: String) {
        if (email.isBlank()) {
            _errorMessage.value = "Please enter your email address."
            return
        }

        _isLoading.value = true
        _errorMessage.value = ""
        _successMessage.value = ""

        authRepository.sendPasswordReset(email) { result ->
            _isLoading.value = false

            result.fold(
                onSuccess = {
                    _successMessage.value =
                        "Password reset link sent. Check your email."
                },
                onFailure = { error ->
                    _errorMessage.value =
                        error.message ?: "Unable to send reset link."
                }
            )
        }
    }

    fun logout() {
        authRepository.logout()
        _authenticatedUser.value = null
        _isAuthenticated.value = false
        _errorMessage.value = ""
        _successMessage.value = ""
    }

    fun clearMessages() {
        _errorMessage.value = ""
        _successMessage.value = ""
    }
}
