package com.dawid.frontend.presentation.register

data class RegisterState(
    val login: String = "",
    val password: String = "",
    val repeatPassword: String = "",
    val error: String? = null,
)
