package com.dawid.frontend.recipe.add.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.global.permission.PermissionDataStore
import com.dawid.frontend.global.views.addViews.AddBottomBar
import com.dawid.frontend.global.views.addViews.AddImage
import com.dawid.frontend.global.views.addViews.CustomTextField
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.recipe.add.controller.RecipeAddViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun RecipeAddScreen(
    recipeAddViewModel: RecipeAddViewModel,
    navController: NavController,
    permissionDataStore: PermissionDataStore
) {
    // Stan UI z ViewModelu
    val recipeAddUiState by recipeAddViewModel.recipeAddState.collectAsState()

    // Lokalny stan do kontroli wyświetlania dialogu dodawania składnika
    var showSearchDialog by remember { mutableStateOf(false) }
    var showEditBottomSheet by remember { mutableStateOf(false) }

    BaseScreen(
        navController = navController,
        primaryScreenName = "Recipe Add",
        topTitle = "Dodaj Przepis",
        content = { modifier ->
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // 1. ZDJĘCIE (Bez zmian)
                item {
                    AddImage(
                        recipeAddUiState.imageUri,
                        permissionDataStore
                    ) { uri ->
                        recipeAddViewModel.updateImage(uri)
                    }
                }

                // 2. NAZWA
                item {
                    CustomTextField(
                        title = "Nazwa przepisu",
                        value = recipeAddUiState.name,
                        onValueChange = { recipeAddViewModel.updateName(it) },
                        placeholder = "Np. Spaghetti Carbonara",
                        modifier = Modifier.height(56.dp)
                    )
                }

                // 3. CZAS I PORCJE (Nowe pola: cook_time_minutes i usage)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Czas
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Czas (min)",
                                color = CustomFrontendTheme.colors.defaultText,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            OutlinedTextField(
                                value = recipeAddUiState.cookTime, // Zakładam, że w State jest to String
                                onValueChange = { recipeAddViewModel.updateCookTime(it) },
                                placeholder = { Text("Np. 45", color = CustomFrontendTheme.colors.textSecondary) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CustomFrontendTheme.colors.accent,
                                    unfocusedBorderColor = CustomFrontendTheme.colors.itemCard,
                                    focusedTextColor = CustomFrontendTheme.colors.defaultText,
                                    unfocusedTextColor = CustomFrontendTheme.colors.defaultText,
                                    cursorColor = CustomFrontendTheme.colors.accent
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Porcje (Usage)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Ilość porcji",
                                color = CustomFrontendTheme.colors.defaultText,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            OutlinedTextField(
                                value = recipeAddUiState.usage, // Zakładam, że w State jest to String
                                onValueChange = { recipeAddViewModel.updateUsage(it) },
                                placeholder = { Text("Np. 4", color = CustomFrontendTheme.colors.textSecondary) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CustomFrontendTheme.colors.accent,
                                    unfocusedBorderColor = CustomFrontendTheme.colors.itemCard,
                                    focusedTextColor = CustomFrontendTheme.colors.defaultText,
                                    unfocusedTextColor = CustomFrontendTheme.colors.defaultText,
                                    cursorColor = CustomFrontendTheme.colors.accent
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // 4. OPIS
                item {
                    CustomTextField(
                        title = "Opis / Instrukcje",
                        value = recipeAddUiState.description,
                        onValueChange = { recipeAddViewModel.updateDescription(it) },
                        placeholder = "Opisz krok po kroku jak przygotować potrawę...",
                        modifier = Modifier.heightIn(min = 140.dp),
                        singleLine = false
                    )
                }

                // 5. OPUBLIKUJ (Nowe pole: is_published)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CustomFrontendTheme.colors.itemCard, RoundedCornerShape(8.dp))
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Opublikuj przepis",
                            color = CustomFrontendTheme.colors.defaultText,
                            fontWeight = FontWeight.Medium
                        )
                        Switch(
                            checked = recipeAddUiState.isPublished,
                            onCheckedChange = { recipeAddViewModel.updateIsPublished(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CustomFrontendTheme.colors.accent,
                                checkedTrackColor = CustomFrontendTheme.colors.accent.copy(alpha = 0.5f)
                            )
                        )
                    }
                }

                // 6. SKŁADNIKI
                item {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Składniki",
                                color = CustomFrontendTheme.colors.defaultText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Button(
                                onClick = {
                                    showSearchDialog = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CustomFrontendTheme.colors.itemCard),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Add,
                                    contentDescription = null,
                                    tint = CustomFrontendTheme.colors.defaultText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "Dodaj składnik",
                                    color = CustomFrontendTheme.colors.defaultText,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // Lista składników
                        if (recipeAddUiState.ingredients.isEmpty()) {
                            Text(
                                "Brak dodanych składników",
                                color = CustomFrontendTheme.colors.textSecondary,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                recipeAddUiState.ingredients.forEachIndexed { index, ingredient ->
                                    IngredientItem(
                                        name = ingredient.name,
                                        amount = ingredient.amount,
                                        unit = ingredient.unit,
                                        onAmountChange = { new ->
                                            recipeAddViewModel.changeAmount(index, new)
                                        },
                                        onDelete = { recipeAddViewModel.deleteIngredient(index) },
                                        itemBg = CustomFrontendTheme.colors.itemCard,
                                        textWhite = CustomFrontendTheme.colors.defaultText,
                                        textMuted = CustomFrontendTheme.colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // DIALOG DODAWANIA SKŁADNIKA
            if (showSearchDialog) {
                SearchIngredientDialog(
                    viewModel = recipeAddViewModel,
                    onDismiss = { showSearchDialog = false },
                    onProductSelected = { product ->
                        // Wybrano produkt z listy:
                        recipeAddViewModel.selectProductForAddition(product) // Ustaw stan w VM
                        showSearchDialog = false // Zamknij szukajkę
                        showEditBottomSheet = true // Otwórz edytor dolny
                    }
                )
            }

        // 2. BOTTOM SHEET EDYCJI
            if (showEditBottomSheet) {
                AddIngredientBottomSheet(
                    viewModel = recipeAddViewModel,
                    onDismiss = { showEditBottomSheet = false },
                    onConfirm = { productId, name, amount, unit ->
                        recipeAddViewModel.addIngredient(productId, name, amount, unit)
                        showEditBottomSheet = false
                        recipeAddViewModel.clearSelection() // Czyścimy po dodaniu
                    }
                )
            }
        },
        topBar = { SimpleTopBar(navController = navController, title = "Dodaj Przepis") },
        bottomBar = {
            AddBottomBar(title = "Zapisz przepis", { recipeAddViewModel.save() })
        }
    )
}
