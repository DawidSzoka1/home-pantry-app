package com.dawid.frontend.profile.controller

import com.google.gson.annotations.SerializedName

/**
 * User profile data from GET /profile/
 */
data class UserProfile(
    val id: Int? = null,
    val username: String = "",
    val email: String = "",
    @SerializedName("first_name")
    val firstName: String = "",
    @SerializedName("last_name")
    val lastName: String = "",
    @SerializedName("image_url")
    val imageUrl: String? = null,
    val image: String? = null,
    val gender: String = "M",
    val weight: Double = 0.0,
    val height: Double = 0.0,
    val birthday: String? = null,
    @SerializedName("date_joined")
    val dateJoined: String? = null
)

/**
 * Request body for updating user profile via POST /profile/
 */
data class UserProfileUpdateRequest(
    @SerializedName("first_name")
    val firstName: String?,
    @SerializedName("last_name")
    val lastName: String?,
    val gender: String?,
    val weight: Double?,
    val height: Double?,
    val birthday: String?
)

/**
 * UI state for the Account screen.
 */
data class AccountState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isEditing: Boolean = false,
    val isUploadingImage: Boolean = false,
    val error: String? = null,
    val saveSuccess: Boolean = false,

    // Profile data (read-only)
    val username: String = "",
    val email: String = "",
    val imageUrl: String? = null,
    val dateJoined: String? = null,

    // Editable fields
    val firstName: String = "",
    val lastName: String = "",
    val gender: String = "M",
    val weight: String = "",
    val height: String = "",
    val birthday: String = ""
) {
    val fullName: String
        get() = "$firstName $lastName".trim()
}
