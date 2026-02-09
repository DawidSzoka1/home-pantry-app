package com.dawid.frontend.recipe.add.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dawid.frontend.R
import com.dawid.frontend.global.state.PaginatedUiState
import com.dawid.frontend.global.views.list.PaginatedListContent
import com.dawid.frontend.global.views.list.ProductImage
import com.dawid.frontend.inventoryItem.controller.InventoryItem
import com.dawid.frontend.recipe.add.controller.IngredientAmountData
import com.dawid.frontend.ui.theme.CustomFrontendTheme

/**
 * Fullscreen dialog for selecting ingredients from inventory.
 * Supports multi-select with checkboxes and amount/unit editing.
 */
@Composable
fun IngredientSelectionDialog(
    state: PaginatedUiState<InventoryItem>,
    selectedItems: Map<Int, InventoryItem>,
    itemAmounts: Map<Int, IngredientAmountData>,
    onItemToggle: (InventoryItem) -> Unit,
    onAmountChange: (Int, String) -> Unit,
    onUnitChange: (Int, String) -> Unit,
    getAvailableUnits: (InventoryItem) -> List<String>,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    onLoadMore: () -> Unit,
    onClearError: () -> Unit,
    onRetry: () -> Unit,
    onSortChanged: (String) -> Unit,
    onFilterChanged: (String, Any?) -> Unit,
    onClearFilters: () -> Unit,
    onSearch: (String) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 32.dp),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = CustomFrontendTheme.colors.background
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Header
                IngredientDialogHeader(
                    selectedCount = selectedItems.size,
                    onClose = onDismiss,
                    onConfirm = onConfirm
                )

                // Selected items section (expandable)
                AnimatedVisibility(
                    visible = selectedItems.isNotEmpty(),
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    SelectedItemsSection(
                        selectedItems = selectedItems,
                        itemAmounts = itemAmounts,
                        onAmountChange = onAmountChange,
                        onUnitChange = onUnitChange,
                        onRemove = { item -> onItemToggle(item) },
                        getAvailableUnits = getAvailableUnits
                    )
                }

                // Content - product list
                PaginatedListContent(
                    state = state,
                    emptyTitle = stringResource(R.string.inventory_items_empty),
                    emptyDescription = stringResource(R.string.inventory_empty_description),
                    emptyButtonText = stringResource(R.string.add_product),
                    emptyIcon = Icons.Default.Inventory2,
                    itemContent = { item ->
                        SelectableInventoryItemCard(
                            inventoryItem = item,
                            isSelected = selectedItems.containsKey(item.id),
                            onToggle = { onItemToggle(item) }
                        )
                    },
                    onLoadMore = onLoadMore,
                    onClearError = onClearError,
                    onRetry = onRetry,
                    onSortChanged = onSortChanged,
                    onFilterChanged = onFilterChanged,
                    onClearFilters = onClearFilters,
                    onSearch = onSearch,
                    onEmptyButtonClick = null,
                    itemKey = { it.id ?: 0 },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

/**
 * Header for the ingredient selection dialog.
 */
@Composable
private fun IngredientDialogHeader(
    selectedCount: Int,
    onClose: () -> Unit,
    onConfirm: () -> Unit
) {
    Surface(
        color = CustomFrontendTheme.colors.background,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Close button
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.close),
                    tint = CustomFrontendTheme.colors.defaultText
                )
            }

            // Title with selection count
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.select_ingredients),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                if (selectedCount > 0) {
                    Text(
                        text = stringResource(R.string.selected_count, selectedCount),
                        color = CustomFrontendTheme.colors.accent,
                        fontSize = 13.sp
                    )
                }
            }

            // Confirm button
            Button(
                onClick = onConfirm,
                enabled = selectedCount > 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CustomFrontendTheme.colors.accent,
                    contentColor = Color.Black,
                    disabledContainerColor = CustomFrontendTheme.colors.itemCard,
                    disabledContentColor = CustomFrontendTheme.colors.textSecondary
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = stringResource(R.string.add),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/**
 * Section showing selected items with amount/unit editing.
 */
@Composable
private fun SelectedItemsSection(
    selectedItems: Map<Int, InventoryItem>,
    itemAmounts: Map<Int, IngredientAmountData>,
    onAmountChange: (Int, String) -> Unit,
    onUnitChange: (Int, String) -> Unit,
    onRemove: (InventoryItem) -> Unit,
    getAvailableUnits: (InventoryItem) -> List<String>
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CustomFrontendTheme.colors.itemCard.copy(alpha = 0.5f))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = stringResource(R.string.selected_ingredients),
            color = CustomFrontendTheme.colors.defaultText,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.heightIn(max = 200.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = selectedItems.values.toList(),
                key = { it.id ?: 0 }
            ) { item ->
                val itemId = item.id ?: return@items
                val amountData = itemAmounts[itemId] ?: IngredientAmountData()
                val availableUnits = getAvailableUnits(item)

                SelectedIngredientRow(
                    item = item,
                    amount = amountData.amount,
                    unit = amountData.unit,
                    availableUnits = availableUnits,
                    onAmountChange = { onAmountChange(itemId, it) },
                    onUnitChange = { onUnitChange(itemId, it) },
                    onRemove = { onRemove(item) }
                )
            }
        }
    }
}

