package com.dawid.frontend.global.apiTools

import com.dawid.frontend.global.state.PaginationInfo

/**
 * Generic wrapper for paginated API responses.
 * Use this data class to parse paginated responses from the backend.
 *
 * Expected backend response format:
 * {
 *   "results": [...],
 *   "count": 100,
 *   "next": "http://api/endpoint?page=2",
 *   "previous": null
 * }
 */
data class PaginatedResponse<T>(
    val results: List<T>,
    val count: Int,
    val next: String?,
    val previous: String?
) {
    /**
     * Convert to PaginationInfo for use with PaginatedUiState.
     *
     * @param currentPage The current page number
     * @param pageSize Number of items per page
     */
    fun toPaginationInfo(currentPage: Int, pageSize: Int = 20): PaginationInfo {
        val totalPages = if (count > 0) {
            (count + pageSize - 1) / pageSize
        } else {
            1
        }

        return PaginationInfo(
            currentPage = currentPage,
            totalPages = totalPages,
            totalItems = count,
            pageSize = pageSize,
            hasNext = next != null,
            hasPrevious = previous != null
        )
    }
}

