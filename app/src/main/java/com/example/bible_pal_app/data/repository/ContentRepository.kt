package com.example.bible_pal_app.data.repository

import com.example.bible_pal_app.data.api.ApiService
import com.example.bible_pal_app.data.model.*

interface ContentRepository {
    suspend fun getContent(): Result<PaginatedResponse<Content>>
    suspend fun getAllContent(): Result<List<Content>>
    suspend fun getContentById(contentId: String): Result<Content>
    suspend fun getFeaturedContent(): Result<List<Content>>
    
    // Additional methods for ContentDetailViewModel
    suspend fun toggleContentLike(contentId: String): Result<Content>
    suspend fun toggleContentBookmark(contentId: String): Result<Unit>
    suspend fun trackContentView(contentId: String): Result<Unit>
    suspend fun trackContentShare(contentId: String): Result<Unit>
}

class ContentRepositoryImpl(
    private val apiService: ApiService
) : ContentRepository {
    
    override suspend fun getAllContent(): Result<List<Content>> {
        return try {
            val response = apiService.getAllContent()
            if (response.isSuccessful) {
                val content = response.body()
                if (content != null) {
                    android.util.Log.d("ContentRepository", "Successfully loaded ${content.size} content items")
                    Result.success(content)
                } else {
                    android.util.Log.e("ContentRepository", "Response body is null")
                    Result.failure(Exception("No content found"))
                }
            } else {
                android.util.Log.e("ContentRepository", "API call failed: ${response.code()} - ${response.message()}")
                Result.failure(Exception("API call failed: ${response.message()}"))
            }
        } catch (e: Exception) {
            android.util.Log.e("ContentRepository", "Exception in getAllContent: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    override suspend fun getContent(): Result<PaginatedResponse<Content>> {
        return try {
            val response = apiService.getContent()
            if (response.isSuccessful) {
                val content = response.body()?.data
                if (content != null) {
                    Result.success(content)
                } else {
                    Result.failure(Exception("No content found"))
                }
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getContentById(contentId: String): Result<Content> {
        return try {
            android.util.Log.d("ContentRepository", "Fetching content with ID: $contentId")
            val response = apiService.getContentById(contentId)
            android.util.Log.d("ContentRepository", "API response code: ${response.code()}")
            
            if (response.isSuccessful) {
                val content = response.body()
                if (content != null) {
                    android.util.Log.d("ContentRepository", "Successfully fetched content: ${content.title}")
                    Result.success(content)
                } else {
                    android.util.Log.e("ContentRepository", "Response body is null for content ID: $contentId")
                    Result.failure(Exception("Content not found"))
                }
            } else {
                android.util.Log.e("ContentRepository", "API call failed for content ID $contentId: ${response.code()} - ${response.message()}")
                Result.failure(Exception("API call failed: ${response.message()}"))
            }
        } catch (e: Exception) {
            android.util.Log.e("ContentRepository", "Exception in getContentById for ID $contentId: ${e.message}", e)
            Result.failure(e)
        }
    }
    
    override suspend fun getFeaturedContent(): Result<List<Content>> {
        return try {
            val response = apiService.getFeaturedContent()
            if (response.isSuccessful) {
                val content = response.body()?.data
                if (content != null) {
                    Result.success(content)
                } else {
                    Result.failure(Exception("No featured content found"))
                }
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun toggleContentLike(contentId: String): Result<Content> {
        return try {
            val response = apiService.toggleContentLike(contentId)
            if (response.isSuccessful) {
                val content = response.body()?.data
                if (content != null) {
                    Result.success(content)
                } else {
                    Result.failure(Exception("Failed to toggle like"))
                }
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun toggleContentBookmark(contentId: String): Result<Unit> {
        return try {
            val response = apiService.toggleContentBookmark(contentId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun trackContentView(contentId: String): Result<Unit> {
        return try {
            val response = apiService.trackContentView(contentId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun trackContentShare(contentId: String): Result<Unit> {
        return try {
            val response = apiService.trackContentShare(contentId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
