package com.dawid.frontend.security

import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(private val credentialManager: CredentialManager): Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        val refreshToken = runBlocking { credentialManager.getRefreshToken() }
        val newAccessToken = ""
        return response.request.newBuilder()
            .header("token", "Bearer $newAccessToken")
            .build()
    }
}