package com.dawid.frontend.inventory.view

import androidx.compose.runtime.Composable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddReaction
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.global.views.addViews.AddBottomBar
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.ui.theme.CustomFrontendTheme


@Composable
fun InventoryAddScreen(
    navController: NavController
) {
    var nazwa by remember { mutableStateOf("") }
    var opis by remember { mutableStateOf("") }
    var showIconPicker by remember { mutableStateOf(false) }
    var selectedIcon by remember { mutableStateOf<ImageVector?>(Icons.Default.AddReaction) }
    if (showIconPicker) {
        IconPicker(
            availableIcons = listOf(
                Icons.Default.AddReaction,
                Icons.AutoMirrored.Filled.ArrowBack,
                Icons.Default.Favorite,
                Icons.Default.Home
                // dodaj więcej ikon
            ),
            onIconSelected = { selectedIcon = it },
            onDismiss = { showIconPicker = false }
        )
    }
    BaseScreen(
        navController = navController,
        content = { modifier ->
            Column(
                modifier
                    .padding(16.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {

                // Nazwa magazynu
                Column {
                    Text(
                        "Nazwa magazynu",
                        color = CustomFrontendTheme.colors.defaultText,
                        fontSize = 16.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = nazwa,
                        onValueChange = { nazwa = it },
                        placeholder = {
                            Text(
                                "np. Kuchnia, Spiżarnia",
                                color = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.4f)
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedTextColor = CustomFrontendTheme.colors.defaultText,
                            focusedTextColor = CustomFrontendTheme.colors.defaultText,
                            focusedBorderColor = CustomFrontendTheme.colors.accent,
                            unfocusedBorderColor = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.2f),
                            focusedContainerColor = CustomFrontendTheme.colors.defaultText.copy(
                                alpha = 0.05f
                            ),
                            unfocusedContainerColor = CustomFrontendTheme.colors.defaultText.copy(
                                alpha = 0.05f
                            )
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    )
                }

                // Opis
                Column {
                    Text(
                        "Opis (opcjonalnie)",
                        color = CustomFrontendTheme.colors.defaultText,
                        fontSize = 16.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = opis,
                        onValueChange = { opis = it },
                        placeholder = {
                            Text(
                                "Dodaj opis...",
                                color = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.4f)
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedTextColor = CustomFrontendTheme.colors.defaultText,
                            focusedTextColor = CustomFrontendTheme.colors.defaultText,
                            focusedBorderColor = CustomFrontendTheme.colors.accent,
                            unfocusedBorderColor = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.2f),
                            focusedContainerColor = CustomFrontendTheme.colors.defaultText.copy(
                                alpha = 0.05f
                            ),
                            unfocusedContainerColor = CustomFrontendTheme.colors.defaultText.copy(
                                alpha = 0.05f
                            )
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 144.dp)
                    )
                }

                // Ikona magazynu
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CustomFrontendTheme.colors.defaultText.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.AddReaction,
                                contentDescription = null,
                                tint = CustomFrontendTheme.colors.defaultText,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Text("Ikona magazynu", color = CustomFrontendTheme.colors.defaultText)
                    }

                    TextButton(onClick = { showIconPicker = true }) {
                        Text(
                            "Wybierz ikonę",
                            color = CustomFrontendTheme.colors.accent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        selectedIcon?.let {
                            Icon(
                                it,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }
        },
        topBar = { SimpleTopBar(navController = navController, title = "Inventory add") },
        bottomBar = { AddBottomBar(title = "Zapisz magazyn") { } }

    )

}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IconPicker(
    availableIcons: List<ImageVector>,
    onIconSelected: (ImageVector) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CustomFrontendTheme.colors.itemCard,
        contentColor = CustomFrontendTheme.colors.defaultText
    ) {
        Column(
            Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Text("Wybierz ikonę", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.height(16.dp))

            val columns = 4
            val rows = (availableIcons.size + columns - 1) / columns

            for (rowIndex in 0 until rows) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    for (colIndex in 0 until columns) {
                        val iconIndex = rowIndex * columns + colIndex
                        if (iconIndex < availableIcons.size) {
                            val icon = availableIcons[iconIndex]
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CustomFrontendTheme.colors.defaultText.copy(alpha = 0.1f))
                                    .clickable {
                                        onIconSelected(icon)
                                        onDismiss()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = CustomFrontendTheme.colors.accent,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
