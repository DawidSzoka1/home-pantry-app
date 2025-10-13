package com.dawid.frontend.presentation

import androidx.lifecycle.ViewModel
import com.dawid.frontend.presentation.index.HomeViewModel
import com.dawid.frontend.presentation.inventory.InventoryViewModel
import com.dawid.frontend.presentation.inventoryItem.InventoryItemViewModel
import com.dawid.frontend.presentation.login.LoginViewModel
import com.dawid.frontend.presentation.recipe.RecipeViewModel
import com.dawid.frontend.presentation.register.RegisterViewModel
import com.dawid.frontend.presentation.settings.SettingViewModel

sealed class Screen(val route: String, val viewModel: ViewModel? = null) {
    object Login : Screen("login_screen", LoginViewModel())
    object Register : Screen("register_screen", RegisterViewModel())
    object Home : Screen("home_screen", HomeViewModel())
    object Inventory : Screen("inventory_screen", InventoryViewModel())
    object Setting : Screen("setting_screen", SettingViewModel())
    object InventoryItem : Screen("inventory_item_screen", InventoryItemViewModel())
    object Recipe : Screen("recipe_screen", RecipeViewModel())
}
