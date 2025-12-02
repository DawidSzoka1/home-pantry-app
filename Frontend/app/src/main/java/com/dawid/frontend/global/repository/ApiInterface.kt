package com.dawid.frontend.global.repository

import retrofit2.Response
import retrofit2.http.Path

interface ApiInterface<T> {
    fun getAll(): Response<List<T>>
    fun update(item: T): Response<T>
    fun create(item: T): Response<T>
    fun getItemById(@Path("id") pk: String): Response<T>
}