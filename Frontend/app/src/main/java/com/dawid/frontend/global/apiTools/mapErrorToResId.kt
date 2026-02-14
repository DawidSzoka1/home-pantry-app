package com.dawid.frontend.global.apiTools

import com.dawid.frontend.R

/**
 * Maps backend error codes to localized string resource IDs.
 * Supports both Polish and English translations via Android resource system.
 */
object ErrorMapper {
    fun getStringResId(errorCode: String): Int = when (errorCode) {
        // Registration errors
        "USERNAME_TAKEN" -> R.string.error_username_taken
        "EMAIL_TAKEN" -> R.string.error_email_taken
        "PASSWORD_MISMATCH" -> R.string.error_password_mismatch

        // Login / Validation errors
        "USERNAME_EMPTY" -> R.string.error_username_empty
        "PASSWORD_EMPTY" -> R.string.error_password_empty
        "USER_NOT_FOUND" -> R.string.error_user_not_found
        "INVALID_CREDENTIALS" -> R.string.error_invalid_credentials

        // Authentication errors
        "TOKEN_MISSING" -> R.string.error_token_missing
        "INVALID_TOKEN_HEADER" -> R.string.error_invalid_token_header
        "TOKEN_EXPIRED" -> R.string.error_token_expired
        "INVALID_TOKEN" -> R.string.error_invalid_token
        "INVALID_USER" -> R.string.error_invalid_user

        // Password management errors
        "INVALID_CURRENT_PASSWORD" -> R.string.error_invalid_current_password
        "KEYCLOAK_PASSWORD_CHANGE_FAILED" -> R.string.error_password_change_failed
        "INVALID_RESET_TOKEN" -> R.string.error_invalid_reset_token
        "RESET_TOKEN_EXPIRED" -> R.string.error_reset_token_expired
        "EMAIL_SEND_FAILED" -> R.string.error_email_send_failed

        // Keycloak errors
        "KEYCLOAK_UNAVAILABLE" -> R.string.error_keycloak_unavailable
        "KEYCLOAK_USER_CREATION_FAILED" -> R.string.error_keycloak_user_creation_failed
        "KEYCLOAK_LOGOUT_FAILED" -> R.string.error_keycloak_logout_failed
        "REFRESH_TOKEN_INVALID" -> R.string.error_refresh_token_invalid

        // Generic errors
        "VALIDATION_ERROR" -> R.string.error_validation
        "NETWORK_ERROR" -> R.string.network_error
        "HTTP_ERROR" -> R.string.error_unknown
        "UNKNOWN_ERROR" -> R.string.error_unknown

        else -> R.string.error_unknown
    }
}
