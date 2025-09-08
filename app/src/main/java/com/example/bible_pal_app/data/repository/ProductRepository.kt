package com.example.bible_pal_app.data.repository

import com.example.bible_pal_app.data.api.ApiService
import com.example.bible_pal_app.data.local.CartManager
import com.example.bible_pal_app.data.model.Product
import com.example.bible_pal_app.data.model.ProductCategory
import kotlinx.coroutines.flow.first

interface ProductRepository {
    suspend fun getProducts(): Result<List<Product>>
    suspend fun getProductById(productId: String): Result<Product>
    suspend fun getFeaturedProducts(): Result<List<Product>>
    suspend fun getProductsByCategory(categoryId: String): Result<List<Product>>
    suspend fun searchProducts(query: String): Result<List<Product>>
    
    // Cart operations
    suspend fun getCartItems(): Result<List<CartManager.CartItem>>
    suspend fun getCartItemCount(): Result<Int>
    suspend fun addToCart(product: Product, quantity: Int = 1): Result<Unit>
    suspend fun removeFromCart(productId: String): Result<Unit>
    suspend fun addToWishlist(product: Product): Result<Unit>
    suspend fun trackProductShare(productId: String): Result<Unit>
    suspend fun updateCartQuantity(productId: String, quantity: Int): Result<Unit>
    suspend fun clearCart(): Result<Unit>
}

class ProductRepositoryImpl(
    private val apiService: ApiService,
    private val cartManager: CartManager
) : ProductRepository {
    
    override suspend fun getProducts(): Result<List<Product>> {
        return try {
            val response = apiService.getShopProducts()
            if (response.isSuccessful) {
                val productsData = response.body() ?: emptyList()
                val products = productsData.mapNotNull { productMap ->
                    try {
                        Product(
                            id = productMap["id"]?.toString() ?: return@mapNotNull null,
                            name = productMap["name"]?.toString() ?: return@mapNotNull null,
                            description = productMap["description"]?.toString(),
                            price = (productMap["price"] as? Number)?.toDouble() ?: 0.0,
                            imageUrl = productMap["image_url"]?.toString(),
                            category = productMap["category"]?.toString(),
                            isAvailable = productMap["is_available"] as? Boolean ?: true,
                            stockQuantity = (productMap["stock_quantity"] as? Number)?.toInt(),
                            rating = (productMap["rating"] as? Number)?.toDouble(),
                            reviewCount = (productMap["review_count"] as? Number)?.toInt() ?: 0,
                            createdAt = productMap["created_at"]?.toString(),
                            updatedAt = productMap["updated_at"]?.toString()
                        )
                    } catch (e: Exception) {
                        null
                    }
                }
                Result.success(products)
            } else {
                Result.failure(Exception("Failed to fetch products"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getProductById(productId: String): Result<Product> {
        return try {
            val products = getProducts().getOrNull() ?: emptyList()
            val product = products.find { it.id == productId }
            if (product != null) {
                Result.success(product)
            } else {
                Result.failure(Exception("Product not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getFeaturedProducts(): Result<List<Product>> {
        return try {
            val products = getProducts().getOrNull() ?: emptyList()
            // For now, return first 6 products as featured
            Result.success(products.take(6))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getProductsByCategory(categoryId: String): Result<List<Product>> {
        return try {
            val products = getProducts().getOrNull() ?: emptyList()
            val filteredProducts = products.filter { it.category == categoryId }
            Result.success(filteredProducts)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun searchProducts(query: String): Result<List<Product>> {
        return try {
            val products = getProducts().getOrNull() ?: emptyList()
            val filteredProducts = products.filter { 
                it.name.contains(query, ignoreCase = true) ||
                it.description?.contains(query, ignoreCase = true) == true ||
                it.category?.contains(query, ignoreCase = true) == true
            }
            Result.success(filteredProducts)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // Cart operations
    override suspend fun getCartItems(): Result<List<CartManager.CartItem>> {
        return try {
            val items = cartManager.cartItems.first()
            Result.success(items)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getCartItemCount(): Result<Int> {
        return try {
            val count = cartManager.cartItemCount.first()
            Result.success(count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun addToCart(product: Product, quantity: Int): Result<Unit> {
        return try {
            cartManager.addToCart(product, quantity)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun removeFromCart(productId: String): Result<Unit> {
        return try {
            cartManager.removeFromCart(productId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun updateCartQuantity(productId: String, quantity: Int): Result<Unit> {
        return try {
            cartManager.updateQuantity(productId, quantity)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun clearCart(): Result<Unit> {
        return try {
            cartManager.clearCart()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun addToWishlist(product: Product): Result<Unit> {
        return try {
            // TODO: Implement wishlist functionality
            // For now, just return success
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun trackProductShare(productId: String): Result<Unit> {
        return try {
            // TODO: Implement product share tracking
            // For now, just return success
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
