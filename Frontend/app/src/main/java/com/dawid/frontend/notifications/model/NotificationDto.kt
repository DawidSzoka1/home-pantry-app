package com.dawid.frontend.notifications.model

import com.google.gson.annotations.SerializedName

data class NotificationDto(
    val id: Int,
    @SerializedName("notification_type") val notificationType: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("received_at") val receivedAt: String?,
    @SerializedName("sent_at") val sentAt: String?,
    val title: String,
    val message: String,
    @SerializedName("is_read") val isRead: Boolean = false,
)

data class UnreadCountDto(val count: Int)
