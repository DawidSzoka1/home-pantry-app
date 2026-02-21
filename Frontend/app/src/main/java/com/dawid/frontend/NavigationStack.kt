package com.dawid.frontend

import android.annotation.SuppressLint
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dawid.frontend.about.view.AboutScreen
import com.dawid.frontend.passwordChange.view.PasswordChangeScreen
import com.dawid.frontend.passwordChange.controller.PasswordChangeViewModel
import com.dawid.frontend.profile.view.AccountScreen
import com.dawid.frontend.profile.controller.AccountViewModel
import com.dawid.frontend.index.view.IndexScreen
import com.dawid.frontend.index.controller.IndexViewModel
import com.dawid.frontend.inventory.view.InventoryScreen
import com.dawid.frontend.inventory.controller.InventoryViewModel
import com.dawid.frontend.inventoryItem.view.InventoryItemScreen
import com.dawid.frontend.inventoryItem.controller.InventoryItemViewModel
import com.dawid.frontend.auth.login.view.LoginScreen
import com.dawid.frontend.auth.login.controller.LoginViewModel
import com.dawid.frontend.recipe.view.RecipeScreen
import com.dawid.frontend.recipe.controller.RecipeViewModel
import com.dawid.frontend.auth.register.view.RegisterScreen
import com.dawid.frontend.auth.register.controller.RegisterViewModel
import com.dawid.frontend.forgotPassword.controller.ForgotPasswordViewModel
import com.dawid.frontend.forgotPassword.view.ForgotPasswordScreen
import com.dawid.frontend.resetPassword.controller.ResetPasswordViewModel
import com.dawid.frontend.resetPassword.view.ResetPasswordScreen
import com.dawid.frontend.global.permission.PermissionDataStore
import com.dawid.frontend.inventory.controller.InventoryAddViewModel
import com.dawid.frontend.inventory.controller.InventoryDetailsViewModel
import com.dawid.frontend.inventory.controller.InventoryLogViewModel
import com.dawid.frontend.inventory.view.InventoryAddScreen
import com.dawid.frontend.inventory.view.InventoryDetailsScreen
import com.dawid.frontend.inventory.view.InventoryLogScreen
import com.dawid.frontend.inventoryItem.add.controller.InventoryItemAddViewModel
import com.dawid.frontend.inventoryItem.add.view.InventoryItemAddScreen
import com.dawid.frontend.inventoryItem.controller.InventoryItemDetailsViewModel
import com.dawid.frontend.inventoryItem.view.InventoryItemDetailsScreen
import com.dawid.frontend.macro.daily.addMeal.controller.AddMealViewModel
import com.dawid.frontend.macro.daily.addMeal.view.AddMealScreen
import com.dawid.frontend.macro.daily.controller.DailyMacroViewModel
import com.dawid.frontend.macro.daily.view.DailyMacroScreen
import com.dawid.frontend.macro.goals.controller.MacroGoalsViewModel
import com.dawid.frontend.macro.goals.view.MacroGoalsScreen
import com.dawid.frontend.macro.history.controller.MacroHistoryViewModel
import com.dawid.frontend.macro.history.view.MacroHistoryScreen
import com.dawid.frontend.notifications.controller.NotificationsViewModel
import com.dawid.frontend.notifications.view.NotificationDetailScreen
import com.dawid.frontend.notifications.view.NotificationsScreen
import com.dawid.frontend.privacyPolicy.view.PrivacyPolicyScreen
import com.dawid.frontend.privacySettings.view.PrivacySettingsScreen
import com.dawid.frontend.recipe.add.controller.RecipeAddViewModel
import com.dawid.frontend.recipe.add.view.RecipeAddScreen
import com.dawid.frontend.recipe.controller.RecipeDetailsViewModel
import com.dawid.frontend.recipe.view.RecipeDetailsScreen
import com.dawid.frontend.scanner.controller.ScannerViewModel
import com.dawid.frontend.scanner.view.ScannerScreen
import com.dawid.frontend.settings.view.SettingScreen
import com.dawid.frontend.settings.controller.SettingsViewModel
import com.dawid.frontend.settings.controller.SettingsViewModelFactory
import com.dawid.frontend.support.controller.SupportViewModel
import com.dawid.frontend.support.view.QuestionDetailScreen
import com.dawid.frontend.support.view.SupportQuestionsScreen
import com.dawid.frontend.support.view.SupportScreen
import com.dawid.frontend.termsOfUse.view.TermsOfUseScreen
import com.dawid.frontend.openSourceLicenses.view.OpenSourceLicensesScreen
import com.dawid.frontend.recipe.generator.controller.RecipeGeneratorViewModel
import com.dawid.frontend.recipe.generator.view.RecipeGeneratorScreen

