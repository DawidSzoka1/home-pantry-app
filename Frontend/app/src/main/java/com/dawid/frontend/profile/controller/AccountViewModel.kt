package com.dawid.frontend.profile.controller

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.auth.AuthService
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.profile.service.UserProfileService
import com.dawid.frontend.security.CredentialManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for the Account/Profile screen.
 * Manages loading, editing, and saving user profile data.
 */
class AccountViewModel : ViewModel() {

    lateinit var getString: ((Int) -> String)

    private val _state = MutableStateFlow(AccountState())
    val state: StateFlow<AccountState> = _state.asStateFlow()

    private val profileService = ApiProvider.create<UserProfileService>()
    private val authService = ApiProvider.create<AuthService>()

    /**
     * Load user profile from the API.
     */
    fun loadProfile() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            handleApiResponse(
                call = { profileService.getProfile() },
                onSuccess = { profile ->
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
                },
                getString = getString,
                onError = { error ->
                    _state.update { it.copy(isLoading = false, error = error) }
                }
            )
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
     * Logout the user: call API, clear tokens, navigate to login.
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
                    // Even on error, clear local tokens
                    clearAndNavigate(context, onLoggedOut)
                }
            )
        }
    }

    private suspend fun clearAndNavigate(context: Context, onLoggedOut: () -> Unit) {
        val credentialManager = CredentialManager(context)
        credentialManager.clearTokens()
        onLoggedOut()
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
