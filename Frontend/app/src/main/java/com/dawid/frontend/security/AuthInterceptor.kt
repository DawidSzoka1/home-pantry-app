package com.dawid.frontend.security

import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val credentialManager: CredentialManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token = runBlocking { credentialManager.getAccessToken() }

        val newRequest = if (token != null) {
            originalRequest.newBuilder()
                .addHeader("token", "Baerer $token")
                .build()

        } else {
            originalRequest
        }
        return chain.proceed(newRequest)
    }
}