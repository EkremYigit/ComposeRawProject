package com.example.composerawproject.data.model

import androidx.compose.runtime.Immutable

enum class SortOption(val label: String) {
    Popularity("Popularity"),
    PriceLowToHigh("Price: Low to High"),
    PriceHighToLow("Price: High to Low"),
}

@Immutable
data class FilterState(
    val minPrice: Float = PRICE_FLOOR,
    val maxPrice: Float = PRICE_CEILING,
    val selectedCategories: Set<String> = emptySet(),
    val sortOption: SortOption = SortOption.Popularity,
) {
    val isActive: Boolean
        get() = minPrice > PRICE_FLOOR ||
            maxPrice < PRICE_CEILING ||
            selectedCategories.isNotEmpty() ||
            sortOption != SortOption.Popularity

    companion object {
        const val PRICE_FLOOR = 0f
        const val PRICE_CEILING = 500f
    }
}
