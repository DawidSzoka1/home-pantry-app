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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawid.frontend.R
import com.dawid.frontend.global.views.list.RecipeImage
import com.dawid.frontend.recipe.Recipe
import com.dawid.frontend.ui.theme.CustomFrontendTheme
import com.dawid.frontend.ui.theme.ErrorRed
import com.dawid.frontend.ui.theme.SuccessGreen
import com.dawid.frontend.ui.theme.WarningOrange

@Composable
fun RecipeItemCard(
    recipe: Recipe,
    modifier: Modifier = Modifier,
    onClick: (String) -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = true) { onClick(recipe.id.toString()) }
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Recipe image
        RecipeImage(
            imageUrl = recipe.imageUrl,
            size = 64.dp,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(Modifier.width(12.dp))

        // Text content
        Column(Modifier.weight(1f)) {
            Text(
                text = recipe.name,
                fontWeight = FontWeight.SemiBold,
                color = CustomFrontendTheme.colors.defaultText,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                recipe.cookTimeMinutes?.let { time ->
                    Text(
                        text = "$time min",
                        color = CustomFrontendTheme.colors.textSecondary,
                        fontSize = 13.sp
                    )
                    Text(" · ", color = CustomFrontendTheme.colors.textSecondary)
                }

                if (recipe.isPublished) {
                    Text(
                        text = "Opublikowany",
                        color = CustomFrontendTheme.colors.accent,
                        fontSize = 13.sp
                    )
                } else {
                    Text(
                        text = "Wersja robocza",
                        color = WarningOrange,
                        fontSize = 13.sp
                    )
                }
            }

            // Ingredients count if available
            recipe.ingredients?.let { ingredients ->
                if (ingredients.isNotEmpty()) {
                    Text(
                        text = "${ingredients.size} składników",
                        color = CustomFrontendTheme.colors.textSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Availability indicator
        recipe.canMake?.let { canMake ->
            if (canMake) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = stringResource(R.string.can_make_recipe),
                    tint = SuccessGreen,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                val missingCount = recipe.missingIngredientsCount ?: 0
                Box(
                    modifier = Modifier
                        .background(ErrorRed.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.missing_count, missingCount),
                        color = ErrorRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Spacer(Modifier.width(4.dp))
        }

        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = CustomFrontendTheme.colors.accent.copy(alpha = 0.8f)
        )
    }

    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 8.dp),
        thickness = 1.dp,
        color = CustomFrontendTheme.colors.itemCard
    )
}
