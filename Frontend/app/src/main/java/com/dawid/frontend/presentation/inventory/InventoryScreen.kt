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
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dawid.frontend.api.responseModel.Inventory

@Composable
fun InventoryScreen(
    inventoryViewModel: InventoryViewModel = InventoryViewModel(),
    navController: NavController = rememberNavController()
) {
    val warehouses = listOf(
        Inventory( "Kuchnia", "Parter"),
        Inventory( "Spiżarnia", "Piwnica"),
        Inventory( "Garaż", "Zewnętrzny budynek"),
        Inventory( "Lodówka", "Kuchnia")
    )

    val inventoryState by inventoryViewModel.inventoryState.collectAsState()
    Scaffold(

        floatingActionButton = {
            ExtendedFloatingActionButton(
                text = { Text("Dodaj magazyn") },
                icon = { Icon(Icons.Default.Add, contentDescription = "Dodaj") },
                onClick = {}
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            if (warehouses.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Brak magazynów. Dodaj nowy za pomocą przycisku „Dodaj”.")
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(warehouses.size) { index  ->
                        InventoryCard(inventory = warehouses[index], onClick = {})
                    }
                }
            }
        }
    }
}