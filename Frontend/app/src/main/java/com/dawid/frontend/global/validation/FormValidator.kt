package com.dawid.frontend.global.validation

/**
 * Centralized form validation utilities.
 * Provides consistent validation logic across the application.
 */
object FormValidator {

    private const val MIN_LOGIN_LENGTH = 2
    private const val MIN_PASSWORD_LENGTH = 6

    /**
     * Validates a login/username field.
     *
     * @param login The login string to validate
     * @param emptyError Error message for empty login
     * @param tooShortError Error message for login that is too short
     * @return Error message or null if valid
     */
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

    /**
     * Validates an email field.
     *
     * @param email The email string to validate
     * @param emptyError Error message for empty email
     * @param invalidError Error message for invalid email format
     * @return Error message or null if valid
     */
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

    /**
     * Validates a password field.
     *
     * @param password The password to validate
     * @param emptyError Error message for empty password
     * @return Error message or null if valid
     */
    fun validatePassword(
        password: String,
        emptyError: String
    ): String? {
        return when {
            password.isEmpty() -> emptyError
            else -> null
        }
    }

    /**
     * Validates that password and confirmation match.
     *
     * @param password The password
     * @param confirmPassword The password confirmation
     * @param mismatchError Error message when passwords don't match
     * @return Error message or null if valid
     */
    fun validatePasswordMatch(
        password: String,
        confirmPassword: String,
        mismatchError: String
    ): String? {
        return if (password != confirmPassword) mismatchError else null
    }

    /**
     * Checks if a required field is not empty.
     *
     * @param value The value to check
     * @param emptyError Error message for empty value
     * @return Error message or null if valid
     */
    fun validateRequired(
        value: String,
        emptyError: String
    ): String? {
        return if (value.isEmpty()) emptyError else null
    }

    /**
     * Validates a numeric field is within range.
     *
     * @param value The value to check
     * @param min Minimum allowed value
     * @param max Maximum allowed value
     * @param rangeError Error message for out of range value
     * @return Error message or null if valid
     */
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
