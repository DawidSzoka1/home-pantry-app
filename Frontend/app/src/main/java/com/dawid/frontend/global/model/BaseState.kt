package com.dawid.frontend.global.model

open class BaseState(
    open val loading: Boolean,
    open val error: Boolean,
    open val success: Boolean
)
