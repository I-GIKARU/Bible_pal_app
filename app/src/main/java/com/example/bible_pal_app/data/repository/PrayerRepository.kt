package com.example.bible_pal_app.data.repository

import com.example.bible_pal_app.data.api.ApiService
import com.example.bible_pal_app.data.model.*

interface PrayerRepository {
    suspend fun getPrayers(): Result<PaginatedResponse<Prayer>>
    suspend fun getCommunityPrayers(): Result<List<Prayer>>
    suspend fun createPrayer(title: String, content: String, isAnonymous: Boolean = false): Result<Prayer>
    suspend fun createPrayer(prayerData: Map<String, Any>): Result<Prayer>
    suspend fun prayForPrayer(prayerId: String): Result<Prayer>
    suspend fun getMyPrayers(): Result<List<Prayer>>
    suspend fun getUserPrayers(): Result<List<Prayer>>
    suspend fun togglePrayerAnswered(prayerId: String): Result<Unit>
    suspend fun deletePrayer(prayerId: String): Result<Unit>
}

class PrayerRepositoryImpl(
    private val apiService: ApiService
) : PrayerRepository {
    
    override suspend fun getPrayers(): Result<PaginatedResponse<Prayer>> {
        return try {
            val response = apiService.getPrayers()
            if (response.isSuccessful) {
                val prayers = response.body()?.data
                if (prayers != null) {
                    Result.success(prayers)
                } else {
                    Result.failure(Exception("No prayers found"))
                }
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getCommunityPrayers(): Result<List<Prayer>> {
        return try {
            val response = apiService.getCommunityPrayers()
            if (response.isSuccessful) {
                val prayers = response.body()
                if (prayers != null) {
                    Result.success(prayers)
                } else {
                    Result.failure(Exception("No community prayers found"))
                }
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun createPrayer(
        title: String,
        content: String,
        isAnonymous: Boolean
    ): Result<Prayer> {
        return try {
            val prayerData = mapOf(
                "title" to title,
                "content" to content,
                "is_public" to !isAnonymous
            )
            val response = apiService.createPrayer(prayerData)
            if (response.isSuccessful) {
                val prayer = response.body()?.data
                if (prayer != null) {
                    Result.success(prayer)
                } else {
                    Result.failure(Exception("Failed to create prayer"))
                }
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun prayForPrayer(prayerId: String): Result<Prayer> {
        return try {
            val response = apiService.prayForPrayer(prayerId)
            if (response.isSuccessful) {
                val prayer = response.body()?.data
                if (prayer != null) {
                    Result.success(prayer)
                } else {
                    Result.failure(Exception("Failed to pray for prayer"))
                }
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun createPrayer(prayerData: Map<String, Any>): Result<Prayer> {
        return try {
            val response = apiService.createPrayer(prayerData)
            if (response.isSuccessful) {
                val prayer = response.body()?.data
                if (prayer != null) {
                    Result.success(prayer)
                } else {
                    Result.failure(Exception("Failed to create prayer"))
                }
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getMyPrayers(): Result<List<Prayer>> {
        return try {
            val response = apiService.getMyPrayers()
            if (response.isSuccessful) {
                val prayers = response.body()?.data
                if (prayers != null) {
                    Result.success(prayers)
                } else {
                    Result.failure(Exception("No prayers found"))
                }
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getUserPrayers(): Result<List<Prayer>> {
        return getMyPrayers() // Same implementation for now
    }
    
    override suspend fun togglePrayerAnswered(prayerId: String): Result<Unit> {
        return try {
            val response = apiService.togglePrayerAnswered(prayerId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun deletePrayer(prayerId: String): Result<Unit> {
        return try {
            val response = apiService.deletePrayer(prayerId)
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
