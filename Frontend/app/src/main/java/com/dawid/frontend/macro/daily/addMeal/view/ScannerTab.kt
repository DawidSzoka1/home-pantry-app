package com.dawid.frontend.macro.daily.addMeal.view

import android.graphics.Rect
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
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

    val showResult = state.scannedProduct != null || state.scannerError != null || state.isScanningLookup

    LaunchedEffect(lastDetectedBarcode) {
        if (lastDetectedBarcode.isNotEmpty()) {
            kotlinx.coroutines.delay(1500)
            enlarged = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Camera preview (always active behind overlays)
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

        // Scanner overlay with corner markers (when no result)
        if (!showResult) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(40.dp))

                Text(
                    stringResource(R.string.point_camera_at_barcode),
                    color = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .aspectRatio(1f)
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ScannerCornerMeal(Alignment.TopStart, Modifier.align(Alignment.TopStart))
                    ScannerCornerMeal(Alignment.TopEnd, Modifier.align(Alignment.TopEnd))
                    ScannerCornerMeal(Alignment.BottomStart, Modifier.align(Alignment.BottomStart))
                    ScannerCornerMeal(Alignment.BottomEnd, Modifier.align(Alignment.BottomEnd))
                }
            }
        }

        // Result overlay (scanning, found, or error)
        if (showResult) {
            // Dark overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f))
            )

            // Bottom card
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
                        // Loading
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

                    state.scannedProduct != null -> {
                        // Product found
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Filled.QrCode2,
                                contentDescription = null,
                                tint = CustomFrontendTheme.colors.accent,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = state.scannedProduct.name,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            if (!state.scannedProduct.brand.isNullOrBlank()) {
                                Text(
                                    text = state.scannedProduct.brand,
                                    color = Color(0xFF888888),
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            val calories = state.scannedProduct.nutriments?.calories?.toInt() ?: 0
                            Text(
                                text = "$calories kcal / 100g",
                                color = CustomFrontendTheme.colors.accent,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.useScannedProduct() },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF53D22D)
                                    )
                                ) {
                                    Text(
                                        stringResource(R.string.use_this_product),
                                        color = Color.Black,
                                        fontWeight = FontWeight.Bold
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

                    state.scannerError != null -> {
                        // Not found / error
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
private fun ScannerCornerMeal(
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
