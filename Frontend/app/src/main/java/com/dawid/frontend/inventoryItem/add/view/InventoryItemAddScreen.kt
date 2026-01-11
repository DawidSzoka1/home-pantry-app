package com.dawid.frontend.inventoryItem.add.view


import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.global.permission.PermissionDataStore
import com.dawid.frontend.global.views.addViews.AddBottomBar
import com.dawid.frontend.global.views.addViews.AddImage
import com.dawid.frontend.global.views.addViews.CustomTextField
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.inventoryItem.add.controller.InventoryItemAddViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import java.util.*
import com.dawid.frontend.R
import androidx.compose.ui.res.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryItemAddScreen(
    inventoryItemAddViewModel: InventoryItemAddViewModel,
    navController: NavController,
    permissionDataStore: PermissionDataStore,
) {
    val context = LocalContext.current
    val inventoryItemAddState by inventoryItemAddViewModel.inventoryItemAddState.collectAsState()



    val itemAddTitle = stringResource(R.string.item_add)
    BaseScreen(
        navController = navController,
        primaryScreenName = itemAddTitle,
        topTitle = itemAddTitle,
        content = { modifier ->
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                item {
                    AddImage(
                        inventoryItemAddState.imageUri,
                        permissionDataStore
                    ) { uri ->
                        inventoryItemAddViewModel.updateState { copy(imageUri = uri) }
                    }
                }

                // Show barcode if pre-filled from scanner
                if (inventoryItemAddState.barcode.isNotEmpty()) {
                    item {
                        CustomTextField(
                            value = inventoryItemAddState.barcode,
                            onValueChange = { },
                            modifier = Modifier.fillMaxWidth(),
                            title = stringResource(R.string.barcode),
                            placeholder = "",
                            enabled = false
                        )
                    }
                }

                item {
                    CustomTextField(
                        value = inventoryItemAddState.name,
                        onValueChange = { inventoryItemAddViewModel.updateState { copy(name = it) } },
                        modifier = Modifier.fillMaxWidth(),
                        title = stringResource(R.string.product_name),
                        placeholder = stringResource(R.string.enter_product_name),
                    )
                }
                item {
                    CustomTextField(
                        value = inventoryItemAddState.description,
                        onValueChange = { inventoryItemAddViewModel.updateState { copy(description = it) } },
                        modifier = Modifier.fillMaxWidth(),
                        title = stringResource(R.string.description),
                        placeholder = stringResource(R.string.enter_description),
                        singleLine = false,

                        )
                }

                item {
                    Text(
                        stringResource(R.string.macros_per_100g),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )


                    MacroField(
                        stringResource(R.string.protein_label),
                        inventoryItemAddState.protein
                    ) { inventoryItemAddViewModel.updateState { copy(protein = it) } }
                    MacroField(
                        stringResource(R.string.carbs_label),
                        inventoryItemAddState.carbs
                    ) { inventoryItemAddViewModel.updateState { copy(carbs = it) } }
                    MacroField(
                        stringResource(R.string.fats_label),
                        inventoryItemAddState.fats
                    ) { inventoryItemAddViewModel.updateState { copy(fats = it) } }

                }
                item {
                    val calendar = Calendar.getInstance()
                    val datePicker = DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            inventoryItemAddViewModel.updateState { copy(expiryDate = "$day.${month + 1}.$year") }
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    )
                    Text(
                        text = stringResource(R.string.expiry_date),
                        color = CustomFrontendTheme.colors.defaultText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = inventoryItemAddState.expiryDate,
                        onValueChange = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { datePicker.show() },
                        enabled = false,
                        trailingIcon = {
                            Icon(Icons.Outlined.CalendarToday, contentDescription = null)
                        }
                    )
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = inventoryItemAddState.amount,
                            onValueChange = { inventoryItemAddViewModel.updateState { copy(amount = it) } },
                            modifier = Modifier.weight(2f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        OutlinedTextField(
                            value = inventoryItemAddState.unit,
                            onValueChange = { inventoryItemAddViewModel.updateState { copy(unit = it) } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    CustomTextField(
                        value = inventoryItemAddState.warehouse,
                        onValueChange = { inventoryItemAddViewModel.updateState { copy(warehouse = it) } },
                        title = stringResource(R.string.target_warehouse),
                        placeholder = stringResource(R.string.select_warehouse),
                        modifier = Modifier
                    )
                }
            }

        },
        topBar = { SimpleTopBar(navController = navController, title = itemAddTitle) },
        bottomBar = { AddBottomBar(title = stringResource(R.string.add_item)) { } }
    )
}

@Composable
fun MacroField(label: String, value: String, onValueChange: (String) -> Unit) {
    CustomTextField(
        value = value,
        onValueChange = onValueChange,
//        label = { Text(label) },
        title = label,
        placeholder = "Podaj ${label}",
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )
}
