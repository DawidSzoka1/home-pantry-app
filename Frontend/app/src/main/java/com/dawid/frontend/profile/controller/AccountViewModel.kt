package com.dawid.frontend.profile.controller

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.dawid.frontend.MainActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.auth.AuthService
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.global.cache.CacheManager
import com.dawid.frontend.global.cache.UserProfileCache
import com.dawid.frontend.profile.service.UserProfileService
import com.dawid.frontend.security.CredentialManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * ViewModel for the Account/Profile screen.
 * Manages loading, editing, and saving user profile data.
 * Uses UserProfileCache for shared profile data.
 */
class AccountViewModel : ViewModel() {

    lateinit var getString: ((Int) -> String)

    private val _state = MutableStateFlow(AccountState())
    val state: StateFlow<AccountState> = _state.asStateFlow()

    private val profileService = ApiProvider.create<UserProfileService>()
    private val authService = ApiProvider.create<AuthService>()

    /**
     * Load user profile from cache (fetches from API only if not cached).
     */
    fun loadProfile() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            UserProfileCache.loadIfNeeded(getString)
            val profile = UserProfileCache.profile.value
            if (profile != null) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        username = profile.username,
                        email = profile.email,
                        firstName = profile.firstName,
                        lastName = profile.lastName,
                        gender = profile.gender,
                        weight = if (profile.weight > 0) profile.weight.toString() else "",
                        height = if (profile.height > 0) profile.height.toString() else "",
                        birthday = profile.birthday ?: "",
                        imageUrl = profile.imageUrl,
                        dateJoined = profile.dateJoined
                    )
                }
            } else {
                val cacheError = UserProfileCache.error.value
                _state.update { it.copy(isLoading = false, error = cacheError) }
            }
        }
    }

    /**
     * Save profile changes to the API.
     */
    fun saveProfile() {
        val s = _state.value
        val request = UserProfileUpdateRequest(
            firstName = s.firstName,
            lastName = s.lastName,
            gender = s.gender,
            weight = s.weight.toDoubleOrNull(),
            height = s.height.toDoubleOrNull(),
            birthday = s.birthday.ifBlank { null }
        )

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, error = null, saveSuccess = false) }
            handleApiResponse(
                call = { profileService.updateProfile(request) },
                onSuccess = { profile ->
                    UserProfileCache.updateCachedProfile(profile)
                    _state.update {
                        it.copy(
                            isSaving = false,
                            isEditing = false,
                            saveSuccess = true,
                            firstName = profile.firstName,
                            lastName = profile.lastName,
                            gender = profile.gender,
                            weight = if (profile.weight > 0) profile.weight.toString() else "",
                            height = if (profile.height > 0) profile.height.toString() else "",
                            birthday = profile.birthday ?: "",
                            imageUrl = profile.imageUrl
                        )
                    }
                },
                getString = getString,
                onError = { error ->
                    _state.update { it.copy(isSaving = false, error = error) }
                }
            )
        }
    }

    /**
     * Logout the user: call API, clear caches and tokens, navigate to login.
     */
    fun logout(context: Context, onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            handleApiResponse(
                call = { authService.logout() },
                onSuccess = {
                    clearAndNavigate(context, onLoggedOut)
                },
                getString = getString,
                onError = {
                    clearAndNavigate(context, onLoggedOut)
                }
            )
        }
    }

    private suspend fun clearAndNavigate(context: Context, onLoggedOut: () -> Unit) {
        CacheManager.clearAll()
        val credentialManager = CredentialManager(context)
        credentialManager.clearTokens()
        restartActivity(context)
    }

    private fun restartActivity(context: Context) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        context.startActivity(intent)
    }

    /**
     * Upload a profile image from the given URI.
     */
    fun uploadProfileImage(context: Context, uri: Uri) {
        viewModelScope.launch {
            _state.update { it.copy(isUploadingImage = true, error = null) }
            try {
                val contentResolver = context.contentResolver
                val mimeType = contentResolver.getType(uri) ?: "image/jpeg"
                val inputStream = contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes() ?: return@launch
                inputStream.close()

                val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
                val part = MultipartBody.Part.createFormData("image", "profile.jpg", requestBody)

                handleApiResponse(
                    call = { profileService.uploadProfileImage(part) },
                    onSuccess = { profile ->
                        UserProfileCache.updateCachedProfile(profile)
                        _state.update {
                            it.copy(
                                isUploadingImage = false,
                                imageUrl = profile.imageUrl
                            )
                        }
                    },
                    getString = getString,
                    onError = { error ->
                        _state.update { it.copy(isUploadingImage = false, error = error) }
                    }
                )
            } catch (e: Exception) {
                _state.update { it.copy(isUploadingImage = false, error = e.message) }
            }
        }
    }

    // --- Field update methods ---

    fun toggleEditing() {
        _state.update { it.copy(isEditing = !it.isEditing, saveSuccess = false) }
    }

    fun onFirstNameChange(value: String) {
        _state.update { it.copy(firstName = value) }
    }

    fun onLastNameChange(value: String) {
        _state.update { it.copy(lastName = value) }
    }

    fun onGenderChange(value: String) {
        _state.update { it.copy(gender = value) }
    }

    fun onWeightChange(value: String) {
        _state.update { it.copy(weight = value) }
    }

    fun onHeightChange(value: String) {
        _state.update { it.copy(height = value) }
    }

    fun onBirthdayChange(value: String) {
        _state.update { it.copy(birthday = value) }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
