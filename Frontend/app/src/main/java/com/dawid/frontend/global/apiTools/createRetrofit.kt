package com.dawid.frontend.global.apiTools

import android.content.Context
import com.dawid.frontend.security.AuthInterceptor
import com.dawid.frontend.security.CredentialManager
import com.dawid.frontend.security.TokenAuthenticator
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

fun createRetrofit(baseUrl: String, context: Context): Retrofit {
    val credentialManager = CredentialManager(context)
    val client = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(credentialManager))
        .authenticator(TokenAuthenticator(credentialManager))
        .build()
    return Retrofit
        .Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}
