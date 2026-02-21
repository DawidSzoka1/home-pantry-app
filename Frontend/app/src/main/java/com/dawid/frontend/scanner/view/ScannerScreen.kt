package com.dawid.frontend.scanner.view

import android.graphics.Rect
import androidx.camera.core.CameraControl
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.navigation.NavController
import com.dawid.frontend.R
import com.dawid.frontend.Screen
import com.dawid.frontend.global.permission.PermissionDataStore
import com.dawid.frontend.global.views.screen.BaseScreen
import com.dawid.frontend.global.views.screen.BottomNav
import com.dawid.frontend.global.views.topBar.SimpleTopBar
import com.dawid.frontend.scanner.controller.ScanResult
import com.dawid.frontend.scanner.controller.ScannerViewModel
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import kotlinx.coroutines.delay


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
    var showManualInput by remember { mutableStateOf(false) }

    val showResultCard = uiState.scanResult !is ScanResult.Idle

    // Zoom in when barcode detected, zoom out when dismissed
    LaunchedEffect(showResultCard) {
        cameraControl?.let { ctrl ->
            if (showResultCard) {
                ctrl.setZoomRatio(2.0f)
            } else {
                ctrl.setZoomRatio(1.0f)
            }
        }
    }

    BaseScreen(
        navController = navController,
        primaryScreenName = stringResource(R.string.scan),
        content = { modifier ->

            if (!cameraPermissionGranted) {
                NoCameraAccessContent(
                    modifier = modifier,
                    onManualEntry = { showManualInput = true },
                    showManualInput = showManualInput,
                    onBarcodeSubmit = { barcode ->
                        showManualInput = false
                        viewModel.onBarcodeDetected(barcode)
                    },
                    onDismissManualInput = { showManualInput = false }
                )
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

                    // Scanner overlay with viewfinder or manual input
                    if (!showResultCard) {
                        if (showManualInput) {
                            ManualBarcodeInput(
                                onSubmit = { barcode ->
                                    showManualInput = false
                                    viewModel.onBarcodeDetected(barcode)
                                },
                                onDismiss = { showManualInput = false }
                            )
                        } else {
                            ScannerOverlay(
                                onManualEntry = { showManualInput = true }
                            )
                        }
                    }
                }
            }
        },
        topBar = {
            SimpleTopBar(
                title = stringResource(R.string.scanner),
                navController = navController
            )
        },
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
                            navController.navigate(
                                Screen.InventoryItemAdd.route +
                                        "?barcode=${product.product?.barcode}" +
                                        "&name=${product.product?.name ?: ""}" +
                                        "&productId=${product.product?.id ?: ""}"
                            )
                            viewModel.resetScan()
                        },
                        onAddManually = { barcode ->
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
private fun NoCameraAccessContent(
    modifier: Modifier,
    onManualEntry: () -> Unit,
    showManualInput: Boolean,
    onBarcodeSubmit: (String) -> Unit,
    onDismissManualInput: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CustomFrontendTheme.colors.background)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (showManualInput) {
            ManualBarcodeInputCard(
                onSubmit = onBarcodeSubmit,
                onDismiss = onDismissManualInput
            )
        } else {
            Icon(
                imageVector = Icons.Outlined.CameraAlt,
                contentDescription = null,
                tint = CustomFrontendTheme.colors.textSecondary,
                modifier = Modifier.size(72.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                stringResource(R.string.no_camera_access),
                color = CustomFrontendTheme.colors.defaultText,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                stringResource(R.string.enter_code_manually),
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onManualEntry,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CustomFrontendTheme.colors.accent
                )
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    stringResource(R.string.enter_code_manually),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
private fun ManualBarcodeInputCard(
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var barcode by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CustomFrontendTheme.colors.itemCard, RoundedCornerShape(16.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Outlined.QrCode2,
            contentDescription = null,
            tint = CustomFrontendTheme.colors.accent,
            modifier = Modifier.size(48.dp)
        )

        Spacer(Modifier.height(16.dp))

        Text(
            stringResource(R.string.enter_code_manually),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = CustomFrontendTheme.colors.defaultText
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = barcode,
            onValueChange = { barcode = it },
            placeholder = {
                Text(
                    stringResource(R.string.enter_barcode_hint),
                    color = CustomFrontendTheme.colors.textSecondary
                )
            },
            leadingIcon = {
                Icon(
                    Icons.Outlined.QrCode2,
                    contentDescription = null,
                    tint = CustomFrontendTheme.colors.textSecondary
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Search
            ),
            keyboardActions = KeyboardActions(
                onSearch = {
                    if (barcode.isNotBlank()) onSubmit(barcode.trim())
                }
            ),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CustomFrontendTheme.colors.accent,
                unfocusedBorderColor = CustomFrontendTheme.colors.borderColor,
                cursorColor = CustomFrontendTheme.colors.accent,
                focusedTextColor = CustomFrontendTheme.colors.defaultText,
                unfocusedTextColor = CustomFrontendTheme.colors.defaultText
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = { if (barcode.isNotBlank()) onSubmit(barcode.trim()) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            enabled = barcode.isNotBlank(),
            colors = ButtonDefaults.buttonColors(
                containerColor = CustomFrontendTheme.colors.accent
            )
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                stringResource(R.string.search_product),
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CustomFrontendTheme.colors.background
            )
        ) {
            Text(
                stringResource(R.string.back),
                color = CustomFrontendTheme.colors.defaultText,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ManualBarcodeInput(
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var barcode by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .background(CustomFrontendTheme.colors.itemCard, RoundedCornerShape(20.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Outlined.QrCode2,
                contentDescription = null,
                tint = CustomFrontendTheme.colors.accent,
                modifier = Modifier.size(48.dp)
            )

            Spacer(Modifier.height(16.dp))

            Text(
                stringResource(R.string.enter_code_manually),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = CustomFrontendTheme.colors.defaultText
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = barcode,
                onValueChange = { barcode = it },
                placeholder = {
                    Text(
                        stringResource(R.string.enter_barcode_hint),
                        color = CustomFrontendTheme.colors.textSecondary
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Outlined.QrCode2,
                        contentDescription = null,
                        tint = CustomFrontendTheme.colors.textSecondary
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        if (barcode.isNotBlank()) onSubmit(barcode.trim())
                    }
                ),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CustomFrontendTheme.colors.accent,
                    unfocusedBorderColor = CustomFrontendTheme.colors.borderColor,
                    cursorColor = CustomFrontendTheme.colors.accent,
                    focusedTextColor = CustomFrontendTheme.colors.defaultText,
                    unfocusedTextColor = CustomFrontendTheme.colors.defaultText
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = { if (barcode.isNotBlank()) onSubmit(barcode.trim()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = barcode.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CustomFrontendTheme.colors.accent
                )
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(R.string.search_product),
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CustomFrontendTheme.colors.background
                )
            ) {
                Text(
                    stringResource(R.string.back),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun ScannerOverlay(
    onManualEntry: () -> Unit
) {
    val density = LocalDensity.current

    // Animated scan line
    val infiniteTransition = rememberInfiniteTransition(label = "scanLine")
    val scanLineProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLineProgress"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Semi-transparent overlay with cutout
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            // Viewfinder dimensions
            val viewfinderWidth = canvasWidth * 0.75f
            val viewfinderHeight = viewfinderWidth * 0.6f
            val left = (canvasWidth - viewfinderWidth) / 2
            val top = canvasHeight * 0.25f

            // Dark overlay
            drawRect(
                color = Color.Black.copy(alpha = 0.5f),
                size = size
            )

            // Clear cutout
            drawRoundRect(
                color = Color.Transparent,
                topLeft = Offset(left, top),
                size = Size(viewfinderWidth, viewfinderHeight),
                cornerRadius = CornerRadius(24f, 24f),
                blendMode = androidx.compose.ui.graphics.BlendMode.Clear
            )

            // Corner brackets
            val cornerLength = 40f
            val cornerStroke = Stroke(width = 5f)
            val accentColor = Color.White

            // Top-left corner
            drawPath(
                path = Path().apply {
                    moveTo(left, top + cornerLength)
                    lineTo(left, top + 12f)
                    quadraticTo(left, top, left + 12f, top)
                    lineTo(left + cornerLength, top)
                },
                color = accentColor,
                style = cornerStroke
            )
            // Top-right corner
            drawPath(
                path = Path().apply {
                    moveTo(left + viewfinderWidth - cornerLength, top)
                    lineTo(left + viewfinderWidth - 12f, top)
                    quadraticTo(left + viewfinderWidth, top, left + viewfinderWidth, top + 12f)
                    lineTo(left + viewfinderWidth, top + cornerLength)
                },
                color = accentColor,
                style = cornerStroke
            )
            // Bottom-left corner
            drawPath(
                path = Path().apply {
                    moveTo(left, top + viewfinderHeight - cornerLength)
                    lineTo(left, top + viewfinderHeight - 12f)
                    quadraticTo(left, top + viewfinderHeight, left + 12f, top + viewfinderHeight)
                    lineTo(left + cornerLength, top + viewfinderHeight)
                },
                color = accentColor,
                style = cornerStroke
            )
            // Bottom-right corner
            drawPath(
                path = Path().apply {
                    moveTo(left + viewfinderWidth - cornerLength, top + viewfinderHeight)
                    lineTo(left + viewfinderWidth - 12f, top + viewfinderHeight)
                    quadraticTo(
                        left + viewfinderWidth,
                        top + viewfinderHeight,
                        left + viewfinderWidth,
                        top + viewfinderHeight - 12f
                    )
                    lineTo(left + viewfinderWidth, top + viewfinderHeight - cornerLength)
                },
                color = accentColor,
                style = cornerStroke
            )

            // Animated scan line
            val scanLineY = top + (viewfinderHeight * scanLineProgress)
            val lineInset = 16f
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFF4299E1).copy(alpha = 0.8f),
                        Color(0xFF4299E1),
                        Color(0xFF4299E1).copy(alpha = 0.8f),
                        Color.Transparent
                    ),
                    startX = left + lineInset,
                    endX = left + viewfinderWidth - lineInset
                ),
                start = Offset(left + lineInset, scanLineY),
                end = Offset(left + viewfinderWidth - lineInset, scanLineY),
                strokeWidth = 3f
            )
        }

        // Instruction text above viewfinder
        Text(
            stringResource(R.string.point_camera_at_barcode),
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 60.dp)
        )

        // Manual input button at bottom
        Button(
            onClick = onManualEntry,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
                .fillMaxWidth(0.65f)
                .height(48.dp),
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CustomFrontendTheme.colors.itemCard.copy(alpha = 0.9f)
            )
        ) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = null,
                tint = CustomFrontendTheme.colors.defaultText,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                stringResource(R.string.enter_code_manually),
                color = CustomFrontendTheme.colors.defaultText,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
        }
    }
}
