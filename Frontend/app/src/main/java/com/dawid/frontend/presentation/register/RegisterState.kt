package com.dawid.frontend.presentation.register

data class RegisterState(
    val login: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val error: String? = null,
    val passwordVisible: Boolean = false,
    val confirmVisible: Boolean = false
)
