package com.dawid.frontend.inventory.controller

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.inventory.responseModel.Inventory
import com.dawid.frontend.inventory.service.InventoryService
import com.dawid.frontend.inventoryItem.controller.InventoryItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Stan ekranu
data class InventoryDetailsState(
    val inventory: Inventory? = null,
    val items: List<InventoryItem> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class InventoryDetailsViewModel(
    savedStateHandle: SavedStateHandle // To wstrzykuje argumenty nawigacji
) : ViewModel() {

    // Automatycznie wyciągamy ID z trasy: route + "/{inventoryId}"
    private val inventoryId: String = checkNotNull(savedStateHandle["inventoryId"])

    private val _state = MutableStateFlow(InventoryDetailsState())
    val state = _state.asStateFlow()

    private val api = ApiProvider.create<InventoryService>()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                // Pobieramy dane sekwencyjnie (najpierw magazyn, potem przedmioty)
                // Można to też zrobić równolegle przy użyciu async/await dla wydajności
                val inventoryData = api.getInventory(inventoryId.toInt())
//                val itemsData = api.getInventoryItems(inventoryId)

                _state.update {
                    it.copy(
                        isLoading = false,
                        inventory = inventoryData.body(),
                        items = emptyList()
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isLoading = false, error = "Błąd pobierania danych: ${e.message}")
                }
            }
        }
    }
}