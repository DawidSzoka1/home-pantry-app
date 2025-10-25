package com.dawid.frontend.support.controller

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SupportViewModel : ViewModel() {
    private val _supportState = MutableStateFlow(SupportState())

    val supportState: StateFlow<SupportState> = _supportState.asStateFlow()

    fun onNameChange(name: String) {
        _supportState.value = _supportState.value.copy(name = name)
    }

    fun onEmailChange(email: String) {
        _supportState.value = _supportState.value.copy(email = email)
    }

    fun onTopicChange(topic: String) {
        _supportState.value = _supportState.value.copy(topic = topic)
    }

    fun onMessageChange(message: String) {
        _supportState.value = _supportState.value.copy(message = message)
    }

    fun onSend() {

    }

}