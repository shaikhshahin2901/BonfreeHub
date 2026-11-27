package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BonfreeDao {

    // Users
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeUserById(userId: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Long): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE UPPER(membershipId) = UPPER(:membershipId) LIMIT 1")
    suspend fun getUserByMembershipId(membershipId: String): UserEntity?

    @Query("SELECT * FROM users WHERE role = 'CUSTOMER' ORDER BY createdAt DESC")
    fun observeAllCustomers(): Flow<List<UserEntity>>

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    // Stamp Transactions
    @Query("SELECT * FROM stamp_transactions WHERE customerId = :customerId ORDER BY createdAt DESC")
    fun observeTransactionsForCustomer(customerId: Long): Flow<List<StampTransactionEntity>>

    @Query("SELECT * FROM stamp_transactions ORDER BY createdAt DESC LIMIT 100")
    fun observeRecentTransactions(): Flow<List<StampTransactionEntity>>

    @Insert
    suspend fun insertTransaction(tx: StampTransactionEntity): Long

    // Rewards
    @Query("SELECT * FROM rewards WHERE isActive = 1 ORDER BY stampsRequired ASC")
    fun observeActiveRewards(): Flow<List<RewardEntity>>

    @Query("SELECT * FROM rewards ORDER BY stampsRequired ASC")
    fun observeAllRewards(): Flow<List<RewardEntity>>

    @Query("SELECT * FROM rewards WHERE id = :rewardId LIMIT 1")
    suspend fun getRewardById(rewardId: Long): RewardEntity?

    @Query("SELECT COUNT(*) FROM rewards")
    suspend fun getRewardCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReward(reward: RewardEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRewards(rewards: List<RewardEntity>)

    @Query("DELETE FROM rewards WHERE id = :rewardId")
    suspend fun deleteRewardById(rewardId: Long)

    // Offers
    @Query("SELECT * FROM offers WHERE isActive = 1 ORDER BY id DESC")
    fun observeActiveOffers(): Flow<List<OfferEntity>>

    @Query("SELECT * FROM offers ORDER BY id DESC")
    fun observeAllOffers(): Flow<List<OfferEntity>>

    @Query("SELECT COUNT(*) FROM offers")
    suspend fun getOfferCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffer(offer: OfferEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffers(offers: List<OfferEntity>)

    @Query("DELETE FROM offers WHERE id = :offerId")
    suspend fun deleteOfferById(offerId: Long)

    // Products
    @Query("SELECT * FROM products ORDER BY CASE WHEN gender = 'MEN' THEN 0 ELSE 1 END, isNewArrival DESC, id ASC")
    fun observeAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT COUNT(*) FROM products")
    suspend fun getProductCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    @Query("DELETE FROM products WHERE id = :productId")
    suspend fun deleteProductById(productId: Long)

    // Loyalty Rules
    @Query("SELECT * FROM loyalty_rules WHERE id = 1 LIMIT 1")
    fun observeLoyaltyRules(): Flow<LoyaltyRuleEntity?>

    @Query("SELECT * FROM loyalty_rules WHERE id = 1 LIMIT 1")
    suspend fun getLoyaltyRules(): LoyaltyRuleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLoyaltyRules(rules: LoyaltyRuleEntity)

    @Transaction
    suspend fun applyStampAdjustmentTransaction(
        customerId: Long,
        deltaStamps: Int,
        purchaseAmountInr: Double,
        type: String,
        note: String,
        adminName: String
    ): UserEntity {
        val current = getUserById(customerId)
            ?: throw IllegalArgumentException("Customer not found")
        val nextStamps = (current.stampsCount + deltaStamps).coerceAtLeast(0)
        val addedLifetime = if (deltaStamps > 0) deltaStamps else 0
        val updated = current.copy(
            stampsCount = nextStamps,
            lifetimeStamps = current.lifetimeStamps + addedLifetime,
            totalSpentInr = (current.totalSpentInr + purchaseAmountInr).coerceAtLeast(0.0)
        )
        updateUser(updated)
        insertTransaction(
            StampTransactionEntity(
                customerId = current.id,
                customerName = current.fullName,
                membershipId = current.membershipId,
                deltaStamps = deltaStamps,
                purchaseAmountInr = purchaseAmountInr,
                type = type,
                note = note,
                issuedByAdmin = adminName
            )
        )
        return updated
    }

    @Transaction
    suspend fun redeemRewardTransaction(
        customerId: Long,
        rewardId: Long
    ): UserEntity {
        val current = getUserById(customerId)
            ?: throw IllegalArgumentException("Customer not found")
        val reward = getRewardById(rewardId)
            ?: throw IllegalArgumentException("Reward not found")
        if (!reward.isActive) {
            throw IllegalStateException("This reward is currently inactive")
        }
        if (current.stampsCount < reward.stampsRequired) {
            throw IllegalStateException("Not enough stamps to redeem ${reward.title}")
        }
        val updated = current.copy(
            stampsCount = current.stampsCount - reward.stampsRequired
        )
        updateUser(updated)
        insertTransaction(
            StampTransactionEntity(
                customerId = current.id,
                customerName = current.fullName,
                membershipId = current.membershipId,
                deltaStamps = -reward.stampsRequired,
                purchaseAmountInr = 0.0,
                type = "REDEEM",
                note = "Redeemed: ${reward.title}",
                issuedByAdmin = "Self-Service Redemption"
            )
        )
        return updated
    }
}
