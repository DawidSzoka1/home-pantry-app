package com.dawid.frontend.support.service

import com.dawid.frontend.global.apiTools.PaginatedResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface SupportService {

    @GET("questions/")
    suspend fun getQuestions(
        @Query("ordering") ordering: String? = "-created_at"
    ): Response<PaginatedResponse<Question>>

    @GET("questions/{id}/")
    suspend fun getQuestion(@Path("id") id: Int): Response<Question>

    @POST("questions/")
    suspend fun createQuestion(@Body body: QuestionRequest): Response<Question>

    @GET("support-info/")
    suspend fun getSupportInfo(): Response<SupportInfo>
}
