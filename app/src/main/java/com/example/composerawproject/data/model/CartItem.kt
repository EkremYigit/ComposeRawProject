package com.example.composerawproject.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class CartItem(
    val product: Product,
    val quantity: Int,
) {
    val lineTotal: Double get() = product.finalPrice * quantity
}
