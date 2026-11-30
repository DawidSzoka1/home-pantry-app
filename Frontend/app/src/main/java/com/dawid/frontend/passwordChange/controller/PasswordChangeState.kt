package com.dawid.frontend.passwordChange.controller

data class PasswordChangeState(
    val password: String = "",
    val passwordVisibility: Boolean = false,
    val newPassword: String = "",
    val newPasswordVisibility: Boolean = false,
    val confirmNewPassword: String = "",
    val confirmNewPasswordVisibility: Boolean = false,
    val error: String? = null,
    val success: Boolean = false,
    val isLoading: Boolean = false
)
