package com.dawid.frontend.scanner.view

import androidx.compose.runtime.Composable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage


@Composable
fun FoundProductCard(
    barcode: String,
    productName: String = "Mleko UHT 3.2%",
    productDescription: String = "Mleko spożywcze, UHT, 3,2% tłuszczu",
    productImage: String = "https://lh3.googleusercontent.com/aida-public/AB6AXuBHAMcUJYN_nUbN8B-yZ6m8eqHXcV5jZ9mVxwgdvAPyig64KxDq3yqZHO1bc49cbu7VQVPZeq73lWDyfDOxHEnaxbop_dCmxMitvfv7xySu6wzL73pab2sxS2EW6I8ZpPaRCCuvav1oN1PlNaVdvxPOfwbf3AMjsVZaNDJnxSnOgNgQ-WQGz3pYWwh0_sj1O2wGOHPoZWWestQ8ocO3w2kbeZvYiqYBY6ZU-XZffW43p4prBFOuNdYfHFlUbg77Ol5-44dE5WI3sUHq",
    onAccept: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {

    // TŁO Z BLUREM – półprzezroczyste
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f))
    )

    // BOTTOM SHEET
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

            // TYTUŁ
            Text(
                "Czy to ten produkt?",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(12.dp))

            // KOD KRESKOWY + IKONA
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

            // ZDJĘCIE PRODUKTU
            AsyncImage(
                model = productImage,
                contentDescription = "Zdjęcie produktu",
                modifier = Modifier
                    .size(150.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(16.dp))

            // NAZWA PRODUKTU
            Text(
                productName,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            // OPIS
            Text(
                productDescription,
                color = Color(0xFFAAAAAA),
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            // PRZYCISKI
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // AKCEPTUJ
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

                // ANULUJ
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
