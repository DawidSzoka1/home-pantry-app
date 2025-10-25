package com.dawid.frontend.forgotPassword.controller

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ForgotPasswordViewModel: ViewModel() {
    private val _forgotPasswordState = MutableStateFlow(ForgotPasswordState())

    val forgotPasswordState: StateFlow<ForgotPasswordState> = _forgotPasswordState.asStateFlow()

    fun onEmailChange(newEmail: String) {
        _forgotPasswordState.value = _forgotPasswordState.value.copy(email = newEmail)
    }

    fun onSubmit(){
        if(_forgotPasswordState.value.email.isEmpty()){
            _forgotPasswordState.value = _forgotPasswordState.value.copy(error = "Podaj email")
            return
        }
//        refresh password ...
    }
}