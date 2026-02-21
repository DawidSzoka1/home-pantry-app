package com.dawid.frontend.macro.daily.addMeal.view

import android.graphics.Rect
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.R
import com.dawid.frontend.macro.daily.addMeal.controller.AddMealState
import com.dawid.frontend.macro.daily.addMeal.controller.AddMealViewModel
import com.dawid.frontend.scanner.view.AnimatedBoundingBox
import com.dawid.frontend.scanner.view.BarcodeScanner
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun ScannerTab(
    state: AddMealState,
    viewModel: AddMealViewModel
) {
    var lastDetectedBarcode by remember { mutableStateOf("") }
    var detectedBox by remember { mutableStateOf<Rect?>(null) }
    var previewWidth by remember { mutableStateOf(1) }
    var previewHeight by remember { mutableStateOf(1) }
    var imageWidth by remember { mutableStateOf(1) }
    var imageHeight by remember { mutableStateOf(1) }
    var enlarged by remember { mutableStateOf(false) }

    val showResult = state.scannerError != null || state.isScanningLookup

    LaunchedEffect(lastDetectedBarcode) {
        if (lastDetectedBarcode.isNotEmpty()) {
            kotlinx.coroutines.delay(1500)
            enlarged = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Camera preview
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
                if (detected.value != lastDetectedBarcode) {
                    lastDetectedBarcode = detected.value
                    viewModel.onBarcodeDetected(detected.value)
                }
            },
            onCameraStarted = {}
        )

        // Bounding box animation
        if (detectedBox != null && !showResult) {
            AnimatedBoundingBox(
                boundingBox = detectedBox!!,
                previewWidth = previewWidth,
                previewHeight = previewHeight,
                imageWidth = imageWidth,
                imageHeight = imageHeight,
                enlarged = enlarged
            )
        }

        // Scanner overlay with viewfinder (same as main scanner)
        if (!showResult) {
            MealScannerOverlay()
        }

        // Result overlay (loading or error)
        if (showResult) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f))
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Color(0xFF1A1A1A),
                        RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    )
                    .padding(24.dp)
            ) {
                when {
                    state.isScanningLookup -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                stringResource(R.string.loading),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            CircularProgressIndicator(
                                color = CustomFrontendTheme.colors.accent,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }

                    state.scannerError != null -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Outlined.SearchOff,
                                contentDescription = null,
                                tint = Color(0xFFFF9800),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                stringResource(R.string.product_not_found),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(bottom = 24.dp)
                            ) {
                                Icon(
                                    Icons.Filled.QrCode2,
                                    contentDescription = null,
                                    tint = Color(0xFFAAAAAA)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = state.scannerError,
                                    color = Color(0xFFAAAAAA),
                                    fontSize = 14.sp
                                )
                            }
                            Button(
                                onClick = {
                                    viewModel.resetScan()
                                    lastDetectedBarcode = ""
                                    detectedBox = null
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF2A2A2A)
                                )
                            ) {
                                Text(
                                    stringResource(R.string.scan_again),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MealScannerOverlay() {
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
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height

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

            // Top-left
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
            // Top-right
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
            // Bottom-left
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
            // Bottom-right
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

        // Instruction text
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
    }
}
