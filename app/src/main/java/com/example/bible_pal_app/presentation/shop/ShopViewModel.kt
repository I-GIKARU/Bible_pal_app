package com.example.bible_pal_app.presentation.shop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bible_pal_app.data.model.Product
import com.example.bible_pal_app.data.repository.ProductRepository
import com.example.bible_pal_app.data.local.CartManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import android.util.Log

data class ShopUiState(
    val isLoading: Boolean = false,
    val products: List<Product> = emptyList(),
    val featuredProducts: List<Product> = emptyList(),
    val categories: List<String> = listOf("All", "Books", "Digital Resources", "Handmade Items"),
    val selectedCategory: String = "All",
    val cartItemCount: Int = 0,
    val error: String? = null
)

class ShopViewModel(
    private val productRepository: ProductRepository,
    private val cartManager: CartManager
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ShopUiState())
    val uiState: StateFlow<ShopUiState> = _uiState.asStateFlow()
    
    private var allProducts: List<Product> = emptyList()
    
    init {
        loadProducts()
        observeCartCount()
    }
    
    private fun observeCartCount() {
        viewModelScope.launch {
            cartManager.cartItemCount.collect { count ->
                _uiState.value = _uiState.value.copy(cartItemCount = count)
                Log.d("ShopViewModel", "🛒 Cart count updated: $count")
            }
        }
    }
    
    fun loadProducts() {
        viewModelScope.launch {
            Log.d("ShopViewModel", "🛒 Loading products...")
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                // Load all products
                productRepository.getProducts()
                    .onSuccess { products ->
                        allProducts = products
                        Log.d("ShopViewModel", "✅ Loaded ${allProducts.size} products")
                        
                        // Extract unique categories from products
                        val productCategories = allProducts.mapNotNull { it.category }.distinct()
                        val categories = listOf("All") + productCategories
                        
                        _uiState.value = _uiState.value.copy(
                            products = allProducts,
                            featuredProducts = allProducts.take(6), // Take first 6 as featured
                            categories = categories,
                            isLoading = false
                        )
                    }
                    .onFailure { exception ->
                        Log.e("ShopViewModel", "❌ Failed to load products", exception)
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = exception.message ?: "Failed to load products"
                        )
                    }
                
            } catch (e: Exception) {
                Log.e("ShopViewModel", "💥 Exception loading products", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }
    
    fun filterByCategory(category: String) {
        Log.d("ShopViewModel", "🏷️ Filtering by category: $category")
        
        val filteredProducts = if (category == "All") {
            allProducts
        } else {
            allProducts.filter { it.category.equals(category, ignoreCase = true) }
        }
        
        _uiState.value = _uiState.value.copy(
            products = filteredProducts,
            selectedCategory = category
        )
        
        Log.d("ShopViewModel", "📦 Filtered to ${filteredProducts.size} products")
    }
    
    fun addToCart(productId: String) {
        viewModelScope.launch {
            Log.d("ShopViewModel", "🛒 Adding product $productId to cart")
            
            try {
                // Find the product first
                val product = allProducts.find { it.id == productId }
                if (product != null) {
                    productRepository.addToCart(product)
                        .onSuccess {
                            Log.d("ShopViewModel", "✅ Product added to cart successfully")
                            // Cart count will be updated automatically via CartManager flow
                        }
                        .onFailure { exception ->
                            Log.e("ShopViewModel", "❌ Failed to add to cart", exception)
                            _uiState.value = _uiState.value.copy(
                                error = exception.message ?: "Failed to add item to cart"
                            )
                        }
                } else {
                    _uiState.value = _uiState.value.copy(
                        error = "Product not found"
                    )
                }
            } catch (e: Exception) {
                Log.e("ShopViewModel", "💥 Exception adding to cart", e)
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }
    
    fun searchProducts(query: String) {
        Log.d("ShopViewModel", "🔍 Searching products: '$query'")
        
        val filteredProducts = if (query.isBlank()) {
            // If search is empty, apply current category filter
            if (_uiState.value.selectedCategory == "All") {
                allProducts
            } else {
                allProducts.filter { it.category?.equals(_uiState.value.selectedCategory, ignoreCase = true) == true }
            }
        } else {
            allProducts.filter { product ->
                product.name.contains(query, ignoreCase = true) ||
                product.description?.contains(query, ignoreCase = true) == true ||
                product.category?.contains(query, ignoreCase = true) == true
            }
        }
        
        _uiState.value = _uiState.value.copy(products = filteredProducts)
        Log.d("ShopViewModel", "🔍 Search returned ${filteredProducts.size} products")
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    fun refreshProducts() {
        Log.d("ShopViewModel", "🔄 Refreshing products")
        loadProducts()
    }
}
