package com.dawid.frontend.global.repository

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Path

interface ApiInterface<T> {
    suspend fun getAll(): Response<List<T>>
    suspend fun update(@Path("id") id: String, @Body item: T): Response<T>
    suspend fun create(@Body item: T): Response<T>
    suspend fun getItemById(@Path("id") pk: String): Response<T>
}