package com.dawid.frontend.global.apiTools

import android.util.Log
import com.google.gson.Gson
import okio.IOException
import retrofit2.HttpException
import retrofit2.Response

private val gson = Gson()

suspend fun <T> safeApiCall(call: suspend () -> Response<T>): Resource<T> {
    try {
        val response = call()
        if (!response.isSuccessful) {
            val apiError = parseErrorBody(response)
            return Resource.Error(apiError)
        }
        val body = response.body()
        if (body != null) {
            return Resource.Success(body)
        }
        // Handle successful responses with no body (e.g. 204 No Content from DELETE)
        @Suppress("UNCHECKED_CAST")
        return Resource.Success(Unit as T)
    } catch (e: IOException) {
        Log.e("API ERROR", "Network error: ${e.message}")
        return Resource.NetworkError
    } catch (e: HttpException) {
        val apiError = ApiError(
            errorCode = "HTTP_ERROR",
            message = e.message(),
            httpCode = e.code()
        )
        return Resource.Error(apiError)
    } catch (e: Exception) {
        Log.e("API ERROR", "Unknown error: ${e.message}")
        return Resource.UnknownError
    }
}

private fun <T> parseErrorBody(response: Response<T>): ApiError {
    return try {
        val errorBody = response.errorBody()?.string()
        if (errorBody.isNullOrBlank()) {
            ApiError.unknown(response.code())
        } else {
            val parsed = gson.fromJson(errorBody, ApiError::class.java)
            parsed.copy(httpCode = response.code())
        }
    } catch (e: Exception) {
        Log.e("API ERROR", "Failed to parse error body: ${e.message}")
        ApiError.unknown(response.code())
    }
}
