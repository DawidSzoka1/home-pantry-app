package com.dawid.frontend.resetPassword.controller

data class ResetPasswordState(
    val token: String = "",
    val newPassword: String = "",
    val newPasswordVisibility: Boolean = false,
    val confirmNewPassword: String = "",
    val confirmNewPasswordVisibility: Boolean = false,
    val error: String? = null,
    val success: Boolean = false,
    val isLoading: Boolean = false
)
