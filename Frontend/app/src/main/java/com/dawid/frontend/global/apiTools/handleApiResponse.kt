package com.dawid.frontend.global.apiTools

import com.dawid.frontend.R
import retrofit2.Response


suspend fun <T> handleApiResponse(
    call: suspend () -> Response<T>,
    onSuccess: suspend (T) -> Unit,
    getString: suspend (Int) -> String,
    onError: suspend (String) -> Unit
) {
    when (val response = safeApiCall(call)) {
        is Resource.Error -> {
            onError(getString(mapErrorToResId(response.message)))
        }

        Resource.NetworkError -> {
            onError(getString(R.string.network_error))
        }

        is Resource.Success<T> -> {
            onSuccess(response.data)
        }

        Resource.UnknownError -> {
            onError(getString(R.string.unknown_error))
        }
    }
}

