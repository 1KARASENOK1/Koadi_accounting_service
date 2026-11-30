package com.example.koadiaccountingservice.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.koadiaccountingservice.data.repository.AuthRepository
import com.example.koadiaccountingservice.domain.Validation
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepository = AuthRepository(application)

    val sessionEmail = authRepository.sessionEmail.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null,
    )

    fun login(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        val emailError = Validation.validateEmail(email)
        if (emailError != null) {
            onError(emailError)
            return
        }
        if (password.isEmpty()) {
            onError("Укажите пароль")
            return
        }
        viewModelScope.launch {
            authRepository.login(email, password)
                .onSuccess { onSuccess() }
                .onFailure { onError(it.message ?: "Ошибка входа") }
        }
    }

    fun register(
        email: String,
        password: String,
        confirmation: String,
        onSuccess: () -> Unit,
        onFieldErrors: (email: String?, password: String?, confirmation: String?) -> Unit,
        onError: (String) -> Unit,
    ) {
        val emailError = Validation.validateEmail(email)
        val passwordError = Validation.validatePassword(password)
        val confirmError = Validation.validatePasswordConfirmation(password, confirmation)
        if (emailError != null || passwordError != null || confirmError != null) {
            onFieldErrors(emailError, passwordError, confirmError)
            return
        }
        viewModelScope.launch {
            authRepository.register(email, password)
                .onSuccess { onSuccess() }
                .onFailure { onError(it.message ?: "Ошибка регистрации") }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onDone()
        }
    }
}