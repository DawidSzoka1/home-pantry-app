package com.dawid.frontend.recipe.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import com.dawid.frontend.ui.theme.WarningOrange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.global.views.list.ImageItemCard
import com.dawid.frontend.recipe.Recipe
import com.dawid.frontend.ui.theme.CustomFrontendTheme

@Composable
fun RecipeItemCard(
    recipe: Recipe,
    onClick: (String) -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = true) { onClick(recipe.toString()) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ImageItemCard(Icons.Default.RamenDining, recipe.imageUrl)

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
                    "${recipe.cookTimeMinutes} min",
                    color = CustomFrontendTheme.colors.textSecondary,
                    fontSize = 13.sp
                )
                Text(" · ", color = CustomFrontendTheme.colors.textSecondary)
                if (recipe.isPublished == true) {
                    Text("Dostępne", color = CustomFrontendTheme.colors.accent, fontSize = 13.sp)
                } else {
                    Text("Brakuje 2", color = WarningOrange, fontSize = 13.sp)
                }
            }
        }

        IconButton(onClick = { /* toggle favorite */ }) {
            Icon(
                if (recipe.isPublished == true) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Ulubione",
                tint = if (recipe.isPublished == true) CustomFrontendTheme.colors.accent else CustomFrontendTheme.colors.textSecondary
            )
        }
    }
}