package com.dawid.frontend.profile.service

import com.dawid.frontend.profile.controller.UserProfile
import com.dawid.frontend.profile.controller.UserProfileUpdateRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface UserProfileService {

    @GET("profile/")
    suspend fun getProfile(): Response<UserProfile>

    @POST("profile/")
    suspend fun updateProfile(
        @Body body: UserProfileUpdateRequest
    ): Response<UserProfile>

    @Multipart
    @POST("profile/")
    suspend fun uploadProfileImage(
        @Part image: MultipartBody.Part
    ): Response<UserProfile>
}
