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
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.R
import com.dawid.frontend.global.views.list.SortConfig
import com.dawid.frontend.global.views.list.SortOption
import com.dawid.frontend.ui.theme.CustomFrontendTheme

/**
 * Generic bottom sheet for selecting sort option.
 *
 * @param sortConfig Current sort configuration with options
 * @param onOptionSelected Called when user selects a sort option
 * @param onDismiss Called when sheet is dismissed
 * @param title Optional title override
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortBottomSheet(
    sortConfig: SortConfig,
    onOptionSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    title: String = stringResource(R.string.sort_by)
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
            // Header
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
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.close),
                        tint = CustomFrontendTheme.colors.defaultText
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Default option (no sorting)
            SortOptionItem(
                label = stringResource(R.string.sort_default),
                isSelected = sortConfig.selectedKey.isBlank(),
                onClick = {
                    onOptionSelected("")
                    onDismiss()
                }
            )

            // Sort options
            sortConfig.options.forEach { option ->
                val label = option.labelResId?.let { stringResource(it) }
                    ?: option.label

                SortOptionItem(
                    label = label,
                    isSelected = option.key == sortConfig.selectedKey,
                    onClick = {
                        onOptionSelected(option.key)
                        onDismiss()
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SortOptionItem(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (isSelected) CustomFrontendTheme.colors.accent.copy(alpha = 0.1f)
                else Color.Transparent
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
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
