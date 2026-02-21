package com.dawid.frontend.inventoryItem.view

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.layout.ContentScale
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.dawid.frontend.R
import com.dawid.frontend.global.views.list.ImageWithFallback
import com.dawid.frontend.global.views.list.ImageType
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.inventoryItem.controller.AllergenDto
import com.dawid.frontend.inventoryItem.controller.ExpiryStatus
import com.dawid.frontend.inventoryItem.controller.InventoryItem
import com.dawid.frontend.inventoryItem.controller.InventoryItemDetailsState
import com.dawid.frontend.inventoryItem.controller.InventoryItemDetailsViewModel
import com.dawid.frontend.inventoryItem.controller.NutrimentsDto
import com.dawid.frontend.inventoryItem.controller.ProductDto
import com.dawid.frontend.inventoryItem.controller.getExpiryStatus
import com.dawid.frontend.macro.MealType
import com.dawid.frontend.macro.daily.addMeal.view.NutritionPreviewCard
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.ErrorRed
import com.dawid.frontend.ui.theme.SuccessGreen
import com.dawid.frontend.ui.theme.WarningOrange
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import org.threeten.bp.LocalDate
import org.threeten.bp.format.DateTimeFormatter
import org.threeten.bp.temporal.ChronoUnit

@Composable
fun InventoryItemDetailsScreen(
    productId: String,
    viewModel: InventoryItemDetailsViewModel,
    navController: NavController,
    onDataChanged: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    var itemToDelete by remember { mutableStateOf<InventoryItem?>(null) }

    LaunchedEffect(productId) {
        viewModel.getString = { resId -> context.getString(resId) }
        viewModel.onDataChanged = onDataChanged
        productId.toIntOrNull()?.let { viewModel.loadProductDetails(it) }
    }

    // Navigate back when last instance is deleted
    LaunchedEffect(state.deleteSuccessNoInstances) {
        if (state.deleteSuccessNoInstances) {
            viewModel.clearDeleteSuccessNoInstances()
            navController.popBackStack()
        }
    }

    // Close use-product sheet on success
    LaunchedEffect(state.useProductSuccess) {
        if (state.useProductSuccess) {
            viewModel.dismissUseProduct()
        }
    }

    // Delete confirmation dialog
    if (itemToDelete != null) {
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            containerColor = CustomFrontendTheme.colors.itemCard,
            titleContentColor = CustomFrontendTheme.colors.defaultText,
            textContentColor = CustomFrontendTheme.colors.textSecondary,
            icon = {
                Icon(
                    Icons.Outlined.Delete,
                    contentDescription = null,
                    tint = ErrorRed,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = { Text(stringResource(R.string.delete_item_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.delete_item_message,
                        formatQuantity(itemToDelete!!.quantity),
                        itemToDelete!!.unitOfMeasure ?: ""
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val item = itemToDelete!!
                        val deleteMsg = context.getString(R.string.item_deleted_success)
                        itemToDelete = null
                        productId.toIntOrNull()?.let { pid ->
                            item.id?.let { viewModel.deleteInstance(it, pid, deleteMsg) }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ErrorRed,
                        contentColor = Color.White
                    ),
                    enabled = !state.isDeleting
                ) {
                    if (state.isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(stringResource(R.string.delete))
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) {
                    Text(
                        stringResource(R.string.cancel),
                        color = CustomFrontendTheme.colors.textSecondary
                    )
                }
            }
        )
    }

    BaseScreen(
        navController = navController,
        content = { modifier ->
            when {
                state.isLoading -> {
                    Box(
                        modifier = modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = CustomFrontendTheme.colors.accent)
                    }
                }

                state.error != null && state.product == null -> {
                    Box(
                        modifier = modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = state.error!!,
                                color = ErrorRed,
                                modifier = Modifier.padding(16.dp)
                            )
                            Button(onClick = {
                                productId.toIntOrNull()?.let { viewModel.loadProductDetails(it) }
                            }) {
                                Text(stringResource(R.string.try_again))
                            }
                        }
                    }
                }

                state.product != null -> {
                    Column(
                        modifier = modifier.verticalScroll(scrollState)
                    ) {
                        ProductHeader(product = state.product!!)
                        ProductInfoSection(product = state.product!!)
                        NutrimentsSection(nutriments = state.product!!.nutriments)
                        AllergensSection(allergens = state.product!!.allergens)
                        BatchesSection(
                            state = state,
                            onDeleteClick = { item -> itemToDelete = item }
                        )
                        ConversionsSection(conversions = state.product!!.conversions)
                        Spacer(Modifier.height(100.dp))
                    }
                }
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
                primaryColor = CustomFrontendTheme.colors.accent,
                darkBackground = CustomFrontendTheme.colors.background,
                onUseClick = { viewModel.showUseProduct() }
            )
        }
    )

    // Use product bottom sheet
    if (state.showUseProductSheet) {
        UseProductSheet(
            state = state,
            onDismiss = { viewModel.dismissUseProduct() },
            onAmountChange = { viewModel.updateUseProductAmount(it) },
            onUnitChange = { viewModel.selectUseProductUnit(it) },
            onMealTypeChange = { viewModel.updateUseProductMealType(it) },
            onInstanceChange = { viewModel.selectUseProductInstance(it) },
            onSubmit = { viewModel.submitUseProduct(context.getString(R.string.product_used_success)) }
        )
    }
}

