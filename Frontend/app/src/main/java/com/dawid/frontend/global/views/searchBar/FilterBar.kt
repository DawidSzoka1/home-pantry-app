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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.ui.theme.CustomFrontendTheme

/**
 * Data class representing a filter option with toggle.
 */
data class FilterOption(
    val id: String,
    val label: String,
    val isEnabled: Boolean
)

/**
 * Bottom sheet with filter options (toggle switches).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBar(
    title: String = "Filtruj",
    options: List<FilterOption>,
    onOptionChanged: (String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CustomFrontendTheme.colors.itemCard,
        contentColor = CustomFrontendTheme.colors.defaultText
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = CustomFrontendTheme.colors.defaultText
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Zamknij",
                        tint = CustomFrontendTheme.colors.defaultText
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            options.forEach { option ->
                FilterToggleOption(
                    label = option.label,
                    isEnabled = option.isEnabled,
                    onToggle = { enabled ->
                        onOptionChanged(option.id, enabled)
                    }
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

/**
 * Single filter option with toggle switch.
 */
@Composable
fun FilterToggleOption(
    label: String,
    isEnabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (isEnabled) CustomFrontendTheme.colors.accent.copy(alpha = 0.1f)
                else Color.Transparent
            )
            .clickable { onToggle(!isEnabled) }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            color = if (isEnabled) CustomFrontendTheme.colors.accent
            else CustomFrontendTheme.colors.defaultText,
            fontWeight = if (isEnabled) FontWeight.SemiBold else FontWeight.Normal
        )
        Switch(
            checked = isEnabled,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = CustomFrontendTheme.colors.accent,
                checkedTrackColor = CustomFrontendTheme.colors.accent.copy(alpha = 0.3f),
                uncheckedThumbColor = CustomFrontendTheme.colors.textSecondary,
                uncheckedTrackColor = CustomFrontendTheme.colors.borderColor
            )
        )
    }
}

/**
 * Simple filter bar for "only available" type filters.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleFilterBar(
    title: String = "Filtruj",
    filterLabel: String,
    isFilterEnabled: Boolean,
    onFilterChanged: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CustomFrontendTheme.colors.itemCard,
        contentColor = CustomFrontendTheme.colors.defaultText
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = CustomFrontendTheme.colors.defaultText
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Zamknij",
                        tint = CustomFrontendTheme.colors.defaultText
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            FilterToggleOption(
                label = filterLabel,
                isEnabled = isFilterEnabled,
                onToggle = { enabled ->
                    onFilterChanged(enabled)
                    onDismiss()
                }
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}
