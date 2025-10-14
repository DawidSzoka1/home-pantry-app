package com.dawid.frontend.presentation.inventory

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frLoginResponseontend.presentation.inventory.InventoryState
import com.dawid.frontend.api.ApiClient
import com.dawid.frontend.api.responseModel.Inventory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class InventoryViewModel(application: Application): AndroidViewModel(application) {
    private val _inventoryState = MutableStateFlow(InventoryState())
    private val apiInstance = ApiClient.provideInventoryClient(application)
    val inventoryState: StateFlow<InventoryState> = _inventoryState.asStateFlow()

    fun loadData(){
        Log.d("load-inventory", "przed sprawdzeniem flagi")
        if(!_inventoryState.value.loaded){
            loadInventories()
            Log.d("load-inventory", "ZAŁADOWAŁO")
            Log.d("load-inventory", _inventoryState.value.data.toString())
            _inventoryState.value = _inventoryState.value.copy(loaded = true)
        }
    }

    fun setLoaded(value: Boolean){
        _inventoryState.value = _inventoryState.value.copy(loaded = value)
    }

    fun resetData() {
        loadInventories()
    }

    private fun loadInventories() {
        viewModelScope.launch {
            val response = apiInstance.getInventories()
            if(!response.isSuccessful) {
                return@launch
            }
            _inventoryState.value = _inventoryState.value.copy(data=response.body() as List<Inventory>)
        }
    }
}