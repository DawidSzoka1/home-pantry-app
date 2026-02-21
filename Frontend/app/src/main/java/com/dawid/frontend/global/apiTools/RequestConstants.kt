package com.dawid.frontend.global.apiTools

object RequestConstants {
    const val BASE_URL: String = "http://192.168.0.114:8000/"
    const val PAGE_SIZE: Int = 25
    const val AUTH_URL: String = BASE_URL + "auth/"
    object AuthApi {
        const val URL: String = AUTH_URL
    }

    object RefreshTokenApi {
        const val URL: String = AUTH_URL
    }

    object ProductApi{
        const val URL: String = BASE_URL
    }

    object InventoryApi{
        const val URL: String = BASE_URL
    }

    object RecipeApi {
        const val URL: String = BASE_URL
    }
}