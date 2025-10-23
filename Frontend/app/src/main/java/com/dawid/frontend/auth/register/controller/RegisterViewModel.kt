package com.dawid.frontend.auth.register.controller

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RegisterViewModel() : ViewModel() {
    private val _registerState = MutableStateFlow(RegisterState())
    val registerState: StateFlow<RegisterState> = _registerState.asStateFlow()


    fun onLoginChange(newLogin: String) {
        _registerState.value = _registerState.value.copy(login = newLogin)
    }

    fun onPasswordChange(newPassword: String) {
        _registerState.value = _registerState.value.copy(password = newPassword)
    }

    fun onConfirmPasswordChange(newConfirmPassword: String){
        _registerState.value = _registerState.value.copy(confirmPassword = newConfirmPassword)
    }

    fun onEmailChange(newEmail: String) {
        _registerState.value = _registerState.value.copy(email = newEmail)
    }

    fun onFirstNameChange(newFirstName: String) {
        _registerState.value = _registerState.value.copy(firstName = newFirstName)
    }

    fun onLastNameChange(newLastName: String) {
        _registerState.value = _registerState.value.copy(lastName = newLastName)
    }

    fun onConfirmVisibleChange() {
        _registerState.value = _registerState.value.copy(confirmVisible = !_registerState.value.confirmVisible)
    }

    fun onPasswordVisibleChange() {
        _registerState.value = _registerState.value.copy(passwordVisible = !_registerState.value.passwordVisible)
    }

    fun onSubmit() {

    }
}