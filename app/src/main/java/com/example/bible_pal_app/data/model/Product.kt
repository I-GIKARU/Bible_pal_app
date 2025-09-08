package com.example.bible_pal_app.data.model

import com.google.gson.annotations.SerializedName

data class Product(
    val id: String,
    val name: String,
    val description: String? = null,
    val price: Double,
    @SerializedName("image_url")
    val imageUrl: String? = null,
    val category: String? = null,
    @SerializedName("is_available")
    val isAvailable: Boolean = true,
    @SerializedName("stock_quantity")
    val stockQuantity: Int? = null,
    val rating: Double? = null,
    @SerializedName("review_count")
    val reviewCount: Int = 0,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null
) {
    val formattedPrice: String
        get() = "$${String.format("%.2f", price)}"
    
    val isInStock: Boolean
        get() = stockQuantity == null || stockQuantity > 0
    
    val formattedRating: String?
        get() = rating?.let { String.format("%.1f", it) }
    
    // Add missing properties for UI compatibility
    val originalPrice: Double?
        get() = null // No original price concept in current model
    
    val calculatedDiscountPercentage: Int
        get() = 0 // No discount concept in current model
    
    val images: List<String>
        get() = listOfNotNull(imageUrl)
}

data class ProductCategory(
    val id: String,
    val name: String,
    val description: String? = null,
    @SerializedName("image_url")
    val imageUrl: String? = null,
    @SerializedName("product_count")
    val productCount: Int = 0
)

data class ProductReview(
    val id: String,
    @SerializedName("product_id")
    val productId: String,
    @SerializedName("user_id")
    val userId: String,
    val rating: Int, // 1-5 stars
    val comment: String? = null,
    @SerializedName("created_at")
    val createdAt: String,
    val user: User? = null
)
