package com.dawid.frontend.presentation.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.api.ApiClient
import com.dawid.frontend.api.service.auth.LoginRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.dawid.frontend.R
import com.dawid.frontend.presentation.global.mapErrorToResId
import com.dawid.frontend.security.CredentialManager
import org.json.JSONObject


class LoginViewModel(application: Application) : AndroidViewModel(application) {

    lateinit var getString: ((Int) -> String)
    private val _loginState = MutableStateFlow(LoginState())
    private val credentialManager = CredentialManager(application)

    init {
        viewModelScope.launch {
            val token = credentialManager.getAccessToken()
            if (token != null) {
                // TODO: check if token is valid else try to refresh token
                _loginState.value = _loginState.value.copy(success = true)
            }
        }
    }

    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    fun saveToken(token: String, refreshToken: String) {
        viewModelScope.launch {
            credentialManager.saveAccessToken(token)
            credentialManager.saveRefreshToken(refreshToken)
        }
    }

    fun onLoginChange(newLogin: String) {
        _loginState.value = _loginState.value.copy(login = newLogin)
    }

    fun onPasswordChange(newPassword: String) {
        _loginState.value = _loginState.value.copy(password = newPassword)
    }

    fun processLogin() {
        _loginState.value = _loginState.value.copy(passwordError = null)
        _loginState.value = _loginState.value.copy(loginError = null)
        _loginState.value = _loginState.value.copy(error = null)
        viewModelScope.launch {

            val password = loginState.value.password
            val login = loginState.value.login
            if (password.isEmpty()) {
                _loginState.value =
                    _loginState.value.copy(passwordError = getString(R.string.password_empty))
                if (login.isEmpty()) {
                    _loginState.value =
                        _loginState.value.copy(loginError = getString(R.string.login_empty))
                }
                return@launch
            }
            if (login.isEmpty()) {
                _loginState.value =
                    _loginState.value.copy(loginError = getString(R.string.login_empty))
                return@launch
            }

            val response = ApiClient.provideLoginClient(application).login(
                LoginRequest(
                    loginState.value.login,
                    loginState.value.password
                )
            )
            if (response.isSuccessful) {
                _loginState.value = _loginState.value.copy(success = true)
                val token = response.body()?.token
                val refreshToken = response.body()?.refreshToken

                if (token != null && refreshToken != null)
                    saveToken(token, refreshToken)
            } else {
                val errorJson = response.errorBody()?.string()
                if (errorJson == null) {
                    _loginState.value =
                        _loginState.value.copy(error = getString(mapErrorToResId("")))
                    return@launch
                }
                val jsonObject = JSONObject(errorJson)
                val errorType = jsonObject.getString("type")
                val errorKey = jsonObject.getString("error")
                when (errorType) {
                    "login" -> {
                        _loginState.value = _loginState.value.copy(
                            loginError = getString(
                                mapErrorToResId(errorKey)
                            )
                        )
                    }

                    "password" -> {
                        _loginState.value = _loginState.value.copy(
                            passwordError = getString(
                                mapErrorToResId(errorKey)
                            )
                        )
                    }

                    else -> {
                        _loginState.value =
                            _loginState.value.copy(error = getString(mapErrorToResId(errorKey)))
                    }
                }


            }

        }
    }

    fun processGoogleLogin() {

    }

}