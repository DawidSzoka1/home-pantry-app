package com.dawid.frontend.recipe.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.RamenDining
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.dawid.frontend.recipe.Recipe
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun RecipeItemCard(
    recipe: Recipe,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = true) { }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (recipe.imageUrl?.isNotBlank() ?: false) {
            AsyncImage(
                model = recipe.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(CustomFrontendTheme.colors.textSecondary.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.RamenDining,
                    contentDescription = null,
                    tint = CustomFrontendTheme.colors.textSecondary
                )
            }
        }

        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                recipe.name,
                fontWeight = FontWeight.SemiBold,
                color = CustomFrontendTheme.colors.defaultText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${recipe.cook_time_minutes} min",
                    color = CustomFrontendTheme.colors.textSecondary,
                    fontSize = 13.sp
                )
                Text(" · ", color = CustomFrontendTheme.colors.textSecondary)
                if (recipe.isAvailable == true) {
                    Text("Dostępne", color = CustomFrontendTheme.colors.accent, fontSize = 13.sp)
                } else {
                    Text("Brakuje 2", color = Color(0xFFFF9800), fontSize = 13.sp)
                }
            }
        }

        IconButton(onClick = { /* toggle favorite */ }) {
            Icon(
                if (recipe.isAvailable == true) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Ulubione",
                tint = if (recipe.isAvailable == true) CustomFrontendTheme.colors.accent else CustomFrontendTheme.colors.textSecondary
            )
        }
    }
}