package com.example.composerawproject.ui.detail

import com.example.composerawproject.data.model.Product
import com.example.composerawproject.data.model.Review

data class ProductDetailUiState(
    val isLoading: Boolean = true,
    val product: Product? = null,
    val reviews: List<Review> = emptyList(),
    val areReviewsLoading: Boolean = true,
)
