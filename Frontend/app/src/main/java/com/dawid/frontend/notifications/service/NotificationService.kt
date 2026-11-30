package com.dawid.frontend.notifications.service

import com.dawid.frontend.global.apiTools.PaginatedResponse
import com.dawid.frontend.notifications.model.NotificationDto
import com.dawid.frontend.notifications.model.UnreadCountDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface NotificationService {

    @GET("notifications/")
    suspend fun getNotifications(
        @Query("page_size") pageSize: Int = 50,
        @Query("ordering") ordering: String = "-created_at"
    ): Response<PaginatedResponse<NotificationDto>>

    @GET("notifications/unread-count/")
    suspend fun getUnreadCount(): Response<UnreadCountDto>

    @POST("notifications/{id}/mark-read/")
    suspend fun markRead(@Path("id") id: Int): Response<NotificationDto>

    @POST("notifications/mark-all-read/")
    suspend fun markAllRead(): Response<Map<String, Int>>
}
