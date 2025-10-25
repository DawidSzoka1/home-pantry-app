package com.dawid.frontend.auth.login

data class LoginResponse (
    val message: String?,
    val error: String?,
    val token: String?,
    val refreshToken: String?
)