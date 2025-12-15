package com.dawid.frontend.inventory.controller

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.IconMapper
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.inventory.responseModel.Inventory
import com.dawid.frontend.inventory.service.InventoryService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InventoryAddState(
    val name: String = "",
    val description: String = "",
    val iconName: String = "home",
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)


class InventoryAddViewModel : ViewModel() {
    lateinit var getString: ((Int) -> String)
    private val _state = MutableStateFlow(InventoryAddState())
    val state = _state.asStateFlow()
    private val _apiInstance = ApiProvider.create<InventoryService>()

    fun onNameChange(newName: String) {
        _state.update { it.copy(name = newName) }
    }

    fun onIconChange(icon: ImageVector) {
        val name = IconMapper.getNameByIcon(icon)
        _state.update { it.copy(iconName = name) }
    }

    fun onDescriptionChange(newDesc: String) {
        _state.update { it.copy(description = newDesc) }
    }

    fun saveInventory(onSuccessCallback: () -> Unit) {
        val currentState = _state.value

        // Prosta walidacja
        if (currentState.name.isBlank()) {
            _state.update { it.copy(error = "Nazwa jest wymagana") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            handleApiResponse(
                call = {
                    _apiInstance.createInventory(
                        Inventory(
                            name = currentState.name,
                            description = currentState.description,
                            iconName = currentState.iconName,
                        )
                    )
                },
                onSuccess = {
                    _state.update { it.copy(isLoading = false, isSuccess = true) }
                    onSuccessCallback()
                },
                getString = getString,
                onError = { error -> _state.update { it.copy(error = error) }}
            )
        }
    }

}