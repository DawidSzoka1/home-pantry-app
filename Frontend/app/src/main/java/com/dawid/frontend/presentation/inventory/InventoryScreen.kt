package com.dawid.frontend.presentation.inventory

import android.util.Log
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dawid.frontend.presentation.global.BackButton
import com.dawid.frontend.R
import com.dawid.frontend.presentation.global.BaseScreen
import com.dawid.frontend.presentation.global.CustomBottomBar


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
    BaseScreen(
        addTitle = stringResource(R.string.inventory_add),
        addAction = {},
        scanAction = {},
        navController = navController,
        topTitle = stringResource(R.string.inventories),
    ) {modifier ->
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                if (inventoryState.data.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.inventory_empty))
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(
                            items = inventoryState.data,
                            key = { it.name }
                        ) { inventory ->
                            InventoryCard(inventory = inventory, onClick = {})
                        }
                    }
                }
            }
        }
}