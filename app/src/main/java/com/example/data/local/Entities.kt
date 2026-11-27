package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object UserRole {
    const val CUSTOMER = "CUSTOMER"
    const val ADMIN = "ADMIN"
}

object ApparelGender {
    const val MEN = "MEN"
    const val WOMEN = "WOMEN"
}

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["email"], unique = true),
        Index(value = ["membershipId"], unique = true)
    ]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val email: String,
    val phone: String,
    val passwordHash: String,
    val role: String = UserRole.CUSTOMER,
    val membershipId: String,
    val qrPayload: String,
    val stampsCount: Int = 0,
    val lifetimeStamps: Int = 0,
    val totalSpentInr: Double = 0.0,
    val registeredViaQr: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "stamp_transactions")
data class StampTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val customerName: String,
    val membershipId: String,
    val deltaStamps: Int,
    val purchaseAmountInr: Double = 0.0,
    val type: String, // EARN, REDEEM, ADJUST, BONUS
    val note: String,
    val issuedByAdmin: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "rewards")
data class RewardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val stampsRequired: Int,
    val badgeText: String,
    val colorKey: String = "BURGUNDY", // BURGUNDY, TEAL, ORANGE, GREEN
    val isActive: Boolean = true
)

@Entity(tableName = "offers")
data class OfferEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subtitle: String,
    val discountTag: String,
    val promoCode: String,
    val segment: String = "ALL", // MEN, WOMEN, ALL
    val colorKey: String = "ORANGE", // BURGUNDY, TEAL, ORANGE, NAVY
    val validUntil: String,
    val isActive: Boolean = true
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val gender: String, // MEN, WOMEN
    val category: String,
    val samplePriceLabel: String, // Clearly marked sample or store-set price
    val sampleStockLabel: String, // Clearly marked sample preview or store-set status
    val isSampleItem: Boolean = true,
    val fitNote: String,
    val fabricNote: String,
    val sizesCsv: String,
    val swatchHex: Long,
    val imageKey: String, // MENS_SHOWCASE, WOMENS_SHOWCASE, NEW_ARRIVALS, HERO
    val isNewArrival: Boolean = false
)

@Entity(tableName = "loyalty_rules")
data class LoyaltyRuleEntity(
    @PrimaryKey val id: Int = 1,
    val stampsPerReward: Int = 10,
    val minPurchaseForStampInr: Int = 500,
    val welcomeBonusStamps: Int = 1,
    val programActive: Boolean = true,
    val storeQrCode: String = "BONFREE-STORE-01",
    val updatedAt: Long = System.currentTimeMillis()
)
