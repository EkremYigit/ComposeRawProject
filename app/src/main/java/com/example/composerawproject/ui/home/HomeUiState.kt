package com.example.composerawproject.ui.home

import com.example.composerawproject.data.model.Category
import com.example.composerawproject.data.model.FilterState
import com.example.composerawproject.data.model.Product

data class SectionData(
    val isLoading: Boolean = true,
    val products: List<Product> = emptyList(),
)

data class HomeUiState(
    val forYou: SectionData = SectionData(),
    val flashSale: SectionData = SectionData(),
    val bestSellers: SectionData = SectionData(),
    val categories: List<Category> = emptyList(),
    val allProducts: List<Product> = emptyList(),
    val isFirstPageLoading: Boolean = true,
    val isAppendingPage: Boolean = false,
    val canLoadMore: Boolean = true,
    val isRefreshing: Boolean = false,
    val query: String = "",
    val isSearching: Boolean = false,
    val searchResults: List<Product> = emptyList(),
    val filter: FilterState = FilterState(),
) {
    val isSearchActive: Boolean get() = query.isNotBlank()
}