/**
 * Row for a selected ingredient with inline amount/unit editing.
 */
@Composable
private fun SelectedIngredientRow(
    item: InventoryItem,
    amount: String,
    unit: String,
    availableUnits: List<String>,
    onAmountChange: (String) -> Unit,
    onUnitChange: (String) -> Unit,
    onRemove: () -> Unit
) {
    var showUnitPicker by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CustomFrontendTheme.colors.background, RoundedCornerShape(8.dp))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Product image
        ProductImage(
            imageUrl = item.product?.imageUrl,
            size = 36.dp,
            shape = RoundedCornerShape(6.dp)
        )

        Spacer(Modifier.width(8.dp))

        // Product name
        Text(
            text = item.product?.name ?: "",
            color = CustomFrontendTheme.colors.defaultText,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Spacer(Modifier.width(8.dp))

        // Amount input
        BasicTextField(
            value = amount,
            onValueChange = { newValue ->
                // Only allow numbers and decimal point
                if (newValue.isEmpty() || newValue.matches(Regex("^\\d*\\.?\\d*$"))) {
                    onAmountChange(newValue)
                }
            },
            textStyle = LocalTextStyle.current.copy(
                color = CustomFrontendTheme.colors.defaultText,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            cursorBrush = SolidColor(CustomFrontendTheme.colors.accent),
            singleLine = true,
            modifier = Modifier
                .width(50.dp)
                .background(
                    CustomFrontendTheme.colors.itemCard,
                    RoundedCornerShape(4.dp)
                )
                .padding(horizontal = 8.dp, vertical = 6.dp)
        )

        Spacer(Modifier.width(4.dp))

        // Unit selector
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(CustomFrontendTheme.colors.itemCard)
                .clickable { showUnitPicker = true }
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Text(
                text = unit,
                color = CustomFrontendTheme.colors.accent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Unit picker dropdown
        DropdownMenu(
            expanded = showUnitPicker,
            onDismissRequest = { showUnitPicker = false }
        ) {
            availableUnits.forEach { unitOption ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = unitOption,
                            color = if (unitOption == unit) {
                                CustomFrontendTheme.colors.accent
                            } else {
                                CustomFrontendTheme.colors.defaultText
                            }
                        )
                    },
                    onClick = {
                        onUnitChange(unitOption)
                        showUnitPicker = false
                    }
                )
            }
        }

        Spacer(Modifier.width(4.dp))

        // Remove button
        IconButton(
            onClick = onRemove,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Delete,
                contentDescription = stringResource(R.string.delete),
                tint = CustomFrontendTheme.colors.accent,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Inventory item card with checkbox for multi-select.
 */
@Composable
fun SelectableInventoryItemCard(
    inventoryItem: InventoryItem,
    isSelected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isSelected) {
        CustomFrontendTheme.colors.accent.copy(alpha = 0.1f)
    } else {
        Color.Transparent
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .clickable(onClick = onToggle)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Checkbox
        Checkbox(
            checked = isSelected,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(
                checkedColor = CustomFrontendTheme.colors.accent,
                uncheckedColor = CustomFrontendTheme.colors.textSecondary,
                checkmarkColor = Color.Black
            )
        )

        Spacer(Modifier.width(8.dp))

        // Product image
        ProductImage(
            imageUrl = inventoryItem.product?.imageUrl,
            size = 48.dp,
            shape = RoundedCornerShape(8.dp)
        )

        Spacer(Modifier.width(12.dp))

        // Text content
        Column(Modifier.weight(1f)) {
            Text(
                text = inventoryItem.product?.name ?: stringResource(R.string.no_name),
                color = CustomFrontendTheme.colors.defaultText,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            val quantityText = buildString {
                append(stringResource(R.string.available_quantity))
                append(": ")
                append(inventoryItem.quantity)
                inventoryItem.product?.quantity?.let {
                    if (it.isNotBlank()) append(" $it")
                }
            }

            Text(
                text = quantityText,
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = 1.dp,
        color = CustomFrontendTheme.colors.itemCard
    )
}
