package com.example.bible_pal_app.data.model

import com.google.gson.annotations.SerializedName

data class Donation(
    val id: String,
    val amount: Double,
    val currency: String = "USD",
    @SerializedName("charity_id")
    val charityId: String? = null,
    @SerializedName("user_id")
    val userId: String,
    val message: String? = null,
    @SerializedName("is_anonymous")
    val isAnonymous: Boolean = false,
    val status: DonationStatus = DonationStatus.PENDING,
    @SerializedName("payment_method")
    val paymentMethod: String? = null,
    @SerializedName("transaction_id")
    val transactionId: String? = null,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String? = null,
    val charity: Charity? = null,
    val user: User? = null
) {
    val formattedAmount: String
        get() = "$${String.format("%.2f", amount)}"
}

enum class DonationStatus {
    @SerializedName("pending")
    PENDING,
    @SerializedName("completed")
    COMPLETED,
    @SerializedName("failed")
    FAILED,
    @SerializedName("cancelled")
    CANCELLED,
    @SerializedName("refunded")
    REFUNDED
}

data class DonationRequest(
    val amount: Double,
    @SerializedName("charity_id")
    val charityId: String? = null,
    val message: String? = null,
    @SerializedName("is_anonymous")
    val isAnonymous: Boolean = false,
    @SerializedName("payment_method")
    val paymentMethod: String
)

data class DonationSummary(
    @SerializedName("total_amount")
    val totalAmount: Double,
    @SerializedName("donation_count")
    val donationCount: Int,
    @SerializedName("recent_donations")
    val recentDonations: List<Donation>
) {
    val formattedTotalAmount: String
        get() = "$${String.format("%.2f", totalAmount)}"
}
