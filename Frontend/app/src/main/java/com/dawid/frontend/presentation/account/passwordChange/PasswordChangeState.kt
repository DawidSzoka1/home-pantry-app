package com.dawid.frontend.presentation.account.passwordChange

data class PasswordChangeState(
    val password: String = "",
    val passwordVisibility: Boolean = true,
    val newPassword: String = "",
    val newPasswordVisibility: Boolean = false,
    val confirmNewPassword: String = "",
    val confirmNewPasswordVisibility: Boolean = false
)