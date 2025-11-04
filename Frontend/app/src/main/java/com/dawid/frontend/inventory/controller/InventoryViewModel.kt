package com.dawid.frontend.inventory.controller

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.inventory.client.InventoryApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class InventoryViewModel(application: Application) : AndroidViewModel(application) {
    private val _inventoryState = MutableStateFlow(InventoryState())
    lateinit var getString: ((Int) -> String)
    private val apiInstance = InventoryApiClient.provideInventoryClient(application)
    val inventoryState: StateFlow<InventoryState> = _inventoryState.asStateFlow()


    fun loadInventories() {
        viewModelScope.launch {
            handleApiResponse(
                call = {
                    apiInstance.getInventories()
                },
                onSuccess = { data ->
                    _inventoryState.value = _inventoryState.value.copy(
                        data = data,
                        needRefresh = false,
                        isEmpty = data.isEmpty()
                    )
                },
                getString = getString,
                onError = { message ->
                }
            )
//            if (!response.isSuccessful) {
//                return@launch
//            }
//            val body = response.body() as List<Inventory>
//            _inventoryState.value = _inventoryState.value.copy(data = body)
//            _inventoryState.value = _inventoryState.value.copy(isEmpty = body.isEmpty())
        }
    }
}