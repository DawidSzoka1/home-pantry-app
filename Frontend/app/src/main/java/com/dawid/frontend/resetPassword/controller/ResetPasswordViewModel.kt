package com.dawid.frontend.resetPassword.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.auth.AuthService
import com.dawid.frontend.auth.ResetPasswordRequest
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ResetPasswordViewModel : ViewModel() {

    lateinit var getString: ((Int) -> String)

    private val _resetPasswordState = MutableStateFlow(ResetPasswordState())
    val resetPasswordState: StateFlow<ResetPasswordState> = _resetPasswordState.asStateFlow()

    private val apiInstance = ApiProvider.create<AuthService>()

    fun setToken(token: String) {
        _resetPasswordState.update { it.copy(token = token) }
    }

    fun onTokenChange(token: String) {
        _resetPasswordState.update { it.copy(token = token, error = null) }
    }

    fun onNewPasswordChange(newPassword: String) {
        _resetPasswordState.update { it.copy(newPassword = newPassword, error = null) }
    }

    fun onConfirmNewPasswordChange(confirmNewPassword: String) {
        _resetPasswordState.update { it.copy(confirmNewPassword = confirmNewPassword, error = null) }
    }

    fun onNewPasswordVisibleChange() {
        _resetPasswordState.update { it.copy(newPasswordVisibility = !it.newPasswordVisibility) }
    }

    fun onConfirmNewPasswordVisibleChange() {
        _resetPasswordState.update { it.copy(confirmNewPasswordVisibility = !it.confirmNewPasswordVisibility) }
    }

    fun resetPassword() {
        val state = _resetPasswordState.value
        if (state.token.isEmpty() || state.newPassword.isEmpty() || state.confirmNewPassword.isEmpty()) {
            return
        }

        _resetPasswordState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            handleApiResponse(
                call = {
                    apiInstance.resetPassword(
                        ResetPasswordRequest(
                            token = state.token,
                            new_password = state.newPassword,
                            new_password_confirm = state.confirmNewPassword
                        )
                    )
                },
                onSuccess = {
                    _resetPasswordState.update { it.copy(success = true, isLoading = false) }
                },
                getString = getString,
                onError = { message ->
                    _resetPasswordState.update { it.copy(error = message, isLoading = false) }
                }
            )
        }
    }
}
