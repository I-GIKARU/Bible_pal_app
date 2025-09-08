package com.example.bible_pal_app.data.repository

import com.example.bible_pal_app.data.api.ApiService
import com.example.bible_pal_app.data.model.*

interface DonationRepository {
    suspend fun getCharities(): Result<List<Charity>>
    suspend fun getCommunityCharities(): Result<List<Charity>>
    suspend fun createDonation(
        amount: Double,
        charityId: String,
        isAnonymous: Boolean = false,
        message: String? = null,
        paymentMethod: String
    ): Result<Donation>
    suspend fun getMyDonations(): Result<List<Donation>>
}

class DonationRepositoryImpl(
    private val apiService: ApiService
) : DonationRepository {
    
    override suspend fun getCommunityCharities(): Result<List<Charity>> {
        return try {
            val response = apiService.getCommunityCharities()
            if (response.isSuccessful) {
                val charities = response.body()
                if (charities != null) {
                    Result.success(charities)
                } else {
                    Result.failure(Exception("No community charities found"))
                }
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getCharities(): Result<List<Charity>> {
        return try {
            val response = apiService.getCharities()
            if (response.isSuccessful) {
                val charities = response.body()?.data
                if (charities != null) {
                    Result.success(charities)
                } else {
                    Result.failure(Exception("No charities found"))
                }
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun createDonation(
        amount: Double,
        charityId: String,
        isAnonymous: Boolean,
        message: String?,
        paymentMethod: String
    ): Result<Donation> {
        return try {
            val response = apiService.createDonation(
                DonationRequest(amount, charityId, message, isAnonymous, paymentMethod)
            )
            if (response.isSuccessful) {
                val donation = response.body()?.data
                if (donation != null) {
                    Result.success(donation)
                } else {
                    Result.failure(Exception("Failed to create donation"))
                }
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getMyDonations(): Result<List<Donation>> {
        return try {
            val response = apiService.getMyDonations()
            if (response.isSuccessful) {
                val donations = response.body()?.data
                if (donations != null) {
                    Result.success(donations)
                } else {
                    Result.failure(Exception("No donations found"))
                }
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
