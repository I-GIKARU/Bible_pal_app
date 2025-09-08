package com.example.bible_pal_app.data.model

import com.google.gson.annotations.SerializedName

data class Content(
    val id: String,
    val title: String,
    val description: String? = null,
    val content: String? = null,
    val type: ContentType,
    @SerializedName("image_url")
    val imageUrl: String? = null,
    @SerializedName("audio_url")
    val audioUrl: String? = null,
    @SerializedName("video_url")
    val videoUrl: String? = null,
    val category: String? = null,
    val tags: List<String> = emptyList(),
    @SerializedName("is_featured")
    val isFeatured: Boolean = false,
    @SerializedName("is_premium")
    val isPremium: Boolean = false,
    @SerializedName("view_count")
    val viewCount: Int = 0,
    @SerializedName("like_count")
    val likeCount: Int = 0,
    @SerializedName("share_count")
    val shareCount: Int = 0,
    @SerializedName("is_liked")
    val isLiked: Boolean = false,
    @SerializedName("is_bookmarked")
    val isBookmarked: Boolean = false,
    val duration: Int? = null, // in seconds for audio/video
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String? = null,
    val author: User? = null
) {
    val formattedDuration: String?
        get() = duration?.let { seconds ->
            val minutes = seconds / 60
            val remainingSeconds = seconds % 60
            String.format("%d:%02d", minutes, remainingSeconds)
        }
    
    // Add missing computed properties
    val readTime: String
        get() = when (type) {
            ContentType.ARTICLE -> "${(content?.length ?: 0) / 200} min read"
            ContentType.AUDIO, ContentType.VIDEO -> formattedDuration ?: "Unknown"
            else -> "5 min read"
        }
    
    val typeIcon: String
        get() = when (type) {
            ContentType.ARTICLE -> "📖"
            ContentType.AUDIO -> "🎵"
            ContentType.VIDEO -> "🎥"
            ContentType.DEVOTIONAL -> "🙏"
            ContentType.SERMON -> "⛪"
            ContentType.BIBLE_STUDY -> "📚"
        }
    
    val body: String
        get() = content ?: description ?: ""
    
    val contentType: String
        get() = type.name.lowercase().replace("_", " ")
}

enum class ContentType {
    @SerializedName("article")
    ARTICLE,
    @SerializedName("audio")
    AUDIO,
    @SerializedName("video")
    VIDEO,
    @SerializedName("devotional")
    DEVOTIONAL,
    @SerializedName("sermon")
    SERMON,
    @SerializedName("bible_study")
    BIBLE_STUDY
}

data class ContentCategory(
    val id: String,
    val name: String,
    val description: String? = null,
    @SerializedName("icon_url")
    val iconUrl: String? = null,
    @SerializedName("content_count")
    val contentCount: Int = 0
)
