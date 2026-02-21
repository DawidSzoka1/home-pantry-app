package com.dawid.frontend.macro.goals.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.R
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.macro.goals.controller.MacroGoalsViewModel
import com.dawid.frontend.ui.theme.BlueAccent
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.PurpleAccent
import com.dawid.frontend.ui.theme.TealAccent
import com.dawid.frontend.ui.theme.YellowAccent

@Composable
fun MacroGoalsScreen(viewModel: MacroGoalsViewModel, navController: NavController) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val savedMessage = stringResource(R.string.goals_saved)

    LaunchedEffect(Unit) {
        viewModel.getString = { context.getString(it) }
        viewModel.loadGoals()
    }

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            snackbarHostState.showSnackbar(savedMessage)
        }
    }

    val title = stringResource(R.string.macro_goals_title)
    BaseScreen(
        navController = navController,
        primaryScreenName = title,
        topTitle = title,
        topBar = { SimpleTopBar(navController = navController, title = title) },
        content = { modifier ->
            Box(modifier = modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Main macros
                    GoalCard(
                        label = stringResource(R.string.kcal_daily),
                        value = state.calorieGoal,
                        color = PurpleAccent,
                        onChange = { viewModel.updateCalorieGoal(it) }
                    )
                    GoalCard(
                        label = stringResource(R.string.protein_goal_label),
                        value = state.proteinGoal,
                        color = BlueAccent,
                        suffix = "g",
                        onChange = { viewModel.updateProteinGoal(it) }
                    )
                    GoalCard(
                        label = stringResource(R.string.fat_goal_label),
                        value = state.fatGoal,
                        color = YellowAccent,
                        suffix = "g",
                        onChange = { viewModel.updateFatGoal(it) }
                    )
                    GoalCard(
                        label = stringResource(R.string.carbs_goal_label),
                        value = state.carbGoal,
                        color = TealAccent,
                        suffix = "g",
                        onChange = { viewModel.updateCarbGoal(it) }
                    )

                    // Extended nutriments
                    GoalCard(
                        label = stringResource(R.string.sugar_goal_label),
                        value = state.sugarGoal,
                        color = Color(0xFFE91E63),
                        suffix = "g",
                        onChange = { viewModel.updateSugarGoal(it) }
                    )
                    GoalCard(
                        label = stringResource(R.string.saturated_fat_goal_label),
                        value = state.saturatedFatGoal,
                        color = Color(0xFFFF9800),
                        suffix = "g",
                        onChange = { viewModel.updateSaturatedFatGoal(it) }
                    )
                    GoalCard(
                        label = stringResource(R.string.fiber_goal_label),
                        value = state.fiberGoal,
                        color = Color(0xFF8BC34A),
                        suffix = "g",
                        onChange = { viewModel.updateFiberGoal(it) }
                    )
                    GoalCard(
                        label = stringResource(R.string.salt_goal_label),
                        value = state.saltGoal,
                        color = Color(0xFF9E9E9E),
                        suffix = "g",
                        onChange = { viewModel.updateSaltGoal(it) }
                    )
                    GoalCard(
                        label = stringResource(R.string.sodium_goal_label),
                        value = state.sodiumGoal,
                        color = Color(0xFF607D8B),
                        suffix = "mg",
                        onChange = { viewModel.updateSodiumGoal(it) }
                    )
                    GoalCard(
                        label = stringResource(R.string.caffeine_goal_label),
                        value = state.caffeineGoal,
                        color = Color(0xFF795548),
                        suffix = "mg",
                        onChange = { viewModel.updateCaffeineGoal(it) }
                    )
                    GoalCard(
                        label = stringResource(R.string.cholesterol_goal_label),
                        value = state.cholesterolGoal,
                        color = Color(0xFFFF5722),
                        suffix = "mg",
                        onChange = { viewModel.updateCholesterolGoal(it) }
                    )

                    // Error
                    state.error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
                    }

                    // Save button
                    Button(
                        onClick = { viewModel.saveGoals() },
                        enabled = !state.isSaving,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CustomFrontendTheme.colors.accent
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.save_goals),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(64.dp))
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
                )
            }
        }
    )
}

@Composable
private fun GoalCard(
    label: String,
    value: Int,
    color: Color,
    suffix: String = "kcal",
    onChange: (Int) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CustomFrontendTheme.colors.itemCard),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                label,
                color = color,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = value.toString(),
                onValueChange = { it.toIntOrNull()?.let(onChange) },
                singleLine = true,
                suffix = {
                    Text(suffix, color = CustomFrontendTheme.colors.textSecondary, fontSize = 14.sp)
                },
                textStyle = LocalTextStyle.current.copy(
                    color = CustomFrontendTheme.colors.defaultText
                ),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = color,
                    unfocusedBorderColor = CustomFrontendTheme.colors.borderColor,
                    focusedContainerColor = CustomFrontendTheme.colors.background.copy(alpha = 0.5f),
                    unfocusedContainerColor = CustomFrontendTheme.colors.background.copy(alpha = 0.5f),
                    cursorColor = color
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
