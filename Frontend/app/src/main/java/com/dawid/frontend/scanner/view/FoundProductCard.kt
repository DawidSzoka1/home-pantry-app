package com.dawid.frontend.scanner.view

import androidx.compose.runtime.Composable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage


@Composable
fun FoundProductCard(
    barcode: String,
    onAccept: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1A1A1A), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {

        Column {

            // ❌ ikona zamknięcia
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.TopEnd
            ) {
                Text(
                    text = "✕",
                    color = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier
                        .padding(4.dp)
                        .clickable { onDismiss() }
                )
            }

            // Tytuł
            Text(
                "Znaleziono produkt",
                color = Color(0xFF53D22D),
                fontSize = 18.sp
            )

            Spacer(Modifier.height(8.dp))

            // Dane produktu (na sztywno)
            Row(verticalAlignment = Alignment.CenterVertically) {

                AsyncImage(
                    model = "https://picsum.photos/200",
                    contentDescription = null,
                    modifier = Modifier
                        .size(70.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(Modifier.width(12.dp))

                Column {
                    Text(
                        "Jogurt naturalny 400g",
                        color = Color.White,
                        fontSize = 16.sp
                    )
                    Text(
                        "Kod kreskowy: $barcode",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // 🔥 PRZYCISK AKCEPTACJI
            Button(
                onClick = { onAccept(barcode) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(100.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF53D22D)
                )
            ) {
                Text("Zobacz szczegóły", color = Color.Black)
            }

            Spacer(Modifier.height(8.dp))


            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(100.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF272727)
                )
            ) {
                Text("Anuluj", color = Color.White)
            }
        }
    }
}


