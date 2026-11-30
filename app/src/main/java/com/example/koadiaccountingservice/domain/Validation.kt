package com.example.koadiaccountingservice.domain

import android.util.Patterns

object Validation {

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        if (trimmed.isEmpty()) return "Укажите email"
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()) {
            return "Некорректный формат email"
        }
        return null
    }

    fun validatePassword(password: String): String? {
        if (password.isEmpty()) return "Укажите пароль"
        if (password.length < 8) return "Пароль должен быть не короче 8 символов"
        val hasLetter = password.any { it.isLetter() }
        val hasDigit = password.any { it.isDigit() }
        if (!hasLetter || !hasDigit) {
            return "Пароль должен содержать буквы и цифры"
        }
        return null
    }

    fun validatePasswordConfirmation(password: String, confirmation: String): String? {
        if (confirmation.isEmpty()) return "Подтвердите пароль"
        if (password != confirmation) return "Пароли не совпадают"
        return null
    }
}