package com.dawid.frontend.global.cache

import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.profile.controller.UserProfile
import com.dawid.frontend.profile.service.UserProfileService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Singleton in-memory cache for the current user's profile.
 * Shared between AccountViewModel and MenuHeaderViewModel.
 */
object UserProfileCache : Clearable {

    private val _profile = MutableStateFlow<UserProfile?>(null)
    val profile: StateFlow<UserProfile?> = _profile.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val mutex = Mutex()
    private var isLoaded = false

    init {
        CacheManager.register(this)
    }

    /**
     * Load profile if not already loaded.
     * Safe to call from multiple VMs concurrently — only one fetch runs.
     */
    suspend fun loadIfNeeded(getString: suspend (Int) -> String) {
        if (isLoaded && _profile.value != null) return
        forceRefresh(getString)
    }

    /**
     * Force a refresh from the API.
     */
    suspend fun forceRefresh(getString: suspend (Int) -> String) {
        mutex.withLock {
            if (isLoaded && _profile.value != null) return
            _isLoading.value = true
            _error.value = null
            val service = ApiProvider.create<UserProfileService>()
            handleApiResponse(
                call = { service.getProfile() },
                onSuccess = { profile ->
                    _profile.value = profile
                    isLoaded = true
                    _isLoading.value = false
                },
                getString = getString,
                onError = { error ->
                    _error.value = error
                    _isLoading.value = false
                }
            )
        }
    }

    /**
     * Update the cached profile directly after a successful save.
     * Avoids an extra network call.
     */
    fun updateCachedProfile(profile: UserProfile) {
        _profile.value = profile
        isLoaded = true
    }

    override fun clear() {
        _profile.value = null
        _isLoading.value = false
        _error.value = null
        isLoaded = false
    }
}
