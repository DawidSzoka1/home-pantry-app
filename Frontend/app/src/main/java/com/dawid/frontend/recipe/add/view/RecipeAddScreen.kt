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
    val context = LocalContext.current
    val permissionGranted by permissionDataStore.imagePermissionGranted.collectAsState(initial = false)

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { recipeAddViewModel.updateImage(it) }
    }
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
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                2.dp,
                                CustomFrontendTheme.colors.accent,
                                RoundedCornerShape(12.dp)
                            )
                            .padding(vertical = 40.dp, horizontal = 24.dp)
                    ) {
                        Text(
                            "Dodaj zdjęcie przepisu",
                            color = CustomFrontendTheme.colors.defaultText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            "Kliknij, aby przesłać lub zrobić zdjęcie",
                            color = CustomFrontendTheme.colors.textSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                        )
                        if (recipeAddUiState.imageUri != null) {
                            AsyncImage(
                                model = recipeAddUiState.imageUri,
                                contentDescription = "Podgląd zdjęcia",
                                modifier = Modifier
                                    .size(180.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        2.dp,
                                        CustomFrontendTheme.colors.accent.copy(alpha = 0.5f),
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentScale = ContentScale.Crop
                            )

                            Text(
                                "Kliknij przycisk, aby zmienić zdjęcie",
                                color = CustomFrontendTheme.colors.textSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 8.dp)
                            )

                            Spacer(Modifier.height(20.dp))
                        }
                        Button(
                            onClick = {
                                if (permissionGranted && PermissionManager.hasImagePermission(
                                        context
                                    )
                                ) {
                                    imagePicker.launch("image/*")
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Brak uprawnień do zdjęć",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CustomFrontendTheme.colors.itemCard),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(40.dp)
                        ) {
                            Icon(
                                Icons.Outlined.AddAPhoto,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = CustomFrontendTheme.colors.defaultText
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Dodaj zdjęcie",
                                color = CustomFrontendTheme.colors.defaultText,
                                fontWeight = FontWeight.Bold
                            )
                        }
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