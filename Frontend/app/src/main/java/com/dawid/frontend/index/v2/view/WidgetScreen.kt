package com.dawid.frontend.index.v2.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DragHandle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Uniwersalna karta widżetu, którą można użyć dla różnych sekcji na ekranie głównym.
 *
 * @param title Tytuł widżetu (np. "Dzienne Makro")
 * @param onClick Co ma się stać po kliknięciu karty (np. przejście do szczegółów)
 * @param onEdit Kliknięcie ikony edycji
 * @param onExpand Kliknięcie ikony powiększenia
 * @param modifier Modifier do przekazania z zewnątrz (np. w drag&drop)
 * @param content Zawartość widżetu (dowolny Composable)
 */
@Composable
fun WidgetCard(
    title: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    onEdit: () -> Unit = {},
    onExpand: () -> Unit = {},
    onDragHandle: (() -> Unit)? = null,
    content: @Composable (() -> Unit)
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .shadow(8.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF18181B), // ciemne tło
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onDragHandle != null) {
                        IconButton(onClick = onDragHandle) {
                            Icon(
                                imageVector = Icons.Outlined.DragHandle,
                                contentDescription = "Przenieś",
                                tint = Color.Gray
                            )
                        }
                    }
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edytuj",
                            tint = Color.Gray
                        )
                    }
                    IconButton(onClick = onExpand) {
                        Icon(
                            imageVector = Icons.Outlined.OpenInFull,
                            contentDescription = "Rozwiń",
                            tint = Color.Gray
                        )
                    }
                }
            }

            content()
        }
    }
}