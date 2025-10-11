package com.dawid.frontend.presentation.login

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.api.ApiClient
import com.dawid.frontend.api.responseModel.Product
import com.dawid.frontend.api.service.auth.LoginRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.lang.Exception
import kotlin.math.log

class LoginViewModel: ViewModel () {
    private val _loginState = MutableStateFlow(LoginState())
//    private val _products = MutableStateFlow<List<Product>>(emptyList())
//    val products: StateFlow<List<Product>> = _products
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

//    fun fetchUsers() {
//        viewModelScope.launch {
//            try {
//                val response = ApiClient.ProductClient.instance.getProducts()
//                Log.d("loginviewmodel", "Resposne: $response")
//                _products.value = response
//            } catch (e: Exception){
//                Log.e("Log", "error ", e)
//                e.printStackTrace()
//            }
//        }
//    }
    fun onLoginChange(newLogin: String) {
        _loginState.value = _loginState.value.copy(login = newLogin)

    }

    fun onPasswordChange(newPassword: String) {
        _loginState.value = _loginState.value.copy(password = newPassword)
    }

    fun processLogin() {
        viewModelScope.launch {
            try {
                val response = ApiClient.LoginClient.instance.login(
                    LoginRequest(
                        loginState.value.login,
                        loginState.value.password
                    )
                )
                Log.d("LoginProccesLogin", "Logged in ${response.token}")
            }catch (e: Exception){
                Log.e("LoginProccesLogin", "ERROR", e)
            }
        }
    }

    fun processGoogleLogin() {

    }

}