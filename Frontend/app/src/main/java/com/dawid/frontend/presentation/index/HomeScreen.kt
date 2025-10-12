package com.dawid.frontend.presentation.index

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Liquor
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController

@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel,
    navController: NavController = rememberNavController()
) {
    Text(
        text = "Witam na stronie głównej"
    )
    val items = listOf(
        HomeItem("Magazyn", Icons.Default.Inventory, {}),
        HomeItem("Produkty", Icons.Default.Liquor, {  }),
        HomeItem("Statystyki", Icons.Default.PieChart, {  }),
        HomeItem("Ustawienia", Icons.Default.Settings, {  })
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(items.size) { index ->
            val item = items[index]
            HomeIconCard(item)
        }
    }
}