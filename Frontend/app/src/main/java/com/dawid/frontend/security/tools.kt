package com.dawid.frontend.security

import com.auth0.android.jwt.JWT

fun isAccessTokenValid(token: String): Boolean {
    return try {
        val jwt = JWT(token)
        !jwt.isExpired(10)
    }catch (e: Exception) {
        false
    }
}