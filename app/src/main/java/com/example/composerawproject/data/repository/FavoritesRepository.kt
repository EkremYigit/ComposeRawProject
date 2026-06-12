package com.example.composerawproject.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/**
 * App-wide favorites, stored as product ids. A single [StateFlow] keeps every screen consistent.
 */
@Singleton
class FavoritesRepository @Inject constructor() {

    private val _favoriteIds = MutableStateFlow<Set<Int>>(emptySet())
    val favoriteIds: StateFlow<Set<Int>> = _favoriteIds.asStateFlow()

    fun toggle(productId: Int) {
        _favoriteIds.update { current ->
            if (productId in current) current - productId else current + productId
        }
    }

    fun isFavorite(productId: Int): Boolean = productId in _favoriteIds.value
}