// ─── Product header with image gallery ───────────────────────────────────────

@Composable
private fun ProductHeader(product: ProductDto) {
    Spacer(Modifier.height(16.dp))

    val allImages: List<Pair<String?, String>> = buildList {
        if (!product.imageUrl.isNullOrEmpty()) add(product.imageUrl to "front")
        product.additionalImages.forEach { add(it.imageUrl to it.imageType) }
    }

    if (allImages.size > 1) {
        val pagerState = rememberPagerState { allImages.size }
        val context = LocalContext.current

        Column {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) { page ->
                val (imageUrl, imageType) = allImages[page]
                val typeLabel = when (imageType) {
                    "front"     -> stringResource(R.string.image_type_front)
                    "back"      -> stringResource(R.string.image_type_back)
                    "nutrition" -> stringResource(R.string.image_type_nutrition)
                    "label"     -> stringResource(R.string.image_type_label)
                    else        -> stringResource(R.string.image_type_other)
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CustomFrontendTheme.colors.itemCard),
                    contentAlignment = Alignment.Center
                ) {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = product.displayName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                        loading = {
                            CircularProgressIndicator(
                                color = CustomFrontendTheme.colors.accent,
                                modifier = Modifier.size(40.dp),
                                strokeWidth = 2.dp
                            )
                        }
                    )
                    // Image type badge (bottom-left overlay)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                            .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = typeLabel,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Page indicator dots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                allImages.indices.forEach { index ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .size(if (pagerState.currentPage == index) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (pagerState.currentPage == index)
                                    CustomFrontendTheme.colors.accent
                                else
                                    CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.4f)
                            )
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CustomFrontendTheme.colors.itemCard),
            contentAlignment = Alignment.Center
        ) {
            ImageWithFallback(
                imageUrl = allImages.firstOrNull()?.first,
                contentDescription = product.displayName,
                size = 250.dp,
                shape = RoundedCornerShape(16.dp),
                imageType = ImageType.PRODUCT
            )
        }
        Spacer(Modifier.height(16.dp))
    }

    Text(
        text = product.displayName,
        color = CustomFrontendTheme.colors.defaultText,
        fontSize = 26.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 16.dp)
    )

    if (!product.brand.isNullOrBlank()) {
        Text(
            text = product.brand!!,
            color = CustomFrontendTheme.colors.textSecondary,
            fontSize = 16.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
        )
    }
}

// ─── Product info rows ──────────────────────────────────────────────────────

@Composable
private fun ProductInfoSection(product: ProductDto) {
    Spacer(Modifier.height(8.dp))

    if (!product.barcode.isNullOrBlank()) {
        DetailRow(
            icon = Icons.Outlined.QrCode,
            label = stringResource(R.string.barcode),
            value = product.barcode!!
        )
    }

    if (!product.quantity.isNullOrBlank() && product.quantity != "unknown") {
        DetailRow(
            icon = Icons.Outlined.Scale,
            label = stringResource(R.string.details_package),
            value = product.quantity!!
        )
    }

    if (product.servingSize != null && product.servingSize > 0) {
        DetailRow(
            icon = Icons.Outlined.Restaurant,
            label = stringResource(R.string.details_serving_size),
            value = "${product.servingSize.toInt()}${product.servingSizeUnit ?: "g"}"
        )
    }
}

// ─── Nutriments section ─────────────────────────────────────────────────────

