package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object UserRole {
    const val BUYER = "BUYER"
    const val SELLER = "SELLER"
    const val ADMIN = "ADMIN"
}

object VideoStatus {
    const val PENDING = "PENDING"
    const val APPROVED = "APPROVED"
    const val FEATURED = "FEATURED"
    const val REJECTED = "REJECTED"
}

object PaymentStatus {
    const val PENDING_PAYMENT = "PENDING_PAYMENT"
    const val PAID = "PAID"
    const val FAILED = "FAILED"
    const val REFUNDED = "REFUNDED"
}

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val email: String,
    val country: String,
    val role: String,
    val passwordHash: String,
    val passwordSalt: String,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "videos")
data class VideoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sellerId: Long,
    val sellerName: String,
    val title: String,
    val description: String,
    val category: String,
    val country: String,
    val priceInr: Double,
    val isBundle: Boolean = false,
    val bundleCount: Int = 1,
    val durationSec: Int = 45,
    val resolution: String = "4K UHD",
    val previewUri: String = "",
    val thumbnailKey: String = "hero",
    val status: String = VideoStatus.PENDING,
    val salesCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val buyerId: Long,
    val buyerName: String,
    val sellerId: Long,
    val sellerName: String,
    val videoId: Long,
    val videoTitle: String,
    val grossAmountInr: Double,
    val commissionRatePct: Double,
    val commissionAmountInr: Double,
    val sellerEarningInr: Double,
    val paymentStatus: String = PaymentStatus.PENDING_PAYMENT,
    val paymentReference: String = "",
    val isBundle: Boolean = false,
    val bundleCount: Int = 1,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "platform_settings")
data class PlatformSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val commissionRatePct: Double = 15.0,
    val whatsappSupportNumber: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
