package com.dawid.frontend.global.cache

import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.macro.UserMacroGoals
import com.dawid.frontend.macro.service.MacroService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Singleton in-memory cache for the user's macro goals.
 * Shared between DailyMacroViewModel and MacroHistoryViewModel.
 */
object MacroGoalsCache : Clearable {

    private val _goals = MutableStateFlow<UserMacroGoals?>(null)
    val goals: StateFlow<UserMacroGoals?> = _goals.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val mutex = Mutex()
    private var isLoaded = false

    init {
        CacheManager.register(this)
    }

    /**
     * Load goals if not already cached.
     */
    suspend fun loadIfNeeded(getString: suspend (Int) -> String) {
        if (isLoaded) return
        forceRefresh(getString)
    }

    /**
     * Force reload from API.
     */
    suspend fun forceRefresh(getString: suspend (Int) -> String) {
        mutex.withLock {
            if (isLoaded) return
            _isLoading.value = true
            val service = ApiProvider.create<MacroService>()
            handleApiResponse(
                call = { service.getGoals() },
                onSuccess = { paginatedGoals ->
                    _goals.value = paginatedGoals.results.firstOrNull()
                    isLoaded = true
                    _isLoading.value = false
                },
                getString = getString,
                onError = {
                    _isLoading.value = false
                }
            )
        }
    }

    /**
     * Update cached goals directly after a successful create/patch.
     */
    fun updateCachedGoals(goals: UserMacroGoals) {
        _goals.value = goals
        isLoaded = true
    }

    override fun clear() {
        _goals.value = null
        _isLoading.value = false
        isLoaded = false
    }
}
