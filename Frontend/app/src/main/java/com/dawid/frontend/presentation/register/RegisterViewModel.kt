package com.dawid.frontend.presentation.register

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RegisterViewModel() : ViewModel() {
    private val _registerState = MutableStateFlow(RegisterState())
    val registerState: StateFlow<RegisterState> = _registerState.asStateFlow()


    fun onChangeLogin(newLogin: String) {
        _registerState.value = _registerState.value.copy(login = newLogin)
    }

    fun onChangePassword(newPassword: String) {
        _registerState.value = _registerState.value.copy(password = newPassword)
    }

    fun onChangeRepeatPassword(newRepeatPassword: String){
        _registerState.value = _registerState.value.copy(repeatPassword = newRepeatPassword)
    }


    fun onSubmit() {

    }
}