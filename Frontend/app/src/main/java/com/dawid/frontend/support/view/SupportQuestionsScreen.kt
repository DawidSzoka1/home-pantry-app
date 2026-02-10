package com.dawid.frontend.support.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.support.controller.SupportViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme

/**
 * Screen displaying a list of the user's support questions.
 */
@Composable
fun SupportQuestionsScreen(
    supportViewModel: SupportViewModel,
    navController: NavController
) {
    val state by supportViewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        supportViewModel.getString = { resId -> context.getString(resId) }
        supportViewModel.loadQuestions()
    }

    BaseScreen(
        primaryScreenName = stringResource(R.string.support_my_questions),
        navController = navController,
        topTitle = stringResource(R.string.support_my_questions),
        content = { modifier ->
            when {
                state.isLoadingQuestions -> {
                    Box(
                        modifier = modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = CustomFrontendTheme.colors.accent
                        )
                    }
                }

                state.questions.isEmpty() -> {
                    Box(
                        modifier = modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.support_no_questions),
                            color = CustomFrontendTheme.colors.textSecondary,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(32.dp)
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        items(state.questions) { question ->
                            QuestionCard(
                                question = question,
                                onClick = {
                                    navController.navigate(
                                        Screen.SupportQuestionDetail.route + "/${question.id}"
                                    )
                                }
                            )
                        }
                    }
                }
            }

            if (state.error != null) {
                Text(
                    text = state.error!!,
                    color = CustomFrontendTheme.colors.accent,
                    modifier = Modifier.padding(16.dp)
                )
            }
        },
        topBar = {
            SimpleTopBar(
                title = stringResource(R.string.support_my_questions),
                navController = navController
            )
        },
        bottomBar = {}
    )
}
