package com.dawid.frontend.scanner.view

import android.graphics.Rect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.navigation.NavController
import com.dawid.frontend.Screen
import com.dawid.frontend.global.permission.PermissionDataStore
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import kotlinx.coroutines.delay
import com.dawid.frontend.R
import com.dawid.frontend.global.views.screen.BottomNav
import com.dawid.frontend.scanner.controller.ScanResult
import com.dawid.frontend.scanner.controller.ScannerViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme


@Composable
fun ScannerScreen(
    navController: NavController,
    permissionDataStore: PermissionDataStore,
    viewModel: ScannerViewModel
) {
    val context = LocalContext.current
    viewModel.getString = { resId -> context.getString(resId) }

    val cameraPermissionGranted by permissionDataStore.cameraPermissionGranted.collectAsState(
        initial = false
    )
    val uiState by viewModel.uiState.collectAsState()

    var cameraControl by remember { mutableStateOf<CameraControl?>(null) }
    var detectedBox by remember { mutableStateOf<Rect?>(null) }

    var previewWidth by remember { mutableStateOf(1) }
    var previewHeight by remember { mutableStateOf(1) }

    var imageWidth by remember { mutableStateOf(1) }
    var imageHeight by remember { mutableStateOf(1) }

    var enlarged by remember { mutableStateOf(false) }

    val showResultCard = uiState.scanResult !is ScanResult.Idle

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
                        stringResource(R.string.no_camera_access),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            navController.navigate(Screen.InventoryItemAdd.route)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(100.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF27272A))
                    ) {
                        Text(stringResource(R.string.enter_code_manually), color = Color.White)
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
                            imageWidth = imgW
                            imageHeight = imgH
                            enlarged = true
                            // Call ViewModel to lookup product
                            viewModel.onBarcodeDetected(detected.value)
                        },
                        onCameraStarted = { cameraControl = it }
                    )

                    LaunchedEffect(uiState.lastScannedBarcode) {
                        delay(1500)
                        enlarged = false
                    }

                    // Dynamic bounding box around barcode
                    if (detectedBox != null && !showResultCard) {
                        AnimatedBoundingBox(
                            boundingBox = detectedBox!!,
                            previewWidth = previewWidth,
                            previewHeight = previewHeight,
                            imageWidth = imageWidth,
                            imageHeight = imageHeight,
                            enlarged = enlarged
                        )
                    }

                    // Scanner overlay
                    if (!showResultCard) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.3f))
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Spacer(modifier = Modifier.height(60.dp))

                            Text(
                                stringResource(R.string.point_camera_at_barcode),
                                color = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Scanner corners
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

                        // Manual input button
                        Button(
                            onClick = {
                                navController.navigate(Screen.InventoryItemAdd.route)
                            },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 10.dp)
                                .fillMaxWidth(0.7f)
                                .height(56.dp),
                            shape = RoundedCornerShape(100.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF27272A)
                            )
                        ) {
                            Text(stringResource(R.string.enter_code_manually), color = Color.White)
                        }
                    }
                }
            }
        },
        topBar = { SimpleTopBar(title = stringResource(R.string.scanner), navController = navController) },
        bottomBar = {
            val drawerState = rememberDrawerState(DrawerValue.Closed)
            val scope = rememberCoroutineScope()

            if (showResultCard) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 30.dp)
                ) {
                    ScanResultCard(
                        scanResult = uiState.scanResult,
                        onAccept = { product ->
                            // Navigate to add inventory item with product data
                            navController.navigate(
                                Screen.InventoryItemAdd.route +
                                        "?barcode=${product.product?.barcode}" +
                                        "&name=${product.product?.name}" +
                                        "&productId=${product.product?.id ?: ""}"
                            )
                            viewModel.resetScan()
                        },
                        onAddManually = { barcode ->
                            // Navigate to add inventory item with just barcode
                            navController.navigate(
                                Screen.InventoryItemAdd.route + "?barcode=$barcode"
                            )
                            viewModel.resetScan()
                        },
                        onDismiss = {
                            viewModel.dismissResult()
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
