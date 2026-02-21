package com.dawid.frontend.macro.daily.addMeal.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.R
import com.dawid.frontend.macro.MealType
import com.dawid.frontend.macro.daily.addMeal.controller.AddMealState
import com.dawid.frontend.macro.daily.addMeal.controller.AddMealViewModel
import com.dawid.frontend.macro.daily.addMeal.controller.MealSelection
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import androidx.compose.foundation.horizontalScroll

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealConfirmationSheet(
    state: AddMealState,
    viewModel: AddMealViewModel,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CustomFrontendTheme.colors.itemCard,
        dragHandle = { BottomSheetDefaults.DragHandle(color = CustomFrontendTheme.colors.textSecondary) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            // Header - selected item name
            val selectionName = when (val sel = state.selection) {
                is MealSelection.ProductSelection -> sel.product.displayName
                is MealSelection.RecipeSelection -> sel.recipe.name
                null -> ""
            }
            Text(
                text = selectionName,
                color = CustomFrontendTheme.colors.defaultText,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Amount input
            val amountLabel = when (state.selection) {
                is MealSelection.ProductSelection -> stringResource(R.string.amount_unit_label, state.selectedUnit)
                is MealSelection.RecipeSelection -> stringResource(R.string.servings_consumed)
                null -> ""
            }
            OutlinedTextField(
                value = state.amount,
                onValueChange = { viewModel.updateAmount(it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(amountLabel) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CustomFrontendTheme.colors.accent,
                    unfocusedBorderColor = CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.3f),
                    focusedTextColor = CustomFrontendTheme.colors.defaultText,
                    unfocusedTextColor = CustomFrontendTheme.colors.defaultText,
                    focusedLabelColor = CustomFrontendTheme.colors.accent,
                    unfocusedLabelColor = CustomFrontendTheme.colors.textSecondary
                )
            )

            // Unit picker chips (for products with conversions)
            if (state.selection is MealSelection.ProductSelection && state.availableUnits.size > 1) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    stringResource(R.string.unit_label),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.availableUnits.keys.forEach { unit ->
                        FilterChip(
                            selected = state.selectedUnit == unit,
                            onClick = { viewModel.selectUnit(unit) },
                            label = { Text(unit, fontSize = 13.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CustomFrontendTheme.colors.accent,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Meal type selector
            Text(
                stringResource(R.string.select_meal_type),
                color = CustomFrontendTheme.colors.defaultText,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MealType.entries.forEach { mealType ->
                    val label = when (mealType) {
                        MealType.BREAKFAST -> stringResource(R.string.meal_breakfast)
                        MealType.LUNCH -> stringResource(R.string.meal_lunch)
                        MealType.DINNER -> stringResource(R.string.meal_dinner)
                        MealType.SNACK -> stringResource(R.string.meal_snack)
                    }
                    FilterChip(
                        selected = state.selectedMealType == mealType,
                        onClick = { viewModel.updateMealType(mealType) },
                        label = { Text(label, fontSize = 12.sp) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CustomFrontendTheme.colors.accent,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // Deduct from inventory toggle (for recipes)
            if (state.selection is MealSelection.RecipeSelection) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.toggleDeductFromInventory() }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.deduct_inventory_toggle),
                        color = CustomFrontendTheme.colors.defaultText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Switch(
                        checked = state.deductFromInventory,
                        onCheckedChange = { viewModel.toggleDeductFromInventory() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = CustomFrontendTheme.colors.accent
                        )
                    )
                }
            }

            // Inventory deduction (for products only)
            if (state.selection is MealSelection.ProductSelection && state.inventoryInstances.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    stringResource(R.string.deduct_from_inventory),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                // No deduction option
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectInventoryItem(null) }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = state.selectedInventoryItemId == null,
                        onClick = { viewModel.selectInventoryItem(null) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = CustomFrontendTheme.colors.accent
                        )
                    )
                    Text(
                        stringResource(R.string.no_deduction),
                        color = CustomFrontendTheme.colors.textSecondary,
                        fontSize = 14.sp
                    )
                }

                // Inventory instances
                state.inventoryInstances.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectInventoryItem(item.id) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = state.selectedInventoryItemId == item.id,
                            onClick = { viewModel.selectInventoryItem(item.id) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = CustomFrontendTheme.colors.accent
                            )
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${item.quantity} ${item.unitOfMeasure ?: "g"}",
                                color = CustomFrontendTheme.colors.defaultText,
                                fontSize = 14.sp
                            )
                            if (!item.expirationDate.isNullOrBlank()) {
                                Text(
                                    "${stringResource(R.string.expires)}: ${item.expirationDate}",
                                    color = CustomFrontendTheme.colors.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            if (state.isLoadingInstances) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = CustomFrontendTheme.colors.accent
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Nutrition preview
            Text(
                stringResource(R.string.nutrition_preview),
                color = CustomFrontendTheme.colors.defaultText,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            NutritionPreviewCard(
                calories = state.previewCalories,
                protein = state.previewProtein,
                fat = state.previewFat,
                carbs = state.previewCarbs
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Submit button
            Button(
                onClick = { viewModel.submitMeal() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !state.isSubmitting && state.amount.toDoubleOrNull() != null && (state.amount.toDoubleOrNull() ?: 0.0) > 0,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CustomFrontendTheme.colors.accent
                )
            ) {
                if (state.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.logging_meal))
                } else {
                    Text(
                        stringResource(R.string.log_meal),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Error
            state.error?.let { error ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun NutritionPreviewCard(
    calories: Double,
    protein: Double,
    fat: Double,
    carbs: Double
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = CustomFrontendTheme.colors.background
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Calories row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "${calories.toInt()} kcal",
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            // Macros row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MacroPreviewItem(
                    label = stringResource(R.string.protein_label),
                    value = "${protein.toInt()}g",
                    color = Color(0xFF3B82F6)
                )
                MacroPreviewItem(
                    label = stringResource(R.string.fats_label),
                    value = "${fat.toInt()}g",
                    color = Color(0xFFFBBF24)
                )
                MacroPreviewItem(
                    label = stringResource(R.string.carbs_label),
                    value = "${carbs.toInt()}g",
                    color = Color(0xFF10B981)
                )
            }
        }
    }
}

@Composable
private fun MacroPreviewItem(
    label: String,
    value: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Text(
            text = label,
            color = CustomFrontendTheme.colors.textSecondary,
            fontSize = 12.sp
        )
    }
}
