package com.dawid.frontend.api

object RequestConstants {
    const val BASE_URL: String = "http://10.0.2.2:8000/"
    const val AUTH_URL: String = BASE_URL + "auth/"
    object AuthApi {
        const val URL: String = BASE_URL + "auth/"
    }

    object RefreshTokenApi {
        const val URL: String = AUTH_URL + "refresh-token/"
    }

    object ProductApi{
        const val URL: String = BASE_URL
    }

    object InventoryApi{
        const val URL: String = BASE_URL + "inventory/"
    }
}