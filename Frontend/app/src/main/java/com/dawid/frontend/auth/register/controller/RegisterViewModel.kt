package com.dawid.frontend.auth.register.controller

import android.app.Application
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.R
import com.dawid.frontend.auth.AuthApiClient
import com.dawid.frontend.auth.register.RegisterRequest
import com.dawid.frontend.global.apiTools.handleApiResponse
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

    fun onConfirmVisibleChange() {
        _registerState.value =
            _registerState.value.copy(confirmVisible = !_registerState.value.confirmVisible)
    }

    fun onPasswordVisibleChange() {
        _registerState.value =
            _registerState.value.copy(passwordVisible = !_registerState.value.passwordVisible)
    }

    fun onSubmit() {
        checkFieldsBeforeSubmit()
        if (!_registerState.value.error.isNullOrEmpty()) {
            return
        }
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
                        _registerState.value.copy(success = true)
                },
                getString = getString,
                onError = { message ->
                    _registerState.value =
                        _registerState.value.copy(error = message)
                }
            )
        }
    }

    fun refreshErrorMessage() {
        _registerState.value =
            _registerState.value.copy(
                loginError = null,
                emailError = null,
                passwordError = null,
                error = null
            )
    }

    fun checkFieldsBeforeSubmit() {
        refreshErrorMessage()
        val login = _registerState.value.login
        val email = _registerState.value.email
        val password = _registerState.value.password
        val confirmPassword = _registerState.value.confirmPassword

        validateLogin(login)
        validateEmail(email)
        validatePassword(password, confirmPassword)
        if (!_registerState.value.loginError.isNullOrEmpty() ||
            !_registerState.value.emailError.isNullOrEmpty() ||
            !_registerState.value.passwordError.isNullOrEmpty()
        ) {
            _registerState.value = _registerState.value.copy(error = getString(R.string.form_error))
        }
    }

    fun validateLogin(login: String) {
        if (login.isEmpty()) {
            _registerState.value =
                _registerState.value.copy(loginError = getString(R.string.login_empty))
        } else if (login.length <= 4) {
            _registerState.value =
                _registerState.value.copy(loginError = getString(R.string.login_to_short))
        }
    }

    fun validateEmail(email: String) {
        if (email.isEmpty()) {
            _registerState.value =
                _registerState.value.copy(emailError = getString(R.string.email_empty))
        } else if (!email.contains("@")) {
            _registerState.value =
                _registerState.value.copy(emailError = getString(R.string.email_invalid))
        }
    }

    fun validatePassword(password: String, confirmPassword: String) {
        if (password.isEmpty()) {
            _registerState.value =
                _registerState.value.copy(passwordError = getString(R.string.password_empty))
        }

        if (password != confirmPassword) {
            _registerState.value =
                _registerState.value.copy(passwordError = getString(R.string.password_does_not_match))
        }
    }
}
