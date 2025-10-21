package com.dawid.frontend.presentation.recipe

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.dawid.frontend.api.ApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RecipeViewModel(application: Application): AndroidViewModel(application) {
    private val _recipeState = MutableStateFlow(RecipeState())
    private val _apiInstance = ApiClient.provideRecipeClient(application)
    val recipeState: StateFlow<RecipeState> = _recipeState.asStateFlow()
}