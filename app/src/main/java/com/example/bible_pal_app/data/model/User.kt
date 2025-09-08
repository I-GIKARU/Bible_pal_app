package com.example.bible_pal_app.data.model

import com.google.gson.annotations.SerializedName

data class User(
    val id: Int,
    val username: String? = null,
    val email: String? = null,
    @SerializedName("first_name")
    val firstName: String? = null,
    @SerializedName("last_name")
    val lastName: String? = null,
    val bio: String? = null,
    @SerializedName("avatar_url")
    val avatar: String? = null,
    @SerializedName("profile_image_url")
    val profileImageUrl: String? = null,
    val role: String? = null,
    @SerializedName("is_verified")
    val isVerified: Boolean = false,
    @SerializedName("is_pastor")
    val isPastor: Boolean = false,
    @SerializedName("is_therapist")
    val isTherapist: Boolean = false,
    @SerializedName("is_admin")
    val isAdmin: Boolean = false,
    @SerializedName("is_email_verified")
    val isEmailVerified: Boolean = false,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null
) {
    val fullName: String
        get() = listOfNotNull(firstName, lastName).joinToString(" ").ifBlank { 
            username ?: email?.substringBefore("@") ?: "User"
        }
    
    val displayName: String
        get() = when {
            !firstName.isNullOrBlank() && !lastName.isNullOrBlank() -> "$firstName $lastName"
            !firstName.isNullOrBlank() -> firstName
            !lastName.isNullOrBlank() -> lastName
            !username.isNullOrBlank() -> username
            !email.isNullOrBlank() -> email.substringBefore("@")
            else -> "User"
        }
}
