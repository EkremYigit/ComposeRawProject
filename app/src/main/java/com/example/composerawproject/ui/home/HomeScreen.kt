package com.example.composerawproject.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.composerawproject.data.model.Product
import com.example.composerawproject.ui.components.AppTopBar
import com.example.composerawproject.ui.components.CategoryStrip
import com.example.composerawproject.ui.components.EmptyState
import com.example.composerawproject.ui.components.ProductCard
import com.example.composerawproject.ui.components.ProductCardPlaceholder
import com.example.composerawproject.ui.components.ProductRow
import com.example.composerawproject.ui.components.RemoteImage
import com.example.composerawproject.ui.components.SectionHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onProductClick: (Int) -> Unit,
    onCartClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val cartCount by viewModel.cartCount.collectAsStateWithLifecycle()

    var showFilterSheet by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    // Trigger pagination as the user approaches the end of the all-products list.
    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total = listState.layoutInfo.totalItemsCount
            total > 0 && lastVisible >= total - 3
        }
    }
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) viewModel.loadNextPage()
    }

    // Collapsing banner driven by nested scroll: collapses on scroll up, re-expands at the top.
    val density = LocalDensity.current
    val maxBannerHeightPx = with(density) { 170.dp.toPx() }
    var bannerHeightPx by remember { mutableFloatStateOf(maxBannerHeightPx) }
    val nestedScrollConnection = remember(maxBannerHeightPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                if (delta < 0) {
                    val newHeight = (bannerHeightPx + delta).coerceIn(0f, maxBannerHeightPx)
                    val consumed = newHeight - bannerHeightPx
                    bannerHeightPx = newHeight
                    return Offset(0f, consumed)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                val delta = available.y
                if (delta > 0) {
                    val newHeight = (bannerHeightPx + delta).coerceIn(0f, maxBannerHeightPx)
                    val consumedY = newHeight - bannerHeightPx
                    bannerHeightPx = newHeight
                    return Offset(0f, consumedY)
                }
                return Offset.Zero
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Compose Shop",
                cartCount = cartCount,
                favoriteCount = favoriteIds.size,
                onCartClick = onCartClick,
            )
        },
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .nestedScroll(nestedScrollConnection),
            ) {
                CollapsingBanner(
                    heightPx = bannerHeightPx,
                    maxHeightPx = maxBannerHeightPx,
                    density = density,
                )
                SearchRow(
                    query = state.query,
                    isFilterActive = state.filter.isActive,
                    onQueryChange = viewModel::onQueryChange,
                    onClear = viewModel::onClearSearch,
                    onFilterClick = { showFilterSheet = true },
                )

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (state.isSearchActive) {
                        searchResultsContent(
                            state = state,
                            favoriteIds = favoriteIds,
                            onProductClick = onProductClick,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onAddToCart = viewModel::addToCart,
                        )
                    } else {
                        homeSectionsContent(
                            state = state,
                            favoriteIds = favoriteIds,
                            onProductClick = onProductClick,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onAddToCart = viewModel::addToCart,
                            onCategoryClick = { name ->
                                viewModel.applyFilter(
                                    state.filter.copy(selectedCategories = setOf(name)),
                                )
                            },
                        )
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        FilterSortSheet(
            currentFilter = state.filter,
            categories = state.categories.map { it.name },
            onApply = {
                viewModel.applyFilter(it)
                showFilterSheet = false
            },
            onDismiss = { showFilterSheet = false },
        )
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.homeSectionsContent(
    state: HomeUiState,
    favoriteIds: Set<Int>,
    onProductClick: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onAddToCart: (Product) -> Unit,
    onCategoryClick: (String) -> Unit,
) {
    item(key = "section_for_you") {
        ProductRow(
            title = "For You",
            products = state.forYou.products,
            favoriteIds = favoriteIds,
            onProductClick = onProductClick,
            onToggleFavorite = onToggleFavorite,
            onAddToCart = onAddToCart,
            isLoading = state.forYou.isLoading,
        )
    }
    item(key = "section_flash") {
        ProductRow(
            title = "Flash Sale",
            products = state.flashSale.products,
            favoriteIds = favoriteIds,
            onProductClick = onProductClick,
            onToggleFavorite = onToggleFavorite,
            onAddToCart = onAddToCart,
            isLoading = state.flashSale.isLoading,
            showFlashCountdown = true,
        )
    }
    item(key = "section_categories") {
        Column {
            SectionHeader(title = "Categories")
            CategoryStrip(
                categories = state.categories,
                onCategoryClick = onCategoryClick,
            )
        }
    }
    item(key = "section_best_sellers") {
        ProductRow(
            title = "Best Sellers",
            products = state.bestSellers.products,
            favoriteIds = favoriteIds,
            onProductClick = onProductClick,
            onToggleFavorite = onToggleFavorite,
            onAddToCart = onAddToCart,
            isLoading = state.bestSellers.isLoading,
        )
    }
    item(key = "section_all_header") {
        SectionHeader(title = "All Products")
    }
    if (state.isFirstPageLoading) {
        items(3, key = { "all_placeholder_$it" }) {
            PlaceholderGridRow()
        }
    } else {
        items(state.allProducts.chunked(2), key = { "all_${it.first().id}" }) { rowItems ->
            ProductGridRow(
                rowItems = rowItems,
                favoriteIds = favoriteIds,
                onProductClick = onProductClick,
                onToggleFavorite = onToggleFavorite,
                onAddToCart = onAddToCart,
            )
        }
        if (state.isAppendingPage) {
            item(key = "all_append_loader") {
                AppendLoader()
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.searchResultsContent(
    state: HomeUiState,
    favoriteIds: Set<Int>,
    onProductClick: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onAddToCart: (Product) -> Unit,
) {
    when {
        state.isSearching && state.searchResults.isEmpty() -> {
            items(3, key = { "search_placeholder_$it" }) {
                PlaceholderGridRow()
            }
        }

        state.searchResults.isEmpty() -> {
            item(key = "search_empty") {
                EmptyState(
                    icon = Icons.Filled.SearchOff,
                    title = "No results for \"${state.query}\"",
                    subtitle = "Try a different keyword or adjust your filters.",
                )
            }
        }

        else -> {
            item(key = "search_count") {
                Text(
                    text = "${state.searchResults.size} results",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            items(state.searchResults.chunked(2), key = { "search_${it.first().id}" }) { rowItems ->
                ProductGridRow(
                    rowItems = rowItems,
                    favoriteIds = favoriteIds,
                    onProductClick = onProductClick,
                    onToggleFavorite = onToggleFavorite,
                    onAddToCart = onAddToCart,
                )
            }
        }
    }
}

@Composable
private fun CollapsingBanner(
    heightPx: Float,
    maxHeightPx: Float,
    density: androidx.compose.ui.unit.Density,
) {
    val heightDp = with(density) { heightPx.toDp() }
    val fraction = (heightPx / maxHeightPx).coerceIn(0f, 1f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp)
            .graphicsLayer { alpha = fraction },
    ) {
        RemoteImage(
            url = "https://picsum.photos/seed/compose_shop_banner/1200/600",
            contentDescription = "Brand banner",
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.28f)),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp),
        ) {
            Text(
                text = "Compose Shop",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            Text(
                text = "Deals you'll love, refreshed daily",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
            )
        }
    }
}

@Composable
private fun SearchRow(
    query: String,
    isFilterActive: Boolean,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    onFilterClick: () -> Unit,
) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text("Search products") },
            leadingIcon = {
                Icon(imageVector = Icons.Filled.Search, contentDescription = null)
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = onClear) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
        )
        IconButton(onClick = onFilterClick) {
            Icon(
                imageVector = Icons.Filled.FilterList,
                contentDescription = "Filter and sort",
                tint = if (isFilterActive) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}

@Composable
private fun ProductGridRow(
    rowItems: List<Product>,
    favoriteIds: Set<Int>,
    onProductClick: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onAddToCart: (Product) -> Unit,
) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        rowItems.forEach { product ->
            ProductCard(
                product = product,
                isFavorite = product.id in favoriteIds,
                onClick = { onProductClick(product.id) },
                onToggleFavorite = { onToggleFavorite(product.id) },
                onAddToCart = { onAddToCart(product) },
                modifier = Modifier.weight(1f),
            )
        }
        if (rowItems.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun PlaceholderGridRow() {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ProductCardPlaceholder(modifier = Modifier.weight(1f))
        ProductCardPlaceholder(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun AppendLoader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}
