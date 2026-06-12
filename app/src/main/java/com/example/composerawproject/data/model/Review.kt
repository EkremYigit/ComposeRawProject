package com.example.composerawproject.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class Review(
    val id: Int,
    val productId: Int,
    val author: String,
    val rating: Int,
    val comment: String,
    val daysAgo: Int,
)
