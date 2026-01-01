package com.android.shared.domain.validator

object InputValidator {

    fun validateEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun validatePassword(password: String): Boolean {
        return password.length >= 6
    }

    fun validateName(name: String): Boolean {
        return name.isNotBlank() && name.length >= 2
    }
}