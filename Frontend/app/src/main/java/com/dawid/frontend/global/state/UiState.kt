package com.dawid.frontend.global.state

import com.dawid.frontend.global.views.list.FilterConfig
import com.dawid.frontend.global.views.list.SortConfig

/**
 * Base interface for all UI states providing consistent error handling.
 * Implement this interface in your state classes to get unified error management.
 */
interface BaseUiState {
    /** Indicates if a network request is in progress */
    val isLoading: Boolean

    /** Error message from API (already localized) */
    val error: String?

    /** Indicates if the last operation was successful */
    val isSuccess: Boolean
}

/**
 * Interface for list-based UI states with pagination support.
 * Extends BaseUiState with pagination fields.
 *
 * @param T The type of items in the list
 */
interface PaginatedUiState<T> : BaseUiState {
    /** The list of items */
    val items: List<T>

    /** Current page number (1-based) */
    val currentPage: Int

    /** Total number of pages available */
    val totalPages: Int

    /** Total number of items across all pages */
    val totalItems: Int

    /** Number of items per page */
    val pageSize: Int

    /** Indicates if there are more pages to load */
    val hasNextPage: Boolean
        get() = currentPage < totalPages

    /** Indicates if the list is empty */
    val isEmpty: Boolean get() = items.isEmpty() && !isLoading

    /** Indicates if currently loading more items (not initial load) */
    val isLoadingMore: Boolean

    /** Indicates if data needs to be refreshed */
    val needsRefresh: Boolean

    /** Sort configuration */
    val sortConfig: SortConfig

    /** Filter configuration */
    val filterConfig: FilterConfig

    /** Current ordering value for API */
    val ordering: String?
        get() = sortConfig.selectedKey.takeIf { it.isNotBlank() }

    /** Current filters as query map for API */
    val filtersMap: Map<String, Any?>
        get() = filterConfig.toQueryMap()

    fun copyWithItems(items: List<T>, pagination: PaginationInfo): PaginatedUiState<T>
    fun copyWithAppend(items: List<T>, pagination: PaginationInfo): PaginatedUiState<T>
    fun copyWithError(error: String?): PaginatedUiState<T>
    fun copyWithLoading(isLoading: Boolean): PaginatedUiState<T>
    fun copyWithLoadingMore(isLoadingMore: Boolean): PaginatedUiState<T>
}

/**
 * Data class representing pagination info from API response.
 * Use this to parse pagination metadata from backend.
 */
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

/**
 * Sealed class representing the result of a UI operation.
 * Use this for one-time events like showing snackbars or navigation.
 */
sealed class UiEvent {
    data class ShowError(val message: String) : UiEvent()
    data class ShowSuccess(val message: String) : UiEvent()
    object NavigateBack : UiEvent()
    data class Navigate(val route: String) : UiEvent()
}

/**
 * Extension function to create a copy of PaginatedUiState with error cleared.
 */
fun <T, S : PaginatedUiState<T>> S.clearError(): S {
    @Suppress("UNCHECKED_CAST")
    return when (this) {
        is ListState<*> -> (this as ListState<T>).copy(error = null) as S
        else -> this
    }
}

/**
 * Default implementation of PaginatedUiState for common use cases.
 * Can be used directly or as a reference for custom implementations.
 */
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

    /**
     * Returns a copy with new page of items appended.
     */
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

    /**
     * Returns a copy with items replaced (for refresh).
     */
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
