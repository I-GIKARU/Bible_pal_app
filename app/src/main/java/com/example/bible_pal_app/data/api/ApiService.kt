package com.example.bible_pal_app.data.api

import com.example.bible_pal_app.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    
    // Authentication
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
    
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>
    
    @GET("auth/me")
    suspend fun getCurrentUser(): Response<User>
    
    @Multipart
    @PUT("auth/me")
    suspend fun updateProfile(
        @Part("first_name") firstName: RequestBody?,
        @Part("last_name") lastName: RequestBody?,
        @Part("bio") bio: RequestBody?,
        @Part avatar: MultipartBody.Part?
    ): Response<User>
    
    @DELETE("auth/me")
    suspend fun deleteAccount(): Response<Unit>
    
    @POST("auth/logout")
    suspend fun logout(): Response<Unit>
    
    // Content
    @GET("content")
    suspend fun getContent(): Response<ApiResponse<PaginatedResponse<Content>>>
    
    @GET("content/all")
    suspend fun getAllContent(): Response<List<Content>>
    
    @GET("content/{id}")
    suspend fun getContentById(@Path("id") contentId: String): Response<Content>
    
    @GET("content/featured")
    suspend fun getFeaturedContent(): Response<ApiResponse<List<Content>>>
    
    // Content Management
    @POST("content/{id}/like")
    suspend fun toggleContentLike(@Path("id") contentId: String): Response<ApiResponse<Content>>
    
    @POST("content/{id}/bookmark")
    suspend fun toggleContentBookmark(@Path("id") contentId: String): Response<ApiResponse<Unit>>
    
    @POST("content/{id}/view")
    suspend fun trackContentView(@Path("id") contentId: String): Response<ApiResponse<Unit>>
    
    @POST("content/{id}/share")
    suspend fun trackContentShare(@Path("id") contentId: String): Response<ApiResponse<Unit>>
    
    // Prayers
    @GET("prayers")
    suspend fun getPrayers(): Response<ApiResponse<PaginatedResponse<Prayer>>>
    
    @GET("community/prayers")
    suspend fun getCommunityPrayers(): Response<List<Prayer>>
    
    @POST("prayers")
    suspend fun createPrayer(@Body request: Map<String, Any>): Response<ApiResponse<Prayer>>
    
    @PUT("prayers/{id}/pray")
    suspend fun prayForPrayer(@Path("id") prayerId: String): Response<ApiResponse<Prayer>>
    
    @GET("prayers/my")
    suspend fun getMyPrayers(): Response<ApiResponse<List<Prayer>>>
    
    @PUT("prayers/{id}/answered")
    suspend fun togglePrayerAnswered(@Path("id") prayerId: String): Response<ApiResponse<Unit>>
    
    @DELETE("prayers/{id}")
    suspend fun deletePrayer(@Path("id") prayerId: String): Response<ApiResponse<Unit>>
    
    // Groups - Updated to match FastAPI patterns
    @GET("community/groups")
    suspend fun getGroups(): Response<List<Group>>
    
    @GET("community/groups/my")  // Match actual FastAPI endpoint
    suspend fun getUserGroups(): Response<List<Group>>
    
    @GET("community/groups/discover")
    suspend fun getDiscoverableGroups(): Response<List<Group>>
    
    @GET("community/groups")
    suspend fun getCommunityGroups(): Response<List<Group>>
    
    @POST("community/groups")
    suspend fun createGroup(@Body request: GroupRequest): Response<Group>
    
    @POST("community/groups/{id}/join")
    suspend fun joinGroup(@Path("id") groupId: String): Response<Unit>
    
    @DELETE("community/groups/{id}/leave")
    suspend fun leaveGroup(@Path("id") groupId: String): Response<Unit>
    
    // Donations & Charities
    @GET("charities")
    suspend fun getCharities(): Response<ApiResponse<List<Charity>>>
    
    @GET("community/charities")
    suspend fun getCommunityCharities(): Response<List<Charity>>
    
    @POST("donations")
    suspend fun createDonation(@Body request: DonationRequest): Response<ApiResponse<Donation>>
    
    @GET("donations/my")
    suspend fun getMyDonations(): Response<ApiResponse<List<Donation>>>
    
    // Shop Products
    @GET("shop/products")
    suspend fun getShopProducts(): Response<List<Map<String, Any?>>>
    
    // Users
    @GET("users/pastors")
    suspend fun getPastors(): Response<List<User>>
}
