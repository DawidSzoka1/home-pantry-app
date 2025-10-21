package com.dawid.frontend.api.service.auth.request

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)