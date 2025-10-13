package com.dawid.frontend.presentation.index

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Liquor
import androidx.compose.material.icons.filled.PersonPinCircle
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.presentation.Screen
import com.dawid.frontend.R
import com.dawid.frontend.api.responseModel.Inventory

@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel = HomeViewModel(),
    navController: NavController = rememberNavController()
) {
    val items = listOf(
        HomeItem(
            stringResource(R.string.inventory),
            Icons.Default.Inventory,
            { navController.navigate(route = Screen.Inventory.route) }),
        HomeItem(
            stringResource(R.string.inventory_item),
            Icons.Default.Liquor,
            { navController.navigate(route = Screen.InventoryItem.route) }
        ),
        HomeItem(
            stringResource(R.string.stats),
            Icons.Default.PieChart,
            {}
        ),
        HomeItem(
            stringResource(R.string.settings),
            Icons.Default.Settings,
            { navController.navigate(route = Screen.Setting.route) }
        ),
        HomeItem(
            stringResource(R.string.profile),
            Icons.Default.PersonPinCircle,
            {}
        ),
        HomeItem(
            stringResource(R.string.recipe),
            Icons.Default.Receipt,
            { navController.navigate(route = Screen.Recipe.route) }
        )
    )

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                text = { Text("Skanuj") },
                icon = { Icon(Icons.Default.CameraAlt, contentDescription = "Skanuj") },
                onClick = {}
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Domowy Magazyn",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(24.dp))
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
    }
}