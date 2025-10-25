package com.dawid.frontend.auth.register.controller

data class RegisterState(
    val login: String = "",
    val loginError: String? = null,
    val email: String = "",
    val emailError: String? = null,
    val password: String = "",
    val passwordError: String? = null,
    val confirmPassword: String = "",
    val error: String? = null,
    val success: Boolean = false,
    val passwordVisible: Boolean = false,
    val confirmVisible: Boolean = false
)