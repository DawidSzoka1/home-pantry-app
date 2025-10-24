package com.dawid.frontend.auth.register.controller

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.auth.AuthApiClient
import com.dawid.frontend.auth.register.RegisterRequest
import com.dawid.frontend.auth.register.RegisterResponse
import com.dawid.frontend.global.apiTools.Resource
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.global.apiTools.safeApiCall
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RegisterViewModel(application: Application) : AndroidViewModel(application) {

    lateinit var getString: ((Int) -> String)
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

    fun onFirstNameChange(newFirstName: String) {
        _registerState.value = _registerState.value.copy(firstName = newFirstName)
    }

    fun onLastNameChange(newLastName: String) {
        _registerState.value = _registerState.value.copy(lastName = newLastName)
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
            handleApiResponse(
                call = {
                    AuthApiClient.provideApiClient(application)
                        .register(
                            RegisterRequest(
                                username = _registerState.value.login,
                                email = _registerState.value.email,
                                password = _registerState.value.password,
                                password_confirm = _registerState.value.confirmPassword
                            )
                        )
                },
                onSuccess = { data ->
                    _registerState.value =
                        _registerState.value.copy(success = data.message)
                },
                getString = getString,
                onError = { message ->
                    _registerState.value =
                        _registerState.value.copy(error = message)
                }
            )
        }
    }
}
