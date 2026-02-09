package com.dawid.frontend.index.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.dawid.frontend.Screen
import com.dawid.frontend.R
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.index.controller.IndexViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.WhiteText


@Composable
fun IndexScreen(
    indexViewModel: IndexViewModel,
    navController: NavController = rememberNavController()
) {
    val context = LocalContext.current
    val state by indexViewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        indexViewModel.getString = { context.getString(it) }
        indexViewModel.loadData()
    }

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

                MacroSection()

                Spacer(Modifier.height(24.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = CustomFrontendTheme.colors.itemCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            stringResource(R.string.stock_status),
                            color = CustomFrontendTheme.colors.defaultText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            stringResource(R.string.products_expiring_soon, 3),
                            color = CustomFrontendTheme.colors.defaultText.copy(0.7f),
                            fontSize = 14.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {},
                            colors = ButtonDefaults.buttonColors(containerColor = CustomFrontendTheme.colors.accent),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            Text(stringResource(R.string.add_or_scan), color = WhiteText)
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                RecipesSection(
                    recipes = state.recommendations,
                    isLoading = state.isLoadingRecommendations,
                    navController = navController
                )
            }
        }
    )
}
