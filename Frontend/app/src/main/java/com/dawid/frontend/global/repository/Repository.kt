package com.dawid.frontend.global.repository

import android.util.Log
import com.dawid.frontend.global.apiTools.handleApiResponse
import kotlinx.coroutines.flow.Flow
import retrofit2.Response

abstract class Repository<T>(
    private val api: ApiInterface<T>,
    private val dao: DaoInterface<T>,
    private val networkCheck: suspend () -> Boolean,
    private val getString: suspend (Int) -> String,
) {

    suspend fun <X> apiCall(
        localCall: suspend () -> X,
        remoteCall: suspend () -> Response<X>,
    ): X {
        if (!networkCheck()) {
            return localCall()
        }

        var result: X? = null
        handleApiResponse(
            call = remoteCall,
            onSuccess = { data ->
                result = data
            },
            getString = getString,
            onError = { msg ->
                Log.e("api-call-error", msg)
                result = localCall()
            }
        )
        if(result == null)
            result = localCall()
        return result!!
    }

    abstract fun getAll(): Flow<List<T>>

    abstract fun add(item: T)

    abstract fun sync()

}