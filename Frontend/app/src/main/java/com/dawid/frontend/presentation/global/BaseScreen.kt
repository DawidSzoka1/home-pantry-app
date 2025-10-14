package com.dawid.frontend.presentation.global

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BaseScreen(
    addTitle: String,
    addAction: () -> Unit,
    scanAction: () -> Unit,
    navController: NavController,
    topTitle: String,
    content: @Composable (Modifier) -> Unit,
) {
    Scaffold(
        topBar = {
            BackButton({ navController.popBackStack() }, topTitle)
        },
        bottomBar = {
            CustomBottomBar(addTitle, addAction, scanAction)
        }
    ) { innerPadding ->
        content(Modifier.padding(innerPadding))
    }
}