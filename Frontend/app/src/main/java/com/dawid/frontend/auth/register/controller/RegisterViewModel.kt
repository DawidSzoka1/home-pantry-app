package com.dawid.frontend.auth.register.controller

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.R
import com.dawid.frontend.auth.AuthService
import com.dawid.frontend.auth.register.RegisterRequest
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.global.validation.FormValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RegisterViewModel(application: Application) : AndroidViewModel(application) {

    lateinit var getString: ((Int) -> String)
    private val _registerState = MutableStateFlow(RegisterState())
    private val _apiInstance = ApiProvider.create<AuthService>()
    val registerState: StateFlow<RegisterState> = _registerState.asStateFlow()

    fun onLoginChange(newLogin: String) {
        _registerState.value = _registerState.value.copy(login = newLogin, loginError = null)
    }

    fun onPasswordChange(newPassword: String) {
        _registerState.value = _registerState.value.copy(password = newPassword, passwordError = null)
    }

    fun onConfirmPasswordChange(newConfirmPassword: String) {
        _registerState.value = _registerState.value.copy(confirmPassword = newConfirmPassword, passwordError = null)
    }

    fun onEmailChange(newEmail: String) {
        _registerState.value = _registerState.value.copy(email = newEmail, emailError = null)
    }

    fun onConfirmVisibleChange() {
        _registerState.value =
            _registerState.value.copy(confirmVisible = !_registerState.value.confirmVisible)
    }

    fun onPasswordVisibleChange() {
        _registerState.value =
            _registerState.value.copy(passwordVisible = !_registerState.value.passwordVisible)
    }

    /**
     * Validate all form fields using FormValidator.
     * @return true if all fields are valid
     */
    private fun validateForm(): Boolean {
        val login = _registerState.value.login
        val email = _registerState.value.email
        val password = _registerState.value.password
        val confirmPassword = _registerState.value.confirmPassword

        val loginError = FormValidator.validateLogin(
            login = login,
            emptyError = getString(R.string.login_empty),
            tooShortError = getString(R.string.login_to_short)
        )

        val emailError = FormValidator.validateEmail(
            email = email,
            emptyError = getString(R.string.email_empty),
            invalidError = getString(R.string.email_invalid)
        )

        val passwordError = FormValidator.validatePassword(
            password = password,
            emptyError = getString(R.string.password_empty)
        ) ?: FormValidator.validatePasswordMatch(
            password = password,
            confirmPassword = confirmPassword,
            mismatchError = getString(R.string.password_does_not_match)
        )

        val hasErrors = loginError != null || emailError != null || passwordError != null

        _registerState.value = _registerState.value.copy(
            loginError = loginError,
            emailError = emailError,
            passwordError = passwordError,
            error = if (hasErrors) getString(R.string.form_error) else null
        )

        return !hasErrors
    }

    fun onSubmit() {
        // Clear previous errors
        clearError()

        // Validate form
        if (!validateForm()) {
            return
        }

        viewModelScope.launch {
            handleApiResponse(
                call = {
                    _apiInstance.register(
                        RegisterRequest(
                            username = _registerState.value.login,
                            email = _registerState.value.email,
                            password = _registerState.value.password,
                            password_confirm = _registerState.value.confirmPassword
                        )
                    )
                },
                onSuccess = { data ->
                    _registerState.value = _registerState.value.copy(success = true)
                },
                getString = getString,
                onError = { message ->
                    _registerState.value = _registerState.value.copy(error = message)
                }
            )
        }
    }

    /**
     * Clear all error states.
     */
    fun clearError() {
        _registerState.value = _registerState.value.copy(
            loginError = null,
            emailError = null,
            passwordError = null,
            error = null
        )
    }
}
