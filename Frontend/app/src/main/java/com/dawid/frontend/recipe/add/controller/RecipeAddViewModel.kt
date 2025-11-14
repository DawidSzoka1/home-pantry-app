package com.dawid.frontend.recipe.add.controller

import android.net.Uri
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class RecipeAddViewModel : ViewModel() {
    private val _recipeAddState = MutableStateFlow(RecipeAddState())
    val recipeAddState: StateFlow<RecipeAddState> = _recipeAddState.asStateFlow()

    fun updateName(newName: String) {
        _recipeAddState.update { it.copy(name = newName) }
    }

    fun updateDescription(newDesc: String) {
        _recipeAddState.update { it.copy(description = newDesc) }
    }

    fun addIngredient(name: String, amount: String) {
        _recipeAddState.update { state ->
            state.copy(ingredients = state.ingredients + Ingredient(name = name, amount = amount))
        }
    }

    fun updateImage(uri: Uri?) {
        _recipeAddState.update { state ->
            state.copy(imageUri = uri)
        }
    }

    fun changeAmount(index: Int, new: String) {
        _recipeAddState.update { state ->
            val updated = state.ingredients.toMutableList()
            if (index in updated.indices) {
                updated[index] = updated[index].copy(amount = new)
            }
            state.copy(ingredients = updated)
        }
    }

    fun deleteIngredient(index: Int) {
        _recipeAddState.update { state ->
            val updated = state.ingredients.toMutableList()
            if (index in updated.indices) {
                updated.removeAt(index)
            }
            state.copy(ingredients = updated)
        }
    }

}