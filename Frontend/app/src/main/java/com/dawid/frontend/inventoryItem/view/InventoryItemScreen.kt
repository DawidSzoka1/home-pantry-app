package com.dawid.frontend.inventoryItem.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.R
import com.dawid.frontend.inventoryItem.controller.InventoryItemViewModel

@Composable
fun InventoryItemScreen(
    inventoryItemViewModel: InventoryItemViewModel,
    navController: NavController = rememberNavController()
) {

    BaseScreen(
        primaryScreenName = stringResource(R.string.inventory_item),
        topTitle = stringResource(R.string.inventory_item_add),
        navController = navController,
        content = { modifier ->
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                if (true) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.inventory_item_empty))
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
    )
}