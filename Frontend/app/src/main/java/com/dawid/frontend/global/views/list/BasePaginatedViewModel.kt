package com.dawid.frontend.global.views.list

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.PaginatedResponse
import com.dawid.frontend.global.apiTools.RequestConstants
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.global.state.ListState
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

    fun getString(resId: Int): String {
        return getApplication<Application>().getString(resId)
    }
    protected abstract val pageSize: Int

    protected open fun getDefaultSortConfig(): SortConfig = SortConfig()

    protected open fun getDefaultFilterConfig(): FilterConfig = FilterConfig()

    protected fun initializeConfig() {
        _uiState.value = _uiState.value.copy(
            sortConfig = getDefaultSortConfig(),
            filterConfig = getDefaultFilterConfig()
        )
    }

    protected abstract suspend fun fetchData(
        page: Int,
        ordering: String?,
        filters: Map<String, Any?>,
        search: String?,
    ): Response<PaginatedResponse<T>>

    private fun calculateTotalPages(totalCount: Int): Int {
        return if (totalCount == 0) 1 else ceil(totalCount.toDouble() / pageSize).toInt()
    }

    fun markNeedsRefresh() {
        _uiState.value = _uiState.value.copy(needsRefresh = true)
    }

    fun loadItems(forceRefresh: Boolean = false) {
        val current = _uiState.value
        if (current.isLoading || (!forceRefresh && !current.needsRefresh)) return

        updateState(isLoading = true, error = null)

        viewModelScope.launch {
            handleApiResponse(
                call = {
                    fetchData(
                        page = 1,
                        ordering = current.ordering,
                        filters = current.filtersMap,
                        search = current.searchQuery,
                    )
                },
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
                getString = { getString(it) },
                onError = { updateState(isLoading = false, error = it) }
            )
        }
    }

    fun loadMoreItems() {
        val current = _uiState.value
        if (current.isLoadingMore || !current.hasNextPage || current.error != null) return

        updateState(isLoadingMore = true)

        viewModelScope.launch {
            val nextPage = current.currentPage + 1
            handleApiResponse(
                call = {
                    fetchData(
                        page = nextPage,
                        ordering = current.ordering,
                        filters = current.filtersMap,
                        search = current.searchQuery,
                    )
                },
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
                getString = { getString(it) },
                onError = { updateState(isLoadingMore = false, error = it) }
            )
        }
    }

    private fun handleSuccess(items: List<T>, pagination: PaginationInfo, isAppend: Boolean) {
        _uiState.value = if (isAppend) {
            _uiState.value.appendItems(items, pagination)
        } else {
            _uiState.value.replaceItems(items, pagination)
        }
    }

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

    fun onSearchChanged(query: String){
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            needsRefresh = true
        )
        loadItems(forceRefresh = true)
    }

    fun onSortChanged(sortKey: String) {
        _uiState.value = _uiState.value.copy(
            sortConfig = _uiState.value.sortConfig.withSelected(sortKey),
            needsRefresh = true
        )
        loadItems(forceRefresh = true)
    }

    fun onFilterChanged(filterKey: String, value: Any?) {
        _uiState.value = _uiState.value.copy(
            filterConfig = _uiState.value.filterConfig.withValue(filterKey, value),
            needsRefresh = true
        )
        loadItems(forceRefresh = true)
    }

    fun clearFilters() {
        _uiState.value = _uiState.value.copy(
            filterConfig = _uiState.value.filterConfig.clear(),
            needsRefresh = true
        )
        loadItems(forceRefresh = true)
    }

    fun clearSort() {
        _uiState.value = _uiState.value.copy(
            sortConfig = _uiState.value.sortConfig.withSelected(""),
            needsRefresh = true
        )
        loadItems(forceRefresh = true)
    }

    fun clearError() {
        updateState(error = null)
    }
}
