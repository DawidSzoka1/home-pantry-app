package com.dawid.frontend.global.apiTools

import android.content.Context
import com.dawid.frontend.global.apiTools.RetrofitModule
import retrofit2.Retrofit

object ApiProvider {
    private const val BASE_URL = RequestConstants.BASE_URL

    var retrofit: Retrofit? = null

    fun init(context: Context){
        retrofit = RetrofitModule.getInstance(BASE_URL, context)
    }

    inline fun <reified T> create(): T {
        if(retrofit == null)
            throw IllegalStateException("ApiProvider.init() must be called first!!!")
        return retrofit!!.create(T::class.java)
    }

}