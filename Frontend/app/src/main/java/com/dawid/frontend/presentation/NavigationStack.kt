package com.dawid.frontend.presentation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.presentation.index.HomeScreen
import com.dawid.frontend.presentation.index.HomeViewModel
import com.dawid.frontend.presentation.inventory.InventoryScreen
import com.dawid.frontend.presentation.inventory.InventoryViewModel
import com.dawid.frontend.presentation.inventoryItem.InventoryItemScreen
import com.dawid.frontend.presentation.inventoryItem.InventoryItemViewModel
import com.dawid.frontend.presentation.login.LoginScreen
import com.dawid.frontend.presentation.login.LoginViewModel
import com.dawid.frontend.presentation.recipe.RecipeScreen
import com.dawid.frontend.presentation.recipe.RecipeViewModel
import com.dawid.frontend.presentation.register.RegisterScreen
import com.dawid.frontend.presentation.register.RegisterViewModel
import com.dawid.frontend.presentation.settings.SettingScreen
import com.dawid.frontend.presentation.settings.SettingViewModel

@Composable
fun NavigationStack() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Screen.Login.route) {
        composable(route = Screen.Login.route) {
            LoginScreen(Screen.Login.viewModel as LoginViewModel, navController)
        }
        composable(route = Screen.Register.route) {
            RegisterScreen(Screen.Register.viewModel as RegisterViewModel, navController)
        }
        composable(route = Screen.Home.route) {
            HomeScreen(Screen.Home.viewModel as HomeViewModel, navController)
        }

        composable(route = Screen.Inventory.route) {
            InventoryScreen(Screen.Inventory.viewModel as InventoryViewModel, navController)
        }
        composable(route = Screen.Setting.route) {
            SettingScreen(Screen.Setting.viewModel as SettingViewModel, navController)
        }
        composable(route = Screen.InventoryItem.route) {
            InventoryItemScreen(
                Screen.InventoryItem.viewModel as InventoryItemViewModel,
                navController
            )
        }
        composable(route = Screen.Recipe.route) {
            RecipeScreen(Screen.Recipe.viewModel as RecipeViewModel, navController)
        }
    }
}