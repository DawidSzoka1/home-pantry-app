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

/**
 * Response wrapper for barcode lookup.
 */
data class FindProductResponse(
    val product: ProductDto?
)

/**
 * Response from GET /products/{id}/user-product/.
 * Contains full product details and all user's inventory instances.
 */
data class UserProductResponse(
    val product: ProductDto,
    val instances: List<InventoryItem>
)

/**
 * Service for product operations.
 */
interface ProductService {

    /**
     * Find product by barcode.
     * Searches local database first, then OpenFoodFacts API if not found.
     *
     * @param barcode The barcode to search for
     * @return Product if found, null product if not found
     */
    @GET("products/find-product/{barcode}/")
    suspend fun findByBarcode(
        @Path("barcode") barcode: String
    ): Response<FindProductResponse>

    /**
     * Get all products with pagination and filtering.
     *
     * @param page Page number (1-based)
     * @param pageSize Number of items per page
     * @param name Filter by product name (partial match)
     * @param brand Filter by brand (partial match)
     * @param barcode Filter by exact barcode
     */
    @GET("products/")
    suspend fun getAllPaginated(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("name") name: String? = null,
        @Query("brand") brand: String? = null,
        @Query("barcode") barcode: String? = null
    ): Response<PaginatedResponse<ProductDto>>

    /**
     * Search products by name.
     */
    @GET("products/")
    suspend fun searchByName(
        @Query("name") name: String,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20
    ): Response<PaginatedResponse<ProductDto>>

    /**
     * Get a single product by ID.
     */
    @GET("products/{id}/")
    suspend fun getProduct(@Path("id") id: Int): Response<ProductDto>

    /**
     * Create a new product.
     */
    @POST("products/")
    suspend fun createProduct(@Body body: Any): Response<ProductDto>

    /**
     * Update an existing product.
     */
    @PUT("products/{id}/")
    suspend fun updateProduct(
        @Path("id") id: Int,
        @Body body: ProductDto
    ): Response<ProductDto>

    /**
     * Delete a product.
     */
    @DELETE("products/{id}/")
    suspend fun deleteProduct(@Path("id") id: Int): Response<Unit>

    /**
     * Create a product with nutriments and optionally an inventory item in one call.
     */
    @POST("products/create-with-item/")
    suspend fun createProductWithItem(@Body body: Any): Response<CreateWithItemResponse>

    /**
     * Get full product details with all user's inventory instances.
     */
    @GET("products/{id}/user-product/")
    suspend fun getUserProduct(@Path("id") id: Int): Response<UserProductResponse>
}

/**
 * Response from POST /products/create-with-item/.
 */
data class CreateWithItemResponse(
    val product: ProductDto,
    @SerializedName("inventory_item")
    val inventoryItem: com.dawid.frontend.inventoryItem.controller.InventoryItem?
)
