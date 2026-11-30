package com.dawid.frontend.global.apiTools

import com.dawid.frontend.global.state.PaginationInfo

data class PaginatedResponse<T>(
    val results: List<T>,
    val count: Int,
    val next: String?,
    val previous: String?
) {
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

