package com.dawid.frontend.global.apiTools

import android.content.Context
import retrofit2.Retrofit

object RetrofitModule {
    private var retrofit: Retrofit? = null

    fun getInstance(baseUrl: String, context: Context): Retrofit {
        if (retrofit == null) {
            retrofit = createRetrofit(baseUrl=baseUrl, context=context)
        }
        return retrofit!!
    }
}