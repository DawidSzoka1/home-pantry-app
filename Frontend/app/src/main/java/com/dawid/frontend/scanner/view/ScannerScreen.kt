package com.dawid.frontend.scanner.view

import android.graphics.Rect
import android.util.Log
import androidx.camera.core.CameraControl
import androidx.compose.runtime.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.navigation.NavController
import com.dawid.frontend.global.permission.PermissionDataStore
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import kotlinx.coroutines.delay
import com.dawid.frontend.R
import com.dawid.frontend.global.views.screen.BottomNav
import com.dawid.frontend.ui.theme.CustomFrontendTheme


@Composable
fun ScannerScreen(
    onCodeScanned: (String) -> Unit,
    onManualInput: () -> Unit,
    navController: NavController,
    permissionDataStore: PermissionDataStore
) {
    val cameraPermissionGranted by permissionDataStore.cameraPermissionGranted.collectAsState(
        initial = false
    )

    var cameraControl by remember { mutableStateOf<CameraControl?>(null) }
    var detectedBox by remember { mutableStateOf<Rect?>(null) }
    var barcodeValue by remember { mutableStateOf<String?>(null) }

    var previewWidth by remember { mutableStateOf(1) }
    var previewHeight by remember { mutableStateOf(1) }

    var imageWidth by remember { mutableStateOf(1) }
    var imageHeight by remember { mutableStateOf(1) }

    var enlarged by remember { mutableStateOf(false) }

    BaseScreen(
        navController = navController,
        primaryScreenName = stringResource(R.string.scan),
        content = { modifier ->

            if (!cameraPermissionGranted) {
                Column(
                    modifier = modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Text(
                        "Brak dostępu do kamery",
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = onManualInput,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(100.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF27272A))
                    ) {
                        Text("Wprowadź kod ręcznie", color = Color.White)
                    }
                }

            } else {

                Box(modifier = modifier.fillMaxSize()) {

                    BarcodeScanner(
                        modifier = Modifier
                            .fillMaxSize()
                            .onGloballyPositioned {
                                previewWidth = it.size.width
                                previewHeight = it.size.height
                            },
                        onDetected = { detected, imgW, imgH ->
                            detectedBox = detected.box
                            barcodeValue = detected.value
                            imageWidth = imgW
                            imageHeight = imgH
                            enlarged = true
                            onCodeScanned(detected.value)
                        },
                        onCameraStarted = { cameraControl = it }
                    )
                    LaunchedEffect(barcodeValue) {
                        delay(1500)
                        enlarged = false
                    }

                    // ---- Dynamiczna ramka dopasowana do barcode ----

                    if (detectedBox != null) {
                        AnimatedBoundingBox(
                            boundingBox = detectedBox!!,
                            previewWidth = previewWidth,
                            previewHeight = previewHeight,
                            imageWidth = imageWidth,
                            imageHeight = imageHeight,
                            enlarged = enlarged
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.3f))
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Spacer(modifier = Modifier.height(60.dp))

                        Text(
                            "Skieruj kamerę na kod kreskowy",
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Standardowe rogi — jak w skanerach telefonów
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.8f)
                                .aspectRatio(1f)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ScannerCorner(
                                Alignment.TopStart,
                                modifier = Modifier.align(Alignment.TopStart)
                            )
                            ScannerCorner(
                                Alignment.TopEnd,
                                modifier = Modifier.align(Alignment.TopEnd),
                            )
                            ScannerCorner(
                                Alignment.BottomStart,
                                modifier = Modifier.align(Alignment.BottomStart),
                            )
                            ScannerCorner(
                                Alignment.BottomEnd,
                                modifier = Modifier.align(Alignment.BottomEnd),
                            )
                        }
                    }
                    if (barcodeValue == null) {
                        Button(
                            onClick = onManualInput,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 10.dp)
                                .fillMaxWidth(0.7f)
                                .height(56.dp),
                            shape = RoundedCornerShape(100.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(
                                    0xFF27272A
                                )
                            )
                        ) {
                            Text("Wprowadź kod ręcznie", color = Color.White)
                        }

                    }
                }

            }

        },
        topBar = { SimpleTopBar(title = "Skaner", navController = navController) },
        bottomBar = {
            val drawerState = rememberDrawerState(DrawerValue.Closed)
            val scope = rememberCoroutineScope()
            if (barcodeValue != null) {
                Log.d("SCANNER", "Wykryto: ${barcodeValue} kodów")
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 30.dp)
                ) {
                    FoundProductCard(
                        barcode = barcodeValue!!,
                        onAccept = { code ->
                            onCodeScanned(code)
                            barcodeValue = null
                            enlarged = false
                            detectedBox = null
                        },
                        onDismiss = {
                            barcodeValue = null
                            enlarged = false
                            detectedBox = null
                        },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            } else {

                    BottomNav(
                        primary = CustomFrontendTheme.colors.accent,
                        background = CustomFrontendTheme.colors.itemCard,
                        secondary = CustomFrontendTheme.colors.textSecondary,
                        primaryScreenName = stringResource(R.string.scan),
                        navController = navController,
                        scope = scope,
                        drawerState = drawerState
                    )
            }
        }
    )
}


@Composable
fun ScannerCorner(
    alignment: Alignment,
    modifier: Modifier,
    color: Color = Color.White,
    size: Dp = 32.dp,
    strokeWidth: Dp = 3.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(12.dp),
                clip = false
            )
            .border(
                width = strokeWidth,
                color = color,
                shape = when (alignment) {
                    Alignment.TopStart -> RoundedCornerShape(topStart = 12.dp)
                    Alignment.TopEnd -> RoundedCornerShape(topEnd = 12.dp)
                    Alignment.BottomStart -> RoundedCornerShape(bottomStart = 12.dp)
                    Alignment.BottomEnd -> RoundedCornerShape(bottomEnd = 12.dp)
                    else -> RoundedCornerShape(0.dp)
                }
            )
    )
}
