package com.dawid.frontend.presentation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.presentation.index.HomeScreen
import com.dawid.frontend.presentation.index.HomeViewModel
import com.dawid.frontend.presentation.login.LoginScreen
import com.dawid.frontend.presentation.login.LoginViewModel
import com.dawid.frontend.presentation.register.RegisterScreen
import com.dawid.frontend.presentation.register.RegisterViewModel

@Composable
fun NavigationStack() {
    val navController = rememberNavController()
    NavHost(navController=navController, startDestination = Screen.Login.route) {
        composable(route = Screen.Login.route) {
            LoginScreen(Screen.Login.viewModel as LoginViewModel, navController)
        }
        composable(route = Screen.Register.route) {
            RegisterScreen(Screen.Register.viewModel as RegisterViewModel, navController)
        }
        composable (route = Screen.Home.route) {
            HomeScreen(Screen.Home.viewModel as HomeViewModel, navController)
        }
    }
}