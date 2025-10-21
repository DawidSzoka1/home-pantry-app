package com.dawid.frontend.api.service.auth.request

data class LoginRequest(
    val username: String,
    val password: String
)