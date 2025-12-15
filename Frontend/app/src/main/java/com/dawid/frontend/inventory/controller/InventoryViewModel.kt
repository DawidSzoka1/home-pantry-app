package com.dawid.frontend.inventory.controller

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.inventory.service.InventoryService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class InventoryViewModel(application: Application) : AndroidViewModel(application) {
    private val _inventoryState = MutableStateFlow(InventoryState())
    lateinit var getString: ((Int) -> String)
    private val _apiInstance = ApiProvider.create<InventoryService>()
    val inventoryState: StateFlow<InventoryState> = _inventoryState.asStateFlow()

    fun refresh() {
        _inventoryState.value = _inventoryState.value.copy(needRefresh = true)
        loadInventories()
    }

    fun loadInventories() {
        viewModelScope.launch {
            handleApiResponse(
                call = {
                    _apiInstance.getInventories()
                },
                onSuccess = { data ->
                    _inventoryState.value = _inventoryState.value.copy(
                        data = data,
                        needRefresh = false,
                    )
                },
                getString = getString,
                onError = { message ->
                }
            )
        }
    }
}