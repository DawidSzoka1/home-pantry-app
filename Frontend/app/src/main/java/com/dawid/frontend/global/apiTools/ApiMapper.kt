package com.dawid.frontend.global.apiTools

import com.dawid.frontend.global.apiTools.Resource

object ApiMapper {

    fun <T> responseMapper(
        response: Resource<T>,
        onError: () -> Unit,
        onSuccess: () -> Unit,
        onNetworkError: () -> Unit,
        onUnknownError: () -> Unit
    ) {
        when (response) {
            is Resource.Error -> onError
            is Resource.Success<T> -> onSuccess
            Resource.NetworkError -> onNetworkError
            Resource.UnknownError -> onUnknownError
        }

    }
}