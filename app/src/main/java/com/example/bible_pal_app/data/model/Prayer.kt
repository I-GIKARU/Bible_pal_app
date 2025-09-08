package com.example.bible_pal_app.data.model

import com.google.gson.annotations.SerializedName

data class Prayer(
    val id: Int,
    val title: String,
    val content: String,
    @SerializedName("user_id")
    val userId: Int,
    @SerializedName("is_public")
    val isPublic: Boolean = true,
    @SerializedName("created_at")
    val createdAt: String,
    val user: User? = null
)

data class PrayerRequest(
    val title: String,
    val content: String,
    @SerializedName("is_public")
    val isPublic: Boolean = true
)
