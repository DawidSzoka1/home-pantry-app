package com.dawid.frontend

sealed class Screen(val route: String) {
    object Args {
        var REGISTER_SUCCESS = ""
    }

    object Login : Screen("login_screen")
    object Register : Screen("register_screen")
    object Home : Screen("home_screen")
    object Inventory : Screen("inventory_screen")
    object Setting : Screen("setting_screen")
    object InventoryItem : Screen("inventory_item_screen")
    object InventoryItemAdd : Screen("inventory_item_add_screen")
    object Recipe : Screen("recipe_screen")
    object RecipeAdd : Screen("recipe_add_screen")
    object Account : Screen("account_screen")
    object PasswordChange : Screen("password_change_screen")
    object ForgotPassword : Screen("forgot_password_screen")
    object ResetPassword : Screen("reset_password_screen")
    object TermOfUse : Screen("term_of_use_screen")
    object Support : Screen("support_screen")
    object About : Screen("about_screen")
    object PrivacyPolicy : Screen("privacy_policy_screen")
    object Notification : Screen("notification_screen")
    object PrivacySettings : Screen("privacy_settings_screen")
    object DailyMacro : Screen("daily_macro_screen")
    object InventoryItemDetails : Screen("inventory_item_details_screen")
    object RecipeDetails : Screen("recipe_details_screen")
    object MacroHistory : Screen("macro_history_screen")
    object InventoryAdd : Screen("inventory_add_screen")
    object InventoryDetails : Screen("inventory_details_screen")
    object InventoryLog : Screen("inventory_log_screen")
    object Scanner : Screen("scanner_screen")
    object OpenSourceLicenses : Screen("open_source_licenses_screen")
    object SupportQuestions : Screen("support_questions_screen")
    object SupportQuestionDetail : Screen("support_question_detail_screen")
    object AddMeal : Screen("add_meal_screen")
    object MacroGoals : Screen("macro_goals_screen")
    object RecipeGenerate : Screen("recipe_generate_screen")
    object NotificationDetail : Screen("notification_detail_screen")
}
