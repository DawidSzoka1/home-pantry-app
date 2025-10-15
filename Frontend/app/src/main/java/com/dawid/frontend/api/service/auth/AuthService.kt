package com.dawid.frontend.api.service.auth

import com.dawid.frontend.api.responseModel.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthService {
    @POST("login/")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @POST("refresh-token/")
    suspend fun refreshToken(@Body body: RefreshRequest): Response<LoginResponse>
}