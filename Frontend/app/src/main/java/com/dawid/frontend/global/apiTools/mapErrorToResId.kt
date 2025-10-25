package com.dawid.frontend.global.apiTools

import com.dawid.frontend.R

fun mapErrorToResId(errorKey: String): Int {
    return when(errorKey) {
        "username_empty" -> R.string.login_empty
        "password_empty" -> R.string.password_empty
        "user_does_not_exist" -> R.string.login_error
        "password_does_not_match" -> R.string.login_error
        "network_error" -> R.string.network_error
        else -> R.string.unknown_error
    }
}