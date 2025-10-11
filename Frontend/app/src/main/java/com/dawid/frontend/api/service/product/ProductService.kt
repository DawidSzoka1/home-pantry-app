package com.dawid.frontend.api.service.product

import com.dawid.frontend.api.responseModel.Product
import retrofit2.http.GET

interface ProductService {
    @GET("products/")
    suspend fun getProducts(): List<Product>
}