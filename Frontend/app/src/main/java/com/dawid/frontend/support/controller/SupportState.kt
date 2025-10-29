package com.dawid.frontend.support.controller

data class SupportState(
    val error: String? = null,
    val name: String = "",
    val email: String = "",
    val message: String = "",
    val topic: String = ""
)