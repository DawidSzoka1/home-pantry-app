package com.dawid.frontend.inventoryItem.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.inventoryItem.controller.InventoryItemDetailsViewModel
import com.dawid.frontend.ui.theme.CustomDarkColorSchema
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.WarningOrange
import com.dawid.frontend.R
import androidx.compose.ui.res.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryItemDetailsScreen(
    productId: String,
    viewModel: InventoryItemDetailsViewModel,
    navController: NavController
) {
    val itemState by viewModel.itemState.collectAsState()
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
                DetailRow(
                    icon = Icons.Outlined.Description,
                    label = stringResource(R.string.description),
                    value = "Pyszny baton oblany czekoladą, idealny jako przekąska po treningu."
                )

                Spacer(Modifier.height(16.dp))
                ProductBatchesSection()

                Text(
                    text = stringResource(R.string.macronutrients),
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
                        label = stringResource(R.string.protein_label),
                        color = CustomFrontendTheme.colors.accent,
                        Modifier.weight(1f)
                    )
                    MacroItem(
                        value = "9g",
                        label = stringResource(R.string.fats_label),
                        color = CustomFrontendTheme.colors.accent,
                        Modifier.weight(1f)
                    )
                    MacroItem(
                        value = "25g",
                        label = stringResource(R.string.carbohydrates_label),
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
                title = stringResource(R.string.product_details)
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
fun ProductBatchesSection() {
    var expanded by remember { mutableStateOf(true) }
    val collapseText = stringResource(R.string.collapse)
    val expandText = stringResource(R.string.expand)
    Column(Modifier.padding(16.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(enabled = true) { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.batches_locations),
                color = CustomFrontendTheme.colors.textSecondary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                contentDescription = if (expanded) collapseText else expandText,
                tint = CustomFrontendTheme.colors.accent.copy(alpha = 0.7f),
                modifier = Modifier.size(28.dp)
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
            exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                WarehouseItem(
                    icon = Icons.Default.Inventory2,
                    name = "Magazyn Główny (8 szt.)",
                    qty = "8 szt.",
                    expiry = "20.08.2025",
                    added = "01.06.2024",
                    warning = false
                )
                WarehouseItem(
                    icon = Icons.Default.Kitchen,
                    name = "Spiżarnia (7 szt.)",
                    qty = "7 szt.",
                    expiry = "15.12.2024",
                    added = "10.11.2023",
                    warning = true
                )
            }
        }

    }
}

@Composable
fun WarehouseItem(
    icon: ImageVector,
    name: String,
    qty: String,
    expiry: String,
    added: String,
    modifier: Modifier = Modifier,
    warning: Boolean = false
) {
    var expanded by remember { mutableStateOf(true) }
    val collapseText = stringResource(R.string.collapse)
    val expandText = stringResource(R.string.expand)
    val addedOnText = stringResource(R.string.added_on, added)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CustomFrontendTheme.colors.itemCard)
    ) {
        // header (przycisk rozwijający)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CustomFrontendTheme.colors.background)
                .clickable(enabled = true) { expanded = !expanded }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CustomFrontendTheme.colors.accent.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = CustomFrontendTheme.colors.accent,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Text(
                    text = name,
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp
                )
            }

            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                contentDescription = if (expanded) collapseText else expandText,
                tint = CustomFrontendTheme.colors.accent.copy(alpha = 0.7f),
                modifier = Modifier.size(28.dp)
            )
        }

        // zawartość rozwijalna
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
            exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .background(Color.Transparent)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        qty,
                        color = CustomFrontendTheme.colors.defaultText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    if (warning) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Default.Warning,
                                contentDescription = stringResource(R.string.warning),
                                tint = WarningOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(expiry, color = WarningOrange, fontSize = 14.sp)
                        }
                    } else {
                        Text(
                            expiry,
                            color = CustomFrontendTheme.colors.textSecondary,
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    addedOnText,
                    color = CustomFrontendTheme.colors.textSecondary,
                    fontSize = 12.sp
                )
            }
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
                Text(stringResource(R.string.edit_product), fontWeight = FontWeight.Bold)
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
                Text(stringResource(R.string.use_product), fontWeight = FontWeight.Bold)
            }
        }
    }
}
