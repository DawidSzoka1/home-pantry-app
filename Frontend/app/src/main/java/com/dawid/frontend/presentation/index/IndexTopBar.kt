package com.dawid.frontend.presentation.index

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.dawid.frontend.R
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IndexTopBar(settingsOnClick: () -> Unit){
    CenterAlignedTopAppBar(
        title = { Text(stringResource(R.string.home))},
        actions = {
            IconButton(onClick = settingsOnClick) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.settings),
                    tint = CustomFrontendTheme.colors.defaultText
                )
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = CustomFrontendTheme.colors.itemCard,
            titleContentColor = CustomFrontendTheme.colors.defaultText
        )
    )
}