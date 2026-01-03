package com.dawid.frontend.recipe.controller

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.PaginatedResponse
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.global.state.PaginationInfo
import com.dawid.frontend.global.views.list.BasePaginatedViewModel
import com.dawid.frontend.recipe.Recipe
import com.dawid.frontend.recipe.service.RecipeService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Response

/**
 * ViewModel for Recipe list with pagination support.
 */
class RecipeViewModel(application: Application) : BasePaginatedViewModel<Recipe>(application) {
    override val pageSize = 20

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