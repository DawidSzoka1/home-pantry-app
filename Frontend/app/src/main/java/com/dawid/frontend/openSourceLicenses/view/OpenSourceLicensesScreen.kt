package com.dawid.frontend.openSourceLicenses.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dawid.frontend.R
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.ui.theme.CustomFrontendTheme

data class OpenSourceLibrary(
    val name: String,
    val version: String,
    val license: String,
    val url: String,
    val description: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpenSourceLicensesScreen(navController: NavController) {
    val libraries = remember {
        listOf(
            OpenSourceLibrary(
                name = "Jetpack Compose",
                version = "1.5.0",
                license = "Apache 2.0",
                url = "https://developer.android.com/jetpack/compose",
                description = "Android's modern toolkit for building native UI"
            ),
            OpenSourceLibrary(
                name = "Kotlin",
                version = "1.9.0",
                license = "Apache 2.0",
                url = "https://kotlinlang.org",
                description = "Programming language for modern multiplatform applications"
            ),
            OpenSourceLibrary(
                name = "Retrofit",
                version = "2.9.0",
                license = "Apache 2.0",
                url = "https://square.github.io/retrofit/",
                description = "Type-safe HTTP client for Android and Java"
            ),
            OpenSourceLibrary(
                name = "OkHttp",
                version = "4.11.0",
                license = "Apache 2.0",
                url = "https://square.github.io/okhttp/",
                description = "HTTP client for Android and Java applications"
            ),
            OpenSourceLibrary(
                name = "Kotlin Coroutines",
                version = "1.7.3",
                license = "Apache 2.0",
                url = "https://github.com/Kotlin/kotlinx.coroutines",
                description = "Library for Kotlin coroutines"
            ),
            OpenSourceLibrary(
                name = "Navigation Compose",
                version = "2.7.0",
                license = "Apache 2.0",
                url = "https://developer.android.com/jetpack/compose/navigation",
                description = "Navigation component for Jetpack Compose"
            ),
            OpenSourceLibrary(
                name = "Material3",
                version = "1.2.0",
                license = "Apache 2.0",
                url = "https://m3.material.io",
                description = "Material Design 3 components for Compose"
            ),
            OpenSourceLibrary(
                name = "Coil",
                version = "2.4.0",
                license = "Apache 2.0",
                url = "https://coil-kt.github.io/coil/",
                description = "Image loading library for Android backed by Kotlin Coroutines"
            ),
            OpenSourceLibrary(
                name = "Gson",
                version = "2.10.1",
                license = "Apache 2.0",
                url = "https://github.com/google/gson",
                description = "Java library for JSON serialization/deserialization"
            ),
            OpenSourceLibrary(
                name = "ML Kit Barcode Scanning",
                version = "17.2.0",
                license = "Apache 2.0",
                url = "https://developers.google.com/ml-kit/vision/barcode-scanning",
                description = "Barcode scanning API from Google ML Kit"
            ),
            OpenSourceLibrary(
                name = "CameraX",
                version = "1.3.0",
                license = "Apache 2.0",
                url = "https://developer.android.com/training/camerax",
                description = "Jetpack library for camera access"
            ),
            OpenSourceLibrary(
                name = "DataStore",
                version = "1.0.0",
                license = "Apache 2.0",
                url = "https://developer.android.com/topic/libraries/architecture/datastore",
                description = "Data storage solution for key-value pairs"
            )
        )
    }

    BaseScreen(
        primaryScreenName = stringResource(R.string.open_source_licenses),
        navController = navController,
        topTitle = stringResource(R.string.open_source_licenses),
        content = { modifier ->
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.open_source_licenses_description),
                    color = CustomFrontendTheme.colors.textSecondary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(libraries) { library ->
                        LibraryItem(library = library)
                    }
                }
            }
        },
        topBar = {
            SimpleTopBar(
                title = stringResource(R.string.open_source_licenses),
                navController = navController
            )
        },
        bottomBar = {}
    )
}

@Composable
fun LibraryItem(library: OpenSourceLibrary) {
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CustomFrontendTheme.colors.itemCard)
            .clickable { uriHandler.openUri(library.url) }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = library.name,
                    color = CustomFrontendTheme.colors.defaultText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LicenseBadge(text = library.version)
                    LicenseBadge(text = library.license)
                }
            }

            Icon(
                imageVector = Icons.Default.OpenInNew,
                contentDescription = stringResource(R.string.open_source_open_link),
                tint = CustomFrontendTheme.colors.accent,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = library.description,
            color = CustomFrontendTheme.colors.textSecondary,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun LicenseBadge(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(CustomFrontendTheme.colors.accent.copy(alpha = 0.15f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            color = CustomFrontendTheme.colors.accent,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
