package com.dawid.frontend.global.apiTools

import android.util.Log
import okio.IOException
import retrofit2.HttpException
import retrofit2.Response


suspend fun <T> safeApiCall(call: suspend () -> Response<T>): Resource<T> {
    try {
        val response = call()
        if (!response.isSuccessful) {
            return Resource.Error("Błąd: ${response.message()}", response.code())
        }
        val body = response.body()
        if (body != null) {
            return Resource.Success(body)
        }
        return Resource.Error("Pusta odpowiedż z serwera", response.code())
    } catch (e: IOException) {
        Log.e("API ERROR", "BŁAD ${e.message}")
        return Resource.NetworkError
    } catch (e: HttpException) {
        return Resource.Error("Błąd serwera: ${e.message}", e.code())
    } catch (e: Exception) {
        Log.e("API ERROR", "BŁAD ${e.message}")
        return Resource.UnknownError
    }
}