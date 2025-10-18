package com.dawid.frontend.presentation.index

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


@Composable
fun IndexContent(
    textDefault: Color,
    cardColor: Color,
    textSecondary: Color,
    accent: Color,
    indexData: List<IndexItem>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(10.dp)) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(10.dp)
            ) {
                Text(
                    text = "Kończące się produkty: 5",
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Sprawdź magazyn, aby uzupełnić zapasy.",
                        color = textSecondary,
                        fontSize = 14.sp
                    )
                    Button(
                        onClick = { /* Zobacz */ },
                        colors = ButtonDefaults.buttonColors(containerColor = textDefault),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Zobacz", color = Color.White)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.size(16.dp))

        Column {
            for (row in indexData.chunked(2)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (tile in row) {
                        IndexCard(
                            item = tile,
                            modifier = Modifier.weight(1f),
                            textSecondary = textSecondary,
                            cardColor = cardColor,
                            textDefault = textDefault,
                            accent = accent
                        )
                    }
                }
            }
        }
    }
}