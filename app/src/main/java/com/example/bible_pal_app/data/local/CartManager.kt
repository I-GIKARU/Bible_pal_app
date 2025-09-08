package com.example.bible_pal_app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.bible_pal_app.data.model.Product
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// DataStore extension
private val Context.cartDataStore: DataStore<Preferences> by preferencesDataStore(name = "cart_prefs")

/**
 * Manages shopping cart state using DataStore for persistence
 */
class CartManager(private val context: Context) {
    
    private val dataStore = context.cartDataStore
    private val gson = Gson()
    
    companion object {
        private val CART_ITEMS_KEY = stringPreferencesKey("cart_items")
    }
    
    /**
     * Cart item with quantity
     */
    data class CartItem(
        val product: Product,
        val quantity: Int = 1
    ) {
        val totalPrice: Double
            get() = product.price * quantity
    }
    
    /**
     * Reactive cart items flow
     */
    val cartItems: Flow<List<CartItem>> = dataStore.data.map { preferences ->
        try {
            val cartJson = preferences[CART_ITEMS_KEY]
            if (!cartJson.isNullOrBlank()) {
                val type = object : TypeToken<List<CartItem>>() {}.type
                gson.fromJson<List<CartItem>>(cartJson, type) ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            android.util.Log.e("CartManager", "Failed to parse cart items: ${e.message}", e)
            emptyList()
        }
    }
    
    /**
     * Reactive cart total flow
     */
    val cartTotal: Flow<Double> = cartItems.map { items ->
        items.sumOf { it.totalPrice }
    }
    
    /**
     * Reactive cart item count flow
     */
    val cartItemCount: Flow<Int> = cartItems.map { items ->
        items.sumOf { it.quantity }
    }
    
    /**
     * Add product to cart or increase quantity if already exists
     */
    suspend fun addToCart(product: Product, quantity: Int = 1) {
        try {
            android.util.Log.d("CartManager", "Adding to cart: ${product.name} (qty: $quantity)")
            
            val currentItems = cartItems.first().toMutableList()
            val existingItemIndex = currentItems.indexOfFirst { it.product.id == product.id }
            
            if (existingItemIndex >= 0) {
                // Update existing item quantity
                val existingItem = currentItems[existingItemIndex]
                currentItems[existingItemIndex] = existingItem.copy(
                    quantity = existingItem.quantity + quantity
                )
            } else {
                // Add new item
                currentItems.add(CartItem(product, quantity))
            }
            
            saveCartItems(currentItems)
            android.util.Log.d("CartManager", "✅ Added to cart successfully")
        } catch (e: Exception) {
            android.util.Log.e("CartManager", "❌ Failed to add to cart: ${e.message}", e)
            throw e
        }
    }
    
    /**
     * Remove product from cart completely
     */
    suspend fun removeFromCart(productId: String) {
        try {
            android.util.Log.d("CartManager", "Removing from cart: $productId")
            
            val currentItems = cartItems.first().toMutableList()
            currentItems.removeAll { it.product.id == productId }
            
            saveCartItems(currentItems)
            android.util.Log.d("CartManager", "✅ Removed from cart successfully")
        } catch (e: Exception) {
            android.util.Log.e("CartManager", "❌ Failed to remove from cart: ${e.message}", e)
            throw e
        }
    }
    
    /**
     * Update quantity of specific product in cart
     */
    suspend fun updateQuantity(productId: String, newQuantity: Int) {
        try {
            android.util.Log.d("CartManager", "Updating quantity for $productId to $newQuantity")
            
            if (newQuantity <= 0) {
                removeFromCart(productId)
                return
            }
            
            val currentItems = cartItems.first().toMutableList()
            val itemIndex = currentItems.indexOfFirst { it.product.id == productId }
            
            if (itemIndex >= 0) {
                currentItems[itemIndex] = currentItems[itemIndex].copy(quantity = newQuantity)
                saveCartItems(currentItems)
                android.util.Log.d("CartManager", "✅ Quantity updated successfully")
            } else {
                android.util.Log.w("CartManager", "⚠️ Product not found in cart: $productId")
            }
        } catch (e: Exception) {
            android.util.Log.e("CartManager", "❌ Failed to update quantity: ${e.message}", e)
            throw e
        }
    }
    
    /**
     * Clear all items from cart
     */
    suspend fun clearCart() {
        try {
            android.util.Log.d("CartManager", "Clearing cart")
            
            dataStore.edit { preferences ->
                preferences.remove(CART_ITEMS_KEY)
            }
            
            android.util.Log.d("CartManager", "✅ Cart cleared successfully")
        } catch (e: Exception) {
            android.util.Log.e("CartManager", "❌ Failed to clear cart: ${e.message}", e)
            throw e
        }
    }
    
    /**
     * Check if product is in cart
     */
    suspend fun isInCart(productId: String): Boolean {
        return cartItems.first().any { it.product.id == productId }
    }
    
    /**
     * Get quantity of specific product in cart
     */
    suspend fun getProductQuantity(productId: String): Int {
        return cartItems.first().find { it.product.id == productId }?.quantity ?: 0
    }
    
    /**
     * Save cart items to DataStore
     */
    private suspend fun saveCartItems(items: List<CartItem>) {
        try {
            val cartJson = gson.toJson(items)
            
            dataStore.edit { preferences ->
                preferences[CART_ITEMS_KEY] = cartJson
            }
        } catch (e: Exception) {
            android.util.Log.e("CartManager", "Failed to save cart items: ${e.message}", e)
            throw e
        }
    }
}
