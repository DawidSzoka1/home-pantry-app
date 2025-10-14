package com.dawid.frontend.presentation.global.screen

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.dawid.frontend.presentation.global.BackButton
import com.dawid.frontend.presentation.global.CustomBottomBar


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BaseScreen(
    addTitle: String? = null,
    addAction: () -> Unit = {},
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
            if(addTitle != null) {
                CustomBottomBar(addTitle, addAction, scanAction)
            }
        }
    ) { innerPadding ->
        content(Modifier.padding(innerPadding))
    }
}