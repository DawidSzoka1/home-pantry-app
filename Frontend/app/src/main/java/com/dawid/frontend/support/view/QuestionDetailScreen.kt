package com.dawid.frontend.support.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.R
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.support.controller.SupportViewModel
import com.dawid.frontend.support.service.Answer
import com.dawid.frontend.ui.theme.CustomFrontendTheme

/**
 * Screen showing details of a single support question with its answers.
 */
@Composable
fun QuestionDetailScreen(
    questionId: Int,
    supportViewModel: SupportViewModel,
    navController: NavController
) {
    val state by supportViewModel.state.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    LaunchedEffect(questionId) {
        supportViewModel.getString = { resId -> context.getString(resId) }
        supportViewModel.loadQuestionDetail(questionId)
    }

    BaseScreen(
        primaryScreenName = stringResource(R.string.support_question_detail),
        navController = navController,
        topTitle = stringResource(R.string.support_question_detail),
        content = { modifier ->
            when {
                state.isLoadingDetail -> {
                    Box(
                        modifier = modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = CustomFrontendTheme.colors.accent
                        )
                    }
                }

                state.selectedQuestion != null -> {
                    val question = state.selectedQuestion!!
                    Column(
                        modifier = modifier
                            .verticalScroll(scrollState)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        // Status and type
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusBadge(status = question.status)
                            TypeBadge(type = question.type)
                        }

                        Spacer(Modifier.height(12.dp))

                        // Question message card
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    CustomFrontendTheme.colors.itemCard,
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Outlined.Person,
                                    contentDescription = null,
                                    tint = CustomFrontendTheme.colors.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${question.firstName} ${question.lastName}",
                                    color = CustomFrontendTheme.colors.defaultText,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                                Spacer(Modifier.weight(1f))
                                Text(
                                    text = formatDate(question.createdAt),
                                    color = CustomFrontendTheme.colors.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = question.message,
                                color = CustomFrontendTheme.colors.defaultText,
                                fontSize = 15.sp,
                                lineHeight = 22.sp
                            )
                        }

                        Spacer(Modifier.height(20.dp))

                        // Answers section
                        if (!question.answers.isNullOrEmpty()) {
                            SectionTitle(stringResource(R.string.support_answers))

                            question.answers.forEach { answer ->
                                AnswerCard(answer = answer)
                                Spacer(Modifier.height(8.dp))
                            }
                        } else {
                            Text(
                                text = stringResource(R.string.support_no_answers),
                                color = CustomFrontendTheme.colors.textSecondary,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }

                state.error != null -> {
                    Box(
                        modifier = modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = state.error!!,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        },
        topBar = {
            SimpleTopBar(
                title = stringResource(R.string.support_question_detail),
                navController = navController
            )
        },
        bottomBar = {}
    )
}

/**
 * Card displaying an admin answer.
 */
@Composable
fun AnswerCard(answer: Answer) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                CustomFrontendTheme.colors.accent.copy(alpha = 0.08f),
                RoundedCornerShape(12.dp)
            )
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Outlined.AdminPanelSettings,
                contentDescription = null,
                tint = CustomFrontendTheme.colors.accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = answer.adminUsername,
                color = CustomFrontendTheme.colors.accent,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = formatDate(answer.createdAt),
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 12.sp
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = answer.message,
            color = CustomFrontendTheme.colors.defaultText,
            fontSize = 15.sp,
            lineHeight = 22.sp
        )
    }
}