@Composable
private fun NutrimentsSection(nutriments: NutrimentsDto?) {
    if (nutriments == null) return

    Text(
        text = stringResource(R.string.macronutrients),
        color = CustomFrontendTheme.colors.textSecondary,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )

    // Main macros row
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MacroItem(
            value = "${nutriments.calories?.toInt() ?: 0}",
            label = stringResource(R.string.calories),
            unit = "kcal",
            color = CustomFrontendTheme.colors.accent,
            modifier = Modifier.weight(1f)
        )
        MacroItem(
            value = "${nutriments.protein?.toInt() ?: 0}",
            label = stringResource(R.string.protein_label),
            unit = "g",
            color = CustomFrontendTheme.colors.accent,
            modifier = Modifier.weight(1f)
        )
        MacroItem(
            value = "${nutriments.fat?.toInt() ?: 0}",
            label = stringResource(R.string.fats_label),
            unit = "g",
            color = CustomFrontendTheme.colors.accent,
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(Modifier.height(8.dp))

    // Secondary macros row
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MacroItem(
            value = "${nutriments.carbohydrates?.toInt() ?: 0}",
            label = stringResource(R.string.carbohydrates_label),
            unit = "g",
            color = CustomFrontendTheme.colors.accent,
            modifier = Modifier.weight(1f)
        )
        MacroItem(
            value = "${nutriments.sugar?.toInt() ?: 0}",
            label = stringResource(R.string.details_sugar),
            unit = "g",
            color = CustomFrontendTheme.colors.accent,
            modifier = Modifier.weight(1f)
        )
        MacroItem(
            value = "${nutriments.fiber?.toInt() ?: 0}",
            label = stringResource(R.string.details_fiber),
            unit = "g",
            color = CustomFrontendTheme.colors.accent,
            modifier = Modifier.weight(1f)
        )
    }

    // NutriScore and NOVA
    if (nutriments.nutriscoreGrade != null || nutriments.novaGroup != null) {
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            nutriments.nutriscoreGrade?.let { grade ->
                NutriScoreBadge(grade = grade)
            }
            nutriments.novaGroup?.let { group ->
                NovaBadge(group = group)
            }
        }
    }
}

