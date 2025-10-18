package com.dawid.frontend.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.presentation.index.IndexScreen
import com.dawid.frontend.presentation.index.IndexViewModel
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
fun NavigationStack(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Screen.Login.route, modifier=modifier) {
        composable(route = Screen.Login.route) {
            val viewModel: LoginViewModel = viewModel()
            LoginScreen(viewModel, navController)
        }
        composable(route = Screen.Register.route) {
            val viewModel: RegisterViewModel = viewModel()
            RegisterScreen(viewModel, navController)
        }
        composable(route = Screen.Home.route) {
            val viewModel: IndexViewModel = viewModel()
            IndexScreen(viewModel, navController)
        }

        composable(route = Screen.Inventory.route) {
            val viewModel: InventoryViewModel = viewModel()
            InventoryScreen(viewModel, navController)
        }
        composable(route = Screen.Setting.route) {
            val viewModel: SettingViewModel = viewModel()
            SettingScreen(viewModel, navController)
        }
        composable(route = Screen.InventoryItem.route) {
            val viewModel: InventoryItemViewModel = viewModel()
            InventoryItemScreen(

                viewModel, navController
            )
        }
        composable(route = Screen.Recipe.route) {
            val viewModel: RecipeViewModel = viewModel()
            RecipeScreen(viewModel, navController)
        }
    }
}