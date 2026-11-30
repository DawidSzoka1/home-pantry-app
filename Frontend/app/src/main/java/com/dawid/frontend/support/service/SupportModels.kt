package com.dawid.frontend.support.service

import com.google.gson.annotations.SerializedName

data class Answer(
    val id: Int,
    val question: Int,
    val admin: Int,
    @SerializedName("admin_username")
    val adminUsername: String,
    val message: String,
    @SerializedName("created_at")
    val createdAt: String
)

data class Question(
    val id: Int? = null,
    val user: Int? = null,
    @SerializedName("first_name")
    val firstName: String = "",
    @SerializedName("last_name")
    val lastName: String = "",
    val email: String = "",
    val type: String = "GEN",
    val status: String = "NEW",
    val message: String = "",
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null,
    val answers: List<Answer>? = null
)

data class QuestionRequest(
    @SerializedName("first_name")
    val firstName: String,
    @SerializedName("last_name")
    val lastName: String,
    val email: String,
    val type: String,
    val message: String
)

data class SupportInfo(
    val id: Int,
    @SerializedName("contact_email")
    val contactEmail: String,
    @SerializedName("phone_number")
    val phoneNumber: String,
    @SerializedName("working_hours")
    val workingHours: String
)
