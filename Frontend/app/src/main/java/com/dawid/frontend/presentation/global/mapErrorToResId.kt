package com.dawid.frontend.presentation.global

import com.dawid.frontend.R

fun mapErrorToResId(errorKey: String): Int {
    return when(errorKey) {
        "username_empty" -> R.string.login_empty
        "password_empty" -> R.string.password_empty
        "user_does_not_exist" -> R.string.user_does_not_exist
        "password_does_not_match" -> R.string.password_does_not_match
        else -> R.string.unknown_error
    }
}