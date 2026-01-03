package com.dawid.frontend.recipe.controller

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.global.state.PaginationInfo
import com.dawid.frontend.global.views.list.BasePaginatedViewModel
import com.dawid.frontend.recipe.Recipe
import com.dawid.frontend.recipe.service.RecipeService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for Recipe list with pagination support.
 */
class RecipeViewModel(application: Application) : BasePaginatedViewModel<Recipe>(application) {
    override val pageSize = 20
    private val api = ApiProvider.create<RecipeService>()


    /**
     * Implementacja pobierania danych wymagana przez BasePaginatedViewModel.
     * Automatycznie otrzymuje parametry page, sort i filter.
     */
    override suspend fun fetchData(page: Int, sort: String?, filter: Boolean?) =
        api.getAllPaginated(
            page = page,
            pageSize = pageSize,
            sort = sort?.ifEmpty { null },
            onlyAvailable = if (filter == true) true else null
        )


//    fun getRecipe(id: String) {
//        viewModelScope.launch {
//            handleApiResponse(
//                call = { api.getItemById(pk = id) },
//                onSuccess = { data ->
//                    _recipeDetails.value = data
//                },
//                getString = getString,
//                onError = { message ->
//                    // Możesz użyć metody updateState z bazy, aby pokazać błąd na ekranie
//                    // updateState(error = message)
//                }
//            )
//        }
//    }

}