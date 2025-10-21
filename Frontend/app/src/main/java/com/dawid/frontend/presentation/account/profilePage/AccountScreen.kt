package com.dawid.frontend.presentation.account.profilePage

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.presentation.Screen
import com.dawid.frontend.presentation.global.screen.BaseScreen
import com.dawid.frontend.presentation.global.topBar.SimpleTopBar
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    accountViewModel: AccountViewModel,
    navController: NavController = rememberNavController()
) {

    var firstName by remember { mutableStateOf(TextFieldValue("Jan")) }
    var lastName by remember { mutableStateOf(TextFieldValue("Kowalski")) }
    var email by remember { mutableStateOf(TextFieldValue("jan.kowalski@example.com")) }

    BaseScreen(
        primaryScreenName = "",
        navController = navController,
        topTitle = "Konto",
        topBar = {
            SimpleTopBar(
                navController = navController,
                title = "Konto"
            )
        },
        bottomBar = {
            Column {
                Button(
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CustomFrontendTheme.colors.accent)
                ) {
                    Text(
                        "Zapisz zmiany",
                        color = CustomFrontendTheme.colors.defaultText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))

                TextButton(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                    Icon(
                        Icons.AutoMirrored.Outlined.Logout,
                        contentDescription = "Wyloguj",
                        tint = Color.Red
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Wyloguj", color = Color.Red, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(24.dp))
            }
        },
        content = { modifier ->
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(CustomFrontendTheme.colors.background)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    "Jan Kowalski",
                    color = CustomFrontendTheme.colors.defaultText,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("jan.kowalski@example.com", color = Color.Gray, fontSize = 14.sp)

                Spacer(Modifier.height(32.dp))


                AccountField(
                    "Imię",
                    firstName,
                    onValueChange = { firstName = it },
                    CustomFrontendTheme.colors.itemCard,
                    CustomFrontendTheme.colors.defaultText,
                    CustomFrontendTheme.colors.accent
                )
                AccountField(
                    "Nazwisko",
                    lastName,
                    onValueChange = { lastName = it },
                    CustomFrontendTheme.colors.itemCard,
                    CustomFrontendTheme.colors.defaultText,
                    CustomFrontendTheme.colors.accent
                )
                AccountField(
                    "Adres e-mail",
                    email,
                    onValueChange = { email = it },
                    CustomFrontendTheme.colors.itemCard,
                    CustomFrontendTheme.colors.defaultText,
                    CustomFrontendTheme.colors.accent
                )

                Spacer(Modifier.height(32.dp))

                AccountActionItem(
                    icon = Icons.Outlined.Lock,
                    label = "Zmień hasło",
                    textColor = CustomFrontendTheme.colors.defaultText,
                    background = CustomFrontendTheme.colors.itemCard,
                    onClick = {navController.navigate(Screen.PasswordChange.route)}
                )
                AccountActionItem(
                    icon = Icons.Outlined.PrivacyTip,
                    label = "Zarządzanie prywatnością",
                    textColor = CustomFrontendTheme.colors.defaultText,
                    background = CustomFrontendTheme.colors.itemCard,
                    onClick = {}
                )

                Spacer(Modifier.height(32.dp))
            }
        }
    )
}
