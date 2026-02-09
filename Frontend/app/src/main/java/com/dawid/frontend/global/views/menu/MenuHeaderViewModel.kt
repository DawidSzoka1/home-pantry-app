package com.dawid.frontend.global.views.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.cache.UserProfileCache
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MenuHeaderState(
    val fullName: String = "",
    val email: String = "",
    val imageUrl: String? = null,
    val isLoaded: Boolean = false
)

class MenuHeaderViewModel : ViewModel() {

    lateinit var getString: ((Int) -> String)

    private val _state = MutableStateFlow(MenuHeaderState())
    val state: StateFlow<MenuHeaderState> = _state.asStateFlow()

    init {
        // Reactively collect profile changes from cache.
        // When AccountViewModel saves profile, the menu header updates automatically.
        viewModelScope.launch {
            UserProfileCache.profile.collect { profile ->
                if (profile != null) {
                    val name = "${profile.firstName} ${profile.lastName}".trim()
                    _state.update {
                        it.copy(
                            fullName = name.ifBlank { profile.username },
                            email = profile.email,
                            imageUrl = profile.imageUrl,
                            isLoaded = true
                        )
                    }
                }
            }
        }
    }

    fun loadIfNeeded() {
        viewModelScope.launch {
            UserProfileCache.loadIfNeeded(getString)
        }
    }
}
