package com.example.composerawproject.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class Spec(
    val label: String,
    val value: String,
)

@Immutable
data class Product(
    val id: Int,
    val name: String,
    val description: String,
    val category: String,
    val price: Double,
    val discountPercent: Int,
    val rating: Double,
    val popularity: Int,
    val imageUrls: List<String>,
    val specs: List<Spec>,
    // Non-null only for flash-sale products; an absolute end time in epoch millis.
    val flashSaleEndEpochMillis: Long?,
) {
    val hasDiscount: Boolean get() = discountPercent > 0

    val finalPrice: Double
        get() = if (hasDiscount) price * (100 - discountPercent) / 100.0 else price
}
