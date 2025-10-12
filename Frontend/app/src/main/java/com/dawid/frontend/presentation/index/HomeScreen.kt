package com.dawid.frontend.presentation.index

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
}