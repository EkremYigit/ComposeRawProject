package com.example.composerawproject.data.repository

import com.example.composerawproject.data.mock.MockProductData
import com.example.composerawproject.data.model.Category
import com.example.composerawproject.data.model.FilterState
import com.example.composerawproject.data.model.Product
import com.example.composerawproject.data.model.Review
import com.example.composerawproject.data.model.SortOption
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

data class PagedProducts(
    val items: List<Product>,
    val page: Int,
    val hasMore: Boolean,
)

/**
 * Read-only catalog access backed by [MockProductData]. Every method adds an artificial delay so
 * the UI can show real loading states; there is no real network here.
 */
@Singleton
class ProductRepository @Inject constructor(
    private val mockData: MockProductData,
) {
    val categories: List<Category> get() = mockData.categories

    suspend fun getForYou(): List<Product> {
        delay(700)
        return mockData.products.shuffled().take(16)
    }

    suspend fun getFlashSale(): List<Product> {
        delay(600)
        return mockData.products.filter { it.flashSaleEndEpochMillis != null }
    }

    suspend fun getBestSellers(): List<Product> {
        delay(500)
        return mockData.products.sortedByDescending { it.popularity }.take(16)
    }

    suspend fun getCategories(): List<Category> {
        delay(300)
        return mockData.categories
    }

    suspend fun getProductPage(page: Int, pageSize: Int, filter: FilterState): PagedProducts {
        delay(800)
        val filtered = applyFilter(mockData.products, filter)
        val fromIndex = page * pageSize
        val items = if (fromIndex >= filtered.size) {
            emptyList()
        } else {
            filtered.subList(fromIndex, minOf(fromIndex + pageSize, filtered.size))
        }
        return PagedProducts(
            items = items,
            page = page,
            hasMore = fromIndex + pageSize < filtered.size,
        )
    }

    suspend fun search(query: String, filter: FilterState): List<Product> {
        delay(400)
        val trimmed = query.trim()
        val base = if (trimmed.isEmpty()) {
            mockData.products
        } else {
            mockData.products.filter {
                it.name.contains(trimmed, ignoreCase = true) ||
                    it.category.contains(trimmed, ignoreCase = true)
            }
        }
        return applyFilter(base, filter)
    }

    suspend fun getProductById(id: Int): Product? {
        delay(500)
        return mockData.products.firstOrNull { it.id == id }
    }

    suspend fun getReviews(productId: Int): List<Review> {
        delay(600)
        return mockData.reviewsFor(productId)
    }

    private fun applyFilter(source: List<Product>, filter: FilterState): List<Product> {
        val filtered = source.filter { product ->
            val price = product.finalPrice
            val inPrice = price >= filter.minPrice && price <= filter.maxPrice
            val inCategory = filter.selectedCategories.isEmpty() ||
                product.category in filter.selectedCategories
            inPrice && inCategory
        }
        return when (filter.sortOption) {
            SortOption.Popularity -> filtered.sortedByDescending { it.popularity }
            SortOption.PriceLowToHigh -> filtered.sortedBy { it.finalPrice }
            SortOption.PriceHighToLow -> filtered.sortedByDescending { it.finalPrice }
        }
    }
}
