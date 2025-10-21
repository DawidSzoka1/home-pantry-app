package com.dawid.frontend.api.service.auth

import com.dawid.frontend.api.service.auth.request.LoginRequest
import com.dawid.frontend.api.service.auth.request.RefreshRequest
import com.dawid.frontend.api.service.auth.request.RegisterRequest
import com.dawid.frontend.api.service.auth.request.RegisterResponse
import com.dawid.frontend.api.service.auth.response.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthService {
    @POST("login/")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @POST("refresh-token/")
    suspend fun refreshToken(@Body body: RefreshRequest): Response<LoginResponse>

    @POST("register/")
    suspend fun register(@Body body: RegisterRequest): Response<RegisterResponse>
}