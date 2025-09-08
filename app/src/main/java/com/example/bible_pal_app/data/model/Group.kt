package com.example.bible_pal_app.data.model

import com.google.gson.annotations.SerializedName

data class Group(
    val id: String,
    val name: String,
    val description: String? = null,
    @SerializedName("image_url")
    val imageUrl: String? = null,
    @SerializedName("member_count")
    val memberCount: Int = 0,
    @SerializedName("is_private")
    val isPrivate: Boolean = false,
    @SerializedName("created_at")
    val createdAt: String,
    val admin: User? = null,
    @SerializedName("is_member")
    val isMember: Boolean = false,
    val category: String? = null
) {
    val displayCategory: String
        get() = category ?: "General"
}

data class GroupRequest(
    val name: String,
    val description: String? = null,
    @SerializedName("is_private")
    val isPrivate: Boolean = false
)

data class Charity(
    val id: String,
    val name: String,
    val description: String? = null,
    @SerializedName("image_url")
    val imageUrl: String? = null,
    @SerializedName("website_url")
    val websiteUrl: String? = null,
    val category: String? = null,
    // Add missing properties for UI
    @SerializedName("donation_link")
    val donationLink: String? = null,
    @SerializedName("progress_percentage")
    val progressPercentage: Float = 0f,
    @SerializedName("current_amount")
    val currentAmount: Double = 0.0,
    @SerializedName("goal_amount")
    val goalAmount: Double = 0.0,
    @SerializedName("display_category")
    val displayCategory: String? = null
) {
    val formattedCurrentAmount: String
        get() = "$${String.format("%.2f", currentAmount)}"
    
    val formattedGoalAmount: String
        get() = "$${String.format("%.2f", goalAmount)}"
}
