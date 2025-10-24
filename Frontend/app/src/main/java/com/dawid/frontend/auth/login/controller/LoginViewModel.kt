package com.dawid.frontend.auth.login.controller

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.R
import com.dawid.frontend.global.apiTools.Resource
import com.dawid.frontend.global.apiTools.safeApiCall
import com.dawid.frontend.auth.login.LoginRequest
import com.dawid.frontend.auth.RefreshRequest
import com.dawid.frontend.auth.login.LoginResponse
import com.dawid.frontend.auth.AuthApiClient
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

            val response = safeApiCall {
                AuthApiClient
                    .provideApiClient(application)
                    .refreshToken(RefreshRequest(refreshToken))
            }
            when (response) {
                is Resource.Error -> ""
                is Resource.Success<LoginResponse> -> {
                    val token = response.data.token
                    val refreshToken = response.data.refreshToken
                    if (token != null && refreshToken != null) {
                        credentialManager.saveAccessToken(token)
                        credentialManager.saveRefreshToken(refreshToken)
                        _loginState.value = _loginState.value.copy(success = true)
                    }
                }

                Resource.NetworkError -> ""
                Resource.UnknownError -> ""
            }

        }
    }

    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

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
                    _loginState.value.copy(error = getString(R.string.login_empty))
                return@launch
            } else if (password.isEmpty()) {
                _loginState.value =
                    _loginState.value.copy(error = getString(R.string.password_empty))
                return@launch
            }
            val response = safeApiCall {
                AuthApiClient
                    .provideApiClient(application)
                    .login(
                        LoginRequest(
                            username = _loginState.value.login,
                            password = _loginState.value.password
                        )
                    )
            }
            when (response) {
                is Resource.Error -> _loginState.value =
                    _loginState.value.copy(error = response.message)

                is Resource.Success<LoginResponse> -> {
                    val token = response.data.token
                    val refreshToken = response.data.refreshToken
                    if (token != null && refreshToken != null) {
                        credentialManager.saveAccessToken(token)
                        credentialManager.saveRefreshToken(refreshToken)
                        _loginState.value = _loginState.value.copy(success = true)
                    }
                }

                Resource.NetworkError -> _loginState.value =
                    _loginState.value.copy(error = "Nettwork error")

                Resource.UnknownError -> _loginState.value =
                    _loginState.value.copy(error = "Unknow error")
            }
        }
    }
}