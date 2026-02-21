package com.dawid.frontend.inventoryItem.add.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.global.views.addViews.AddBottomBar
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.snackbar.SnackbarManager
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.inventoryItem.add.controller.InventoryItemAddViewModel
import com.dawid.frontend.global.permission.PermissionDataStore
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.ErrorRed
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryItemAddScreen(
    viewModel: InventoryItemAddViewModel,
    navController: NavController,
    permissionDataStore: PermissionDataStore,
) {
    val context = LocalContext.current
    val state by viewModel.inventoryItemAddState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getString = { context.getString(it) }
        viewModel.loadInventories()
    }

    // Handle success
    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            SnackbarManager.showMessage(context.getString(R.string.item_added_success))
            navController.popBackStack()
        }
    }

    val itemAddTitle = stringResource(R.string.item_add)
    BaseScreen(
        navController = navController,
        primaryScreenName = itemAddTitle,
        topTitle = itemAddTitle,
        content = { modifier ->
            Box(modifier = modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Error banner
                    state.error?.let { errorMessage ->
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ErrorRed.copy(alpha = 0.1f))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Outlined.ErrorOutline,
                                    contentDescription = null,
                                    tint = ErrorRed,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = errorMessage,
                                    fontSize = 14.sp,
                                    color = ErrorRed,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Barcode section
                    if (state.productId != null && state.barcode.isNotEmpty()) {
                        // Read-only barcode (product already linked from scanner)
                        item {
                            SectionCard {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        Icons.Outlined.QrCode2,
                                        contentDescription = null,
                                        tint = CustomFrontendTheme.colors.accent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            stringResource(R.string.barcode),
                                            fontSize = 12.sp,
                                            color = CustomFrontendTheme.colors.textSecondary
                                        )
                                        Text(
                                            state.barcode,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = CustomFrontendTheme.colors.defaultText
                                        )
                                    }
                                }
                            }
                        }
                    } else if (state.productId == null) {
                        // Editable barcode with lookup button
                        item {
                            SectionCard {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.QrCode2,
                                        contentDescription = null,
                                        tint = CustomFrontendTheme.colors.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    SectionTitle(stringResource(R.string.barcode))
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    StyledTextField(
                                        value = state.barcode,
                                        onValueChange = {
                                            viewModel.updateState { copy(barcode = it) }
                                        },
                                        placeholder = stringResource(R.string.barcode_placeholder),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { viewModel.lookupBarcode() },
                                        enabled = state.barcode.isNotEmpty() && !state.isLookingUp
                                    ) {
                                        if (state.isLookingUp) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                strokeWidth = 2.dp,
                                                color = CustomFrontendTheme.colors.accent
                                            )
                                        } else {
                                            Icon(
                                                Icons.Outlined.Search,
                                                contentDescription = null,
                                                tint = CustomFrontendTheme.colors.accent
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Product name
                    item {
                        SectionCard {
                            if (state.productId != null) {
                                // Known product - show name as read-only info
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Outlined.QrCode2,
                                        contentDescription = null,
                                        tint = CustomFrontendTheme.colors.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            stringResource(R.string.product_name),
                                            fontSize = 12.sp,
                                            color = CustomFrontendTheme.colors.textSecondary
                                        )
                                        Text(
                                            state.name,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = CustomFrontendTheme.colors.defaultText
                                        )
                                    }
                                }
                            } else {
                                // Manual product - editable name + brand
                                SectionTitle(stringResource(R.string.product_name) + " *")
                                Spacer(Modifier.height(8.dp))
                                StyledTextField(
                                    value = state.name,
                                    onValueChange = {
                                        viewModel.updateState { copy(name = it, fieldErrors = fieldErrors - "name") }
                                    },
                                    placeholder = stringResource(R.string.enter_product_name),
                                    isError = state.fieldErrors.containsKey("name")
                                )
                                state.fieldErrors["name"]?.let { FieldError(it) }

                                Spacer(Modifier.height(12.dp))
                                SectionTitle(stringResource(R.string.brand_label))
                                Spacer(Modifier.height(8.dp))
                                StyledTextField(
                                    value = state.brand,
                                    onValueChange = { viewModel.updateState { copy(brand = it) } },
                                    placeholder = stringResource(R.string.brand_placeholder),
                                )
                            }
                        }
                    }

                    // Quantity & Unit
                    item {
                        SectionCard {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(bottom = 12.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Scale,
                                    contentDescription = null,
                                    tint = CustomFrontendTheme.colors.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                SectionTitle(stringResource(R.string.quantity_and_unit) + " *")
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                StyledTextField(
                                    value = state.quantity,
                                    onValueChange = {
                                        viewModel.updateState { copy(quantity = it, fieldErrors = fieldErrors - "quantity") }
                                    },
                                    placeholder = stringResource(R.string.quantity_label),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f),
                                    isError = state.fieldErrors.containsKey("quantity")
                                )
                                UnitSelector(
                                    selectedUnit = state.unit,
                                    onUnitSelected = { viewModel.updateState { copy(unit = it) } },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            state.fieldErrors["quantity"]?.let { FieldError(it) }
                        }
                    }

                    // Expiry date
                    item {
                        SectionCard {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(bottom = 12.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.CalendarToday,
                                    contentDescription = null,
                                    tint = CustomFrontendTheme.colors.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                SectionTitle(stringResource(R.string.expiry_date))
                            }
                            DatePickerField(
                                displayDate = state.expiryDate,
                                onDateSelected = { millis ->
                                    val formatted = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
                                        .format(Date(millis))
                                    viewModel.updateState {
                                        copy(expiryDate = formatted, expiryDateMillis = millis)
                                    }
                                }
                            )
                        }
                    }

                    // Inventory selector
                    item {
                        SectionCard {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(bottom = 12.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Inventory2,
                                    contentDescription = null,
                                    tint = CustomFrontendTheme.colors.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                SectionTitle(stringResource(R.string.target_warehouse))
                            }
                            InventorySelector(
                                inventories = state.inventories,
                                selectedId = state.selectedInventoryId,
                                onSelected = {
                                    viewModel.updateState { copy(selectedInventoryId = it, fieldErrors = fieldErrors - "inventory") }
                                },
                                isError = state.fieldErrors.containsKey("inventory")
                            )
                            state.fieldErrors["inventory"]?.let { FieldError(it) }
                        }
                    }

                    // Macros (only for manual products)
                    if (state.productId == null) {
                        item {
                            SectionCard {
                                SectionTitle(stringResource(R.string.macros_per_100g))
                                Spacer(Modifier.height(12.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    MacroInput(
                                        label = stringResource(R.string.calories_label),
                                        value = state.calories,
                                        onValueChange = { viewModel.updateState { copy(calories = it) } },
                                        suffix = "kcal",
                                        modifier = Modifier.weight(1f)
                                    )
                                    MacroInput(
                                        label = stringResource(R.string.protein_label),
                                        value = state.protein,
                                        onValueChange = { viewModel.updateState { copy(protein = it) } },
                                        suffix = "g",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    MacroInput(
                                        label = stringResource(R.string.carbs_label),
                                        value = state.carbs,
                                        onValueChange = { viewModel.updateState { copy(carbs = it) } },
                                        suffix = "g",
                                        modifier = Modifier.weight(1f)
                                    )
                                    MacroInput(
                                        label = stringResource(R.string.fats_label),
                                        value = state.fats,
                                        onValueChange = { viewModel.updateState { copy(fats = it) } },
                                        suffix = "g",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

            }
        },
        topBar = { SimpleTopBar(navController = navController, title = itemAddTitle) },
        bottomBar = {
            AddBottomBar(
                title = if (state.isLoading) stringResource(R.string.saving)
                else stringResource(R.string.add_item)
            ) {
                if (!state.isLoading) {
                    viewModel.saveItem {
                        SnackbarManager.showMessage(context.getString(R.string.item_added_success))
                    }
                }
            }
        }
    )
}

// ──────────────────────────────────────────────
// Reusable components
// ──────────────────────────────────────────────

@Composable
private fun SectionCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CustomFrontendTheme.colors.itemCard)
            .padding(16.dp),
        content = content
    )
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = CustomFrontendTheme.colors.defaultText
    )
}

@Composable
private fun StyledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(placeholder, color = CustomFrontendTheme.colors.textSecondary)
        },
        enabled = enabled,
        isError = isError,
        singleLine = true,
        keyboardOptions = keyboardOptions,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = CustomFrontendTheme.colors.defaultText,
            unfocusedTextColor = CustomFrontendTheme.colors.defaultText,
            disabledTextColor = CustomFrontendTheme.colors.textSecondary,
            focusedBorderColor = CustomFrontendTheme.colors.accent,
            unfocusedBorderColor = CustomFrontendTheme.colors.borderColor,
            disabledBorderColor = CustomFrontendTheme.colors.borderColor,
            errorBorderColor = MaterialTheme.colorScheme.error,
            focusedContainerColor = CustomFrontendTheme.colors.background.copy(alpha = 0.5f),
            unfocusedContainerColor = CustomFrontendTheme.colors.background.copy(alpha = 0.5f),
            disabledContainerColor = CustomFrontendTheme.colors.background.copy(alpha = 0.3f),
            cursorColor = CustomFrontendTheme.colors.accent,
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun FieldError(message: String) {
    Text(
        text = message,
        color = MaterialTheme.colorScheme.error,
        fontSize = 12.sp,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UnitSelector(
    selectedUnit: String,
    onUnitSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val units = listOf("szt", "g", "kg", "ml", "l", "opakowanie")
    var showSheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, CustomFrontendTheme.colors.borderColor, RoundedCornerShape(12.dp))
            .background(CustomFrontendTheme.colors.background.copy(alpha = 0.5f))
            .clickable { showSheet = true }
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = selectedUnit,
                color = CustomFrontendTheme.colors.defaultText,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
            Icon(
                Icons.Filled.ArrowDropDown,
                contentDescription = null,
                tint = CustomFrontendTheme.colors.textSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            containerColor = CustomFrontendTheme.colors.itemCard,
            contentColor = CustomFrontendTheme.colors.defaultText
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    stringResource(R.string.unit_label),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = CustomFrontendTheme.colors.defaultText,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                units.forEach { unit ->
                    val isSelected = unit == selectedUnit
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) CustomFrontendTheme.colors.accent.copy(alpha = 0.15f)
                                else Color.Transparent
                            )
                            .clickable {
                                onUnitSelected(unit)
                                showSheet = false
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Text(
                            unit,
                            fontSize = 16.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) CustomFrontendTheme.colors.accent
                            else CustomFrontendTheme.colors.defaultText
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerField(
    displayDate: String,
    onDateSelected: (Long) -> Unit
) {
    var showPicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, CustomFrontendTheme.colors.borderColor, RoundedCornerShape(12.dp))
            .background(CustomFrontendTheme.colors.background.copy(alpha = 0.5f))
            .clickable { showPicker = true }
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = displayDate.ifEmpty { stringResource(R.string.select_date) },
                color = if (displayDate.isEmpty()) CustomFrontendTheme.colors.textSecondary
                else CustomFrontendTheme.colors.defaultText,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
            Icon(
                Icons.Outlined.CalendarToday,
                contentDescription = null,
                tint = CustomFrontendTheme.colors.textSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }

    if (showPicker) {
        val pickerColors = DatePickerDefaults.colors(
            containerColor = CustomFrontendTheme.colors.itemCard,
            titleContentColor = CustomFrontendTheme.colors.defaultText,
            headlineContentColor = CustomFrontendTheme.colors.defaultText,
            weekdayContentColor = CustomFrontendTheme.colors.textSecondary,
            subheadContentColor = CustomFrontendTheme.colors.defaultText,
            navigationContentColor = CustomFrontendTheme.colors.defaultText,
            yearContentColor = CustomFrontendTheme.colors.defaultText,
            currentYearContentColor = CustomFrontendTheme.colors.accent,
            selectedYearContainerColor = CustomFrontendTheme.colors.accent,
            dayContentColor = CustomFrontendTheme.colors.defaultText,
            selectedDayContainerColor = CustomFrontendTheme.colors.accent,
            selectedDayContentColor = Color.White,
            todayDateBorderColor = CustomFrontendTheme.colors.accent,
            todayContentColor = CustomFrontendTheme.colors.accent,
            disabledDayContentColor = CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.4f),
            dayInSelectionRangeContentColor = CustomFrontendTheme.colors.defaultText,
            dividerColor = CustomFrontendTheme.colors.borderColor,
            dateTextFieldColors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = CustomFrontendTheme.colors.defaultText,
                unfocusedTextColor = CustomFrontendTheme.colors.defaultText,
                cursorColor = CustomFrontendTheme.colors.accent,
                focusedBorderColor = CustomFrontendTheme.colors.accent,
                unfocusedBorderColor = CustomFrontendTheme.colors.borderColor,
                focusedLabelColor = CustomFrontendTheme.colors.accent,
                unfocusedLabelColor = CustomFrontendTheme.colors.textSecondary,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
            ),
        )

        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { onDateSelected(it) }
                        showPicker = false
                    }
                ) {
                    Text(stringResource(R.string.confirm), color = CustomFrontendTheme.colors.accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text(stringResource(R.string.cancel), color = CustomFrontendTheme.colors.textSecondary)
                }
            },
            colors = pickerColors
        ) {
            DatePicker(
                state = datePickerState,
                colors = pickerColors
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InventorySelector(
    inventories: List<com.dawid.frontend.inventory.responseModel.Inventory>,
    selectedId: Int?,
    onSelected: (Int) -> Unit,
    isError: Boolean = false
) {
    var showSheet by remember { mutableStateOf(false) }
    val selectedName = inventories.find { it.id == selectedId }?.name ?: ""
    val borderColor = if (isError) MaterialTheme.colorScheme.error else CustomFrontendTheme.colors.borderColor

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .background(CustomFrontendTheme.colors.background.copy(alpha = 0.5f))
            .clickable { showSheet = true }
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = selectedName.ifEmpty { stringResource(R.string.select_warehouse) },
                color = if (selectedName.isEmpty()) CustomFrontendTheme.colors.textSecondary
                else CustomFrontendTheme.colors.defaultText,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
            Icon(
                Icons.Filled.ArrowDropDown,
                contentDescription = null,
                tint = CustomFrontendTheme.colors.textSecondary
            )
        }
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            containerColor = CustomFrontendTheme.colors.itemCard,
            contentColor = CustomFrontendTheme.colors.defaultText
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    stringResource(R.string.select_warehouse),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = CustomFrontendTheme.colors.defaultText,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                inventories.forEach { inventory ->
                    val isSelected = inventory.id == selectedId
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) CustomFrontendTheme.colors.accent.copy(alpha = 0.15f)
                                else Color.Transparent
                            )
                            .clickable {
                                inventory.id?.let { onSelected(it) }
                                showSheet = false
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Text(
                            inventory.name,
                            fontSize = 16.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) CustomFrontendTheme.colors.accent
                            else CustomFrontendTheme.colors.defaultText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    suffix: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = CustomFrontendTheme.colors.textSecondary,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            suffix = {
                Text(suffix, color = CustomFrontendTheme.colors.textSecondary, fontSize = 14.sp)
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = CustomFrontendTheme.colors.defaultText,
                unfocusedTextColor = CustomFrontendTheme.colors.defaultText,
                focusedBorderColor = CustomFrontendTheme.colors.accent,
                unfocusedBorderColor = CustomFrontendTheme.colors.borderColor,
                focusedContainerColor = CustomFrontendTheme.colors.background.copy(alpha = 0.5f),
                unfocusedContainerColor = CustomFrontendTheme.colors.background.copy(alpha = 0.5f),
                cursorColor = CustomFrontendTheme.colors.accent,
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
