package com.dawid.frontend

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dawid.frontend.presentation.NavigationStack
import com.dawid.frontend.presentation.settings.SettingsViewModel
import com.dawid.frontend.presentation.settings.SettingsViewModelFactory
import com.dawid.frontend.presentation.settings.compose.SettingScreen
import com.dawid.frontend.ui.theme.FrontendTheme
import com.dawid.frontend.ui.theme.LocalFrontendColors


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppContent(context=this)
        }
    }
}

@Composable
fun AppContent(context: Context, theme: Boolean = isSystemInDarkTheme()) {
    var isDarkTheme by remember { mutableStateOf(theme) }
    val viewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModelFactory(context)
    )
    FrontendTheme(darkTheme = isDarkTheme, context=context) {
        val colors = LocalFrontendColors.current
        Surface(
            modifier = Modifier
                .fillMaxSize(),
            color = colors.background
        ) {
            SettingScreen(
                isDarkTheme = isDarkTheme,
                onThemeToggle = { isDarkTheme = !isDarkTheme },
                settingViewModel = viewModel
            )
        }

    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {

}