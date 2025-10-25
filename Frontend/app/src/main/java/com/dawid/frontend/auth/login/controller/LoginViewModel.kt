package com.dawid.frontend.auth.login.controller

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.R
import com.dawid.frontend.auth.login.LoginRequest
import com.dawid.frontend.auth.RefreshRequest
import com.dawid.frontend.auth.login.LoginResponse
import com.dawid.frontend.auth.AuthApiClient
import com.dawid.frontend.global.apiTools.handleApiResponse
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
                    AuthApiClient
                        .provideApiClient(application)
                        .refreshToken(RefreshRequest(refreshToken))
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
        _loginState.value = _loginState.value.copy(login = newLogin)
    }

    fun onPasswordChange(newPassword: String) {
        _loginState.value = _loginState.value.copy(password = newPassword)
    }

    fun onVisibleChange() {
        _loginState.value =
            _loginState.value.copy(passwordVisible = !_loginState.value.passwordVisible)
    }

    fun processLogin() {
        _loginState.value = _loginState.value.copy(error = null)
        viewModelScope.launch {
            val password = loginState.value.password
            val login = loginState.value.login
            if (login.isEmpty()) {
                _loginState.value =
                    _loginState.value.copy(
                        error = getString(R.string.form_error),
                        loginError = getString(R.string.login_empty)
                    )
            } else if (login.length <= 4) {
                _loginState.value =
                    _loginState.value.copy(
                        error = getString(R.string.form_error),
                        loginError = getString(R.string.login_to_short)
                    )
            }

            if (password.isEmpty()) {
                _loginState.value =
                    _loginState.value.copy(
                        error = getString(R.string.form_error),
                        passwordError = getString(R.string.password_empty)
                    )
            }
            if (!_loginState.value.error.isNullOrEmpty()) {
                return@launch
            }
            handleApiResponse(
                call = {
                    AuthApiClient
                        .provideApiClient(application)
                        .login(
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