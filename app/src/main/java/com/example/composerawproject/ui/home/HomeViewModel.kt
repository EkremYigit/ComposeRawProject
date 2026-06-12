package com.example.composerawproject.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.composerawproject.data.model.FilterState
import com.example.composerawproject.data.model.Product
import com.example.composerawproject.data.repository.CartRepository
import com.example.composerawproject.data.repository.FavoritesRepository
import com.example.composerawproject.data.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository,
    private val favoritesRepository: FavoritesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    val favoriteIds: StateFlow<Set<Int>> = favoritesRepository.favoriteIds
    val cartCount: StateFlow<Int> = cartRepository.totalQuantity

    private val queryFlow = MutableStateFlow("")
    private var nextPage = 0

    init {
        loadSections()
        loadFirstPage()
        observeSearch()
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
        queryFlow.value = query
    }

    fun onClearSearch() = onQueryChange("")

    fun applyFilter(filter: FilterState) {
        _uiState.update { it.copy(filter = filter) }
        loadFirstPage()
        if (_uiState.value.isSearchActive) {
            viewModelScope.launch { performSearch(_uiState.value.query) }
        }
    }

    fun loadNextPage() {
        val state = _uiState.value
        if (state.isAppendingPage || !state.canLoadMore || state.isFirstPageLoading || state.isSearchActive) {
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAppendingPage = true) }
            val page = productRepository.getProductPage(nextPage, PAGE_SIZE, _uiState.value.filter)
            nextPage += 1
            _uiState.update {
                it.copy(
                    allProducts = it.allProducts + page.items,
                    canLoadMore = page.hasMore,
                    isAppendingPage = false,
                )
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            try {
                coroutineScope {
                    val forYou = async { productRepository.getForYou() }
                    val flash = async { productRepository.getFlashSale() }
                    val best = async { productRepository.getBestSellers() }
                    val cats = async { productRepository.getCategories() }
                    val firstPage = async { productRepository.getProductPage(0, PAGE_SIZE, _uiState.value.filter) }
                    val page = firstPage.await()
                    nextPage = 1
                    _uiState.update {
                        it.copy(
                            forYou = SectionData(false, forYou.await()),
                            flashSale = SectionData(false, flash.await()),
                            bestSellers = SectionData(false, best.await()),
                            categories = cats.await(),
                            allProducts = page.items,
                            canLoadMore = page.hasMore,
                            isFirstPageLoading = false,
                        )
                    }
                }
            } finally {
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    fun toggleFavorite(productId: Int) = favoritesRepository.toggle(productId)

    fun addToCart(product: Product) = cartRepository.add(product)

    private fun loadSections() {
        viewModelScope.launch {
            _uiState.update { it.copy(forYou = it.forYou.copy(isLoading = true)) }
            val data = productRepository.getForYou()
            _uiState.update { it.copy(forYou = SectionData(false, data)) }
        }
        viewModelScope.launch {
            val data = productRepository.getFlashSale()
            _uiState.update { it.copy(flashSale = SectionData(false, data)) }
        }
        viewModelScope.launch {
            val data = productRepository.getBestSellers()
            _uiState.update { it.copy(bestSellers = SectionData(false, data)) }
        }
        viewModelScope.launch {
            val cats = productRepository.getCategories()
            _uiState.update { it.copy(categories = cats) }
        }
    }

    private fun loadFirstPage() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isFirstPageLoading = true, allProducts = emptyList(), canLoadMore = true)
            }
            val page = productRepository.getProductPage(0, PAGE_SIZE, _uiState.value.filter)
            nextPage = 1
            _uiState.update {
                it.copy(
                    allProducts = page.items,
                    canLoadMore = page.hasMore,
                    isFirstPageLoading = false,
                )
            }
        }
    }

    private fun observeSearch() {
        viewModelScope.launch {
            queryFlow
                .debounce(300)
                .distinctUntilChanged()
                .collectLatest { query -> performSearch(query) }
        }
    }

    private suspend fun performSearch(query: String) {
        if (query.isBlank()) {
            _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
            return
        }
        _uiState.update { it.copy(isSearching = true) }
        val results = productRepository.search(query, _uiState.value.filter)
        _uiState.update { it.copy(searchResults = results, isSearching = false) }
    }

    private companion object {
        const val PAGE_SIZE = 10
    }
}
