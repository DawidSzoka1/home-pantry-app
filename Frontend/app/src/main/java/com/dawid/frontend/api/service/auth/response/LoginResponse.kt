package com.dawid.frontend.api.service.auth.response

data class LoginResponse (
    val message: String?,
    val error: String?,
    val token: String?,
    val refreshToken: String?
)