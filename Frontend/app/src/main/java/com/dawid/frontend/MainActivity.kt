package com.dawid.frontend

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.dawid.frontend.presentation.NavigationStack
import com.dawid.frontend.presentation.login.LoginScreen
import com.dawid.frontend.ui.theme.FrontendTheme
import com.dawid.frontend.ui.theme.LocalFrontendColors


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val colors = LocalFrontendColors.current
            FrontendTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize(),
                    color = colors.background
                ) {
                    NavigationStack(modifier = Modifier.safeContentPadding())
                }

            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    FrontendTheme {
        LoginScreen()
    }
}