@Composable
private fun NutriScoreBadge(grade: String) {
    val color = when (grade.lowercase()) {
        "a" -> SuccessGreen
        "b" -> Color(0xFF85BB2F)
        "c" -> WarningOrange
        "d" -> Color(0xFFE67E00)
        "e" -> ErrorRed
        else -> CustomFrontendTheme.colors.textSecondary
    }
    Row(
        modifier = Modifier
            .background(color.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "NutriScore: ",
            color = CustomFrontendTheme.colors.textSecondary,
            fontSize = 13.sp
        )
        Text(
            text = grade.uppercase(),
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}

@Composable
private fun NovaBadge(group: Int) {
    val color = when (group) {
        1 -> SuccessGreen
        2 -> Color(0xFF85BB2F)
        3 -> WarningOrange
        4 -> ErrorRed
        else -> CustomFrontendTheme.colors.textSecondary
    }
    Row(
        modifier = Modifier
            .background(color.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "NOVA: ",
            color = CustomFrontendTheme.colors.textSecondary,
            fontSize = 13.sp
        )
        Text(
            text = "$group",
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}

// ─── Allergens section ──────────────────────────────────────────────────────

@Composable
private fun AllergensSection(allergens: List<AllergenDto>?) {
    Spacer(Modifier.height(16.dp))

    if (allergens.isNullOrEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(CustomFrontendTheme.colors.itemCard, RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.Info,
                    contentDescription = null,
                    tint = CustomFrontendTheme.colors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.details_allergens),
                    color = CustomFrontendTheme.colors.textSecondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.allergens_no_info),
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 14.sp
            )
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(ErrorRed.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    tint = ErrorRed,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.details_allergens),
                    color = ErrorRed,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
            Spacer(Modifier.height(8.dp))
            allergens.forEach { allergen ->
                Text(
                    text = "• ${allergen.name ?: ""}",
                    color = CustomFrontendTheme.colors.defaultText,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}

// ─── Batches section (grouped by warehouse) ──────────────────────────────────

@Composable
private fun BatchesSection(
    state: InventoryItemDetailsState,
    onDeleteClick: (InventoryItem) -> Unit
) {
    if (state.instances.isEmpty()) return

    var expanded by remember { mutableStateOf(true) }

    Spacer(Modifier.height(16.dp))

    Column(Modifier.padding(16.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded },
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
                contentDescription = null,
                tint = CustomFrontendTheme.colors.accent.copy(alpha = 0.7f),
                modifier = Modifier.size(28.dp)
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
            exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.groupedByWarehouse.forEach { (inventoryId, items) ->
                    val warehouseName = state.getInventoryName(inventoryId)
                    val iconName = state.getInventoryIcon(inventoryId)
                    val icon = when (iconName) {
                        "kitchen" -> Icons.Default.Kitchen
                        else -> Icons.Default.Inventory2
                    }
                    val totalQty = items.sumOf { it.quantity }

                    WarehouseGroup(
                        icon = icon,
                        warehouseName = warehouseName,
                        totalQuantity = totalQty,
                        items = items,
                        onDeleteClick = onDeleteClick
                    )
                }
            }
        }
    }
}

@Composable
private fun WarehouseGroup(
    icon: ImageVector,
    warehouseName: String,
    totalQuantity: Double,
    items: List<InventoryItem>,
    onDeleteClick: (InventoryItem) -> Unit
) {
    var expanded by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CustomFrontendTheme.colors.itemCard)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CustomFrontendTheme.colors.background)
                .clickable { expanded = !expanded }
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
                    text = "$warehouseName (${formatQuantity(totalQuantity)})",
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                contentDescription = null,
                tint = CustomFrontendTheme.colors.accent.copy(alpha = 0.7f),
                modifier = Modifier.size(28.dp)
            )
        }

        // Items
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
            exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut()
        ) {
            Column {
                items.forEach { item ->
                    BatchItem(item = item, onDeleteClick = { onDeleteClick(item) })
                    if (item != items.last()) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = CustomFrontendTheme.colors.borderColor.copy(alpha = 0.3f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BatchItem(item: InventoryItem, onDeleteClick: () -> Unit) {
    val expiryStatus = getExpiryStatus(item.expirationDate)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${formatQuantity(item.quantity)} ${item.unitOfMeasure ?: ""}".trim(),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                if (item.expirationDate != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (expiryStatus != ExpiryStatus.OK) {
                            Icon(
                                Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (expiryStatus == ExpiryStatus.EXPIRED) ErrorRed else WarningOrange,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = formatDateDisplay(item.expirationDate),
                            color = when (expiryStatus) {
                                ExpiryStatus.EXPIRED -> ErrorRed
                                ExpiryStatus.EXPIRING_SOON -> WarningOrange
                                ExpiryStatus.OK -> CustomFrontendTheme.colors.textSecondary
                            },
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            item.createdAt?.let { createdAt ->
                Text(
                    text = stringResource(R.string.added_on, formatDateDisplay(createdAt.substring(0, 10))),
                    color = CustomFrontendTheme.colors.textSecondary,
                    fontSize = 12.sp
                )
            }
        }

        IconButton(onClick = onDeleteClick) {
            Icon(
                Icons.Outlined.Delete,
                contentDescription = stringResource(R.string.delete),
                tint = ErrorRed.copy(alpha = 0.7f),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

// ─── Conversions section ────────────────────────────────────────────────────

@Composable
private fun ConversionsSection(conversions: Map<String, Double>?) {
    if (conversions.isNullOrEmpty()) return

    Spacer(Modifier.height(8.dp))

    Column(Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = stringResource(R.string.details_units),
            color = CustomFrontendTheme.colors.textSecondary,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CustomFrontendTheme.colors.itemCard, RoundedCornerShape(12.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            conversions.forEach { (unitName, weight) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "1 $unitName",
                        color = CustomFrontendTheme.colors.defaultText,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "${formatQuantity(weight)}g",
                        color = CustomFrontendTheme.colors.textSecondary,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

// ─── Shared components ──────────────────────────────────────────────────────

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
fun MacroItem(value: String, label: String, unit: String, color: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .aspectRatio(1f)
            .background(color.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "$value$unit",
            color = CustomFrontendTheme.colors.defaultText,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Text(label, color = CustomFrontendTheme.colors.textSecondary, fontSize = 12.sp)
    }
}

@Composable
fun BottomActionBar(primaryColor: Color, darkBackground: Color, onUseClick: () -> Unit = {}) {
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
                onClick = { },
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
                onClick = onUseClick,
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

// ─── Utilities ───────────────────────────────────────────────────────────────

private fun formatDateDisplay(dateStr: String): String {
    return try {
        val date = LocalDate.parse(dateStr)
        date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
    } catch (e: Exception) {
        dateStr
    }
}

@SuppressLint("DefaultLocale")
private fun formatQuantity(qty: Double): String {
    return if (qty == qty.toLong().toDouble()) {
        qty.toLong().toString()
    } else {
        String.format("%.1f", qty)
    }
}

// ─── Use Product Sheet ──────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UseProductSheet(
    state: InventoryItemDetailsState,
    onDismiss: () -> Unit,
    onAmountChange: (String) -> Unit,
    onUnitChange: (String) -> Unit,
    onMealTypeChange: (MealType) -> Unit,
    onInstanceChange: (Int?) -> Unit,
    onSubmit: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CustomFrontendTheme.colors.itemCard,
        dragHandle = { BottomSheetDefaults.DragHandle(color = CustomFrontendTheme.colors.textSecondary) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            // Header
            Text(
                text = state.product?.displayName ?: "",
                color = CustomFrontendTheme.colors.defaultText,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Amount input
            OutlinedTextField(
                value = state.useProductAmount,
                onValueChange = onAmountChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.amount_unit_label, state.useProductUnit)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CustomFrontendTheme.colors.accent,
                    unfocusedBorderColor = CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.3f),
                    focusedTextColor = CustomFrontendTheme.colors.defaultText,
                    unfocusedTextColor = CustomFrontendTheme.colors.defaultText,
                    focusedLabelColor = CustomFrontendTheme.colors.accent,
                    unfocusedLabelColor = CustomFrontendTheme.colors.textSecondary
                )
            )

            // Unit picker
            if (state.useProductAvailableUnits.size > 1) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    stringResource(R.string.unit_label),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.useProductAvailableUnits.keys.forEach { unit ->
                        FilterChip(
                            selected = state.useProductUnit == unit,
                            onClick = { onUnitChange(unit) },
                            label = { Text(unit, fontSize = 13.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CustomFrontendTheme.colors.accent,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Meal type selector
            Text(
                stringResource(R.string.select_meal_type),
                color = CustomFrontendTheme.colors.defaultText,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MealType.entries.forEach { mealType ->
                    val label = when (mealType) {
                        MealType.BREAKFAST -> stringResource(R.string.meal_breakfast)
                        MealType.LUNCH -> stringResource(R.string.meal_lunch)
                        MealType.DINNER -> stringResource(R.string.meal_dinner)
                        MealType.SNACK -> stringResource(R.string.meal_snack)
                    }
                    FilterChip(
                        selected = state.useProductMealType == mealType,
                        onClick = { onMealTypeChange(mealType) },
                        label = { Text(label, fontSize = 12.sp) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CustomFrontendTheme.colors.accent,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // Inventory instance selector
            if (state.instances.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    stringResource(R.string.deduct_from_inventory),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                // No deduction option
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onInstanceChange(null) }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = state.useProductSelectedInstanceId == null,
                        onClick = { onInstanceChange(null) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = CustomFrontendTheme.colors.accent
                        )
                    )
                    Text(
                        stringResource(R.string.no_deduction),
                        color = CustomFrontendTheme.colors.textSecondary,
                        fontSize = 14.sp
                    )
                }

                state.instances.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onInstanceChange(item.id) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = state.useProductSelectedInstanceId == item.id,
                            onClick = { onInstanceChange(item.id) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = CustomFrontendTheme.colors.accent
                            )
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${formatQuantity(item.quantity)} ${item.unitOfMeasure ?: "g"}",
                                color = CustomFrontendTheme.colors.defaultText,
                                fontSize = 14.sp
                            )
                            if (!item.expirationDate.isNullOrBlank()) {
                                Text(
                                    "${stringResource(R.string.expires)}: ${formatDateDisplay(item.expirationDate)}",
                                    color = CustomFrontendTheme.colors.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Nutrition preview
            Text(
                stringResource(R.string.nutrition_preview),
                color = CustomFrontendTheme.colors.defaultText,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            NutritionPreviewCard(
                calories = state.useProductPreviewCalories,
                protein = state.useProductPreviewProtein,
                fat = state.useProductPreviewFat,
                carbs = state.useProductPreviewCarbs
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Submit button
            Button(
                onClick = onSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !state.isUseProductSubmitting && state.useProductAmount.toDoubleOrNull() != null && (state.useProductAmount.toDoubleOrNull() ?: 0.0) > 0,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CustomFrontendTheme.colors.accent
                )
            ) {
                if (state.isUseProductSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.logging_meal))
                } else {
                    Text(
                        stringResource(R.string.log_meal),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Error
            state.error?.let { error ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = error,
                    color = ErrorRed,
                    fontSize = 13.sp
                )
            }
        }
    }
}
