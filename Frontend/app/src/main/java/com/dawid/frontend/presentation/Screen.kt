package com.dawid.frontend.presentation

import androidx.lifecycle.ViewModel
import com.dawid.frontend.presentation.index.HomeViewModel
import com.dawid.frontend.presentation.login.LoginViewModel
import com.dawid.frontend.presentation.register.RegisterViewModel

sealed class Screen(val route: String, val viewModel: ViewModel? = null) {
    object Login: Screen("login_screen", LoginViewModel())
    object Register: Screen("register_screen", RegisterViewModel())

    object Home: Screen("home_screen", HomeViewModel())
}
