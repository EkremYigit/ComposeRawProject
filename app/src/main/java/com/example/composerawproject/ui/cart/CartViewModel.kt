package com.example.composerawproject.ui.cart

import androidx.lifecycle.ViewModel
import com.example.composerawproject.data.model.CartItem
import com.example.composerawproject.data.repository.CartRepository
import com.example.composerawproject.data.repository.FavoritesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartRepository: CartRepository,
    favoritesRepository: FavoritesRepository,
) : ViewModel() {

    val items: StateFlow<List<CartItem>> = cartRepository.items
    val totalPrice: StateFlow<Double> = cartRepository.totalPrice
    val cartCount: StateFlow<Int> = cartRepository.totalQuantity
    val favoriteIds: StateFlow<Set<Int>> = favoritesRepository.favoriteIds

    fun increment(productId: Int) = cartRepository.increment(productId)

    fun decrement(productId: Int) = cartRepository.decrement(productId)

    fun remove(productId: Int) = cartRepository.remove(productId)

    fun clear() = cartRepository.clear()
}
