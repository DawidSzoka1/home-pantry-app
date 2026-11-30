package com.dawid.frontend.notifications.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.notifications.model.NotificationDto
import com.dawid.frontend.notifications.service.NotificationService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NotificationsState(
    val notifications: List<NotificationDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
) {
    val unreadCount: Int get() = notifications.count { !it.isRead }
}

class NotificationsViewModel : ViewModel() {

    lateinit var getString: ((Int) -> String)

    private val _state = MutableStateFlow(NotificationsState())
    val state: StateFlow<NotificationsState> = _state.asStateFlow()

    private val service = ApiProvider.create<NotificationService>()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            handleApiResponse(
                call = { service.getNotifications() },
                onSuccess = { response ->
                    _state.update { it.copy(notifications = response.results, isLoading = false) }
                },
                getString = getString,
                onError = { error ->
                    _state.update { it.copy(isLoading = false, error = error) }
                }
            )
        }
    }

    fun markRead(id: Int) {
        viewModelScope.launch {
            handleApiResponse(
                call = { service.markRead(id) },
                onSuccess = { updated ->
                    _state.update { s ->
                        s.copy(notifications = s.notifications.map { if (it.id == id) updated else it })
                    }
                },
                getString = getString,
                onError = {}
            )
        }
    }

    fun markAllRead() {
        viewModelScope.launch {
            handleApiResponse(
                call = { service.markAllRead() },
                onSuccess = { _ -> load() },
                getString = getString,
                onError = {}
            )
        }
    }
}
