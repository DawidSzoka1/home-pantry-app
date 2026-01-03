package com.dawid.frontend.auth.login.controller

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.R
import com.dawid.frontend.auth.login.LoginRequest
import com.dawid.frontend.auth.RefreshRequest
import com.dawid.frontend.auth.login.LoginResponse
import com.dawid.frontend.auth.AuthService
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.global.validation.FormValidator
import com.dawid.frontend.security.CredentialManager
import com.dawid.frontend.security.isAccessTokenValid
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    lateinit var getString: ((Int) -> String)
    private val _loginState = MutableStateFlow(LoginState())
    private val credentialManager = CredentialManager(application)
    private val _apiInstance = ApiProvider.create<AuthService>()
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    init {
        viewModelScope.launch {
            val token = credentialManager.getAccessToken()
            val refreshToken = credentialManager.getRefreshToken()
            if (token == null) {
                return@launch
            }
            if (isAccessTokenValid(token)) {
                _loginState.value = _loginState.value.copy(success = true)
                return@launch
            }

            if (refreshToken == null) {
                return@launch
            }
            handleApiResponse(
                call = {
                    _apiInstance.refreshToken(RefreshRequest(refreshToken)).execute()
                },
                onSuccess = { data ->
                    handleSuccess(data, credentialManager, _loginState)
                },
                getString = getString,
                onError = { }
            )
        }
    }

    fun onLoginChange(newLogin: String) {
        _loginState.value = _loginState.value.copy(login = newLogin, loginError = null)
    }

    fun onPasswordChange(newPassword: String) {
        _loginState.value = _loginState.value.copy(password = newPassword, passwordError = null)
    }

    fun onVisibleChange() {
        _loginState.value =
            _loginState.value.copy(passwordVisible = !_loginState.value.passwordVisible)
    }

    /**
     * Validate form fields using FormValidator.
     * @return true if all fields are valid
     */
    private fun validateForm(): Boolean {
        val login = _loginState.value.login
        val password = _loginState.value.password

        val loginError = FormValidator.validateLogin(
            login = login,
            emptyError = getString(R.string.login_empty),
            tooShortError = getString(R.string.login_to_short)
        )

        val passwordError = FormValidator.validatePassword(
            password = password,
            emptyError = getString(R.string.password_empty)
        )

        _loginState.value = _loginState.value.copy(
            loginError = loginError,
            passwordError = passwordError,
            error = if (loginError != null || passwordError != null) getString(R.string.form_error) else null
        )

        return loginError == null && passwordError == null
    }

    fun processLogin() {
        // Clear previous errors
        _loginState.value = _loginState.value.copy(error = null, loginError = null, passwordError = null)

        // Validate form
        if (!validateForm()) {
            return
        }

        viewModelScope.launch {
            handleApiResponse(
                call = {
                    _apiInstance.login(
                        LoginRequest(
                            username = _loginState.value.login,
                            password = _loginState.value.password
                        )
                    )
                },
                onSuccess = { data ->
                    handleSuccess(data, credentialManager, _loginState)
                },
                getString = getString,
                onError = { message ->
                    _loginState.value = _loginState.value.copy(error = message)
                }
            )
        }
    }

    /**
     * Clear error state.
     */
    fun clearError() {
        _loginState.value = _loginState.value.copy(error = null)
    }
}

suspend fun handleSuccess(
    data: LoginResponse,
    credentialManager: CredentialManager,
    loginState: MutableStateFlow<LoginState>
) {
    val token = data.token
    val refreshToken = data.refreshToken
    if (token != null && refreshToken != null) {
        credentialManager.saveAccessToken(token)
        credentialManager.saveRefreshToken(refreshToken)
        loginState.value = loginState.value.copy(success = true)
    } else {
        loginState.value = loginState.value.copy(success = false)
    }
}