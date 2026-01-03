package com.dawid.frontend.inventory.view

import androidx.compose.runtime.Composable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.dawid.frontend.Screen
import com.dawid.frontend.global.IconMapper
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.inventory.controller.InventoryDetailsViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme



@Composable
fun InventoryDetailsScreen(
    navController: NavController,
    viewModel: InventoryDetailsViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    BaseScreen(
        navController = navController,
        topTitle = "Szczegóły magazynu",
        content = { modifier ->
            Box(modifier = modifier.fillMaxSize()) {
                if (state.isLoading) {
                    // --- STAN ŁADOWANIA ---
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = CustomFrontendTheme.colors.accent
                    )
                } else if (state.error != null) {
                    // --- STAN BŁĘDU ---
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Błąd: ${state.error}", color = MaterialTheme.colorScheme.error)
                        Button(onClick = { viewModel.loadData() }) {
                            Text("Spróbuj ponownie")
                        }
                    }
                } else {
                    // --- STAN SUKCESU (DANE) ---
                    val inventory = state.inventory

                    Column(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxSize()
                    ) {
                        // 1. Górna część z ikoną i nazwą magazynu
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 24.dp)
                        ) {
                            // Ikona dynamiczna z Mappera
                            val iconVector: ImageVector = inventory?.iconName?.let {
                                IconMapper.getIconByName(it)
                            } ?: IconMapper.getIconByName("home")

                            Box(
                                modifier = Modifier
                                    .size(128.dp)
                                    .clip(CircleShape)
                                    .background(CustomFrontendTheme.colors.accent.copy(0.2f)), // Tło kółka
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = iconVector,
                                    contentDescription = null,
                                    tint = CustomFrontendTheme.colors.accent,
                                    modifier = Modifier.size(64.dp)
                                )
                            }

                            Spacer(Modifier.height(16.dp))

                            Text(
                                text = inventory?.name ?: "Bez nazwy",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = CustomFrontendTheme.colors.defaultText
                            )
                            if (!inventory?.description.isNullOrBlank()) {
                                Text(
                                    text = inventory.description,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = CustomFrontendTheme.colors.textSecondary,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }

                        // 2. Lista produktów
                        Text(
                            text = "Produkty w tym magazynie (${state.items.size})",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = CustomFrontendTheme.colors.defaultText,
                            modifier = Modifier.padding(top = 32.dp, bottom = 12.dp)
                        )

                        if (state.items.isEmpty()) {
                            Text(
                                "Ten magazyn jest pusty.",
                                color = CustomFrontendTheme.colors.textSecondary,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .weight(1f),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(bottom = 24.dp)
                            ) {
                                items(state.items) { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(CustomFrontendTheme.colors.itemCard)
                                            .clickable {
                                                // Przejście do szczegółów produktu
                                                 navController.navigate(Screen.InventoryItemDetails.route + "/${item.id}")
                                            }
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            // Zakładam, że InventoryItem ma pole 'product' lub 'name'
                                            // Dostosuj te pola do swojego DTO
                                            Text(
                                                text = item.product?.name ?: "",
                                                fontWeight = FontWeight.SemiBold,
                                                color = CustomFrontendTheme.colors.defaultText,
                                                fontSize = 16.sp
                                            )
                                            Text(
                                                text = "${item.quantity} ${item.product?.quantity}",
                                                fontWeight = FontWeight.Normal,
                                                color = CustomFrontendTheme.colors.textSecondary,
                                                fontSize = 14.sp
                                            )
                                        }
                                        Icon(
                                            Icons.Default.ChevronRight,
                                            contentDescription = null,
                                            tint = CustomFrontendTheme.colors.accent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}