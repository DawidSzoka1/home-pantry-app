package com.dawid.frontend.auth

import android.content.Context
import com.dawid.frontend.global.apiTools.RequestConstants
import com.dawid.frontend.global.apiTools.createRetrofit

object AuthApiClient {
    fun provideApiClient(context: Context): AuthService {
        return createRetrofit(RequestConstants.AuthApi.URL, context).create(AuthService::class.java)
    }
}