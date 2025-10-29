package com.dawid.frontend.forgotPassword.controller

data class ForgotPasswordState(
    val email: String = "",
    val error: String? = null
)
