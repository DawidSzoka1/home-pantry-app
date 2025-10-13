package com.dawid.frontend.presentation.inventory

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dawid.frontend.presentation.global.BackButton
import com.dawid.frontend.presentation.global.ScanProductButton
import com.dawid.frontend.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    inventoryViewModel: InventoryViewModel = InventoryViewModel(),
    navController: NavController = rememberNavController()
) {

    val inventoryState by inventoryViewModel.inventoryState.collectAsState()
    LaunchedEffect(Unit) {
        inventoryViewModel.loadData()
    }

    Scaffold(
        bottomBar = {
            BottomAppBar(
                actions = {
                    ScanProductButton(
                        onClick = { /* TODO: skanowanie */ },
                        modifier = Modifier.padding(start = 8.dp)
                    )
                },
                floatingActionButton = {
                    ExtendedFloatingActionButton(
                        text = { Text("Dodaj magazyn") },
                        icon = { Icon(Icons.Default.Add, contentDescription = "") },
                        onClick = { /* TODO: dodaj magazyn */ }
                    )
                }
            )
        },
        topBar = {
            BackButton({}, stringResource(R.string.inventories))

        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            if (inventoryState.data.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Brak magazynów. Dodaj nowy za pomocą przycisku „Dodaj”.")
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(inventoryState.data.size) { index ->
                        InventoryCard(inventory = inventoryState.data[index], onClick = {})
                    }
                }
            }
        }
    }
}