package com.dawid.frontend.global.views.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.profile.service.UserProfileService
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

    private val profileService = ApiProvider.create<UserProfileService>()

    fun loadIfNeeded() {
        if (_state.value.isLoaded) return
        viewModelScope.launch {
            handleApiResponse(
                call = { profileService.getProfile() },
                onSuccess = { profile ->
                    val name = "${profile.firstName} ${profile.lastName}".trim()
                    _state.update {
                        it.copy(
                            fullName = name.ifBlank { profile.username },
                            email = profile.email,
                            imageUrl = profile.imageUrl,
                            isLoaded = true
                        )
                    }
                },
                getString = getString,
                onError = {}
            )
        }
    }
}
