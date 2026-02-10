package com.dawid.frontend.support.service

import com.dawid.frontend.global.apiTools.PaginatedResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit service for support endpoints.
 */
interface SupportService {

    /**
     * Get all questions for the authenticated user.
     */
    @GET("questions/")
    suspend fun getQuestions(
        @Query("ordering") ordering: String? = "-created_at"
    ): Response<PaginatedResponse<Question>>

    /**
     * Get a single question with its answers.
     */
    @GET("questions/{id}/")
    suspend fun getQuestion(@Path("id") id: Int): Response<Question>

    /**
     * Create a new support question.
     */
    @POST("questions/")
    suspend fun createQuestion(@Body body: QuestionRequest): Response<Question>

    /**
     * Get support contact info.
     */
    @GET("support-info/")
    suspend fun getSupportInfo(): Response<SupportInfo>
}
