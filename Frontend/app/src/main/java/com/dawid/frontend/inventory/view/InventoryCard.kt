package com.dawid.frontend.inventory.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.global.IconMapper
import com.dawid.frontend.inventory.responseModel.Inventory
import com.dawid.frontend.ui.theme.CustomFrontendTheme


@Composable
fun InventoryCard(inventory: Inventory, modifier: Modifier, onClick: (String) -> Unit) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(CustomFrontendTheme.colors.itemCard, shape = MaterialTheme.shapes.medium)
            .padding(16.dp)
            .clickable(enabled=true, onClick={ onClick(inventory.id!!.toString())}),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(CustomFrontendTheme.colors.iconBg, shape = MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = IconMapper.getIconByName(inventory.iconName),
                    contentDescription = null,
                    tint = CustomFrontendTheme.colors.accent
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    inventory.name,
                    color = CustomFrontendTheme.colors.defaultText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                inventory.description?.let {
                    Text(
                        it,
                        color = CustomFrontendTheme.colors.textSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        }
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = CustomFrontendTheme.colors.defaultText
        )
    }
}
