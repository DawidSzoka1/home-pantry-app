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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.dawid.frontend.scanner.controller.ScanResult
import com.dawid.frontend.scanner.service.FindProductResponse
import com.dawid.frontend.ui.theme.CustomFrontendTheme


/**
 * Card shown when a barcode is detected.
 * Handles different states: loading, found, not found.
 */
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
            .background(Color.Black.copy(alpha = 0.7f))
    )

    // Bottom sheet
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF1A1A1A), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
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
            "Szukam produktu...",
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

@Composable
private fun FoundProductContent(
    product: FindProductResponse,
    onAccept: () -> Unit,
    onDismiss: () -> Unit
) {
    val productInfo = product.product!!
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Czy to ten produkt?",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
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
                tint = Color(0xFFAAAAAA)
            )
            Spacer(modifier = Modifier.width(6.dp))
            productInfo.barcode?.let {
                Text(
                    it,
                    color = Color(0xFFAAAAAA),
                    fontSize = 14.sp
                )
            }
        }

        // Product image
//        if (productInfo.image != null) {
//            AsyncImage(
//                model = productInfo.image,
//                contentDescription = "Zdjęcie produktu",
//                modifier = Modifier
//                    .size(150.dp)
//                    .clip(RoundedCornerShape(16.dp)),
//                contentScale = ContentScale.Crop
//            )
//        } else {
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF2A2A2A)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.QrCode2,
                    contentDescription = null,
                    tint = Color(0xFF666666),
                    modifier = Modifier.size(64.dp)
                )
            }
//        }

        Spacer(modifier = Modifier.height(16.dp))

        // Product name
        Text(
            productInfo.name,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center
        )

        // Description
//        productInfo.description?.let { desc ->
//            Text(
//                desc,
//                color = Color(0xFFAAAAAA),
//                fontSize = 14.sp,
//                textAlign = TextAlign.Center,
//                modifier = Modifier.padding(bottom = 8.dp)
//            )
//        }

        // Brand/Category
        productInfo.brand?.let { brand ->
            Text(
                brand,
                color = Color(0xFF888888),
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
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF53D22D)
                )
            ) {
                Text("Tak, dodaj do magazynu", color = Color.Black, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2A2A2A)
                )
            ) {
                Text("Nie, skanuj ponownie", color = Color.White, fontWeight = FontWeight.Bold)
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
            tint = Color(0xFFFF9800),
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Produkt nie znaleziony",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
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
                tint = Color(0xFFAAAAAA)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                barcode,
                color = Color(0xFFAAAAAA),
                fontSize = 14.sp
            )
        }

        Text(
            "Nie znaleźliśmy tego produktu w bazie.\nMożesz dodać go ręcznie.",
            color = Color(0xFFAAAAAA),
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
                modifier = Modifier.fillMaxWidth(),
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
                Text("Dodaj produkt ręcznie", color = Color.White, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2A2A2A)
                )
            ) {
                Text("Skanuj ponownie", color = Color.White, fontWeight = FontWeight.Bold)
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
            "Wystąpił błąd",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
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
                tint = Color(0xFFAAAAAA)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                barcode,
                color = Color(0xFFAAAAAA),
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
                modifier = Modifier.fillMaxWidth(),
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
                Text("Dodaj produkt ręcznie", color = Color.White, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2A2A2A)
                )
            ) {
                Text("Skanuj ponownie", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}


// Legacy component for backwards compatibility
@Composable
fun FoundProductCard(
    barcode: String,
    productName: String = "Mleko UHT 3.2%",
    productDescription: String = "Mleko spożywcze, UHT, 3,2% tłuszczu",
    productImage: String = "",
    onAccept: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f))
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF1A1A1A), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Czy to ten produkt?",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.QrCode2,
                    contentDescription = null,
                    tint = Color(0xFFAAAAAA)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    barcode,
                    color = Color(0xFFAAAAAA),
                    fontSize = 14.sp
                )
            }

            if (productImage.isNotEmpty()) {
                AsyncImage(
                    model = productImage,
                    contentDescription = "Zdjęcie produktu",
                    modifier = Modifier
                        .size(150.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                productName,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                productDescription,
                color = Color(0xFFAAAAAA),
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { onAccept(barcode) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF53D22D)
                    )
                ) {
                    Text("Tak, akceptuj", color = Color.Black, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { onDismiss() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2A2A2A)
                    )
                ) {
                    Text("Nie, to inny", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
