package com.dawid.frontend.recipe.generator.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Warehouse
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.global.IconMapper
import com.dawid.frontend.inventory.responseModel.Inventory
import com.dawid.frontend.recipe.generator.controller.RecipeGeneratorViewModel
import com.dawid.frontend.recipe.view.RecipeItemCard
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeGeneratorScreen(
    viewModel: RecipeGeneratorViewModel,
    navController: NavController
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.getString = { context.getString(it) }
        viewModel.loadInventories()
    }

    Scaffold(
        containerColor = CustomFrontendTheme.colors.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.recipe_generator_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = null,
                            tint = CustomFrontendTheme.colors.defaultText
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CustomFrontendTheme.colors.itemCard,
                    titleContentColor = CustomFrontendTheme.colors.defaultText
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Section 1: Inventory selection
            InventorySelectionSection(
                inventories = state.inventories,
                selectedIds = state.selectedInventoryIds,
                isLoading = state.isLoadingInventories,
                onSelectAll = { viewModel.selectAll() },
                onToggle = { id -> viewModel.toggleInventory(id) }
            )

            HorizontalDivider(color = CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.2f))

            // Section 2: Recipe count
            RecipeCountSection(
                count = state.count,
                onCountChange = { viewModel.setCount(it) }
            )

            HorizontalDivider(color = CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.2f))

            // Section 3: Only-makeable toggle
            OnlyMakeableSection(
                onlyMakeable = state.onlyMakeable,
                onToggle = { viewModel.toggleOnlyMakeable() }
            )

            HorizontalDivider(color = CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.2f))

            // Section 4: Generate button
            Button(
                onClick = { viewModel.generate() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !state.isGenerating && !state.isLoadingInventories,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CustomFrontendTheme.colors.accent,
                    contentColor = Color.White
                )
            ) {
                if (state.isGenerating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.generating))
                } else {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(R.string.generate),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Error
            state.error?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp
                )
            }

            // Section 4: Results
            if (state.hasGenerated) {
                HorizontalDivider(color = CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.2f))
                ResultsSection(
                    recipes = state.recipes,
                    recipeCount = state.count,
                    inventoryProductCount = state.inventoryProductCount,
                    totalCandidates = state.totalCandidates,
                    isFallback = state.isFallback,
                    navController = navController,
                    onRegenerate = { viewModel.generate() },
                    isGenerating = state.isGenerating
                )
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InventorySelectionSection(
    inventories: List<Inventory>,
    selectedIds: Set<Int>,
    isLoading: Boolean,
    onSelectAll: () -> Unit,
    onToggle: (Int) -> Unit
) {
    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val allSelected = selectedIds.isEmpty()
    val summaryText = when {
        isLoading -> stringResource(R.string.loading)
        allSelected -> stringResource(R.string.all_inventories)
        selectedIds.size == 1 -> inventories.firstOrNull { it.id in selectedIds }?.name
            ?: stringResource(R.string.all_inventories)
        else -> stringResource(R.string.inventories_selected_count, selectedIds.size)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(R.string.select_inventories),
            color = CustomFrontendTheme.colors.defaultText,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CustomFrontendTheme.colors.itemCard)
                .border(
                    width = 1.5.dp,
                    color = if (!allSelected) CustomFrontendTheme.colors.accent
                            else CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(12.dp)
                )
                .clickable(enabled = !isLoading) { showSheet = true }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = CustomFrontendTheme.colors.accent,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        Icons.Outlined.Warehouse,
                        contentDescription = null,
                        tint = if (!allSelected) CustomFrontendTheme.colors.accent
                               else CustomFrontendTheme.colors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    summaryText ?: stringResource(R.string.all_inventories),
                    color = if (!allSelected) CustomFrontendTheme.colors.accent
                            else CustomFrontendTheme.colors.defaultText,
                    fontWeight = if (!allSelected) FontWeight.SemiBold else FontWeight.Normal,
                    fontSize = 15.sp
                )
            }
            Icon(
                Icons.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = CustomFrontendTheme.colors.textSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = sheetState,
            containerColor = CustomFrontendTheme.colors.itemCard,
            contentColor = CustomFrontendTheme.colors.defaultText
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 32.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.select_inventories),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = CustomFrontendTheme.colors.defaultText
                    )
                    IconButton(onClick = { showSheet = false }) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = null,
                            tint = CustomFrontendTheme.colors.defaultText
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // All inventories row
                InventorySheetRow(
                    icon = { Icon(Icons.Outlined.Warehouse, contentDescription = null, modifier = Modifier.size(20.dp), tint = it) },
                    label = stringResource(R.string.all_inventories),
                    isSelected = allSelected,
                    onClick = {
                        onSelectAll()
                        showSheet = false
                    }
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 4.dp),
                    color = CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.15f)
                )

                // Individual inventories
                inventories.forEach { inventory ->
                    val isSelected = inventory.id != null && inventory.id in selectedIds
                    InventorySheetRow(
                        icon = {
                            Icon(
                                imageVector = IconMapper.getIconByName(inventory.iconName),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = it
                            )
                        },
                        label = inventory.name,
                        isSelected = isSelected,
                        onClick = { inventory.id?.let { onToggle(it) } }
                    )
                }
            }
        }
    }
}

