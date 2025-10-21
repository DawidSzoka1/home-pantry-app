package com.dawid.frontend.presentation.account.passwordChange

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PasswordChangeViewModel : ViewModel() {
    private val _passwordChangeState = MutableStateFlow(PasswordChangeState())
    val passwordChangeState: StateFlow<PasswordChangeState> = _passwordChangeState.asStateFlow()

    fun onNewPasswordChange(newPassword: String) {
        _passwordChangeState.value = _passwordChangeState.value.copy(newPassword = newPassword)
    }

    fun onPasswordChange(newPassword: String) {
        _passwordChangeState.value = _passwordChangeState.value.copy(password = newPassword)
    }

    fun onConfirmNewPasswordChange(newPassword: String) {
        _passwordChangeState.value =
            _passwordChangeState.value.copy(confirmNewPassword = newPassword)
    }

    fun onPasswordVisibleChange() {
        _passwordChangeState.value =
            _passwordChangeState.value.copy(passwordVisibility = !_passwordChangeState.value.passwordVisibility)
    }

    fun onNewPasswordVisibleChange() {
        _passwordChangeState.value =
            _passwordChangeState.value.copy(newPasswordVisibility = !_passwordChangeState.value.newPasswordVisibility)
    }

    fun onConfirmNewPasswordVisibleChange() {
        _passwordChangeState.value =
            _passwordChangeState.value.copy(confirmNewPasswordVisibility = !_passwordChangeState.value.confirmNewPasswordVisibility)
    }
}