@SuppressLint("ContextCastToActivity")
@Composable
fun NavigationStack(
    modifier: Modifier = Modifier,
    permissionDataStore: PermissionDataStore,
    deepLinkResetToken: String? = null
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val activity = LocalContext.current as ComponentActivity

    LaunchedEffect(deepLinkResetToken) {
        deepLinkResetToken?.let { token ->
            navController.navigate(Screen.ResetPassword.route + "?token=$token")
        }
    }

    // Activity-scoped ViewModels — persist across navigation, data is not re-fetched
    val inventoryViewModel: InventoryViewModel = viewModel(activity)
    val recipeViewModel: RecipeViewModel = viewModel(activity)
    val inventoryItemViewModel: InventoryItemViewModel = viewModel(activity)
    val dailyMacroViewModel: DailyMacroViewModel = viewModel(activity)
    val macroHistoryViewModel: MacroHistoryViewModel = viewModel(activity)
    val supportViewModel: SupportViewModel = viewModel(activity)
    val notificationsViewModel: NotificationsViewModel = viewModel(activity)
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
            InventoryScreen(inventoryViewModel, navController)
        }
        composable(route = Screen.Setting.route) {
            val viewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModelFactory(context)
            )
            SettingScreen(
                settingViewModel = viewModel,
                navController = navController
            )
        }
        composable(route = Screen.InventoryItem.route) {
            InventoryItemScreen(inventoryItemViewModel, navController)
        }
        composable(route = Screen.Recipe.route) {
            RecipeScreen(recipeViewModel = recipeViewModel, navController)
        }
        composable(route = Screen.Account.route) {
            val viewModel: AccountViewModel = viewModel()
            AccountScreen(viewModel, navController)
        }
        composable(route = Screen.PasswordChange.route) {
            val viewModel: PasswordChangeViewModel = viewModel()
            PasswordChangeScreen(viewModel, navController)
        }
        composable(route = Screen.ForgotPassword.route) {
            val viewModel: ForgotPasswordViewModel = viewModel()
            ForgotPasswordScreen(viewModel, navController)
        }
        composable(
            route = Screen.ResetPassword.route + "?token={token}",
            arguments = listOf(navArgument("token") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val viewModel: ResetPasswordViewModel = viewModel()
            val token = backStackEntry.arguments?.getString("token")
            LaunchedEffect(token) {
                token?.let { viewModel.setToken(it) }
            }
            ResetPasswordScreen(viewModel, navController)
        }
        composable(route = Screen.TermOfUse.route) {
            TermsOfUseScreen(navController)
        }
        composable(route = Screen.Support.route) {
            SupportScreen(supportViewModel, navController)
        }
        composable(route = Screen.SupportQuestions.route) {
            SupportQuestionsScreen(supportViewModel, navController)
        }
        composable(
            route = Screen.SupportQuestionDetail.route + "/{questionId}",
            arguments = listOf(navArgument("questionId") {
                type = NavType.StringType
            })
        ) { backStackEntry ->
            val questionId = backStackEntry.arguments?.getString("questionId")?.toIntOrNull() ?: return@composable
            QuestionDetailScreen(questionId, supportViewModel, navController)
        }
        composable(route = Screen.About.route) {
            AboutScreen(navController)
        }
        composable(route = Screen.OpenSourceLicenses.route) {
            OpenSourceLicensesScreen(navController)
        }
        composable(route = Screen.PrivacyPolicy.route) {
            PrivacyPolicyScreen(navController)
        }

        composable(route = Screen.DailyMacro.route) {
            DailyMacroScreen(dailyMacroViewModel, navController)
        }

        composable(route = Screen.AddMeal.route) {
            val viewModel: AddMealViewModel = viewModel()
            val mealInventoryVM: InventoryItemViewModel = viewModel(key = "addMeal_inventory")
            val mealRecipeVM: RecipeViewModel = viewModel(key = "addMeal_recipe")
            AddMealScreen(viewModel, mealInventoryVM, mealRecipeVM, navController, permissionDataStore)
        }

        composable(route = Screen.MacroGoals.route) {
            val viewModel: MacroGoalsViewModel = viewModel()
            MacroGoalsScreen(viewModel, navController)
        }

        composable(route = Screen.Notification.route) {
            NotificationsScreen(viewModel = notificationsViewModel, navController = navController)
        }

        composable(
            route = Screen.NotificationDetail.route + "/{notificationId}",
            arguments = listOf(navArgument("notificationId") {
                type = NavType.StringType
            })
        ) { backStackEntry ->
            val notificationId = backStackEntry.arguments?.getString("notificationId")?.toIntOrNull()
                ?: return@composable
            NotificationDetailScreen(
                notificationId = notificationId,
                viewModel = notificationsViewModel,
                navController = navController
            )
        }

        composable(route = Screen.PrivacySettings.route) {
            PrivacySettingsScreen(navController)
        }

        composable(route = Screen.RecipeAdd.route) {
            val viewModel: RecipeAddViewModel = viewModel()
            RecipeAddScreen(viewModel, navController, permissionDataStore)
        }

        composable(
            route = Screen.InventoryItemAdd.route + "?barcode={barcode}&name={name}&productId={productId}&inventoryId={inventoryId}",
            arguments = listOf(
                navArgument("barcode") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("name") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("productId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("inventoryId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val viewModel: InventoryItemAddViewModel = viewModel()
            val barcode = backStackEntry.arguments?.getString("barcode")
            val name = backStackEntry.arguments?.getString("name")
            val productId = backStackEntry.arguments?.getString("productId")?.toIntOrNull()
            val inventoryId = backStackEntry.arguments?.getString("inventoryId")?.toIntOrNull()

            LaunchedEffect(barcode, inventoryId) {
                viewModel.prefillFromBarcode(barcode, name, productId)
                inventoryId?.let { viewModel.preselectInventory(it) }
            }

            InventoryItemAddScreen(viewModel, navController, permissionDataStore)
        }

        composable(
            route = Screen.InventoryItemDetails.route + "/{productId}",
            arguments = listOf(navArgument("productId") {
                type = NavType.StringType
            })
        ) { backStackEntry ->
            val viewModel: InventoryItemDetailsViewModel = viewModel()
            InventoryItemDetailsScreen(
                backStackEntry.arguments?.getString("productId")!!,
                viewModel,
                navController,
                onDataChanged = { inventoryItemViewModel.markNeedsRefresh() }
            )
        }
        composable(
            route = Screen.RecipeDetails.route + "/{recipeId}",
            arguments = listOf(
                navArgument("recipeId") {
                    type = NavType.StringType
                })
        ) { backStackEntry ->
            val viewModel: RecipeDetailsViewModel = viewModel()
            RecipeDetailsScreen(
                recipeId = backStackEntry.arguments!!.getString("recipeId")!!,
                navController = navController,
                viewModel = viewModel
            )
        }
        composable(
            route = Screen.MacroHistory.route
        ) {
            MacroHistoryScreen(viewModel = macroHistoryViewModel, navController = navController)
        }
        composable(
            route = Screen.InventoryAdd.route
        ) {
            val viewModel: InventoryAddViewModel = viewModel()
            InventoryAddScreen(navController = navController, viewModel=viewModel)
        }
        composable(route = Screen.InventoryLog.route) {
            val viewModel: InventoryLogViewModel = viewModel()
            InventoryLogScreen(viewModel = viewModel, navController = navController)
        }
        composable(
            route = Screen.InventoryDetails.route + "/{inventoryId}",
            arguments = listOf(
                navArgument("inventoryId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val viewModel: InventoryDetailsViewModel = viewModel()
            InventoryDetailsScreen(navController = navController, viewModel=viewModel)
        }

        composable(
            route = Screen.Scanner.route,
        ) {
            val viewModel: ScannerViewModel = viewModel()
            ScannerScreen(navController, permissionDataStore, viewModel)
        }

        composable(route = Screen.RecipeGenerate.route) {
            val viewModel: RecipeGeneratorViewModel = viewModel()
            RecipeGeneratorScreen(viewModel = viewModel, navController = navController)
        }
    }

}