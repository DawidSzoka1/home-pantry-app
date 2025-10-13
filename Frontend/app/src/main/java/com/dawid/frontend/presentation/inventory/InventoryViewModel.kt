package com.dawid.frontend.presentation.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frLoginResponseontend.presentation.inventory.InventoryState
import com.dawid.frontend.api.ApiClient
import com.dawid.frontend.api.responseModel.Inventory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class InventoryViewModel: ViewModel() {
    private val _inventoryState = MutableStateFlow(InventoryState())
    val inventoryState: StateFlow<InventoryState> = _inventoryState.asStateFlow()

    fun loadData(){
        if(!_inventoryState.value.loaded){
            loadInventories()
            _inventoryState.value = _inventoryState.value.copy(loaded = true)
        }
    }

    fun resetData() {
        loadInventories()
    }

    private fun loadInventories() {
        viewModelScope.launch {
            val response = ApiClient.InventoryClient.instance.getInventories()
            if(!response.isSuccessful) {
                return@launch
            }
            _inventoryState.value = _inventoryState.value.copy(data=response.body() as List<Inventory>)
        }
    }
}