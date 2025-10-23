package com.dawid.frontend.presentation.register

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.api.ApiClient
import com.dawid.frontend.api.Resource
import com.dawid.frontend.api.safeApiCall
import com.dawid.frontend.api.service.auth.request.RegisterRequest
import com.dawid.frontend.api.service.auth.request.RegisterResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RegisterViewModel(application: Application) : AndroidViewModel(application) {
    private val _registerState = MutableStateFlow(RegisterState())
    val registerState: StateFlow<RegisterState> = _registerState.asStateFlow()


    fun onLoginChange(newLogin: String) {
        _registerState.value = _registerState.value.copy(login = newLogin)
    }

    fun onPasswordChange(newPassword: String) {
        _registerState.value = _registerState.value.copy(password = newPassword)
    }

    fun onConfirmPasswordChange(newConfirmPassword: String) {
        _registerState.value = _registerState.value.copy(confirmPassword = newConfirmPassword)
    }

    fun onEmailChange(newEmail: String) {
        _registerState.value = _registerState.value.copy(email = newEmail)
    }

    fun onConfirmVisibleChange() {
        _registerState.value =
            _registerState.value.copy(confirmVisible = !_registerState.value.confirmVisible)
    }

    fun onPasswordVisibleChange() {
        _registerState.value =
            _registerState.value.copy(passwordVisible = !_registerState.value.passwordVisible)
    }

    fun onSubmit() {
        viewModelScope.launch {
            val response = safeApiCall {
                ApiClient.provideLoginClient(context = application)
                    .register(
                        body = RegisterRequest(
                            username = _registerState.value.login,
                            email = _registerState.value.email,
                            password = _registerState.value.password
                        )
                    )
            }
            when (response) {
                is Resource.Error -> _registerState.value =
                    _registerState.value.copy(error = response.message)

                Resource.NetworkError -> _registerState.value =
                    _registerState.value.copy(error = "")

                is Resource.Success<RegisterResponse> -> {
                    val successMessage = response.data.message
                    if (successMessage != null) {
                        _registerState.value = _registerState.value.copy(success = successMessage)
                    }
                }

                Resource.UnknownError -> _registerState.value =
                    _registerState.value.copy(error = "")
            }
        }
    }
}