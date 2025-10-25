package com.dawid.frontend.privacyPolicy.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(navController: NavController) {
    val scrollState = rememberScrollState()
    BaseScreen(
        primaryScreenName = stringResource(R.string.privacy_policy),
        navController = navController,
        topTitle = stringResource(R.string.privacy_policy),
        content = {
            modifier ->
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(scrollState)
            ) {
                SectionTitle("1. Wprowadzenie")
                SectionBody("Niniejsza Polityka Prywatności określa zasady przetwarzania i ochrony danych osobowych przekazywanych przez Użytkowników w związku z korzystaniem przez nich z aplikacji mobilnej do zarządzania magazynem (\"Aplikacja\"). Dbamy o Twoją prywatność i chcemy, abyś czuł się bezpiecznie korzystając z naszych usług.")

                SectionTitle("2. Administrator Danych Osobowych")
                SectionBody("Administratorem Twoich danych osobowych jest [Nazwa Firmy], z siedzibą w [Adres Firmy], NIP: [Numer NIP]. Kontakt z administratorem jest możliwy pod adresem email: [adres email].")

                SectionTitle("3. Zakres zbieranych danych")
                BulletList(
                    listOf(
                        "Dane podane dobrowolnie przez użytkownika (np. imię, nazwisko, adres e-mail) podczas rejestracji konta.",
                        "Dane zbierane automatycznie podczas korzystania z aplikacji (np. dane o urządzeniu, adres IP, dane z zeskanowanych kodów produktów).",
                        "Dane dotyczące przepisów i składników dodawanych przez użytkownika."
                    )
                )

                SectionTitle("4. Cel przetwarzania danych")
                BulletList(
                    listOf(
                        "Świadczenia usług drogą elektroniczną w ramach Aplikacji.",
                        "Obsługi zgłoszeń i zapytań.",
                        "Analizy statystycznej i ulepszania działania Aplikacji.",
                        "Zapewnienia bezpieczeństwa Aplikacji."
                    )
                )

                SectionTitle("5. Prawa Użytkownika")
                BulletList(
                    listOf(
                        "Dostępu do swoich danych oraz otrzymania ich kopii.",
                        "Sprostowania (poprawiania) swoich danych.",
                        "Usunięcia danych.",
                        "Ograniczenia przetwarzania danych.",
                        "Wniesienia sprzeciwu wobec przetwarzania danych."
                    )
                )
                SectionBody("W celu realizacji swoich praw, skontaktuj się z nami pod adresem e-mail: privacy@example.com.")

                SectionTitle("6. Udostępnianie danych")
                SectionBody("Twoje dane osobowe mogą być udostępniane podmiotom uprawnionym do ich otrzymania na mocy obowiązujących przepisów prawa, w tym właściwym organom wymiaru sprawiedliwości.")

                SectionTitle("7. Zmiany w polityce prywatności")
                SectionBody("Zastrzegamy sobie prawo do wprowadzania zmian w polityce prywatności. O wszelkich zmianach będziemy informować poprzez komunikaty w Aplikacji lub drogą mailową.")

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Ostatnia aktualizacja: 24 maja 2024 r.",
                    color = CustomFrontendTheme.colors.textSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        },
        topBar = { SimpleTopBar(
            title = stringResource(R.string.privacy_policy),
            navController=navController
        ) },
        bottomBar = {}
    )
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        color = CustomFrontendTheme.colors.defaultText,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        modifier = Modifier.padding(bottom = 4.dp, top = 12.dp)
    )
}

@Composable
fun SectionBody(text: String) {
    Text(
        text = text,
        color = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.8f),
        fontSize = 14.sp,
        lineHeight = 20.sp,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
fun BulletList(items: List<String>) {
    Column(modifier = Modifier.padding(bottom = 8.dp)) {
        items.forEach { item ->
            Row(modifier = Modifier.padding(start = 8.dp, bottom = 4.dp)) {
                Text("• ", color = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.8f))
                Text(
                    text = item,
                    color = CustomFrontendTheme.colors.defaultText.copy(alpha = 0.8f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}