package com.example.composerawproject.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class Category(
    val id: Int,
    val name: String,
    val imageUrl: String,
)
