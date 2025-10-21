package com.dawid.frontend.presentation.login

data class LoginState (
    val login: String = "",
    val password: String = "",
    val error: String? = null,
    val success: Boolean = false,
    val passwordVisible: Boolean = false
)