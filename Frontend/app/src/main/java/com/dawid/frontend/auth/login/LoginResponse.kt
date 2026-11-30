package com.dawid.frontend.auth.login

import com.google.gson.annotations.SerializedName

data class LoginResponse(
    val message: String?,
    val token: String?,
    @SerializedName("expires_in")
    val expiresIn: Int?,
    val refreshToken: String?,
    @SerializedName("refresh_expires_in")
    val refreshExpiresIn: Int?
)
