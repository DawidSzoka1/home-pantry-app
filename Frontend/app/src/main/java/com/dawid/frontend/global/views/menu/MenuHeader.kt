package com.dawid.frontend.global.views.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.dawid.frontend.Screen
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.R

@Composable
fun MenuHeader(navController: NavController) {
    val context = LocalContext.current
    val viewModel: MenuHeaderViewModel = viewModel()
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getString = { context.getString(it) }
        viewModel.loadIfNeeded()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            stringResource(R.string.menu),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = CustomFrontendTheme.colors.defaultText
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { navController.navigate(Screen.Account.route) }
        ) {
            if (state.imageUrl != null) {
                AsyncImage(
                    model = state.imageUrl,
                    contentDescription = stringResource(R.string.profile_picture),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(CustomFrontendTheme.colors.itemCard),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Person,
                        contentDescription = stringResource(R.string.profile_picture),
                        modifier = Modifier.size(28.dp),
                        tint = CustomFrontendTheme.colors.textSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    state.fullName.ifBlank { stringResource(R.string.profile) },
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = CustomFrontendTheme.colors.defaultText
                )
                if (state.email.isNotBlank()) {
                    Text(
                        state.email,
                        fontSize = 13.sp,
                        color = CustomFrontendTheme.colors.textSecondary
                    )
                }
            }
        }
    }
}
