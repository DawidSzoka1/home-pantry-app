package com.dawid.frontend.auth

import com.dawid.frontend.auth.login.LoginRequest
import com.dawid.frontend.auth.RefreshRequest
import com.dawid.frontend.auth.register.RegisterRequest
import com.dawid.frontend.auth.register.RegisterResponse
import com.dawid.frontend.auth.login.LoginResponse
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