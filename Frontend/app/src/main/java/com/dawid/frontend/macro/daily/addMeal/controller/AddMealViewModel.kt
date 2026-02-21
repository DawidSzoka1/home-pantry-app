package com.dawid.frontend.macro.daily.addMeal.controller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.inventoryItem.controller.InventoryItem
import com.dawid.frontend.inventoryItem.controller.ProductDto
import com.dawid.frontend.inventoryItem.service.InventoryItemService
import com.dawid.frontend.macro.DailyLogRequest
import com.dawid.frontend.macro.LogRecipeRequest
import com.dawid.frontend.macro.MealType
import com.dawid.frontend.macro.service.MacroService
import com.dawid.frontend.recipe.Recipe
import com.dawid.frontend.recipe.service.RecipeService
import com.dawid.frontend.scanner.service.ProductService
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AddMealViewModel : ViewModel() {

    lateinit var getString: ((Int) -> String)

    private val _state = MutableStateFlow(AddMealState())
    val state: StateFlow<AddMealState> = _state.asStateFlow()

    private val macroService = ApiProvider.create<MacroService>()
    private val productService = ApiProvider.create<ProductService>()
    private val recipeService = ApiProvider.create<RecipeService>()
    private val inventoryItemService = ApiProvider.create<InventoryItemService>()


    // --- Tab ---

    fun selectTab(tab: AddMealTab) {
        _state.update { it.copy(activeTab = tab) }
    }

    // --- Initial Data Loading ---

    fun loadInitialData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingInitialData = true) }
            val inventoryDeferred = async { loadInventoryItems() }
            val recipesDeferred = async { loadAllRecipes() }
            inventoryDeferred.await()
            recipesDeferred.await()
            _state.update { it.copy(isLoadingInitialData = false) }
        }
    }

    private suspend fun loadInventoryItems() {
        handleApiResponse(
            call = { inventoryItemService.getAllForMealLog() },
            onSuccess = { response ->
                val items = response.results.filter { it.product != null }

                // Group by product (same logic as InventoryItemViewModel)
                val grouped = items
                    .groupBy { it.product!!.id }
                    .map { (_, inventoryItems) ->
                        val first = inventoryItems.first()
                        val totalQty = inventoryItems.sumOf { it.quantity }
                        val earliestExpiry = inventoryItems.mapNotNull { it.expirationDate }.minOrNull()
                        val instanceCount = inventoryItems.size
                        first.copy(
                            quantity = totalQty,
                            expirationDate = earliestExpiry,
                            instanceCount = instanceCount
                        )
                    }

                // Build map: productId -> list of all inventory instances (for deduction selection)
                val instanceMap = items
                    .groupBy { it.product!!.id }

                _state.update {
                    it.copy(
                        allInventoryItems = items,
                        groupedInventoryItems = grouped,
                        filteredInventoryItems = grouped,
                        inventoryProductMap = instanceMap
                    )
                }
            },
            getString = getString,
            onError = { error ->
                _state.update { it.copy(error = error) }
            }
        )
    }

    private suspend fun loadAllRecipes() {
        handleApiResponse(
            call = { recipeService.getAllPaginated(pageSize = 200, filters = emptyMap()) },
            onSuccess = { response ->
                _state.update {
                    it.copy(
                        allRecipes = response.results,
                        filteredRecipes = response.results
                    )
                }
            },
            getString = getString,
            onError = { error ->
                _state.update { it.copy(error = error) }
            }
        )
    }

    // --- Product Search (local filter on grouped inventory items) ---

    private var productSearchJob: Job? = null

    fun onProductSearchChanged(query: String) {
        _state.update { it.copy(productSearchQuery = query) }

        if (query.isBlank()) {
            _state.update { it.copy(filteredInventoryItems = it.groupedInventoryItems) }
            productSearchJob?.cancel()
            return
        }

        val queryLower = query.lowercase()
        val localFiltered = _state.value.groupedInventoryItems.filter { item ->
            val product = item.product ?: return@filter false
            product.displayName.lowercase().contains(queryLower) ||
                    (product.brand?.lowercase()?.contains(queryLower) == true)
        }
        _state.update { it.copy(filteredInventoryItems = localFiltered) }
    }

    // --- Recipe Search (local filter only) ---

    fun onRecipeSearchChanged(query: String) {
        _state.update { it.copy(recipeSearchQuery = query) }

        if (query.isBlank()) {
            _state.update { it.copy(filteredRecipes = it.allRecipes) }
            return
        }

        val queryLower = query.lowercase()
        val filtered = _state.value.allRecipes.filter { recipe ->
            recipe.name.lowercase().contains(queryLower)
        }
        _state.update { it.copy(filteredRecipes = filtered) }
    }

    // --- Selection ---

    fun selectProduct(product: ProductDto) {
        val nut = product.nutriments
        val preloadedInstances = _state.value.inventoryProductMap[product.id]

        // Build available units: always include "g" + conversions from product + portion
        val units = buildMap {
            put("g", 1.0)
            product.conversions?.forEach { (name, gramsPerUnit) ->
                val abbr = unitNameToAbbreviation(name)
                put(abbr, gramsPerUnit)
            }
            val serving = product.servingSize
            if (serving != null && serving > 0) {
                put("porcja (${serving.toInt()}g)", serving)
            }
        }

        // Default to 1 portion if serving size available, otherwise 100g
        val hasServing = product.servingSize != null && product.servingSize > 0
        val defaultAmount = if (hasServing) "1" else "100"
        val defaultUnit = if (hasServing) units.keys.first { it.startsWith("porcja") } else "g"
        val defaultGrams = if (hasServing) product.servingSize!! else 100.0
        val factor = defaultGrams / 100.0

        if (preloadedInstances != null) {
            val shortestExpiry = preloadedInstances
                .filter { !it.expirationDate.isNullOrBlank() }
                .minByOrNull { it.expirationDate!! }
                ?: preloadedInstances.firstOrNull()
            _state.update {
                it.copy(
                    selection = MealSelection.ProductSelection(product),
                    showConfirmation = true,
                    amount = defaultAmount,
                    selectedUnit = defaultUnit,
                    availableUnits = units,
                    isLoadingInstances = false,
                    inventoryInstances = preloadedInstances,
                    selectedInventoryItemId = shortestExpiry?.id,
                    previewCalories = (nut?.calories ?: 0.0) * factor,
                    previewProtein = (nut?.protein ?: 0.0) * factor,
                    previewFat = (nut?.fat ?: 0.0) * factor,
                    previewCarbs = (nut?.carbohydrates ?: 0.0) * factor
                )
            }
        } else {
            _state.update {
                it.copy(
                    selection = MealSelection.ProductSelection(product),
                    showConfirmation = true,
                    amount = defaultAmount,
                    selectedUnit = defaultUnit,
                    availableUnits = units,
                    isLoadingInstances = true,
                    inventoryInstances = emptyList(),
                    selectedInventoryItemId = null,
                    previewCalories = (nut?.calories ?: 0.0) * factor,
                    previewProtein = (nut?.protein ?: 0.0) * factor,
                    previewFat = (nut?.fat ?: 0.0) * factor,
                    previewCarbs = (nut?.carbohydrates ?: 0.0) * factor
                )
            }
            loadInventoryInstances(product.id)
        }
    }

    private fun unitNameToAbbreviation(name: String): String = when (name.lowercase()) {
        "kilogram" -> "kg"
        "sztuka" -> "szt"
        "mililitr" -> "ml"
        "litr" -> "l"
        "opakowanie" -> "op"
        "łyżka" -> "łyżka"
        "łyżeczka" -> "łyżeczka"
        "szklanka" -> "szkl"
        "plaster" -> "plaster"
        else -> name.lowercase()
    }

    fun selectRecipe(recipe: Recipe) {
        val servings = (recipe.servings ?: 1).coerceAtLeast(1)
        _state.update {
            it.copy(
                selection = MealSelection.RecipeSelection(recipe),
                showConfirmation = true,
                amount = "1",
                inventoryInstances = emptyList(),
                selectedInventoryItemId = null,
                isLoadingInstances = false,
                previewCalories = (recipe.totalCalories ?: 0.0) / servings,
                previewProtein = (recipe.totalProtein ?: 0.0) / servings,
                previewFat = (recipe.totalFat ?: 0.0) / servings,
                previewCarbs = (recipe.totalCarbs ?: 0.0) / servings
            )
        }
    }

    private fun loadInventoryInstances(productId: Int) {
        viewModelScope.launch {
            handleApiResponse(
                call = { productService.getUserProduct(productId) },
                onSuccess = { response ->
                    val instances = response.instances
                    val shortestExpiry = instances
                        .filter { !it.expirationDate.isNullOrBlank() }
                        .minByOrNull { it.expirationDate!! }
                        ?: instances.firstOrNull()
                    _state.update {
                        it.copy(
                            inventoryInstances = instances,
                            selectedInventoryItemId = shortestExpiry?.id,
                            isLoadingInstances = false
                        )
                    }
                },
                getString = getString,
                onError = {
                    _state.update {
                        it.copy(isLoadingInstances = false, inventoryInstances = emptyList())
                    }
                }
            )
        }
    }

    // --- Barcode ---

    fun onBarcodeDetected(barcode: String) {
        if (_state.value.scanLocked || _state.value.isScanningLookup) return
        viewModelScope.launch {
            _state.update { it.copy(scanLocked = true, isScanningLookup = true, scannerError = null, scannedProduct = null) }
            handleApiResponse(
                call = { productService.findByBarcode(barcode) },
                onSuccess = { response ->
                    val product = response.product
                    if (product != null) {
                        _state.update { it.copy(scannedProduct = product, isScanningLookup = false) }
                        selectProduct(product)
                    } else {
                        _state.update {
                            it.copy(
                                isScanningLookup = false,
                                scannerError = barcode
                            )
                        }
                    }
                },
                getString = getString,
                onError = { error ->
                    _state.update { it.copy(isScanningLookup = false, scannerError = error) }
                }
            )
        }
    }

    fun resetScan() {
        _state.update { it.copy(scannedProduct = null, scannerError = null, isScanningLookup = false, scanLocked = false) }
    }

    // --- Confirmation ---

    fun updateAmount(amount: String) {
        _state.update { it.copy(amount = amount) }
        recalculatePreview()
    }

    fun updateMealType(mealType: MealType) {
        _state.update { it.copy(selectedMealType = mealType) }
    }

    fun selectUnit(unit: String) {
        _state.update { it.copy(selectedUnit = unit) }
        recalculatePreview()
    }

    fun toggleDeductFromInventory() {
        _state.update { it.copy(deductFromInventory = !it.deductFromInventory) }
    }

    fun selectInventoryItem(itemId: Int?) {
        _state.update { it.copy(selectedInventoryItemId = itemId) }
    }

    fun dismissConfirmation() {
        _state.update {
            it.copy(
                showConfirmation = false,
                selection = null,
                amount = "",
                selectedUnit = "g",
                availableUnits = emptyMap(),
                deductFromInventory = true,
                inventoryInstances = emptyList(),
                selectedInventoryItemId = null,
                previewCalories = 0.0,
                previewProtein = 0.0,
                previewFat = 0.0,
                previewCarbs = 0.0,
                scannedProduct = null,
                scannerError = null,
                isScanningLookup = false,
                scanLocked = false
            )
        }
    }

    private fun recalculatePreview() {
        val s = _state.value
        val amountVal = s.amount.toDoubleOrNull() ?: return

        when (val sel = s.selection) {
            is MealSelection.ProductSelection -> {
                val nut = sel.product.nutriments ?: return
                val gramsPerUnit = s.availableUnits[s.selectedUnit] ?: 1.0
                val amountInGrams = amountVal * gramsPerUnit
                val factor = amountInGrams / 100.0
                _state.update {
                    it.copy(
                        previewCalories = (nut.calories ?: 0.0) * factor,
                        previewProtein = (nut.protein ?: 0.0) * factor,
                        previewFat = (nut.fat ?: 0.0) * factor,
                        previewCarbs = (nut.carbohydrates ?: 0.0) * factor
                    )
                }
            }

            is MealSelection.RecipeSelection -> {
                val recipe = sel.recipe
                val servings = (recipe.servings ?: 1).coerceAtLeast(1)
                val factor = amountVal / servings
                _state.update {
                    it.copy(
                        previewCalories = (recipe.totalCalories ?: 0.0) * factor,
                        previewProtein = (recipe.totalProtein ?: 0.0) * factor,
                        previewFat = (recipe.totalFat ?: 0.0) * factor,
                        previewCarbs = (recipe.totalCarbs ?: 0.0) * factor
                    )
                }
            }

            null -> {}
        }
    }

    // --- Submit ---

    fun submitMeal() {
        val s = _state.value
        val amountVal = s.amount.toDoubleOrNull() ?: return

        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true, error = null) }

            when (val sel = s.selection) {
                is MealSelection.ProductSelection -> {
                    // Convert to grams using the selected unit
                    val gramsPerUnit = s.availableUnits[s.selectedUnit] ?: 1.0
                    val amountInGrams = amountVal * gramsPerUnit
                    handleApiResponse(
                        call = {
                            macroService.createDailyLog(
                                DailyLogRequest(
                                    product = sel.product.id,
                                    amountConsumed = amountInGrams,
                                    mealType = s.selectedMealType.value,
                                    inventoryItemId = s.selectedInventoryItemId
                                )
                            )
                        },
                        onSuccess = {
                            _state.update { it.copy(isSubmitting = false, submitSuccess = true) }
                        },
                        getString = getString,
                        onError = { error ->
                            _state.update { it.copy(isSubmitting = false, error = error) }
                        }
                    )
                }

                is MealSelection.RecipeSelection -> {
                    handleApiResponse(
                        call = {
                            macroService.logRecipe(
                                LogRecipeRequest(
                                    recipeId = sel.recipe.id!!,
                                    servingsConsumed = amountVal,
                                    mealType = s.selectedMealType.value,
                                    deductFromInventory = s.deductFromInventory
                                )
                            )
                        },
                        onSuccess = {
                            _state.update { it.copy(isSubmitting = false, submitSuccess = true) }
                        },
                        getString = getString,
                        onError = { error ->
                            _state.update { it.copy(isSubmitting = false, error = error) }
                        }
                    )
                }

                null -> {
                    _state.update { it.copy(isSubmitting = false) }
                }
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
