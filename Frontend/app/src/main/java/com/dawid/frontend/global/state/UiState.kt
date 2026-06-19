package com.dawid.frontend.global.state

import com.dawid.frontend.global.views.list.FilterConfig
import com.dawid.frontend.global.views.list.SortConfig

interface BaseUiState {
    val isLoading: Boolean

    val error: String?

    val isSuccess: Boolean
}

interface PaginatedUiState<T> : BaseUiState {
    val items: List<T>

    val currentPage: Int

    val totalPages: Int

    val totalItems: Int

    val pageSize: Int

    val hasNextPage: Boolean
        get() = currentPage < totalPages

    val isEmpty: Boolean get() = items.isEmpty() && !isLoading

    val isLoadingMore: Boolean

    val needsRefresh: Boolean

    val sortConfig: SortConfig

    val filterConfig: FilterConfig

    val ordering: String?
        get() = sortConfig.selectedKey.takeIf { it.isNotBlank() }

    val filtersMap: Map<String, Any?>
        get() = filterConfig.toQueryMap()

    fun copyWithItems(items: List<T>, pagination: PaginationInfo): PaginatedUiState<T>
    fun copyWithAppend(items: List<T>, pagination: PaginationInfo): PaginatedUiState<T>
    fun copyWithError(error: String?): PaginatedUiState<T>
    fun copyWithLoading(isLoading: Boolean): PaginatedUiState<T>
    fun copyWithLoadingMore(isLoadingMore: Boolean): PaginatedUiState<T>
}

data class PaginationInfo(
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val totalItems: Int = 0,
    val pageSize: Int = 20,
    val hasNext: Boolean = false,
    val hasPrevious: Boolean = false
) {
    companion object {
        fun empty() = PaginationInfo()

        fun fromResponse(
            page: Int,
            totalPages: Int,
            totalItems: Int,
            pageSize: Int = 20
        ) = PaginationInfo(
            currentPage = page,
            totalPages = totalPages,
            totalItems = totalItems,
            pageSize = pageSize,
            hasNext = page < totalPages,
            hasPrevious = page > 1
        )
    }
}

sealed class UiEvent {
    data class ShowError(val message: String) : UiEvent()
    data class ShowSuccess(val message: String) : UiEvent()
    object NavigateBack : UiEvent()
    data class Navigate(val route: String) : UiEvent()
}

fun <T, S : PaginatedUiState<T>> S.clearError(): S {
    @Suppress("UNCHECKED_CAST")
    return when (this) {
        is ListState<*> -> (this as ListState<T>).copy(error = null) as S
        else -> this
    }
}

data class ListState<T>(
    override val items: List<T> = emptyList(),
    override val isLoading: Boolean = false,
    override val error: String? = null,
    override val isSuccess: Boolean = false,
    override val currentPage: Int = 1,
    override val totalPages: Int = 1,
    override val totalItems: Int = 0,
    override val pageSize: Int = 20,
    override val isLoadingMore: Boolean = false,
    override val needsRefresh: Boolean = true,
    override val sortConfig: SortConfig = SortConfig(),
    override val filterConfig: FilterConfig = FilterConfig(),
    val searchQuery: String = ""
) : PaginatedUiState<T> {

    companion object {
        fun <T> empty() = ListState<T>()

        fun <T> loading() = ListState<T>(isLoading = true)

        fun <T> error(message: String) = ListState<T>(error = message)

        fun <T> withConfig(
            sortConfig: SortConfig = SortConfig(),
            filterConfig: FilterConfig = FilterConfig()
        ) = ListState<T>(
            sortConfig = sortConfig,
            filterConfig = filterConfig
        )
    }

    fun appendItems(
        newItems: List<T>,
        pagination: PaginationInfo
    ): ListState<T> = copy(
        items = items + newItems,
        currentPage = pagination.currentPage,
        totalPages = pagination.totalPages,
        totalItems = pagination.totalItems,
        isLoadingMore = false,
        isLoading = false,
        needsRefresh = false,
        isSuccess = true
    )

    fun replaceItems(
        newItems: List<T>,
        pagination: PaginationInfo
    ): ListState<T> = copy(
        items = newItems,
        currentPage = pagination.currentPage,
        totalPages = pagination.totalPages,
        totalItems = pagination.totalItems,
        isLoadingMore = false,
        isLoading = false,
        needsRefresh = false,
        isSuccess = true
    )

    override fun copyWithItems(items: List<T>, pagination: PaginationInfo) = copy(
        items = items,
        currentPage = pagination.currentPage,
        totalPages = pagination.totalPages,
        totalItems = pagination.totalItems,
        isLoading = false,
        isLoadingMore = false,
        needsRefresh = false,
        isSuccess = true,
        error = null
    )

    override fun copyWithAppend(items: List<T>, pagination: PaginationInfo) = copy(
        items = this.items + items,
        currentPage = pagination.currentPage,
        totalPages = pagination.totalPages,
        totalItems = pagination.totalItems,
        isLoadingMore = false,
        isSuccess = true,
        error = null
    )

    override fun copyWithError(error: String?) = copy(error = error, isLoading = false, isLoadingMore = false)
    override fun copyWithLoading(isLoading: Boolean) = copy(isLoading = isLoading)
    override fun copyWithLoadingMore(isLoadingMore: Boolean) = copy(isLoadingMore = isLoadingMore)
}