@Composable
private fun InventorySheetRow(
    icon: @Composable (tint: Color) -> Unit,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (isSelected) CustomFrontendTheme.colors.accent.copy(alpha = 0.10f)
                else Color.Transparent
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            icon(
                if (isSelected) CustomFrontendTheme.colors.accent
                else CustomFrontendTheme.colors.textSecondary
            )
            Spacer(Modifier.width(12.dp))
            Text(
                label,
                color = if (isSelected) CustomFrontendTheme.colors.accent
                        else CustomFrontendTheme.colors.defaultText,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                fontSize = 15.sp
            )
        }
        if (isSelected) {
            Icon(
                Icons.Default.Check,
                contentDescription = null,
                tint = CustomFrontendTheme.colors.accent,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun OnlyMakeableSection(
    onlyMakeable: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                stringResource(R.string.only_show_makeable),
                color = CustomFrontendTheme.colors.defaultText,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
            Spacer(Modifier.height(2.dp))
            Text(
                stringResource(R.string.only_show_makeable_hint),
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 12.sp
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = onlyMakeable,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = CustomFrontendTheme.colors.accent
            )
        )
    }
}

@Composable
private fun RecipeCountSection(
    count: Int,
    onCountChange: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            stringResource(R.string.recipe_count),
            color = CustomFrontendTheme.colors.defaultText,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(1, 2, 3, 5).forEach { n ->
                FilterChip(
                    selected = count == n,
                    onClick = { onCountChange(n) },
                    label = {
                        Text(
                            n.toString(),
                            fontWeight = if (count == n) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CustomFrontendTheme.colors.accent,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }
    }
}

@Composable
private fun ResultsSection(
    recipes: List<com.dawid.frontend.recipe.Recipe>,
    recipeCount: Int,
    inventoryProductCount: Int,
    totalCandidates: Int,
    isFallback: Boolean,
    navController: NavController,
    onRegenerate: () -> Unit,
    isGenerating: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (recipes.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CustomFrontendTheme.colors.itemCard)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = CustomFrontendTheme.colors.textSecondary,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    stringResource(R.string.no_recipes_generated),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
                Text(
                    stringResource(R.string.no_recipes_generated_hint),
                    color = CustomFrontendTheme.colors.textSecondary,
                    fontSize = 13.sp
                )
            }
        } else {
            if (isFallback) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(18.dp).padding(top = 1.dp)
                    )
                    Text(
                        stringResource(R.string.recipes_fallback_warning),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontSize = 13.sp
                    )
                }
            }

            Text(
                stringResource(
                    R.string.generated_summary,
                    recipes.size,
                    inventoryProductCount,
                    totalCandidates
                ),
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 13.sp
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CustomFrontendTheme.colors.itemCard)
            ) {
                recipes.forEach { recipe ->
                    RecipeItemCard(
                        recipe = recipe,
                        onClick = { recipeId ->
                            navController.navigate(Screen.RecipeDetails.route + "/$recipeId")
                        }
                    )
                }
            }
        }

        OutlinedButton(
            onClick = onRegenerate,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            enabled = !isGenerating,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = CustomFrontendTheme.colors.accent
            )
        ) {
            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.regenerate))
        }
    }
}
