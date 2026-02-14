package com.dawid.frontend.recipe.add.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.global.permission.PermissionDataStore
import com.dawid.frontend.global.views.addViews.AddBottomBar
import com.dawid.frontend.global.views.addViews.AddImage
import com.dawid.frontend.global.views.addViews.CustomTextField
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.recipe.add.controller.RecipeAddViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.global.views.snackbar.SnackbarManager
import com.dawid.frontend.R
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dawid.frontend.inventoryItem.controller.InventoryItemViewModel

@Composable
fun RecipeAddScreen(
    recipeAddViewModel: RecipeAddViewModel,
    navController: NavController,
    permissionDataStore: PermissionDataStore,
    inventoryItemViewModel: InventoryItemViewModel = viewModel(),
) {
    // Stan UI z ViewModelu
    val recipeAddUiState by recipeAddViewModel.recipeAddState.collectAsState()
    val inventoryItemState by inventoryItemViewModel.uiState.collectAsState()
    val multiSelectionState by recipeAddViewModel.multiSelectionState.collectAsState()

    // Lokalny stan do kontroli wyświetlania dialogu dodawania składnika
    var showIngredientDialog by remember { mutableStateOf(false) }
    val recipeAddTitle = stringResource(R.string.recipe_add_title)

    val context = LocalContext.current

    // Handle save success - navigate back
    LaunchedEffect(recipeAddUiState.saveSuccess) {
        if (recipeAddUiState.saveSuccess) {
            SnackbarManager.showMessage(context.getString(R.string.recipe_added_success))
            recipeAddViewModel.resetForm()
            navController.popBackStack()
        }
    }

    // Load inventory items when dialog is shown
    LaunchedEffect(showIngredientDialog) {
        if (showIngredientDialog) {
            inventoryItemViewModel.loadItems(forceRefresh = true)
        }
    }

    // Show error snackbar
    recipeAddUiState.saveError?.let { error ->
        LaunchedEffect(error) {
            // Error will be shown in UI
        }
    }

    BaseScreen(
        navController = navController,
        primaryScreenName = recipeAddTitle,
        topTitle = recipeAddTitle,
        content = { modifier ->
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // 1. ZDJĘCIE (Bez zmian)
                item {
                    AddImage(
                        recipeAddUiState.imageUri,
                        permissionDataStore
                    ) { uri ->
                        recipeAddViewModel.updateImage(uri)
                    }
                }

                // 2. NAZWA
                item {
                    CustomTextField(
                        title = stringResource(R.string.recipe_name),
                        value = recipeAddUiState.name,
                        onValueChange = { recipeAddViewModel.updateName(it) },
                        placeholder = stringResource(R.string.recipe_name_placeholder),
                        modifier = Modifier.height(56.dp)
                    )
                }

                // 3. CZAS I PORCJE (Nowe pola: cook_time_minutes i usage)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Czas
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                stringResource(R.string.time_minutes),
                                color = CustomFrontendTheme.colors.defaultText,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            OutlinedTextField(
                                value = recipeAddUiState.cookTime, // Zakładam, że w State jest to String
                                onValueChange = { recipeAddViewModel.updateCookTime(it) },
                                placeholder = { Text(stringResource(R.string.time_placeholder), color = CustomFrontendTheme.colors.textSecondary) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CustomFrontendTheme.colors.accent,
                                    unfocusedBorderColor = CustomFrontendTheme.colors.itemCard,
                                    focusedTextColor = CustomFrontendTheme.colors.defaultText,
                                    unfocusedTextColor = CustomFrontendTheme.colors.defaultText,
                                    cursorColor = CustomFrontendTheme.colors.accent
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Porcje (Servings)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                stringResource(R.string.servings),
                                color = CustomFrontendTheme.colors.defaultText,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            OutlinedTextField(
                                value = recipeAddUiState.servings,
                                onValueChange = { recipeAddViewModel.updateServings(it) },
                                placeholder = { Text(stringResource(R.string.servings_placeholder), color = CustomFrontendTheme.colors.textSecondary) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CustomFrontendTheme.colors.accent,
                                    unfocusedBorderColor = CustomFrontendTheme.colors.itemCard,
                                    focusedTextColor = CustomFrontendTheme.colors.defaultText,
                                    unfocusedTextColor = CustomFrontendTheme.colors.defaultText,
                                    cursorColor = CustomFrontendTheme.colors.accent
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // 4. OPIS
                item {
                    CustomTextField(
                        title = stringResource(R.string.instructions),
                        value = recipeAddUiState.description,
                        onValueChange = { recipeAddViewModel.updateDescription(it) },
                        placeholder = stringResource(R.string.instructions_placeholder),
                        modifier = Modifier.heightIn(min = 140.dp),
                        singleLine = false
                    )
                }

                // 5. OPUBLIKUJ (Nowe pole: is_published)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CustomFrontendTheme.colors.itemCard, RoundedCornerShape(8.dp))
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.publish_recipe),
                            color = CustomFrontendTheme.colors.defaultText,
                            fontWeight = FontWeight.Medium
                        )
                        Switch(
                            checked = recipeAddUiState.isPublished,
                            onCheckedChange = { recipeAddViewModel.updateIsPublished(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CustomFrontendTheme.colors.accent,
                                checkedTrackColor = CustomFrontendTheme.colors.accent.copy(alpha = 0.5f)
                            )
                        )
                    }
                }

                // 6. SKŁADNIKI
                item {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                stringResource(R.string.ingredients),
                                color = CustomFrontendTheme.colors.defaultText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Button(
                                onClick = {
                                    showIngredientDialog = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CustomFrontendTheme.colors.itemCard),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Add,
                                    contentDescription = null,
                                    tint = CustomFrontendTheme.colors.defaultText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    stringResource(R.string.add_ingredient),
                                    color = CustomFrontendTheme.colors.defaultText,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // Lista składników
                        if (recipeAddUiState.ingredients.isEmpty()) {
                            Text(
                                stringResource(R.string.no_ingredients),
                                color = CustomFrontendTheme.colors.textSecondary,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                recipeAddUiState.ingredients.forEachIndexed { index, ingredient ->
                                    IngredientItem(
                                        name = ingredient.name,
                                        amount = ingredient.amount,
                                        unit = ingredient.unit,
                                        onAmountChange = { new ->
                                            recipeAddViewModel.changeAmount(index, new)
                                        },
                                        onDelete = { recipeAddViewModel.deleteIngredient(index) },
                                        itemBg = CustomFrontendTheme.colors.itemCard,
                                        textWhite = CustomFrontendTheme.colors.defaultText,
                                        textMuted = CustomFrontendTheme.colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // DIALOG WYBORU SKŁADNIKÓW Z MULTI-SELECT
            if (showIngredientDialog) {
                IngredientSelectionDialog(
                    state = inventoryItemState,
                    selectedItems = multiSelectionState.selectedItems,
                    itemAmounts = multiSelectionState.itemAmounts,
                    onItemToggle = { item ->
                        recipeAddViewModel.toggleItemSelection(item)
                    },
                    onAmountChange = { itemId, amount ->
                        recipeAddViewModel.updateItemAmount(itemId, amount)
                    },
                    onUnitChange = { itemId, unit ->
                        recipeAddViewModel.updateItemUnit(itemId, unit)
                    },
                    getAvailableUnits = { item ->
                        recipeAddViewModel.getAvailableUnitsForProduct(item)
                    },
                    onConfirm = {
                        recipeAddViewModel.addSelectedItemsAsIngredients()
                        showIngredientDialog = false
                    },
                    onDismiss = {
                        recipeAddViewModel.clearMultiSelection()
                        showIngredientDialog = false
                    },
                    onLoadMore = inventoryItemViewModel::loadMoreItems,
                    onClearError = inventoryItemViewModel::clearError,
                    onRetry = { inventoryItemViewModel.loadItems(forceRefresh = true) },
                    onSortChanged = inventoryItemViewModel::onSortChanged,
                    onFilterChanged = inventoryItemViewModel::onFilterChanged,
                    onClearFilters = inventoryItemViewModel::clearFilters,
                    onSearch = inventoryItemViewModel::onSearchChanged
                )
            }
            // Error message
            recipeAddUiState.saveError?.let { error ->
                Snackbar(
                    modifier = Modifier.padding(16.dp),
                    action = {
                        TextButton(onClick = { recipeAddViewModel.clearSaveError() }) {
                            Text(stringResource(R.string.close), color = CustomFrontendTheme.colors.accent)
                        }
                    }
                ) {
                    Text(error)
                }
            }
        },
        topBar = { SimpleTopBar(navController = navController, title = recipeAddTitle) },
        bottomBar = {
            AddBottomBar(
                title = if (recipeAddUiState.isSaving) {
                    stringResource(R.string.saving)
                } else {
                    stringResource(R.string.save_recipe)
                },
                onClick = {
                    if (!recipeAddUiState.isSaving) {
                        recipeAddViewModel.save()
                    }
                }
            )
        }
    )
}
