package com.dawid.frontend.index.v2.controller

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class HomeViewModelv2(private val repo: WidgetRepository) : ViewModel() {
    var widgets by mutableStateOf<List<WidgetConfig>>(emptyList())
        private set

    init {
        viewModelScope.launch {
            widgets = repo.loadConfig().ifEmpty {
                listOf(
                    WidgetConfig(WidgetType.MACROS, "MAKRO", true, 0),
                    WidgetConfig(WidgetType.STORAGE, "STORAGE", true, 1),
                    WidgetConfig(WidgetType.ACTIONS, "ACTIONS", true, 2),
                    WidgetConfig(WidgetType.RECENT, "RECENT", true, 3),
                    WidgetConfig(WidgetType.RECIPES, "RECIPES", true, 4)
                )
            }
        }
    }

    fun updateOrder(from: Int, to: Int) {
        val list = widgets.toMutableList()
        val moved = list.removeAt(from)
        list.add(to, moved)
        widgets = list.mapIndexed { i, w -> w.copy(order = i) }
        save()
    }

    fun toggleVisibility(type: WidgetType) {
        widgets = widgets.map {
            if (it.type == type) it.copy(isVisible = !it.isVisible) else it
        }
        save()
    }

    private fun save() {
        viewModelScope.launch {
            repo.saveConfig(widgets)
        }
    }
}

class HomeViewModelFactory(
    private val repo: WidgetRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModelv2::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModelv2(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}