package com.dawid.frontend.api

import android.content.Context
import com.dawid.frontend.api.service.auth.AuthService
import com.dawid.frontend.api.service.inventory.InventoryService
import com.dawid.frontend.api.service.product.ProductService
import com.dawid.frontend.security.AuthInterceptor
import com.dawid.frontend.security.CredentialManager
import com.dawid.frontend.security.TokenAuthenticator
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    private fun createRetrofit(baseUrl: String, context: Context): Retrofit {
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

    fun provideLoginClient(context: Context): AuthService {
        return createRetrofit(RequestConstants.AuthApi.URL, context).create(AuthService::class.java)
    }

    fun provideProductClient(context: Context): ProductService {
        return createRetrofit(
            RequestConstants.ProductApi.URL,
            context
        ).create(ProductService::class.java)
    }

    fun provideInventoryClient(context: Context): InventoryService {
        return createRetrofit(
            RequestConstants.InventoryApi.URL,
            context
        ).create(InventoryService::class.java)
    }
    object InventoryClient {
        val retrofit: Retrofit by lazy {
            Retrofit.Builder()
                .baseUrl(RequestConstants.InventoryApi.URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        val instance: InventoryService by lazy {
            retrofit.create(InventoryService::class.java)
        }
    }
}