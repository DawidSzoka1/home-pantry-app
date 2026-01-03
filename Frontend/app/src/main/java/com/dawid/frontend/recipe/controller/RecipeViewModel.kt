package com.dawid.frontend.recipe.controller

import android.app.Application
import com.dawid.frontend.R
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.PaginatedResponse
import com.dawid.frontend.global.views.list.BasePaginatedViewModel
import com.dawid.frontend.global.views.list.FilterConfig
import com.dawid.frontend.global.views.list.FilterItem
import com.dawid.frontend.global.views.list.FilterType
import com.dawid.frontend.global.views.list.SortConfig
import com.dawid.frontend.global.views.list.SortOption
import com.dawid.frontend.recipe.Recipe
import com.dawid.frontend.recipe.service.RecipeService
import retrofit2.Response

/**
 * ViewModel for Recipe list with pagination support.
 */
class RecipeViewModel(application: Application) : BasePaginatedViewModel<Recipe>(application) {
    override val pageSize = 20

    init {
        _uiState.value = _uiState.value.copy(
            sortConfig = SortConfig(
                options = listOf(
                    SortOption("name", R.string.sort_name_asc),
                    SortOption("-name", R.string.sort_name_desc),
                    SortOption("-created_at", R.string.created_at_desc),
                    SortOption("created_at", R.string.created_at_asc),
                ),
                selectedKey = "name"
            ),
            filterConfig = FilterConfig(
                items = listOf(
                    FilterItem(
                        "is_available",
                        R.string.filter_available_only,
                        type = FilterType.TOGGLE
                    )
                )
            )
        )
    }
    private val api = ApiProvider.create<RecipeService>()

    override suspend fun fetchData(
        page: Int,
        ordering: String?,
        filters: Map<String, Any?>,
        search: String?,
    ): Response<PaginatedResponse<Recipe>> {
        return api.getAllPaginated(
            page=page,
            ordering=ordering,
            filters=filters,
            search = search,
        )
    }

}