package com.dawid.frontend.auth.login.controller

data class LoginState (
    val login: String = "",
    val loginError: String? = null,
    val password: String = "",
    val passwordError: String? = null,
    val error: String? = null,
    val success: Boolean = false,
    val passwordVisible: Boolean = false
)