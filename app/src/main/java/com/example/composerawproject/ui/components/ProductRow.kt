package com.example.composerawproject.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.composerawproject.data.model.Product

private val HorizontalCardWidth = 168.dp

/**
 * A titled, horizontally scrolling product section. Favorite lookups are passed in as a [Set] so
 * the row reflects the shared favorites state.
 */
@Composable
fun ProductRow(
    title: String,
    products: List<Product>,
    favoriteIds: Set<Int>,
    onProductClick: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onAddToCart: (Product) -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    showFlashCountdown: Boolean = false,
) {
    Column(modifier = modifier) {
        SectionHeader(title = title)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (isLoading) {
                items(4) {
                    ProductCardPlaceholder(modifier = Modifier.width(HorizontalCardWidth))
                }
            } else {
                items(products, key = { it.id }) { product ->
                    ProductCard(
                        product = product,
                        isFavorite = product.id in favoriteIds,
                        onClick = { onProductClick(product.id) },
                        onToggleFavorite = { onToggleFavorite(product.id) },
                        onAddToCart = { onAddToCart(product) },
                        showFlashCountdown = showFlashCountdown,
                        modifier = Modifier.width(HorizontalCardWidth),
                    )
                }
            }
        }
    }
}
