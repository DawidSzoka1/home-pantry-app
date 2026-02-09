package com.dawid.frontend.profile.view

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.profile.controller.AccountViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.WhiteText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    accountViewModel: AccountViewModel,
    navController: NavController = rememberNavController()
) {
    val context = LocalContext.current
    val state by accountViewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        accountViewModel.getString = { context.getString(it) }
        accountViewModel.loadProfile()
    }

    BaseScreen(
        primaryScreenName = "",
        navController = navController,
        topTitle = stringResource(R.string.account),
        topBar = {
            SimpleTopBar(
                navController = navController,
                title = stringResource(R.string.account),
                actions = {
                    IconButton(onClick = { accountViewModel.toggleEditing() }) {
                        Icon(
                            Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.edit),
                            tint = CustomFrontendTheme.colors.defaultText
                        )
                    }
                }
            )
        },
        bottomBar = {
            Column {
                if (state.isEditing) {
                    Button(
                        onClick = { accountViewModel.saveProfile() },
                        enabled = !state.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CustomFrontendTheme.colors.accent)
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.height(20.dp).width(20.dp),
                                color = WhiteText,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                stringResource(R.string.save_changes),
                                color = WhiteText,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }

                TextButton(
                    onClick = {
                        accountViewModel.logout(context) {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.AutoMirrored.Outlined.Logout,
                        contentDescription = stringResource(R.string.logout),
                        tint = Color.Red
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.logout), color = Color.Red, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(24.dp))
            }
        },
        content = { modifier ->
            if (state.isLoading) {
                Box(
                    modifier = modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = CustomFrontendTheme.colors.accent)
                }
            } else {
                val imagePicker = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.GetContent()
                ) { uri ->
                    uri?.let { accountViewModel.uploadProfileImage(context, it) }
                }

                Column(
                    modifier = modifier
                        .fillMaxSize()
                        .background(CustomFrontendTheme.colors.background)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.height(20.dp))

                    // Profile avatar
                    Box(
                        contentAlignment = Alignment.BottomEnd,
                        modifier = Modifier
                            .size(100.dp)
                            .clickable { imagePicker.launch("image/*") }
                    ) {
                        if (state.imageUrl != null) {
                            AsyncImage(
                                model = state.imageUrl,
                                contentDescription = stringResource(R.string.profile_picture),
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(CircleShape)
                                    .background(CustomFrontendTheme.colors.itemCard),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Outlined.Person,
                                    contentDescription = stringResource(R.string.profile_picture),
                                    modifier = Modifier.size(48.dp),
                                    tint = CustomFrontendTheme.colors.textSecondary
                                )
                            }
                        }

                        if (state.isUploadingImage) {
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.4f)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(32.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(CustomFrontendTheme.colors.accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Outlined.CameraAlt,
                                    contentDescription = stringResource(R.string.change_photo),
                                    modifier = Modifier.size(16.dp),
                                    tint = WhiteText
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        state.fullName.ifBlank { state.username },
                        color = CustomFrontendTheme.colors.defaultText,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(state.email, color = Color.Gray, fontSize = 14.sp)

                    if (!state.dateJoined.isNullOrBlank()) {
                        Text(
                            stringResource(R.string.member_since, state.dateJoined!!),
                            color = CustomFrontendTheme.colors.textSecondary,
                            fontSize = 12.sp
                        )
                    }

                    if (state.saveSuccess) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            stringResource(R.string.profile_saved),
                            color = CustomFrontendTheme.colors.accent,
                            fontSize = 14.sp
                        )
                    }

                    state.error?.let { error ->
                        Spacer(Modifier.height(8.dp))
                        Text(error, color = Color.Red, fontSize = 14.sp)
                    }

                    Spacer(Modifier.height(16.dp))

                    AccountField(
                        stringResource(R.string.first_name),
                        state.firstName,
                        onValueChange = { accountViewModel.onFirstNameChange(it) },
                        CustomFrontendTheme.colors.itemCard,
                        CustomFrontendTheme.colors.defaultText,
                        CustomFrontendTheme.colors.accent,
                        enabled = state.isEditing
                    )
                    AccountField(
                        stringResource(R.string.last_name),
                        state.lastName,
                        onValueChange = { accountViewModel.onLastNameChange(it) },
                        CustomFrontendTheme.colors.itemCard,
                        CustomFrontendTheme.colors.defaultText,
                        CustomFrontendTheme.colors.accent,
                        enabled = state.isEditing
                    )

                    // Gender selector
                    GenderSelector(
                        selectedGender = state.gender,
                        onGenderChange = { accountViewModel.onGenderChange(it) },
                        enabled = state.isEditing
                    )

                    AccountField(
                        stringResource(R.string.weight_kg),
                        state.weight,
                        onValueChange = { accountViewModel.onWeightChange(it) },
                        CustomFrontendTheme.colors.itemCard,
                        CustomFrontendTheme.colors.defaultText,
                        CustomFrontendTheme.colors.accent,
                        enabled = state.isEditing
                    )
                    AccountField(
                        stringResource(R.string.height_cm),
                        state.height,
                        onValueChange = { accountViewModel.onHeightChange(it) },
                        CustomFrontendTheme.colors.itemCard,
                        CustomFrontendTheme.colors.defaultText,
                        CustomFrontendTheme.colors.accent,
                        enabled = state.isEditing
                    )
                    AccountField(
                        stringResource(R.string.birthday),
                        state.birthday,
                        onValueChange = { accountViewModel.onBirthdayChange(it) },
                        CustomFrontendTheme.colors.itemCard,
                        CustomFrontendTheme.colors.defaultText,
                        CustomFrontendTheme.colors.accent,
                        enabled = state.isEditing
                    )

                    Spacer(Modifier.height(32.dp))

                    AccountActionItem(
                        icon = Icons.Outlined.Lock,
                        label = stringResource(R.string.change_password),
                        textColor = CustomFrontendTheme.colors.defaultText,
                        background = CustomFrontendTheme.colors.itemCard,
                        onClick = { navController.navigate(Screen.PasswordChange.route) }
                    )
                    AccountActionItem(
                        icon = Icons.Outlined.PrivacyTip,
                        label = stringResource(R.string.manage_privacy),
                        textColor = CustomFrontendTheme.colors.defaultText,
                        background = CustomFrontendTheme.colors.itemCard,
                        onClick = {}
                    )

                    Spacer(Modifier.height(32.dp))
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenderSelector(
    selectedGender: String,
    onGenderChange: (String) -> Unit,
    enabled: Boolean
) {
    val genderOptions = listOf(
        "M" to stringResource(R.string.gender_male),
        "F" to stringResource(R.string.gender_female)
    )
    val selectedLabel = genderOptions.find { it.first == selectedGender }?.second ?: selectedGender
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            stringResource(R.string.gender),
            color = CustomFrontendTheme.colors.defaultText,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        ExposedDropdownMenuBox(
            expanded = expanded && enabled,
            onExpandedChange = { if (enabled) expanded = it }
        ) {
            OutlinedTextField(
                value = selectedLabel,
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded && enabled) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CustomFrontendTheme.colors.accent,
                    unfocusedBorderColor = Color.Transparent,
                    disabledBorderColor = Color.Transparent,
                    focusedTextColor = CustomFrontendTheme.colors.defaultText,
                    unfocusedTextColor = CustomFrontendTheme.colors.defaultText,
                    disabledTextColor = CustomFrontendTheme.colors.defaultText,
                    focusedContainerColor = CustomFrontendTheme.colors.itemCard,
                    unfocusedContainerColor = CustomFrontendTheme.colors.itemCard,
                    disabledContainerColor = CustomFrontendTheme.colors.itemCard,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
            )
            ExposedDropdownMenu(
                expanded = expanded && enabled,
                onDismissRequest = { expanded = false }
            ) {
                genderOptions.forEach { (code, label) ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        onClick = {
                            onGenderChange(code)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
    Spacer(Modifier.height(12.dp))
}
