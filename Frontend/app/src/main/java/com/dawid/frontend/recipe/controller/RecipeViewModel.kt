package com.dawid.frontend.recipe.controller

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.recipe.service.RecipeService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RecipeViewModel(application: Application) : AndroidViewModel(application) {
    private val _recipeState = MutableStateFlow(RecipeState())
    lateinit var getString: ((Int) -> String)
    private val _apiInstance = ApiProvider.create<RecipeService>()
    val recipeState: StateFlow<RecipeState> = _recipeState.asStateFlow()


    fun onSortChanged(selected: String) {
        _recipeState.value = _recipeState.value.copy(selectedSort = selected)
    }

    suspend fun getData() {
        handleApiResponse(
            call = {
                _apiInstance.getAll()
            },
            onSuccess = { data ->
                Log.d("RECIPE TEST", "$data")
                _recipeState.value = _recipeState.value.copy(
                    data = data,
                    isEmpty = data.isEmpty(),
                    needRefresh = false
                )
            },
            getString = getString,
            onError = { message ->
                Log.d("RECIPE TEST", message)
            }
        )
    }

    suspend fun getRecipe(id: String) {
        handleApiResponse(
            call = { _apiInstance.getItemById(pk = id) },
            onSuccess = { data ->
                _recipeState.value = _recipeState.value.copy(
                    recipeDetails = data
                )
            },
            getString = getString,
            onError = {}
        )
    }
}