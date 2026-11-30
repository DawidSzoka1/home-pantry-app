package com.dawid.frontend.forgotPassword.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.auth.AuthService
import com.dawid.frontend.auth.ForgotPasswordRequest
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ForgotPasswordViewModel : ViewModel() {

    lateinit var getString: ((Int) -> String)

    private val _forgotPasswordState = MutableStateFlow(ForgotPasswordState())
    val forgotPasswordState: StateFlow<ForgotPasswordState> = _forgotPasswordState.asStateFlow()

    private val apiInstance = ApiProvider.create<AuthService>()

    fun onEmailChange(newEmail: String) {
        _forgotPasswordState.update { it.copy(email = newEmail, error = null) }
    }

    fun onSubmit() {
        val email = _forgotPasswordState.value.email
        if (email.isEmpty()) {
            return
        }

        _forgotPasswordState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            handleApiResponse(
                call = {
                    apiInstance.forgotPassword(ForgotPasswordRequest(email = email))
                },
                onSuccess = {
                    _forgotPasswordState.update { it.copy(success = true, isLoading = false) }
                },
                getString = getString,
                onError = { message ->
                    _forgotPasswordState.update { it.copy(error = message, isLoading = false) }
                }
            )
        }
    }
}
