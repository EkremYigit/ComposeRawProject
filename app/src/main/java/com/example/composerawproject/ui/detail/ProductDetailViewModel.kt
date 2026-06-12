package com.example.composerawproject.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.composerawproject.data.repository.CartRepository
import com.example.composerawproject.data.repository.FavoritesRepository
import com.example.composerawproject.data.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

const val PRODUCT_ID_ARG = "productId"

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository,
    private val favoritesRepository: FavoritesRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val productId: Int = savedStateHandle.get<Int>(PRODUCT_ID_ARG) ?: -1

    private val _uiState = MutableStateFlow(ProductDetailUiState())
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    val favoriteIds: StateFlow<Set<Int>> = favoritesRepository.favoriteIds
    val cartCount: StateFlow<Int> = cartRepository.totalQuantity

    init {
        loadProduct()
        loadReviews()
    }

    fun toggleFavorite() = favoritesRepository.toggle(productId)

    fun addToCart() {
        _uiState.value.product?.let { cartRepository.add(it) }
    }

    private fun loadProduct() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val product = productRepository.getProductById(productId)
            _uiState.update { it.copy(product = product, isLoading = false) }
        }
    }

    private fun loadReviews() {
        viewModelScope.launch {
            _uiState.update { it.copy(areReviewsLoading = true) }
            val reviews = productRepository.getReviews(productId)
            _uiState.update { it.copy(reviews = reviews, areReviewsLoading = false) }
        }
    }
}
