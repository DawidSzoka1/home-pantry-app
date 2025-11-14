package com.dawid.frontend.inventoryItem.view

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.inventoryItem.controller.InventoryItemDetailsViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryItemDetailsScreen(
    productId: String,
    viewModel: InventoryItemDetailsViewModel,
    navController: NavController
) {
    val scrollState = rememberScrollState()
    BaseScreen(
        navController = navController,
        content = { modifier ->
            Column(
                modifier = modifier
                    .verticalScroll(scrollState)
            ) {
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CustomFrontendTheme.colors.itemCard)
                ) {
                    AsyncImage(
                        model = "https://lh3.googleusercontent.com/aida-public/AB6AXuAb_qqyrs9MWFm2Fv5QOJQp1bXwD9W7d71sBhzrPzET11Wq0yPDEqxmLrbxmmYf7IWabv79KX2GG6DLNmgu0B7NyR4_ZkoHvjCSSCIv7NVg1-S-WFZC1n-zip62TPexF2-JItrSTrxV2in8ot4WA96XzAqOrIR_rKLvOGEWCIminb_TSE5FT4stOKFFZyU5RTfTJ-deQB3-zfAr-o4XQRFwMtOWQQLf3_XXSgLAGygvKrznusmikCfRpgkW8yM0Qsd9Q2dnJkg5SlAQ",
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Baton proteinowy GO ON $productId",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(Modifier.height(16.dp))

                DetailRow(icon = Icons.Outlined.Inventory2, label = "Ilośc", value = "15 szt.")
                DetailRow(
                    icon = Icons.Outlined.Place,
                    label = "Lokalizacja",
                    value = "Regał A, Półka 3"
                )


                DetailRow(
                    icon = Icons.Outlined.CalendarMonth,
                    label = "Data ważności",
                    value = "20.08.2025"
                )
                DetailRow(
                    icon = Icons.Outlined.Description,
                    label = "Opis",
                    value = "Pyszny baton oblany czekoladą, idealny jako przekąska po treningu."
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Makroskładniki",
                    color = Color(0x80FFFFFF),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MacroItem(
                        value = "20g",
                        label = "Białko",
                        color = CustomFrontendTheme.colors.accent,
                        Modifier.weight(1f)
                    )
                    MacroItem(
                        value = "9g",
                        label = "Tłuszcze",
                        color = CustomFrontendTheme.colors.accent,
                        Modifier.weight(1f)
                    )
                    MacroItem(
                        value = "25g",
                        label = "Węglowodany",
                        color = CustomFrontendTheme.colors.accent,
                        Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(100.dp))
            }
        },
        topBar = {
            SimpleTopBar(
                navController = navController,
                title = "Szczegóły produktu"
            )
        },
        bottomBar = {
            BottomActionBar(
                CustomFrontendTheme.colors.accent,
                CustomFrontendTheme.colors.background
            )
        },
    )

}


@Composable
fun DetailRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    CustomFrontendTheme.colors.accent.copy(alpha = 0.2f),
                    RoundedCornerShape(8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = CustomFrontendTheme.colors.accent,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, color = CustomFrontendTheme.colors.textSecondary, fontSize = 13.sp)
            Text(value, color = CustomFrontendTheme.colors.defaultText, fontSize = 16.sp)
        }
    }
}

@Composable
fun MacroItem(value: String, label: String, color: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .aspectRatio(1f)
            .background(color.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            value,
            color = CustomFrontendTheme.colors.defaultText,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Text(label, color = CustomFrontendTheme.colors.textSecondary, fontSize = 13.sp)
    }
}

@Composable
fun BottomActionBar(primaryColor: Color, darkBackground: Color) {
    Box(
        modifier = Modifier
            .background(
                Brush.verticalGradient(
                    listOf(darkBackground, Color.Transparent)
                )
            )
            .padding(16.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { /* TODO: Edycja */ },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryColor.copy(alpha = 0.2f),
                    contentColor = primaryColor
                ),
                shape = RoundedCornerShape(50)
            ) {
                Text("Edytuj produkt", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { /* TODO: Wykorzystaj */ },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryColor,
                    contentColor = CustomFrontendTheme.colors.defaultText.copy(0.7f)
                ),
                shape = RoundedCornerShape(50)
            ) {
                Icon(Icons.Outlined.AddShoppingCart, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Wykorzystaj", fontWeight = FontWeight.Bold)
            }
        }
    }
}
