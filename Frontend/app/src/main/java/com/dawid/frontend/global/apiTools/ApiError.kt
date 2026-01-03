package com.dawid.frontend.global.apiTools

import com.google.gson.annotations.SerializedName

/**
 * Represents an error response from the backend API.
 *
 * @property errorCode The error code (e.g., "USERNAME_TAKEN", "INVALID_CREDENTIALS")
 * @property message The English error message from the server (not displayed to user)
 * @property httpCode The HTTP status code
 */
data class ApiError(
    @SerializedName("error_code")
    val errorCode: String,
    @SerializedName("default_message")
    val message: String? = null,
    @SerializedName("status_code")
    val httpCode: Int = 0
) {
    companion object {
        fun unknown(httpCode: Int = 0) = ApiError(
            errorCode = "UNKNOWN_ERROR",
            message = "An unexpected error occurred",
            httpCode = httpCode
        )

        fun networkError() = ApiError(
            errorCode = "NETWORK_ERROR",
            message = "Network connection error",
            httpCode = 0
        )
    }
}
