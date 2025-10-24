package com.dawid.frontend.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.presentation.account.passwordChange.PasswordChangeScreen
import com.dawid.frontend.presentation.account.passwordChange.PasswordChangeViewModel
import com.dawid.frontend.presentation.account.profilePage.AccountScreen
import com.dawid.frontend.presentation.account.profilePage.AccountViewModel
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
import com.dawid.frontend.presentation.settings.compose.SettingScreen
import com.dawid.frontend.presentation.settings.SettingsViewModel
import com.dawid.frontend.presentation.settings.SettingsViewModelFactory

@Composable
fun NavigationStack(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route,
        modifier = modifier
    ) {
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
            val context = LocalContext.current
            val viewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModelFactory(context)
            )
            SettingScreen(
                settingViewModel = viewModel,
                navController = navController
            )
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
        composable(route = Screen.Account.route) {
            val viewModel: AccountViewModel = viewModel()
            AccountScreen(viewModel, navController)
        }
        composable(route = Screen.PasswordChange.route) {
            val viewModel: PasswordChangeViewModel = viewModel()
            PasswordChangeScreen(viewModel, navController)
        }
    }
}