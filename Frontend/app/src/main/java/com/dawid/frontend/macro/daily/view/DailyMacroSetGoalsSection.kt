package com.dawid.frontend.macro.daily.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.R
import com.dawid.frontend.macro.daily.controller.DailyMacroState
import com.dawid.frontend.macro.daily.controller.DailyMacroViewModel
import com.dawid.frontend.ui.theme.BlueAccent
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.PurpleAccent
import com.dawid.frontend.ui.theme.TealAccent
import com.dawid.frontend.ui.theme.WhiteText
import com.dawid.frontend.ui.theme.YellowAccent

@Composable
fun DailyMacroSetGoalsSection(
    dailyMacroUiState: DailyMacroState,
    dailyMacroViewModel: DailyMacroViewModel
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CustomFrontendTheme.colors.itemCard),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.set_daily_goals),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(onClick = {}) {
                    Icon(
                        Icons.Outlined.Edit,
                        contentDescription = "Edytuj",
                        tint = CustomFrontendTheme.colors.accent
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    stringResource(R.string.kcal_daily),
                    color = PurpleAccent,
                    fontWeight = FontWeight.Medium
                )
                OutlinedTextField(
                    value = dailyMacroUiState.calorieGoal.toString(),
                    onValueChange = {
                        it.toIntOrNull()?.let { v ->
                            dailyMacroViewModel.updateState {
                                copy(
                                    calorieGoal = v,
                                    caloriesProgress = totalCalories.toFloat() / v
                                )
                            }
                        }
                    },
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(color = CustomFrontendTheme.colors.defaultText),
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .fillMaxWidth()
                        .background(
                            CustomFrontendTheme.colors.itemCard,
                            RoundedCornerShape(8.dp)
                        ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CustomFrontendTheme.colors.accent,
                        unfocusedBorderColor = Color.Transparent,
                        cursorColor = CustomFrontendTheme.colors.accent
                    )
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DailyMacroGoalInput(
                    stringResource(R.string.protein),
                    dailyMacroUiState.proteinGoal,
                    BlueAccent
                ) {
                    it.let { v ->
                        dailyMacroViewModel.updateState {
                            copy(proteinGoal = v)
                        }
                    }
                }
                DailyMacroGoalInput(
                    stringResource(R.string.fat),
                    dailyMacroUiState.fatGoal,
                    YellowAccent
                ) {
                    it.let { v ->
                        dailyMacroViewModel.updateState {
                            copy(fatGoal = v)
                        }
                    }
                }
                DailyMacroGoalInput(
                    stringResource(R.string.carbohydrates),
                    dailyMacroUiState.carbGoal,
                    TealAccent
                ) {
                    it.let { v ->
                        dailyMacroViewModel.updateState {
                            copy(carbGoal = v)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { /* TODO: save to backend */ },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CustomFrontendTheme.colors.itemCard,
                    contentColor = WhiteText
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = "Save",
                    tint = CustomFrontendTheme.colors.accent
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.save_goals),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.Bold
                )
            }
        }

    }
}


@Composable
fun DailyMacroGoalInput(label: String, value: Int, color: Color, onChange: (Int) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = color, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        OutlinedTextField(
            value = value.toString(),
            onValueChange = { it.toIntOrNull()?.let(onChange) },
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(
                color = CustomFrontendTheme.colors.defaultText,
                fontSize = 14.sp
            ),
            modifier = Modifier
                .padding(top = 4.dp)
                .width(90.dp)
                .background(CustomFrontendTheme.colors.itemCard, RoundedCornerShape(8.dp)),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CustomFrontendTheme.colors.accent,
                unfocusedBorderColor = Color.Transparent,
                cursorColor = CustomFrontendTheme.colors.accent
            )
        )
    }
}
