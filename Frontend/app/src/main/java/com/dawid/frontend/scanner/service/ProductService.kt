package com.dawid.frontend.scanner.service

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * Product data from barcode lookup.
 */
data class ScannedProduct(
    val id: Int?,
    val barcode: String,
    val name: String,
    val description: String?,
    val image: String?,
    val category: String?,
    val brand: String?,
    val unit: String?,
    val default_quantity: Int?
)

/**
 * Service for product barcode lookup.
 */
interface ProductService {

    /**
     * Find product by barcode.
     * @param barcode The barcode to search for
     * @return Product if found, 404 if not found
     */
    @GET("products/find-product/{barcode}/")
    suspend fun findByBarcode(@Path("barcode") barcode: String): Response<ScannedProduct>
}
