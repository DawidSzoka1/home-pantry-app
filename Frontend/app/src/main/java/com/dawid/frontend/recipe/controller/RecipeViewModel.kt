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

    private val api = ApiProvider.create<RecipeService>()

    init {
        initializeConfig()
    }

    override fun getDefaultSortConfig(): SortConfig = SortConfig(
        options = listOf(
            SortOption(key = "name", labelResId = R.string.sort_name_asc),
            SortOption(key = "-name", labelResId = R.string.sort_name_desc),
            SortOption(key = "-created_at", labelResId = R.string.created_at_desc),
            SortOption(key = "created_at", labelResId = R.string.created_at_asc),
            SortOption(key = "cook_time_minutes", label = "Czas przygotowania (rosnąco)"),
            SortOption(key = "-cook_time_minutes", label = "Czas przygotowania (malejąco)")
        ),
        selectedKey = "name"
    )

    override fun getDefaultFilterConfig(): FilterConfig = FilterConfig(
        items = listOf(
            FilterItem(
                key = "is_published",
                labelResId = R.string.filter_published_only,
                type = FilterType.TOGGLE,
                value = false
            ),
            FilterItem(
                key = "can_make",
                labelResId = R.string.filter_can_make,
                type = FilterType.TOGGLE,
                value = false
            )
        )
    )

    override suspend fun fetchData(
        page: Int,
        ordering: String?,
        filters: Map<String, Any?>,
        search: String?,
    ): Response<PaginatedResponse<Recipe>> {
        return api.getAllPaginated(
            page = page,
            ordering = ordering,
            filters = filters.filterValues { it != null && it != false },
            search = search
        )
    }
}
