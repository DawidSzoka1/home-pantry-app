package com.dawid.frontend.global

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

object IconMapper {
    private val iconMap: Map<String, ImageVector> = mapOf(
        "home" to Icons.Default.Home,
        "favorite" to Icons.Default.Favorite,
        "kitchen" to Icons.Default.Kitchen,
        "shopping_cart" to Icons.Default.ShoppingCart,
        "star" to Icons.Default.Star,
        "inventory" to Icons.Default.Inventory,
        "fastfood" to Icons.Default.Fastfood,
        "restaurant" to Icons.Default.Restaurant
    )

    val availableIcons: List<ImageVector> = iconMap.values.toList()


    fun getIconByName(name: String): ImageVector {
        return iconMap[name] ?: Icons.Default.Home
    }

    fun getNameByIcon(icon: ImageVector): String {
        return iconMap.entries.find { it.value == icon }?.key ?: "home"
    }
}