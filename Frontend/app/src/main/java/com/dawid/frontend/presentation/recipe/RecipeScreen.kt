package com.dawid.frontend.presentation.recipe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.R
import com.dawid.frontend.presentation.global.BackButton
import com.dawid.frontend.presentation.global.CustomBottomBar
import com.dawid.frontend.presentation.inventory.InventoryCard

@Composable
fun RecipeScreen(
    recipeViewModel: RecipeViewModel,
    navController: NavController = rememberNavController()
) {
    Scaffold(
        bottomBar = {
            CustomBottomBar("Dodaj przepis", {}, {})
        },
        topBar = {
            BackButton({ navController.popBackStack() }, stringResource(R.string.recipe))
        }
    ){ innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            if (true) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Brak przepisów. Dodaj nowy za pomocą przycisku „Dodaj”.")
                }
            } else {
//                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
//                    items(inventoryState.data.size) { index ->
//                        InventoryCard(inventory = inventoryState.data[index], onClick = {})
//                    }
//                }
            }
        }
    }
}