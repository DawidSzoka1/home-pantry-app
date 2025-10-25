package com.dawid.frontend.global.apiTools

sealed class Resource<out T> {
    data class Success<out T>(val data: T) : Resource<T>()
    data class Error(val message: String, val code: Int? = null) : Resource<Nothing>()
    data object NetworkError : Resource<Nothing>()
    data object UnknownError : Resource<Nothing>()
}