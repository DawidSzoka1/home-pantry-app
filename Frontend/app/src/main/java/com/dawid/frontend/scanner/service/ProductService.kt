package com.dawid.frontend.scanner.service

import com.dawid.frontend.global.apiTools.PaginatedResponse
import com.dawid.frontend.inventoryItem.controller.InventoryItem
import com.dawid.frontend.inventoryItem.controller.ProductDto
import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

data class FindProductResponse(
    val product: ProductDto?
)

data class UserProductResponse(
    val product: ProductDto,
    val instances: List<InventoryItem>
)

interface ProductService {

    @GET("products/find-product/{barcode}/")
    suspend fun findByBarcode(
        @Path("barcode") barcode: String
    ): Response<FindProductResponse>

    @GET("products/")
    suspend fun getAllPaginated(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("name") name: String? = null,
        @Query("brand") brand: String? = null,
        @Query("barcode") barcode: String? = null
    ): Response<PaginatedResponse<ProductDto>>

    @GET("products/")
    suspend fun searchByName(
        @Query("name") name: String,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20
    ): Response<PaginatedResponse<ProductDto>>

    @GET("products/{id}/")
    suspend fun getProduct(@Path("id") id: Int): Response<ProductDto>

    @POST("products/")
    suspend fun createProduct(@Body body: Any): Response<ProductDto>

    @PUT("products/{id}/")
    suspend fun updateProduct(
        @Path("id") id: Int,
        @Body body: ProductDto
    ): Response<ProductDto>

    @DELETE("products/{id}/")
    suspend fun deleteProduct(@Path("id") id: Int): Response<Unit>

    @POST("products/create-with-item/")
    suspend fun createProductWithItem(@Body body: Any): Response<CreateWithItemResponse>

    @GET("products/{id}/user-product/")
    suspend fun getUserProduct(@Path("id") id: Int): Response<UserProductResponse>
}

data class CreateWithItemResponse(
    val product: ProductDto,
    @SerializedName("inventory_item")
    val inventoryItem: com.dawid.frontend.inventoryItem.controller.InventoryItem?
)
