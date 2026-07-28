package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.entities.UserEntity
import com.example.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AuthFormMode {
    SIGN_IN,
    SIGN_UP,
    EMAIL_VERIFICATION,
    PROFILE_VIEW,
    EDIT_PROFILE
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepository = AuthRepository(application)

    val activeUser: StateFlow<UserEntity?> = authRepository.activeUserFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _authFormMode = MutableStateFlow(AuthFormMode.SIGN_IN)
    val authFormMode: StateFlow<AuthFormMode> = _authFormMode.asStateFlow()

    val emailInput = MutableStateFlow("")
    val passwordInput = MutableStateFlow("")
    val confirmPasswordInput = MutableStateFlow("")
    val displayNameInput = MutableStateFlow("")
    val bioInput = MutableStateFlow("")
    val avatarStyleInput = MutableStateFlow("BURGUNDY")
    val verificationCodeInput = MutableStateFlow("")

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.initDemoUserIfNeeded()
        }
    }

    fun setAuthFormMode(mode: AuthFormMode) {
        _authFormMode.value = mode
        _errorMessage.value = null
        _successMessage.value = null
    }

    fun signUp() {
        val email = emailInput.value
        val pass = passwordInput.value
        val confirmPass = confirmPasswordInput.value
        val name = displayNameInput.value

        if (pass != confirmPass) {
            _errorMessage.value = "Passwords do not match. Please verify your password."
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = authRepository.signUp(
                email = email,
                password = pass,
                displayName = name,
                bio = bioInput.value,
                avatarStyle = avatarStyleInput.value
            )
            _isLoading.value = false

            result.onSuccess { user ->
                _successMessage.value = "Account created! Verification code sent to ${user.email} (Code: ${user.verificationCode})"
                _authFormMode.value = AuthFormMode.EMAIL_VERIFICATION
            }.onFailure { err ->
                _errorMessage.value = err.message ?: "Sign up failed."
            }
        }
    }

    fun signIn() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = authRepository.signIn(emailInput.value, passwordInput.value)
            _isLoading.value = false

            result.onSuccess { user ->
                _successMessage.value = "Welcome back, ${user.displayName}!"
                if (!user.isEmailVerified && !user.verificationCode.isNull_or_empty_check()) {
                    _authFormMode.value = AuthFormMode.EMAIL_VERIFICATION
                } else {
                    _authFormMode.value = AuthFormMode.PROFILE_VIEW
                }
            }.onFailure { err ->
                _errorMessage.value = err.message ?: "Sign in failed."
            }
        }
    }

    fun verifyEmailCode() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = authRepository.verifyEmailCode(verificationCodeInput.value)
            _isLoading.value = false

            result.onSuccess { user ->
                _successMessage.value = "Email verified successfully! You are now a Verified Member."
                _authFormMode.value = AuthFormMode.PROFILE_VIEW
            }.onFailure { err ->
                _errorMessage.value = err.message ?: "Verification failed."
            }
        }
    }

    fun resendVerificationCode() {
        viewModelScope.launch {
            _isLoading.value = true
            val result = authRepository.resendVerificationCode()
            _isLoading.value = false

            result.onSuccess { code ->
                _successMessage.value = "New 6-digit verification code sent to your email (Code: $code)"
            }.onFailure { err ->
                _errorMessage.value = err.message ?: "Could not resend verification code."
            }
        }
    }

    fun saveProfileChanges() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = authRepository.updateProfile(
                displayName = displayNameInput.value,
                bio = bioInput.value,
                avatarStyle = avatarStyleInput.value
            )
            _isLoading.value = false

            result.onSuccess {
                _successMessage.value = "Profile updated successfully!"
                _authFormMode.value = AuthFormMode.PROFILE_VIEW
            }.onFailure { err ->
                _errorMessage.value = err.message ?: "Failed to update profile."
            }
        }
    }

    fun prepareEditProfile(user: UserEntity) {
        displayNameInput.value = user.displayName
        bioInput.value = user.bio
        avatarStyleInput.value = user.avatarStyle
        _authFormMode.value = AuthFormMode.EDIT_PROFILE
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
            emailInput.value = ""
            passwordInput.value = ""
            confirmPasswordInput.value = ""
            displayNameInput.value = ""
            _successMessage.value = "Signed out successfully."
            _authFormMode.value = AuthFormMode.SIGN_IN
        }
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    private fun String?.isNull_or_empty_check(): Boolean = this == null || this.isEmpty()
}
