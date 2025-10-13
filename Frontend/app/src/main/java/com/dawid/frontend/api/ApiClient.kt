package com.dawid.frontend.api

import com.dawid.frontend.api.service.auth.AuthService
import com.dawid.frontend.api.service.inventory.InventoryService
import com.dawid.frontend.api.service.product.ProductService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    object LoginClient {
        val retrofit: Retrofit by lazy {
            Retrofit.Builder()
                .baseUrl(RequestConstants.AuthApi.URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }

        val instance: AuthService by lazy {
            retrofit.create(AuthService::class.java)
        }
    }

    object ProductClient {
        val retrofit: Retrofit by lazy {
            Retrofit.Builder()
                .baseUrl(RequestConstants.ProductApi.URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }

        val instance: ProductService by lazy {
            retrofit.create(ProductService::class.java)
        }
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