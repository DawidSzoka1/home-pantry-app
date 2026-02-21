package com.dawid.frontend.security

import android.content.Context
import android.content.Intent
import com.dawid.frontend.MainActivity
import com.dawid.frontend.auth.AuthService
import com.dawid.frontend.auth.RefreshRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.lang.Exception

class TokenAuthenticator(
    private val credentialManager: CredentialManager,
    private val context: Context,
    private val authApi: AuthService
    ) : Authenticator {
    private val authPaths = listOf(
        "auth/login/",
        "auth/register/",
        "auth/refresh-token/",
        "auth/forgot-password/",
        "auth/reset-password/"
    )

    override fun authenticate(route: Route?, response: Response): Request? {
        val requestPath = response.request.url.encodedPath
        if (authPaths.any { requestPath.contains(it) }) {
            return null
        }
        if (responseCount(response) >= 3) {
            return null // Poddajemy się po 3 próbach
        }
        val refreshToken = runBlocking { credentialManager.getRefreshToken() }
        if (refreshToken == null) {
            logoutUser()
            return null
        }
        synchronized(this) {
            val currentAccessToken = runBlocking { credentialManager.getAccessToken() }
            val requestAccessToken = response.request.header("token")?.replace("Bearer ", "")
            if(currentAccessToken != requestAccessToken && currentAccessToken != null){
                return response.request.newBuilder()
                    .header("token", "Bearer $currentAccessToken")
                    .build()
            }
            try {
                val refreshCall = authApi.refreshToken(RefreshRequest(refreshToken))
                val refreshResponse = refreshCall.execute()
                if (refreshResponse.isSuccessful) {
                    val newTokens = refreshResponse.body()
                    if (newTokens != null) {

                        runBlocking {
                            credentialManager.saveAccessToken(newTokens.token!!)
                            credentialManager.saveRefreshToken(newTokens.refreshToken!!)
                        }
                        return response.request.newBuilder()
                            .header("token", "Bearer ${newTokens.token}")
                            .build()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        logoutUser()
        return null
    }

    private fun logoutUser() {
        runBlocking { credentialManager.clearTokens() }
        val intent = Intent(context, MainActivity::class.java).apply {
            // Czyścimy stos aktywności, żeby user nie mógł cofnąć się przyciskiem Back
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        context.startActivity(intent)
    }

    private fun responseCount(response: Response): Int {
        var result = 1
        var prior = response.priorResponse
        while (prior != null) {
            result++
            prior = prior.priorResponse
        }
        return result
    }
}