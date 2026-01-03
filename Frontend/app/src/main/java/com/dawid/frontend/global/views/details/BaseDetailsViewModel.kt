package com.dawid.frontend.global.views.details

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.handleApiResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import retrofit2.Response
import kotlinx.coroutines.launch

/**
 * State for details screen.
 */
data class DetailsState<T>(
    val item: T? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

/**
 * Base ViewModel for details screens.
 * Provides common functionality for loading single item details.
 *
 * @param T The type of item being displayed
 */
abstract class BaseDetailsViewModel<T>(
    application: Application
) : AndroidViewModel(application) {

    protected val _uiState = MutableStateFlow(DetailsState<T>())
    val uiState = _uiState.asStateFlow()

    lateinit var getString: ((Int) -> String)

    /**
     * Fetch item details from API.
     * Must be implemented by concrete ViewModel.
     */
    protected abstract suspend fun fetchItem(id: String): Response<T>

    /**
     * Load item details by ID.
     */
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

    /**
     * Refresh item details.
     */
    fun refresh(id: String) {
        _uiState.value = _uiState.value.copy(item = null)
        loadItem(id)
    }

    /**
     * Clear error state.
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    /**
     * Reset state to initial.
     */
    fun reset() {
        _uiState.value = DetailsState()
    }
}
