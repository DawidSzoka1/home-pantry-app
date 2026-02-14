package com.dawid.frontend.passwordChange.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.auth.AuthService
import com.dawid.frontend.auth.ChangePasswordRequest
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PasswordChangeViewModel : ViewModel() {

    lateinit var getString: ((Int) -> String)

    private val _passwordChangeState = MutableStateFlow(PasswordChangeState())
    val passwordChangeState: StateFlow<PasswordChangeState> = _passwordChangeState.asStateFlow()

    private val apiInstance = ApiProvider.create<AuthService>()

    fun onPasswordChange(newPassword: String) {
        _passwordChangeState.update { it.copy(password = newPassword, error = null) }
    }

    fun onNewPasswordChange(newPassword: String) {
        _passwordChangeState.update { it.copy(newPassword = newPassword, error = null) }
    }

    fun onConfirmNewPasswordChange(newPassword: String) {
        _passwordChangeState.update { it.copy(confirmNewPassword = newPassword, error = null) }
    }

    fun onPasswordVisibleChange() {
        _passwordChangeState.update { it.copy(passwordVisibility = !it.passwordVisibility) }
    }

    fun onNewPasswordVisibleChange() {
        _passwordChangeState.update { it.copy(newPasswordVisibility = !it.newPasswordVisibility) }
    }

    fun onConfirmNewPasswordVisibleChange() {
        _passwordChangeState.update { it.copy(confirmNewPasswordVisibility = !it.confirmNewPasswordVisibility) }
    }

    fun changePassword() {
        val state = _passwordChangeState.value
        if (state.password.isEmpty() || state.newPassword.isEmpty() || state.confirmNewPassword.isEmpty()) {
            return
        }

        _passwordChangeState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            handleApiResponse(
                call = {
                    apiInstance.changePassword(
                        ChangePasswordRequest(
                            current_password = state.password,
                            new_password = state.newPassword,
                            new_password_confirm = state.confirmNewPassword
                        )
                    )
                },
                onSuccess = {
                    _passwordChangeState.update { it.copy(success = true, isLoading = false) }
                },
                getString = getString,
                onError = { message ->
                    _passwordChangeState.update { it.copy(error = message, isLoading = false) }
                }
            )
        }
    }
}
