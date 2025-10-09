package com.dawid.frontend

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.dawid.frontend.presentation.NavigationStack
import com.dawid.frontend.presentation.login.LoginScreen
import com.dawid.frontend.presentation.login.LoginViewModel
import com.dawid.frontend.presentation.register.RegisterScreen
import com.dawid.frontend.presentation.register.RegisterViewModel
import com.dawid.frontend.ui.theme.FrontendTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FrontendTheme {
                NavigationStack()
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    FrontendTheme {
        NavigationStack()
    }
}