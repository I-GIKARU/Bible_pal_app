package com.example.bible_pal_app.data.model

import kotlinx.serialization.Serializable

/**
 * Generic API response wrapper
 */
@Serializable
data class ApiResponse<T>(
    val data: T,
    val message: String? = null,
    val success: Boolean = true,
    val status: Int = 200
)

/**
 * Paginated response wrapper for lists
 */
@Serializable
data class PaginatedResponse<T>(
    val items: List<T>,
    val total: Int,
    val page: Int,
    val limit: Int,
    val totalPages: Int,
    val hasNext: Boolean,
    val hasPrevious: Boolean
) {
    companion object {
        fun <T> empty(): PaginatedResponse<T> = PaginatedResponse(
            items = emptyList(),
            total = 0,
            page = 1,
            limit = 10,
            totalPages = 0,
            hasNext = false,
            hasPrevious = false
        )
    }
}

/**
 * Error response model
 */
@Serializable
data class ErrorResponse(
    val error: String,
    val message: String? = null,
    val details: Map<String, String>? = null,
    val status: Int = 400
)
