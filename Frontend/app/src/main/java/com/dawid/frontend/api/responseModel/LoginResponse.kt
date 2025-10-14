package com.dawid.frontend.api.responseModel

data class LoginResponse (
    val message: String?,
    val error: String?,
    val token: String?,
    val refreshToken: String?
)