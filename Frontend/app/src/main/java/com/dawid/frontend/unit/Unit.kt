package com.dawid.frontend.unit

import com.google.gson.annotations.SerializedName

/**
 * Unit of measurement for ingredients.
 */
data class Unit(
    val id: Int,
    val name: String,
    val abbreviation: String,
    @SerializedName("is_base_unit")
    val isBaseUnit: Boolean = false
)

/**
 * Product unit conversion - defines how much a unit weighs for a specific product.
 */
data class ProductUnitConversion(
    val id: Int,
    val product: Int,
    val unit: Unit,
    val weight: Double
)

/**
 * Default units available when product has no specific conversions.
 */
object DefaultUnits {
    val GRAM = Unit(id = 1, name = "gram", abbreviation = "g", isBaseUnit = true)
    val KILOGRAM = Unit(id = 2, name = "kilogram", abbreviation = "kg", isBaseUnit = false)
    val MILLILITER = Unit(id = 3, name = "milliliter", abbreviation = "ml", isBaseUnit = true)
    val LITER = Unit(id = 4, name = "liter", abbreviation = "l", isBaseUnit = false)
    val PIECE = Unit(id = 5, name = "piece", abbreviation = "szt", isBaseUnit = false)
    val TABLESPOON = Unit(id = 6, name = "tablespoon", abbreviation = "tbsp", isBaseUnit = false)
    val TEASPOON = Unit(id = 7, name = "teaspoon", abbreviation = "tsp", isBaseUnit = false)
    val CUP = Unit(id = 8, name = "cup", abbreviation = "cup", isBaseUnit = false)

    val defaultList = listOf(GRAM, KILOGRAM, MILLILITER, LITER, PIECE, TABLESPOON, TEASPOON, CUP)

    fun getAbbreviations(): List<String> = defaultList.map { it.abbreviation }
}
