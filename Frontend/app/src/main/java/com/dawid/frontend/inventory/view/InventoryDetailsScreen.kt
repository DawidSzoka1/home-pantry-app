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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.ui.theme.CustomFrontendTheme

data class Product(val name: String, val quantity: String)

@Composable
fun InventoryDetailsScreen(
    navController: NavController
) {
    val magazynName: String = "Magazyn Główny"
    val magazynDesc: String = "Produkty suche i napoje"
    val products: List<Product> = listOf(
    Product("Mąka pszenna", "2 kg"),
    Product("Cukier biały", "5 kg"),
    Product("Olej rzepakowy", "3 L"),
    Product("Woda mineralna", "12 szt."),
    Product("Sól kuchenna", "1 kg")
    )
    BaseScreen(
        navController = navController,
        content = { modifier ->
            Column(
                modifier = modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxSize()
            ) {

                // Górna część z ikoną i nazwą magazynu
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(128.dp)
                            .clip(CircleShape)
                            .background(CustomFrontendTheme.colors.background),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Warehouse,
                            contentDescription = null,
                            tint = CustomFrontendTheme.colors.textSecondary,
                            modifier = Modifier.size(64.dp)
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Text(
                        magazynName,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = CustomFrontendTheme.colors.defaultText
                    )
                    Text(
                        magazynDesc,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                        color = CustomFrontendTheme.colors.textSecondary
                    )
                }

                // Lista produktów
                Text(
                    "Produkty w tym magazynie",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = CustomFrontendTheme.colors.defaultText,
                    modifier = Modifier.padding(top = 32.dp, bottom = 8.dp)
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(products) { product ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(CustomFrontendTheme.colors.itemCard.copy(alpha = 0.1f))
                                .clickable { /* otwórz produkt */ }
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    product.name,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CustomFrontendTheme.colors.defaultText
                                )
                                Text(
                                    product.quantity,
                                    fontWeight = FontWeight.Normal,
                                    color = CustomFrontendTheme.colors.textSecondary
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

                Spacer(modifier = Modifier.height(80.dp)) // miejsce dla przycisku
            }
        },
        topBar = { SimpleTopBar(navController=navController, title = "Szczegóły magazynu") },
        bottomBar = {},
    )

}