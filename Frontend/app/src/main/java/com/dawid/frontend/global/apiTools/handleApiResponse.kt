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
            val resId = ErrorMapper.getStringResId(response.apiError.errorCode)
            onError(getString(resId))
        }

        Resource.NetworkError -> {
            onError(getString(R.string.network_error))
        }

        is Resource.Success<T> -> {
            onSuccess(response.data)
        }

        Resource.UnknownError -> {
            onError(getString(R.string.error_unknown))
        }
    }
}

suspend fun <T> handleApiResponse(
    call: suspend () -> Response<T>,
    onSuccess: suspend (T) -> Unit,
    getString: suspend (Int) -> String,
    onError: suspend (String) -> Unit,
    onNotFound: suspend () -> Unit
) {
    when (val response = safeApiCall(call)) {

        is Resource.Error -> {
            if (response.apiError.httpCode == 404) {
                onNotFound()
            } else {
                val resId = ErrorMapper.getStringResId(response.apiError.errorCode)
                onError(getString(resId))
            }
        }

        Resource.NetworkError -> {
            onError(getString(R.string.network_error))
        }

        is Resource.Success<T> -> {
            onSuccess(response.data)
        }

        Resource.UnknownError -> {
            onError(getString(R.string.error_unknown))
        }
    }
}

suspend fun <T> handleApiResponseWithError(
    call: suspend () -> Response<T>,
    onSuccess: suspend (T) -> Unit,
    getString: suspend (Int) -> String,
    onError: suspend (ApiError, String) -> Unit
) {
    when (val response = safeApiCall(call)) {
        is Resource.Error -> {
            val resId = ErrorMapper.getStringResId(response.apiError.errorCode)
            onError(response.apiError, getString(resId))
        }

        Resource.NetworkError -> {
            onError(ApiError.networkError(), getString(R.string.network_error))
        }

        is Resource.Success<T> -> {
            onSuccess(response.data)
        }

        Resource.UnknownError -> {
            onError(ApiError.unknown(), getString(R.string.error_unknown))
        }
    }
}
