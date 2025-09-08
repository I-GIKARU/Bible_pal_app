package com.example.bible_pal_app.data.model

import com.google.gson.annotations.SerializedName

data class UpdateProfileRequest(
    @SerializedName("username")
    val username: String? = null,
    
    @SerializedName("email")
    val email: String? = null,
    
    @SerializedName("first_name")
    val firstName: String? = null,
    
    @SerializedName("last_name")
    val lastName: String? = null,
    
    @SerializedName("bio")
    val bio: String? = null,
    
    @SerializedName("phone")
    val phone: String? = null,
    
    @SerializedName("location")
    val location: String? = null,
    
    @SerializedName("profile_image_url")
    val profileImageUrl: String? = null
)
