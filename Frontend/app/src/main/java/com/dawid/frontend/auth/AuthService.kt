package com.dawid.frontend.auth

import com.dawid.frontend.auth.login.LoginRequest
import com.dawid.frontend.auth.login.LoginResponse
import com.dawid.frontend.auth.register.RegisterRequest
import com.dawid.frontend.auth.register.RegisterResponse
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthService {

    @POST("auth/login/")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @POST("auth/refresh-token/")
    fun refreshToken(@Body body: RefreshRequest): Call<LoginResponse>

    @POST("auth/register/")
    suspend fun register(@Body body: RegisterRequest): Response<RegisterResponse>

    @POST("auth/logout/")
    suspend fun logout(): Response<LogoutResponse>
}

data class LogoutResponse(
    val message: String?
)
