package com.example.bible_pal_app.presentation.shop

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bible_pal_app.data.model.Product
import com.example.bible_pal_app.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProductDetailUiState(
    val isLoading: Boolean = false,
    val product: Product? = null,
    val quantity: Int = 1,
    val isAddingToCart: Boolean = false,
    val error: String? = null
)

class ProductDetailViewModel(
    private val productRepository: ProductRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ProductDetailUiState())
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()
    
    fun loadProduct(productId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            productRepository.getProductById(productId)
                .onSuccess { product ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        product = product
                    )
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message
                    )
                }
        }
    }
    
    fun updateQuantity(newQuantity: Int) {
        val maxQuantity = _uiState.value.product?.stockQuantity ?: 99
        val validQuantity = newQuantity.coerceIn(1, maxQuantity)
        _uiState.value = _uiState.value.copy(quantity = validQuantity)
    }
    
    fun addToCart() {
        val product = _uiState.value.product ?: return
        val quantity = _uiState.value.quantity
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isAddingToCart = true, error = null)
            
            // Create a cart item with the current product and quantity
            val cartProduct = product.copy() // Use the current product
            productRepository.addToCart(cartProduct)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(isAddingToCart = false)
                    // Reset quantity after successful add to cart
                    _uiState.value = _uiState.value.copy(quantity = 1)
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isAddingToCart = false,
                        error = exception.message ?: "Failed to add to cart"
                    )
                }
        }
    }
    
    fun addToWishlist() {
        val product = _uiState.value.product ?: return
        
        viewModelScope.launch {
            productRepository.addToWishlist(product)
                .onSuccess {
                    // TODO: Update UI to show wishlist status
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(error = exception.message)
                }
        }
    }
    
    fun shareProduct() {
        val product = _uiState.value.product ?: return
        
        // TODO: Implement actual sharing functionality
        // For now, just track the share event
        viewModelScope.launch {
            productRepository.trackProductShare(product.id)
                .onSuccess {
                    // Share tracked successfully
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(error = exception.message)
                }
        }
    }
}
