package com.dawid.frontend.global.views.list


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.PaginatedResponse
import com.dawid.frontend.global.apiTools.RequestConstants
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.global.state.ListState
import com.dawid.frontend.global.state.PaginatedUiState
import com.dawid.frontend.global.state.PaginationInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Response
import kotlin.math.ceil

abstract class BasePaginatedViewModel<T>(
    application: Application,
) : AndroidViewModel(application) {

    protected val _uiState = MutableStateFlow(ListState<T>())
    val uiState = _uiState.asStateFlow()

    lateinit var getString: ((Int) -> String)
    protected abstract val pageSize: Int

    // Metoda, którą musi zaimplementować konkretny ViewModel (wywołanie API)
    protected abstract suspend fun fetchData(
        page: Int,
        sort: String?,
        filter: Boolean?
    ): Response<PaginatedResponse<T>>

    private fun calculateTotalPages(totalCount: Int): Int {
        return if (totalCount == 0) 1 else ceil(totalCount.toDouble() / pageSize).toInt()
    }

    /**
     * Oznacza stan jako wymagający odświeżenia.
     * Używane po dodaniu/edycji elementu.
     */
    fun markNeedsRefresh() {
        _uiState.value = _uiState.value.copy(needsRefresh = true)
    }

    /**
     * Inicjalne ładowanie danych.
     */
    fun loadItems(forceRefresh: Boolean = false) {
        val current = _uiState.value
        if (current.isLoading || (!forceRefresh && !current.needsRefresh)) return

        updateState(isLoading = true, error = null)

        viewModelScope.launch {
            handleApiResponse(
                call = { fetchData(1, current.sortBy, current.filterOnlyAvailable) },
                onSuccess = { response ->
                    val totalPages = calculateTotalPages(response.count)
                    val pagination = PaginationInfo.fromResponse(
                        1,
                        totalPages,
                        response.count,
                        RequestConstants.PAGE_SIZE
                    )
                    handleSuccess(response.results, pagination, isAppend = false)
                },
                getString = getString,
                onError = { updateState(isLoading = false, error = it) }
            )
        }
    }

    /**
     * Paginacja - ładuj więcej.
     */
    fun loadMoreItems() {
        val current = _uiState.value
        if (current.isLoadingMore || !current.hasNextPage || current.error != null) return

        updateState(isLoadingMore = true)

        viewModelScope.launch {
            val nextPage = current.currentPage + 1
            handleApiResponse(
                call = { fetchData(nextPage, current.sortBy, current.filterOnlyAvailable) },
                onSuccess = { response ->
                    val totalPages = calculateTotalPages(response.count)
                    val pagination = PaginationInfo.fromResponse(
                        nextPage,
                        totalPages,
                        response.count,
                        RequestConstants.PAGE_SIZE
                    )
                    handleSuccess(response.results, pagination, isAppend = true)
                },
                getString = getString,
                onError = { updateState(isLoadingMore = false, error = it) }
            )
        }
    }

    // Pomocnicze metody do aktualizacji stanu (muszą być zaimplementowane w konkretnych stanach)
    private fun handleSuccess(items: List<T>, pagination: PaginationInfo, isAppend: Boolean) {
        _uiState.value = if (isAppend) {
            _uiState.value.appendItems(items, pagination) // Używa Twojej metody z ListState
        } else {
            _uiState.value.replaceItems(items, pagination) // Używa Twojej metody z ListState
        }
    }

    /**
     * Uniwersalna aktualizacja stanów ładowania i błędów
     */
    private fun updateState(
        isLoading: Boolean? = null,
        isLoadingMore: Boolean? = null,
        error: String? = null
    ) {
        _uiState.value = _uiState.value.copy(
            isLoading = isLoading ?: _uiState.value.isLoading,
            isLoadingMore = isLoadingMore ?: _uiState.value.isLoadingMore,
            error = error
        )
    }

    fun onSortChanged(selected: String) {
        _uiState.value = _uiState.value.copy(sortBy = selected, needsRefresh = true)
        loadItems(forceRefresh = true)
    }

    fun onFilterChanged(onlyAvailable: Boolean) {
        _uiState.value =
            _uiState.value.copy(filterOnlyAvailable = onlyAvailable, needsRefresh = true)
        loadItems(forceRefresh = true)
    }

    fun clearError() {
        updateState(error = null)
    }
}