package com.dawid.frontend.global.repository

import android.util.Log
import com.dawid.frontend.global.apiTools.handleApiResponse
import kotlinx.coroutines.flow.Flow
import retrofit2.Response

abstract class RepositoryClass<T>(
    private val networkCheck: suspend () -> Boolean,
    private val getString: suspend (Int) -> String,
) {

    suspend fun <X> apiCall(
        remoteCall: suspend () -> Response<X>,
        localCall: (suspend () -> X)? = null,
    ): X {
        var result: X? = null
        handleApiResponse(
            call = remoteCall,
            onSuccess = { data ->
                result = data
            },
            getString = getString,
            onError = { msg ->
                if (localCall != null) {
                    result = localCall()
                } else {
                    throw Exception(msg) as Throwable
                }
            }
        )
        return result!!
    }

    abstract fun getAll(): Flow<List<T>>

    abstract fun add(item: T)

    abstract fun sync()

}