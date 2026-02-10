package com.dawid.frontend.support.view

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TypeSpecimen
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.global.views.genericTextFields.OutlinedTextFieldWithIcon
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.support.controller.SupportViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme

/**
 * Main support screen with FAQ, contact info, form, and link to questions list.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportScreen(
    supportViewModel: SupportViewModel,
    navController: NavController
) {
    val scrollState = rememberScrollState()
    val state by supportViewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        supportViewModel.getString = { resId -> context.getString(resId) }
    }

    val typeOptions = listOf(
        "GEN" to stringResource(R.string.support_type_general),
        "BUG" to stringResource(R.string.support_type_bug),
        "FEA" to stringResource(R.string.support_type_feature),
        "ACC" to stringResource(R.string.support_type_account),
        "OTH" to stringResource(R.string.support_type_other)
    )

    val selectedTypeLabel = typeOptions.find { it.first == state.selectedType }?.second
        ?: stringResource(R.string.support_type_general)

    val successMessage = stringResource(R.string.support_send_success)
    LaunchedEffect(state.sendSuccess) {
        if (state.sendSuccess) {
            Toast.makeText(context, successMessage, Toast.LENGTH_SHORT).show()
            supportViewModel.clearSendSuccess()
        }
    }

    BaseScreen(
        primaryScreenName = stringResource(R.string.support_title),
        navController = navController,
        topTitle = stringResource(R.string.support_title),
        content = { modifier ->
            Column(
                modifier = modifier
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {

                SectionTitle("FAQ")

                FaqItem(
                    question = stringResource(R.string.product_faq_question),
                    answer = stringResource(R.string.product_faq_answer)
                )

                FaqItem(
                    question = stringResource(R.string.recipe_faq_question),
                    answer = stringResource(R.string.recipe_faq_answer)
                )

                FaqItem(
                    question = stringResource(R.string.login_faq_question),
                    answer = stringResource(R.string.login_faq_answer)
                )

                Spacer(modifier = Modifier.height(24.dp))
                SectionTitle(stringResource(R.string.support_contact))

                ContactRow(
                    icon = Icons.Outlined.Phone,
                    label = "+48 123 456 789",
                    description = stringResource(R.string.support_contact_description),
                    onActionClick = {}
                )

                ContactRow(
                    icon = Icons.Outlined.MailOutline,
                    label = "wsparcie@magazyn.app",
                    description = "",
                    onActionClick = {}
                )

                Spacer(modifier = Modifier.height(24.dp))

                // My Questions button
                SectionTitle(stringResource(R.string.support_my_questions))
                OutlinedButton(
                    onClick = { navController.navigate(Screen.SupportQuestions.route) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = CustomFrontendTheme.colors.accent
                    ),
                    border = ButtonDefaults.outlinedButtonBorder(enabled = true)
                ) {
                    Icon(
                        Icons.Outlined.QuestionAnswer,
                        contentDescription = null,
                        tint = CustomFrontendTheme.colors.accent
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(R.string.support_view_questions),
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Support form
                SectionTitle(stringResource(R.string.support_form_title))

                OutlinedTextFieldWithIcon(
                    value = state.firstName,
                    onValueChange = { supportViewModel.onFirstNameChange(it) },
                    placeholder = stringResource(R.string.first_name),
                    isError = false,
                    errorMessage = "",
                    label = "",
                    icon = Icons.Default.Person,
                    spaceUp = false
                )

                OutlinedTextFieldWithIcon(
                    value = state.lastName,
                    onValueChange = { supportViewModel.onLastNameChange(it) },
                    placeholder = stringResource(R.string.last_name),
                    isError = false,
                    errorMessage = "",
                    label = "",
                    icon = Icons.Default.Person
                )

                OutlinedTextFieldWithIcon(
                    value = state.email,
                    onValueChange = { supportViewModel.onEmailChange(it) },
                    placeholder = stringResource(R.string.e_mail),
                    isError = false,
                    errorMessage = "",
                    label = "",
                    icon = Icons.Default.Email
                )

                // Type dropdown
                var expanded by remember { mutableStateOf(false) }

                Box {
                    OutlinedTextFieldWithIcon(
                        value = selectedTypeLabel,
                        onValueChange = { },
                        label = "",
                        placeholder = "",
                        icon = Icons.Default.TypeSpecimen,
                        trailingIcon = {
                            IconButton(onClick = { expanded = !expanded }) {
                                Icon(
                                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                    contentDescription = null,
                                    tint = CustomFrontendTheme.colors.accent
                                )
                            }
                        },
                        isError = false,
                        errorMessage = ""
                    )
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        containerColor = CustomFrontendTheme.colors.itemCard
                    ) {
                        typeOptions.forEach { (code, label) ->
                            DropdownMenuItem(
                                text = { Text(label, color = CustomFrontendTheme.colors.defaultText) },
                                onClick = {
                                    supportViewModel.onTypeChange(code)
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = state.message,
                    onValueChange = { supportViewModel.onMessageChange(it) },
                    placeholder = {
                        Text(
                            stringResource(R.string.describe_your_problem),
                            color = CustomFrontendTheme.colors.defaultText
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CustomFrontendTheme.colors.accent,
                        unfocusedBorderColor = CustomFrontendTheme.colors.borderColor,
                        focusedTextColor = CustomFrontendTheme.colors.defaultText,
                        unfocusedTextColor = CustomFrontendTheme.colors.defaultText
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                )

                if (state.error != null) {
                    Text(
                        text = state.error!!,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Button(
                    onClick = { supportViewModel.sendQuestion() },
                    enabled = !state.isSending,
                    colors = ButtonDefaults.buttonColors(containerColor = CustomFrontendTheme.colors.accent),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    if (state.isSending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = CustomFrontendTheme.colors.background,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        stringResource(R.string.send),
                        color = CustomFrontendTheme.colors.background,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        },
        topBar = {
            SimpleTopBar(
                title = stringResource(R.string.support_title),
                navController = navController
            )
        },
        bottomBar = {}
    )
}
