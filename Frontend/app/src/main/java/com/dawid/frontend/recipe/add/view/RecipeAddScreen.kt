package com.dawid.frontend.recipe.add.view

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.dawid.frontend.recipe.add.controller.RecipeAddViewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.dawid.frontend.global.permission.PermissionDataStore
import com.dawid.frontend.global.permission.PermissionManager
import com.dawid.frontend.global.views.addViews.AddBottomBar
import com.dawid.frontend.global.views.addViews.AddImage
import com.dawid.frontend.global.views.addViews.CustomTextField
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.ui.theme.CustomFrontendTheme


@Composable
fun RecipeAddScreen(
    recipeAddViewModel: RecipeAddViewModel,
    navController: NavController,
    permissionDataStore: PermissionDataStore
) {
    val recipeAddUiState by recipeAddViewModel.recipeAddState.collectAsState()
    BaseScreen(
        navController = navController,
        primaryScreenName = "Recipe Add",
        topTitle = "Recie Add",
        content = { modifier ->
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                item {
                    AddImage(
                        recipeAddUiState.imageUri,
                        permissionDataStore
                    ){ uri ->
                        recipeAddViewModel.updateImage(uri)
                    }
                }

                item {

                    CustomTextField(
                        title = "Nazwa przepisu",
                        value = recipeAddUiState.name,
                        onValueChange = { recipeAddViewModel.updateName(it) },
                        placeholder = "Wpisz nazwę...",
                        modifier = Modifier.height(56.dp)
                    )

                }

                item {
                    CustomTextField(
                        title = "Opis / Instrukcje",
                        value = recipeAddUiState.description,
                        onValueChange = { recipeAddViewModel.updateDescription(it) },
                        placeholder = "Wpisz nazwę...",
                        modifier = Modifier.heightIn(min = 140.dp),
                        singleLine = false
                    )
                }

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
                                    // ADD screen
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

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            recipeAddUiState.ingredients.forEachIndexed { index, (name, amount) ->
                                IngredientItem(
                                    name = name,
                                    amount = amount,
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
        },
        topBar = { SimpleTopBar(navController = navController, title = "Recipe Add") },
        bottomBar = {
            AddBottomBar(title = "Save recipe", {})
        }
    )
}

@Composable
private fun IngredientItem(
    name: String,
    amount: String,
    onAmountChange: (String) -> Unit,
    onDelete: () -> Unit,
    itemBg: Color,
    textWhite: Color,
    textMuted: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(itemBg, RoundedCornerShape(8.dp))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(name, color = textWhite, modifier = Modifier.weight(1f))
        TextField(
            value = amount,
            onValueChange = onAmountChange,
            placeholder = { Text("Ilość", color = textMuted, textAlign = TextAlign.Center) },
//            colors = TextFieldDefaults.textFieldColors(
//                containerColor = sectionBg,
//                textColor = textWhite,
//                focusedIndicatorColor = primary,
//                unfocusedIndicatorColor = Color.Transparent
//            ),
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontSize = 14.sp),
            modifier = Modifier
                .width(90.dp)
                .height(36.dp)
        )
        IconButton(onClick = onDelete) {
            Icon(
                Icons.Outlined.Delete,
                contentDescription = null,
                tint = CustomFrontendTheme.colors.accent
            )
        }
    }
}