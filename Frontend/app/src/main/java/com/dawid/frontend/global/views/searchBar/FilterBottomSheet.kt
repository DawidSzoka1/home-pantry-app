package com.dawid.frontend.global.views.searchBar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.FilterAltOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.R
import com.dawid.frontend.global.views.list.FilterConfig
import com.dawid.frontend.global.views.list.FilterItem
import com.dawid.frontend.global.views.list.FilterType
import com.dawid.frontend.ui.theme.CustomFrontendTheme

/**
 * Generic bottom sheet for filter options.
 *
 * @param filterConfig Current filter configuration
 * @param onFilterChanged Called when a filter value changes
 * @param onClearFilters Called when user clears all filters
 * @param onDismiss Called when sheet is dismissed
 * @param title Optional title override
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheet(
    filterConfig: FilterConfig,
    onFilterChanged: (key: String, value: Any?) -> Unit,
    onClearFilters: () -> Unit,
    onDismiss: () -> Unit,
    title: String = stringResource(R.string.filter)
) {
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CustomFrontendTheme.colors.itemCard,
        contentColor = CustomFrontendTheme.colors.defaultText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header with clear button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = CustomFrontendTheme.colors.defaultText
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (filterConfig.hasActiveFilters) {
                        TextButton(
                            onClick = {
                                onClearFilters()
                                onDismiss()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FilterAltOff,
                                contentDescription = null,
                                tint = CustomFrontendTheme.colors.accent
                            )
                            Text(
                                text = stringResource(R.string.clear),
                                color = CustomFrontendTheme.colors.accent
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = CustomFrontendTheme.colors.defaultText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Filter items
            filterConfig.items.forEach { filterItem ->
                when (filterItem.type) {
                    FilterType.TOGGLE -> ToggleFilterItem(
                        filterItem = filterItem,
                        onValueChanged = { value ->
                            onFilterChanged(filterItem.key, value)
                        }
                    )

                    FilterType.SINGLE_SELECT -> SingleSelectFilterItem(
                        filterItem = filterItem,
                        onValueChanged = { value ->
                            onFilterChanged(filterItem.key, value)
                        }
                    )

                    FilterType.TEXT -> TextFilterItem(
                        filterItem = filterItem,
                        onValueChanged = { value ->
                            onFilterChanged(filterItem.key, value)
                        }
                    )

                    FilterType.NUMBER -> NumberFilterItem(
                        filterItem = filterItem,
                        onValueChanged = { value ->
                            onFilterChanged(filterItem.key, value)
                        }
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ToggleFilterItem(
    filterItem: FilterItem,
    onValueChanged: (Boolean) -> Unit
) {
    val isEnabled = filterItem.value as? Boolean ?: false
    val label = filterItem.labelResId?.let { stringResource(it) } ?: filterItem.label

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (isEnabled) CustomFrontendTheme.colors.accent.copy(alpha = 0.1f)
                else Color.Transparent
            )
            .clickable { onValueChanged(!isEnabled) }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = if (isEnabled) CustomFrontendTheme.colors.accent
            else CustomFrontendTheme.colors.defaultText,
            fontWeight = if (isEnabled) FontWeight.SemiBold else FontWeight.Normal
        )
        Switch(
            checked = isEnabled,
            onCheckedChange = onValueChanged,
            colors = SwitchDefaults.colors(
                checkedThumbColor = CustomFrontendTheme.colors.accent,
                checkedTrackColor = CustomFrontendTheme.colors.accent.copy(alpha = 0.3f),
                uncheckedThumbColor = CustomFrontendTheme.colors.textSecondary,
                uncheckedTrackColor = CustomFrontendTheme.colors.borderColor
            )
        )
    }
}

@Composable
private fun SingleSelectFilterItem(
    filterItem: FilterItem,
    onValueChanged: (String?) -> Unit
) {
    val selectedValue = filterItem.value as? String
    val label = filterItem.labelResId?.let { stringResource(it) } ?: filterItem.label

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = CustomFrontendTheme.colors.textSecondary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )

        filterItem.options.forEach { option ->
            val optionLabel = option.labelResId?.let { stringResource(it) } ?: option.label
            val isSelected = option.key == selectedValue

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (isSelected) CustomFrontendTheme.colors.accent.copy(alpha = 0.1f)
                        else Color.Transparent
                    )
                    .clickable {
                        onValueChanged(if (isSelected) null else option.key)
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = optionLabel,
                    color = if (isSelected) CustomFrontendTheme.colors.accent
                    else CustomFrontendTheme.colors.defaultText,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                )
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = CustomFrontendTheme.colors.accent
                    )
                }
            }
        }
    }
}

@Composable
private fun TextFilterItem(
    filterItem: FilterItem,
    onValueChanged: (String?) -> Unit
) {
    var textValue by remember { mutableStateOf(filterItem.value as? String ?: "") }
    val label = filterItem.labelResId?.let { stringResource(it) } ?: filterItem.label

    OutlinedTextField(
        value = textValue,
        onValueChange = { newValue ->
            textValue = newValue
            onValueChanged(newValue.takeIf { it.isNotBlank() })
        },
        label = { Text(label, color = CustomFrontendTheme.colors.textSecondary) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        singleLine = true,
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedTextColor = CustomFrontendTheme.colors.defaultText,
            focusedTextColor = CustomFrontendTheme.colors.defaultText,
            cursorColor = CustomFrontendTheme.colors.accent,
            focusedBorderColor = CustomFrontendTheme.colors.accent,
            unfocusedBorderColor = CustomFrontendTheme.colors.borderColor,
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent
        )
    )
}

@Composable
private fun NumberFilterItem(
    filterItem: FilterItem,
    onValueChanged: (Int?) -> Unit
) {
    var textValue by remember {
        mutableStateOf((filterItem.value as? Int)?.toString() ?: "")
    }
    val label = filterItem.labelResId?.let { stringResource(it) } ?: filterItem.label

    OutlinedTextField(
        value = textValue,
        onValueChange = { newValue ->
            textValue = newValue.filter { it.isDigit() }
            onValueChanged(textValue.toIntOrNull())
        },
        label = { Text(label, color = CustomFrontendTheme.colors.textSecondary) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        singleLine = true,
        shape = RoundedCornerShape(8.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedTextColor = CustomFrontendTheme.colors.defaultText,
            focusedTextColor = CustomFrontendTheme.colors.defaultText,
            cursorColor = CustomFrontendTheme.colors.accent,
            focusedBorderColor = CustomFrontendTheme.colors.accent,
            unfocusedBorderColor = CustomFrontendTheme.colors.borderColor,
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent
        )
    )
}
