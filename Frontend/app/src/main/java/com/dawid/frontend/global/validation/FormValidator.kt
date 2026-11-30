package com.dawid.frontend.global.validation

object FormValidator {

    private const val MIN_LOGIN_LENGTH = 2
    private const val MIN_PASSWORD_LENGTH = 6

    fun validateLogin(
        login: String,
        emptyError: String,
        tooShortError: String
    ): String? {
        return when {
            login.isEmpty() -> emptyError
            login.length <= MIN_LOGIN_LENGTH -> tooShortError
            else -> null
        }
    }

    fun validateEmail(
        email: String,
        emptyError: String,
        invalidError: String
    ): String? {
        return when {
            email.isEmpty() -> emptyError
            !email.contains("@") || !email.contains(".") -> invalidError
            else -> null
        }
    }

    fun validatePassword(
        password: String,
        emptyError: String
    ): String? {
        return when {
            password.isEmpty() -> emptyError
            else -> null
        }
    }

    fun validatePasswordMatch(
        password: String,
        confirmPassword: String,
        mismatchError: String
    ): String? {
        return if (password != confirmPassword) mismatchError else null
    }

    fun validateRequired(
        value: String,
        emptyError: String
    ): String? {
        return if (value.isEmpty()) emptyError else null
    }

    fun validateNumberInRange(
        value: Number,
        min: Number,
        max: Number,
        rangeError: String
    ): String? {
        val doubleValue = value.toDouble()
        val minDouble = min.toDouble()
        val maxDouble = max.toDouble()
        return if (doubleValue < minDouble || doubleValue > maxDouble) rangeError else null
    }
}
