package com.dawid.frontend.global.apiTools

import com.google.gson.annotations.SerializedName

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
