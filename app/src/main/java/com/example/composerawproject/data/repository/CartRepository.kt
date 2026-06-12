package com.example.composerawproject.data.repository

import com.example.composerawproject.data.model.CartItem
import com.example.composerawproject.data.model.Product
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/**
 * App-wide cart. Holds a single [StateFlow] so every screen observes the same source of truth.
 */
@Singleton
class CartRepository @Inject constructor() {

    // App-scoped: this singleton lives for the whole process lifetime.
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _items = MutableStateFlow<List<CartItem>>(emptyList())
    val items: StateFlow<List<CartItem>> = _items.asStateFlow()

    val totalQuantity: StateFlow<Int> = _items
        .map { list -> list.sumOf { it.quantity } }
        .stateIn(scope, SharingStarted.Eagerly, 0)

    val totalPrice: StateFlow<Double> = _items
        .map { list -> list.sumOf { it.lineTotal } }
        .stateIn(scope, SharingStarted.Eagerly, 0.0)

    fun add(product: Product) {
        _items.update { current ->
            val existing = current.firstOrNull { it.product.id == product.id }
            if (existing == null) {
                current + CartItem(product, 1)
            } else {
                current.map {
                    if (it.product.id == product.id) it.copy(quantity = it.quantity + 1) else it
                }
            }
        }
    }

    fun increment(productId: Int) {
        _items.update { current ->
            current.map {
                if (it.product.id == productId) it.copy(quantity = it.quantity + 1) else it
            }
        }
    }

    fun decrement(productId: Int) {
        _items.update { current ->
            current.mapNotNull {
                if (it.product.id == productId) {
                    if (it.quantity <= 1) null else it.copy(quantity = it.quantity - 1)
                } else {
                    it
                }
            }
        }
    }

    fun remove(productId: Int) {
        _items.update { current -> current.filterNot { it.product.id == productId } }
    }

    fun clear() {
        _items.value = emptyList()
    }
}
