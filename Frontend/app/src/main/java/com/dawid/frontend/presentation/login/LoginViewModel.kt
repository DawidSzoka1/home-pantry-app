package com.dawid.frontend.presentation.login

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.api.ApiClient
import com.dawid.frontend.api.service.auth.LoginRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.dawid.frontend.R
import com.dawid.frontend.api.responseModel.LoginResponse
import com.dawid.frontend.api.service.auth.RefreshRequest
import com.dawid.frontend.presentation.global.mapErrorToResId
import com.dawid.frontend.security.CredentialManager
import com.dawid.frontend.security.isAccessTokenValid
import okhttp3.Response
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException


class LoginViewModel(application: Application) : AndroidViewModel(application) {

    lateinit var getString: ((Int) -> String)
    private val _loginState = MutableStateFlow(LoginState())
    private val credentialManager = CredentialManager(application)

    init {
        viewModelScope.launch {
            val token = credentialManager.getAccessToken()
            val refreshToken = credentialManager.getRefreshToken()
            if (token != null) {
                if (isAccessTokenValid(token)) {
                    _loginState.value = _loginState.value.copy(success = true)
                } else {
                    if (refreshToken != null) {
                        try {
                            val response = ApiClient
                                .provideLoginClient(application)
                                .refreshToken(RefreshRequest(refreshToken))
                            if (response.isSuccessful) {
                                val token = response.body()?.token
                                val refreshToken = response.body()?.refreshToken
                                if (token != null && refreshToken != null) {
                                    credentialManager.saveAccessToken(token)
                                    credentialManager.saveRefreshToken(refreshToken)
                                    _loginState.value = _loginState.value.copy(success = true)
                                }
                            } else {
                                _loginState.value = _loginState.value.copy(success = false)
                            }
                        }catch (e: Exception) {
                            _loginState.value = _loginState.value.copy(success = false)
                        }
                    }
                }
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

    fun onVisibleChange(){
        _loginState.value = _loginState.value.copy(passwordVisible = !_loginState.value.passwordVisible)
    }

    fun processLogin() {
        _loginState.value = _loginState.value.copy(passwordError = null)
        _loginState.value = _loginState.value.copy(loginError = null)
        _loginState.value = _loginState.value.copy(error = null)
        viewModelScope.launch {
            Log.d("login", "ZACZYNAM")
            val password = loginState.value.password
            val login = loginState.value.login
            if (password.isEmpty()) {
                _loginState.value =
                    _loginState.value.copy(error = getString(R.string.password_empty))
                if (login.isEmpty()) {
                    _loginState.value =
                        _loginState.value.copy(error = getString(R.string.login_empty))
                }
                return@launch
            }
            if (login.isEmpty()) {
                _loginState.value =
                    _loginState.value.copy(error = getString(R.string.login_empty))
                return@launch
            }
            Log.d("login", "przed request")
            var response: retrofit2.Response<LoginResponse>? = null
            try {
                 response = ApiClient.provideLoginClient(application).login(
                    LoginRequest(
                        login,
                        password
                    )
                )
            }catch (e: IOException) {
                Log.e("RetrofitError", "Network error: ${e.message}")
                return@launch
            } catch (e: HttpException) {
                Log.e("RetrofitError", "HTTP exception: ${e.message()}")
                return@launch
            } catch (e: Exception) {
                Log.e("RetrofitError", "Unknown error: ${e.message}")
                return@launch
            }
            Log.d("login", "po request")
            if (response.isSuccessful) {
                _loginState.value = _loginState.value.copy(success = true)
                val token = response.body()?.token
                val refreshToken = response.body()?.refreshToken
                if (token != null && refreshToken != null) {
                    credentialManager.saveAccessToken(token)
                    credentialManager.saveRefreshToken(refreshToken)
                }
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
                Log.d("login", "ERROR login $errorType $errorKey")
                when (errorType) {
                    "login" -> {
                        _loginState.value = _loginState.value.copy(
                            error = getString(
                                mapErrorToResId(errorKey)
                            )
                        )
                    }

                    "password" -> {
                        _loginState.value = _loginState.value.copy(
                            error = getString(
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