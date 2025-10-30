package com.dawid.frontend.global.views.menu

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.R

@Composable
fun MenuHeader() {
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = "https://lh3.googleusercontent.com/aida-public/AB6AXuDrD-PNS9wUSPYlhD2R-EVot_D1Ox8p18Vgotr1u7veRVFDWoHubCgW3z7Q9_bB9OvYcwwuwa6M9KTbFbjMGGtB9OZr_gz5IUiBwfwRJlvlMNR2qwZeUbcLPrjas6Co2Q_cv6edlHoSxjlmpEgg9BNvghgUqJpJikPHgRq6UAn5G5UX6hLvN1SY1yhoi-Bg_Q_ZFxo61TogpjgpZwivkxnpKenEIdMV7AJ2K2mCb_nxdivuoBP6n_K_9mrXNBVCddPHLnOrGR7p8D7w",
                contentDescription = "User Avatar",
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    "Jan Kowalski",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = CustomFrontendTheme.colors.defaultText
                )
                Text(
                    "jan.kowalski@email.com",
                    fontSize = 13.sp,
                    color = CustomFrontendTheme.colors.textSecondary
                )
            }
        }
    }
}
