package com.dawid.frontend.scanner.view

import androidx.compose.runtime.Composable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.dawid.frontend.R
import com.dawid.frontend.scanner.controller.ScanResult
import com.dawid.frontend.scanner.service.FindProductResponse
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.WarningOrange


@Composable
fun ScanResultCard(
    scanResult: ScanResult,
    onAccept: (FindProductResponse) -> Unit,
    onAddManually: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Background overlay
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
    )

    // Bottom sheet
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                CustomFrontendTheme.colors.itemCard,
                RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            )
            .padding(24.dp)
    ) {
        when (scanResult) {
            is ScanResult.Scanning -> {
                LoadingContent()
            }
            is ScanResult.Found -> {
                FoundProductContent(
                    product = scanResult.product,
                    onAccept = { onAccept(scanResult.product) },
                    onDismiss = onDismiss
                )
            }
            is ScanResult.NotFound -> {
                NotFoundContent(
                    barcode = scanResult.barcode,
                    onAddManually = { onAddManually(scanResult.barcode) },
                    onDismiss = onDismiss
                )
            }
            is ScanResult.Error -> {
                ErrorContent(
                    message = scanResult.message,
                    barcode = scanResult.barcode,
                    onAddManually = { onAddManually(scanResult.barcode) },
                    onDismiss = onDismiss
                )
            }
            else -> {}
        }
    }
}

@Composable
private fun LoadingContent() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(R.string.searching_product),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = CustomFrontendTheme.colors.defaultText
        )

        Spacer(modifier = Modifier.height(24.dp))

        CircularProgressIndicator(
            color = CustomFrontendTheme.colors.accent,
            modifier = Modifier.size(48.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun FoundProductContent(
    product: FindProductResponse,
    onAccept: () -> Unit,
    onDismiss: () -> Unit
) {
    val productInfo = product.product ?: return
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(R.string.is_this_product),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = CustomFrontendTheme.colors.defaultText
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Barcode
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.QrCode2,
                contentDescription = null,
                tint = CustomFrontendTheme.colors.textSecondary
            )
            Spacer(modifier = Modifier.width(6.dp))
            productInfo.barcode?.let {
                Text(
                    it,
                    color = CustomFrontendTheme.colors.textSecondary,
                    fontSize = 14.sp
                )
            }
        }

        // Product placeholder image
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CustomFrontendTheme.colors.background),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.QrCode2,
                contentDescription = null,
                tint = CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.5f),
                modifier = Modifier.size(56.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Product name
        Text(
            productInfo.displayName,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = CustomFrontendTheme.colors.defaultText,
            textAlign = TextAlign.Center
        )

        // Brand
        productInfo.brand?.let { brand ->
            Text(
                brand,
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 20.dp)
            )
        } ?: Spacer(modifier = Modifier.height(20.dp))

        // Buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onAccept,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CustomFrontendTheme.colors.accent
                )
            ) {
                Text(
                    stringResource(R.string.yes_add_to_inventory),
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CustomFrontendTheme.colors.background
                )
            ) {
                Text(
                    stringResource(R.string.no_scan_again),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun NotFoundContent(
    barcode: String,
    onAddManually: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.SearchOff,
            contentDescription = null,
            tint = WarningOrange,
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            stringResource(R.string.product_not_found),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = CustomFrontendTheme.colors.defaultText
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Barcode
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.QrCode2,
                contentDescription = null,
                tint = CustomFrontendTheme.colors.textSecondary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                barcode,
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 14.sp
            )
        }

        Text(
            stringResource(R.string.product_not_found_desc),
            color = CustomFrontendTheme.colors.textSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onAddManually,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CustomFrontendTheme.colors.accent
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    stringResource(R.string.add_product_manually),
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CustomFrontendTheme.colors.background
                )
            ) {
                Text(
                    stringResource(R.string.scan_again),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ErrorContent(
    message: String,
    barcode: String,
    onAddManually: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(R.string.error_occurred),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = CustomFrontendTheme.colors.defaultText
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            message,
            color = Color(0xFFFF5252),
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Barcode
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(bottom = 24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.QrCode2,
                contentDescription = null,
                tint = CustomFrontendTheme.colors.textSecondary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                barcode,
                color = CustomFrontendTheme.colors.textSecondary,
                fontSize = 14.sp
            )
        }

        // Buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onAddManually,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CustomFrontendTheme.colors.accent
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    stringResource(R.string.add_product_manually),
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CustomFrontendTheme.colors.background
                )
            ) {
                Text(
                    stringResource(R.string.scan_again),
                    color = CustomFrontendTheme.colors.defaultText,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
