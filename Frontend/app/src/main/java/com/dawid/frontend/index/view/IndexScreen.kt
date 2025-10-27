package com.dawid.frontend.index.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Liquor
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Egg
import androidx.compose.material.icons.outlined.LocalPizza
import androidx.compose.material.icons.outlined.OilBarrel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.Screen
import com.dawid.frontend.R
import com.dawid.frontend.index.controller.IndexItem
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.index.controller.IndexViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.WhiteText


@Composable
fun IndexScreen(
    indexViewModel: IndexViewModel = IndexViewModel(),
    navController: NavController = rememberNavController()
) {
    val recipes = listOf(
        Recipe("Sałatka z kurczakiem", "150 kcal",
            "https://lh3.googleusercontent.com/aida-public/AB6AXuBU2FR12IAAIpYPusjjiResMBGfmXN_AYAa-ZTbnecmYqJXO5cKzL6nlVEEBrMzktf4fZSSwJGUAE8s0Ze1ZGvniU7ngd9Jm7jCx7xbeKqxtQ9up-UkbOHOEsodS-s5XSxu7Z4rJF-fQRhlzIQVcRvk1uvgQ-UZ21f9i-B5P8cMkdWT0WYH-FWNUjby_hVIaOgKmoTO_EI5zcf1QMBl52vBgATzScGju3LTqSqId6w0d91JMXbzAfZ3YtTpER1XIhXIOxUyxtJ5zcDa"),
        Recipe("Pikantne curry", "450 kcal",
            "https://lh3.googleusercontent.com/aida-public/AB6AXuA-EAQ4sBt97X8ERS99VAX2LBf4M6C-4qZg4SUHGiV8lQHvIRxS1iPTmnAj8dXtLo94uKn6msAEjqFAMj8XpQL38Jve009GJ-MDwkM_7qCd58iUkCXrqyvjDNJkvuRjYiyXKGSV3CZo-Hn_HyrfyNqRMpLPg55Oll0Hh3V4hWGbG2dbJZTIphd7m62Afa0CtilJCQqY-3qDea8rtiWB17ffJpR2Vhg5vdWcHsgV2pgpr6IcLrTIsmNkOKl0y7X2rc0agWwwI-R-oXcC"),
        Recipe("Owsianka z jagodami", "300 kcal",
            "https://lh3.googleusercontent.com/aida-public/AB6AXuAQwDqQWEojZsnxi19zP2rXXt366_YF2ZH364iFUnse7WxzJQoYHIm7ffs9TBpCTtAH6TEUY1OxvpJQsw2GDQJ8UXtIX5NXNPQ7c43J2NEmdB6kxcVnYtxbsH6uLQaspJzM_usR4mk-09GAMP4hVwRczRhXdju5sqQLt_6lzdol0aT9igNvpGzDnK9tOJzBSbEtJ8ySCm3Yl86pVOQCauKoSg91skZSicbXs5uap76rjSkE-6y1LzYv14p3CiMYKIB-Zmwby_uHmPKO"),
        Recipe("Tosty z awokado", "250 kcal",
            "https://images.unsplash.com/photo-1604908176997-3b2f3b9a93d5"),
        Recipe("Smoothie truskawkowe", "180 kcal",
            "https://images.unsplash.com/photo-1572441710534-680b41d4b88e")
    )

    BaseScreen(
        primaryScreenName = stringResource(R.string.home),
        navController = navController,
        topTitle = "",
        topBar = {
            IndexTopBar { navController.navigate(Screen.Setting.route) }
        },
        content = { modifier ->
            Column(
                modifier = modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {

                // Sekcja: Makro
                Card(
                    colors = CardDefaults.cardColors(containerColor = CustomFrontendTheme.colors.itemCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Twoje makro na dziś",
                                color = CustomFrontendTheme.colors.defaultText,
                                fontWeight = FontWeight.Medium
                            )
                            Icon(
                                Icons.Outlined.ChevronRight,
                                contentDescription = null,
                                tint = CustomFrontendTheme.colors.accent.copy(0.7f)
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            MakroItem(
                                icon = Icons.Outlined.Egg,
                                label = "Białko",
                                value = "80g / 100g",
                                progress = 0.8f,
                                color = Color(0xFF3B82F6)
                            )
                            MakroItem(
                                icon = Icons.Outlined.OilBarrel,
                                label = "Tłuszcze",
                                value = "50g / 70g",
                                progress = 0.71f,
                                color = Color(0xFFFACC15)
                            )
                            MakroItem(
                                icon = Icons.Outlined.LocalPizza,
                                label = "Węgle",
                                value = "200g / 250g",
                                progress = 0.8f,
                                color = Color(0xFFEF4444)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CustomFrontendTheme.colors.accent)
                ) {
                    Text("Ustaw/Edytuj cele", color = WhiteText, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(24.dp))

                // Sekcja: Stan magazynu
                Card(
                    colors = CardDefaults.cardColors(containerColor = CustomFrontendTheme.colors.itemCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            "Stan Magazynu",
                            color = CustomFrontendTheme.colors.defaultText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Masz 3 produkty, które wkrótce się przeterminują",
                            color = CustomFrontendTheme.colors.defaultText.copy(0.7f),
                            fontSize = 14.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {},
                            colors = ButtonDefaults.buttonColors(containerColor = CustomFrontendTheme.colors.accent),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            Text("Dodaj/Skanuj", color = WhiteText)
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                RecipesSection(
                    recipes
                )
            }
        }
    )
}