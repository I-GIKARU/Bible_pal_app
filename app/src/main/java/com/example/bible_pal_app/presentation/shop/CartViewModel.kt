package com.example.bible_pal_app.presentation.shop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bible_pal_app.data.local.CartManager
import com.example.bible_pal_app.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CartViewModel(
    private val productRepository: ProductRepository,
    private val cartManager: CartManager
) : ViewModel() {

    private val _cartItems = MutableStateFlow<List<CartManager.CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartManager.CartItem>> = _cartItems.asStateFlow()

    private val _cartTotal = MutableStateFlow(0.0)
    val cartTotal: StateFlow<Double> = _cartTotal.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadCartItems()
        observeCartChanges()
    }

    private fun observeCartChanges() {
        viewModelScope.launch {
            cartManager.cartItems.collect { items ->
                _cartItems.value = items
            }
        }
        
        viewModelScope.launch {
            cartManager.cartTotal.collect { total ->
                _cartTotal.value = total
            }
        }
    }

    private fun loadCartItems() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                productRepository.getCartItems()
                    .onSuccess { items ->
                        _cartItems.value = items
                        _error.value = null
                    }
                    .onFailure { exception ->
                        _error.value = exception.message
                    }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateQuantity(productId: String, newQuantity: Int) {
        viewModelScope.launch {
            try {
                productRepository.updateCartQuantity(productId, newQuantity)
                    .onSuccess {
                        _error.value = null
                    }
                    .onFailure { exception ->
                        _error.value = exception.message
                    }
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun removeFromCart(productId: String) {
        viewModelScope.launch {
            try {
                productRepository.removeFromCart(productId)
                    .onSuccess {
                        _error.value = null
                    }
                    .onFailure { exception ->
                        _error.value = exception.message
                    }
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            try {
                productRepository.clearCart()
                    .onSuccess {
                        _error.value = null
                    }
                    .onFailure { exception ->
                        _error.value = exception.message
                    }
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
