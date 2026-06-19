package com.dawid.frontend.global.views.details

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.handleApiResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import retrofit2.Response
import kotlinx.coroutines.launch

data class DetailsState<T>(
    val item: T? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

abstract class BaseDetailsViewModel<T>(
    application: Application
) : AndroidViewModel(application) {

    protected val _uiState = MutableStateFlow(DetailsState<T>())
    val uiState = _uiState.asStateFlow()

    lateinit var getString: ((Int) -> String)

    protected abstract suspend fun fetchItem(id: String): Response<T>

    fun loadItem(id: String) {
        if (_uiState.value.isLoading) return

        _uiState.value = _uiState.value.copy(isLoading = true, error = null)

        viewModelScope.launch {
            handleApiResponse(
                call = { fetchItem(id) },
                onSuccess = { item ->
                    _uiState.value = _uiState.value.copy(
                        item = item,
                        isLoading = false,
                        isSuccess = true,
                        error = null
                    )
                },
                getString = getString,
                onError = { message ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = message,
                        isSuccess = false
                    )
                }
            )
        }
    }

    fun refresh(id: String) {
        _uiState.value = _uiState.value.copy(item = null)
        loadItem(id)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun reset() {
        _uiState.value = DetailsState()
    }
}
