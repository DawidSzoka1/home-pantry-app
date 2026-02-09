package com.dawid.frontend.index.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.recipe.service.RecipeService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class IndexViewModel : ViewModel() {

    lateinit var getString: ((Int) -> String)

    private val _state = MutableStateFlow(IndexState())
    val state: StateFlow<IndexState> = _state.asStateFlow()

    private val recipeService = ApiProvider.create<RecipeService>()
    private var isLoaded = false

    fun loadData() {
        if (isLoaded) return
        isLoaded = true
        loadRecommendations()
    }

    private fun loadRecommendations() {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingRecommendations = true, error = null) }
            handleApiResponse(
                call = { recipeService.getRecommendations(limit = 10) },
                onSuccess = { wrapper ->
                    _state.update {
                        it.copy(
                            isLoadingRecommendations = false,
                            recommendations = wrapper.data
                        )
                    }
                },
                getString = getString,
                onError = { error ->
                    _state.update { it.copy(isLoadingRecommendations = false, error = error) }
                },
                onNotFound = {
                    _state.update {
                        it.copy(isLoadingRecommendations = false, recommendations = emptyList())
                    }
                }
            )
        }
    }

    fun refreshRecommendations() {
        isLoaded = false
        loadRecommendations()
    }
}
