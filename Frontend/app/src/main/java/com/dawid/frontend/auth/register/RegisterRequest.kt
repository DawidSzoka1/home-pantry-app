package com.dawid.frontend.auth.register

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
    val password_confirm: String
)