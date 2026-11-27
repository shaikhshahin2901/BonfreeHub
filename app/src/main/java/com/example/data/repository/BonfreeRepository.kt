package com.example.data.repository

import com.example.data.local.ApparelGender
import com.example.data.local.BonfreeDao
import com.example.data.local.LoyaltyRuleEntity
import com.example.data.local.OfferEntity
import com.example.data.local.ProductEntity
import com.example.data.local.RewardEntity
import com.example.data.local.StampTransactionEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.data.prefs.SessionPreferences
import com.example.data.security.PasswordHasher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

class BonfreeRepository(
    private val dao: BonfreeDao,
    private val sessionPrefs: SessionPreferences
) {
    val loggedInUserId: Flow<Long?> = sessionPrefs.loggedInUserId

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentUser: Flow<UserEntity?> = sessionPrefs.loggedInUserId.flatMapLatest { id ->
        if (id == null) flowOf(null) else dao.observeUserById(id)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentCustomerTransactions: Flow<List<StampTransactionEntity>> =
        sessionPrefs.loggedInUserId.flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else dao.observeTransactionsForCustomer(id)
        }

    val allProducts: Flow<List<ProductEntity>> = dao.observeAllProducts()
    val activeOffers: Flow<List<OfferEntity>> = dao.observeActiveOffers()
    val allOffers: Flow<List<OfferEntity>> = dao.observeAllOffers()
    val activeRewards: Flow<List<RewardEntity>> = dao.observeActiveRewards()
    val allRewards: Flow<List<RewardEntity>> = dao.observeAllRewards()
    val loyaltyRules: Flow<LoyaltyRuleEntity?> = dao.observeLoyaltyRules()
    val allCustomers: Flow<List<UserEntity>> = dao.observeAllCustomers()
    val recentTransactions: Flow<List<StampTransactionEntity>> = dao.observeRecentTransactions()

    suspend fun seedInitialDataIfNeeded() {
        if (dao.getLoyaltyRules() == null) {
            dao.upsertLoyaltyRules(LoyaltyRuleEntity())
        }
        if (dao.getProductCount() == 0) {
            dao.insertProducts(sampleCatalogProducts())
        }
        if (dao.getOfferCount() == 0) {
            dao.insertOffers(defaultOffers())
        }
        if (dao.getRewardCount() == 0) {
            dao.insertRewards(defaultRewards())
        }
        if (dao.getUserCount() == 0) {
            val adminId = "BFH-STAFF-0001"
            dao.insertUser(
                UserEntity(
                    fullName = "BONFREE HUB Store Admin",
                    email = "admin@bonfreehub.com",
                    phone = "+91 98000 00001",
                    passwordHash = PasswordHasher.hashPassword("BonfreeAdmin#2026"),
                    role = UserRole.ADMIN,
                    membershipId = adminId,
                    qrPayload = PasswordHasher.buildMemberQrPayload(adminId),
                    stampsCount = 0,
                    lifetimeStamps = 0,
                    totalSpentInr = 0.0
                )
            )
            val sampleMemberId = "BFH-2026-1042"
            val customerId = dao.insertUser(
                UserEntity(
                    fullName = "Arjun Sharma (Sample Member)",
                    email = "arjun@bonfreehub.com",
                    phone = "+91 98111 22334",
                    passwordHash = PasswordHasher.hashPassword("Shopper#123"),
                    role = UserRole.CUSTOMER,
                    membershipId = sampleMemberId,
                    qrPayload = PasswordHasher.buildMemberQrPayload(sampleMemberId),
                    stampsCount = 6,
                    lifetimeStamps = 6,
                    totalSpentInr = 3450.0,
                    registeredViaQr = true
                )
            )
            dao.insertTransaction(
                StampTransactionEntity(
                    customerId = customerId,
                    customerName = "Arjun Sharma (Sample Member)",
                    membershipId = sampleMemberId,
                    deltaStamps = 1,
                    purchaseAmountInr = 0.0,
                    type = "BONUS",
                    note = "Welcome Store QR Bonus Stamp",
                    issuedByAdmin = "BONFREE HUB Store QR"
                )
            )
            dao.insertTransaction(
                StampTransactionEntity(
                    customerId = customerId,
                    customerName = "Arjun Sharma (Sample Member)",
                    membershipId = sampleMemberId,
                    deltaStamps = 5,
                    purchaseAmountInr = 3450.0,
                    type = "EARN",
                    note = "In-store apparel purchase (Men's Shirts & Jeans)",
                    issuedByAdmin = "BONFREE HUB Store Admin"
                )
            )
        }
    }

    suspend fun registerCustomer(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        storeQrCode: String?
    ): Result<UserEntity> = runCatching {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim().lowercase()
        val cleanPhone = phone.trim()
        require(cleanName.length >= 2) { "Please enter your full name." }
        require(cleanEmail.contains("@") && cleanEmail.contains(".")) { "Please enter a valid email address." }
        require(cleanPhone.length >= 8) { "Please enter a valid phone number." }
        require(password.length >= 6) { "Password must be at least 6 characters." }
        if (dao.getUserByEmail(cleanEmail) != null) {
            throw IllegalStateException("An account with this email already exists.")
        }

        val rules = dao.getLoyaltyRules() ?: LoyaltyRuleEntity()
        val qrUsed = !storeQrCode.isNullOrBlank()
        if (qrUsed && !storeQrCode!!.trim().equals(rules.storeQrCode, ignoreCase = true)) {
            throw IllegalArgumentException("Invalid store QR code. Expected ${rules.storeQrCode}.")
        }

        var memberId = PasswordHasher.generateMembershipId()
        while (dao.getUserByMembershipId(memberId) != null) {
            memberId = PasswordHasher.generateMembershipId()
        }

        val bonusStamps = if (qrUsed && rules.programActive) rules.welcomeBonusStamps else 0
        val newUser = UserEntity(
            fullName = cleanName,
            email = cleanEmail,
            phone = cleanPhone,
            passwordHash = PasswordHasher.hashPassword(password),
            role = UserRole.CUSTOMER,
            membershipId = memberId,
            qrPayload = PasswordHasher.buildMemberQrPayload(memberId),
            stampsCount = bonusStamps,
            lifetimeStamps = bonusStamps,
            registeredViaQr = qrUsed
        )
        val id = dao.insertUser(newUser)
        val created = newUser.copy(id = id)
        if (bonusStamps > 0) {
            dao.insertTransaction(
                StampTransactionEntity(
                    customerId = id,
                    customerName = cleanName,
                    membershipId = memberId,
                    deltaStamps = bonusStamps,
                    purchaseAmountInr = 0.0,
                    type = "BONUS",
                    note = "Store QR Registration Welcome Bonus",
                    issuedByAdmin = "BONFREE HUB Store QR"
                )
            )
        }
        sessionPrefs.setLoggedInUserId(id)
        created
    }

    suspend fun login(email: String, password: String, requireAdmin: Boolean): Result<UserEntity> = runCatching {
        val cleanEmail = email.trim().lowercase()
        val user = dao.getUserByEmail(cleanEmail)
            ?: throw IllegalArgumentException("No account found for $cleanEmail")
        if (!PasswordHasher.verifyPassword(password, user.passwordHash)) {
            throw IllegalArgumentException("Incorrect password. Please try again.")
        }
        if (requireAdmin && user.role != UserRole.ADMIN) {
            throw SecurityException("Customer accounts cannot access the Private Admin Panel.")
        }
        sessionPrefs.setLoggedInUserId(user.id)
        user
    }

    suspend fun logout() {
        sessionPrefs.setLoggedInUserId(null)
    }

    suspend fun redeemReward(customerId: Long, rewardId: Long): Result<UserEntity> = runCatching {
        val current = dao.getUserById(customerId)
            ?: throw IllegalStateException("Please sign in to redeem rewards.")
        if (current.role != UserRole.CUSTOMER) {
            throw SecurityException("Only customer loyalty accounts can redeem rewards.")
        }
        dao.redeemRewardTransaction(customerId, rewardId)
    }

    suspend fun resolveCustomerFromQrOrId(adminUserId: Long, rawInput: String): Result<UserEntity> = runCatching {
        requireAdmin(adminUserId)
        val parsedId = PasswordHasher.parseAndVerifyMemberQr(rawInput)
            ?: rawInput.trim().uppercase()
        val customer = dao.getUserByMembershipId(parsedId)
            ?: throw IllegalArgumentException("No customer found for QR / ID: $parsedId")
        if (customer.role != UserRole.CUSTOMER) {
            throw IllegalArgumentException("Scanned ID belongs to staff, not a customer loyalty card.")
        }
        customer
    }

    suspend fun adminAdjustStamps(
        adminUserId: Long,
        customerId: Long,
        deltaStamps: Int,
        purchaseAmountInr: Double,
        note: String
    ): Result<UserEntity> = runCatching {
        val admin = requireAdmin(adminUserId)
        require(deltaStamps != 0 || purchaseAmountInr > 0.0) {
            "Enter at least 1 stamp change or a purchase amount."
        }
        require(purchaseAmountInr >= 0.0) { "Purchase amount cannot be negative." }
        val txType = when {
            deltaStamps > 0 -> "EARN"
            deltaStamps < 0 -> "ADJUST"
            else -> "EARN"
        }
        val cleanNote = note.trim().ifBlank {
            if (deltaStamps >= 0) "In-store purchase stamp update" else "Admin stamp adjustment"
        }
        dao.applyStampAdjustmentTransaction(
            customerId = customerId,
            deltaStamps = deltaStamps,
            purchaseAmountInr = purchaseAmountInr,
            type = txType,
            note = cleanNote,
            adminName = admin.fullName
        )
    }

    suspend fun adminSaveReward(adminUserId: Long, reward: RewardEntity): Result<Unit> = runCatching {
        requireAdmin(adminUserId)
        require(reward.title.isNotBlank()) { "Reward title cannot be empty." }
        require(reward.stampsRequired in 1..50) { "Stamps required must be between 1 and 50." }
        dao.insertReward(reward)
    }

    suspend fun adminDeleteReward(adminUserId: Long, rewardId: Long): Result<Unit> = runCatching {
        requireAdmin(adminUserId)
        dao.deleteRewardById(rewardId)
    }

    suspend fun adminSaveOffer(adminUserId: Long, offer: OfferEntity): Result<Unit> = runCatching {
        requireAdmin(adminUserId)
        require(offer.title.isNotBlank()) { "Offer title cannot be empty." }
        require(offer.discountTag.isNotBlank()) { "Offer badge tag cannot be empty." }
        dao.insertOffer(offer)
    }

    suspend fun adminDeleteOffer(adminUserId: Long, offerId: Long): Result<Unit> = runCatching {
        requireAdmin(adminUserId)
        dao.deleteOfferById(offerId)
    }

    suspend fun adminUpdateRules(adminUserId: Long, rules: LoyaltyRuleEntity): Result<Unit> = runCatching {
        requireAdmin(adminUserId)
        require(rules.stampsPerReward in 3..30) { "Stamps per reward must be 3 to 30." }
        require(rules.minPurchaseForStampInr >= 100) { "Minimum purchase must be at least ₹100." }
        require(rules.welcomeBonusStamps in 0..5) { "Welcome bonus must be 0 to 5 stamps." }
        dao.upsertLoyaltyRules(rules.copy(id = 1, updatedAt = System.currentTimeMillis()))
    }

    suspend fun adminSaveProduct(adminUserId: Long, product: ProductEntity): Result<Unit> = runCatching {
        requireAdmin(adminUserId)
        require(product.name.isNotBlank()) { "Product name cannot be empty." }
        dao.insertProduct(product)
    }

    private suspend fun requireAdmin(userId: Long): UserEntity {
        val user = dao.getUserById(userId)
            ?: throw SecurityException("Authentication required.")
        if (user.role != UserRole.ADMIN) {
            throw SecurityException("Unauthorized: Only BONFREE HUB Admins can perform this action.")
        }
        return user
    }

    companion object {
        // 75% Men's clothing (~9 items) and 25% Women's clothing (~3 items)
        // Clearly marked as Sample Products until live inventory & prices are added.
        private fun sampleCatalogProducts(): List<ProductEntity> = listOf(
            // MEN (9 items across all 6 Men's categories)
            ProductEntity(
                name = "Everyday Oxford Casual Shirt",
                gender = ApparelGender.MEN,
                category = "Casual Shirts",
                samplePriceLabel = "Sample Price • Preview",
                sampleStockLabel = "Sample Item (Ask In-Store)",
                isSampleItem = true,
                fitNote = "Regular Everyday Fit",
                fabricNote = "100% Breathable Washed Cotton",
                sizesCsv = "S,M,L,XL,XXL",
                swatchHex = 0xFF0F8B8D,
                imageKey = "MENS_SHOWCASE",
                isNewArrival = true
            ),
            ProductEntity(
                name = "Checked Flannel Weekend Shirt",
                gender = ApparelGender.MEN,
                category = "Casual Shirts",
                samplePriceLabel = "Sample Price • Preview",
                sampleStockLabel = "Sample Item (Ask In-Store)",
                isSampleItem = true,
                fitNote = "Relaxed Everyday Fit",
                fabricNote = "Soft Brushed Cotton Twill",
                sizesCsv = "M,L,XL,XXL",
                swatchHex = 0xFF172A45,
                imageKey = "MENS_SHOWCASE",
                isNewArrival = true
            ),
            ProductEntity(
                name = "Crisp Office Formal Shirt",
                gender = ApparelGender.MEN,
                category = "Formal Shirts",
                samplePriceLabel = "Sample Price • Preview",
                sampleStockLabel = "Sample Item (Ask In-Store)",
                isSampleItem = true,
                fitNote = "Tailored Comfort Fit",
                fabricNote = "Easy-Iron Cotton Blend",
                sizesCsv = "38,40,42,44",
                swatchHex = 0xFF3E6591,
                imageKey = "MENS_SHOWCASE",
                isNewArrival = false
            ),
            ProductEntity(
                name = "Burgundy Classic Polo T-Shirt",
                gender = ApparelGender.MEN,
                category = "T-Shirts",
                samplePriceLabel = "Sample Price • Preview",
                sampleStockLabel = "Sample Item (Ask In-Store)",
                isSampleItem = true,
                fitNote = "Smart Casual Fit",
                fabricNote = "Combed Cotton Piqué",
                sizesCsv = "S,M,L,XL,XXL",
                swatchHex = 0xFF781C31,
                imageKey = "HERO",
                isNewArrival = true
            ),
            ProductEntity(
                name = "Teal Daily Crew-Neck Tee",
                gender = ApparelGender.MEN,
                category = "T-Shirts",
                samplePriceLabel = "Sample Price • Preview",
                sampleStockLabel = "Sample Item (Ask In-Store)",
                isSampleItem = true,
                fitNote = "Regular Everyday Fit",
                fabricNote = "180 GSM Bio-Washed Cotton",
                sizesCsv = "S,M,L,XL",
                swatchHex = 0xFF0F8B8D,
                imageKey = "NEW_ARRIVALS",
                isNewArrival = true
            ),
            ProductEntity(
                name = "Mid-Wash Everyday Stretch Jeans",
                gender = ApparelGender.MEN,
                category = "Jeans",
                samplePriceLabel = "Sample Price • Preview",
                sampleStockLabel = "Sample Item (Ask In-Store)",
                isSampleItem = true,
                fitNote = "Slim-Straight Everyday Fit",
                fabricNote = "Comfort Stretch Denim",
                sizesCsv = "30,32,34,36,38",
                swatchHex = 0xFF254873,
                imageKey = "NEW_ARRIVALS",
                isNewArrival = true
            ),
            ProductEntity(
                name = "Dark Indigo Tapered Denim",
                gender = ApparelGender.MEN,
                category = "Jeans",
                samplePriceLabel = "Sample Price • Preview",
                sampleStockLabel = "Sample Item (Ask In-Store)",
                isSampleItem = true,
                fitNote = "Tapered Comfort Fit",
                fabricNote = "Durable Ring-Spun Denim",
                sizesCsv = "30,32,34,36",
                swatchHex = 0xFF172A45,
                imageKey = "MENS_SHOWCASE",
                isNewArrival = false
            ),
            ProductEntity(
                name = "Warm Beige Cotton Chinos",
                gender = ApparelGender.MEN,
                category = "Trousers",
                samplePriceLabel = "Sample Price • Preview",
                sampleStockLabel = "Sample Item (Ask In-Store)",
                isSampleItem = true,
                fitNote = "Straight Everyday Fit",
                fabricNote = "Twill Stretch Cotton",
                sizesCsv = "30,32,34,36",
                swatchHex = 0xFFC5A882,
                imageKey = "HERO",
                isNewArrival = true
            ),
            ProductEntity(
                name = "Classic Mandarin Cotton Kurta",
                gender = ApparelGender.MEN,
                category = "Traditional Wear",
                samplePriceLabel = "Sample Price • Preview",
                sampleStockLabel = "Sample Item (Ask In-Store)",
                isSampleItem = true,
                fitNote = "Comfort Straight Cut",
                fabricNote = "Handloom-Look Slub Cotton",
                sizesCsv = "S,M,L,XL,XXL",
                swatchHex = 0xFFE3D2B6,
                imageKey = "NEW_ARRIVALS",
                isNewArrival = false
            ),

            // WOMEN (3 items ~25% across Women's categories)
            ProductEntity(
                name = "Block-Print Everyday Cotton Kurti",
                gender = ApparelGender.WOMEN,
                category = "Kurtis",
                samplePriceLabel = "Sample Price • Preview",
                sampleStockLabel = "Sample Item (Ask In-Store)",
                isSampleItem = true,
                fitNote = "Easy A-Line Everyday Fit",
                fabricNote = "Pure Breathable Cambric Cotton",
                sizesCsv = "XS,S,M,L,XL",
                swatchHex = 0xFF781C31,
                imageKey = "WOMENS_SHOWCASE",
                isNewArrival = true
            ),
            ProductEntity(
                name = "Breezy Teal Everyday Top",
                gender = ApparelGender.WOMEN,
                category = "Tops",
                samplePriceLabel = "Sample Price • Preview",
                sampleStockLabel = "Sample Item (Ask In-Store)",
                isSampleItem = true,
                fitNote = "Relaxed Drape Fit",
                fabricNote = "Soft Viscose Cotton Blend",
                sizesCsv = "S,M,L,XL",
                swatchHex = 0xFF0F8B8D,
                imageKey = "WOMENS_SHOWCASE",
                isNewArrival = true
            ),
            ProductEntity(
                name = "Marigold Comfort Midi Dress",
                gender = ApparelGender.WOMEN,
                category = "Dresses",
                samplePriceLabel = "Sample Price • Preview",
                sampleStockLabel = "Sample Item (Ask In-Store)",
                isSampleItem = true,
                fitNote = "Flared Everyday Comfort",
                fabricNote = "Lightweight Printed Cotton",
                sizesCsv = "XS,S,M,L,XL",
                swatchHex = 0xFFE87A24,
                imageKey = "WOMENS_SHOWCASE",
                isNewArrival = false
            ),
            ProductEntity(
                name = "Warm Cream Embroidered Tunic",
                gender = ApparelGender.WOMEN,
                category = "Casual Wear",
                samplePriceLabel = "Sample Price • Preview",
                sampleStockLabel = "Sample Item (Ask In-Store)",
                isSampleItem = true,
                fitNote = "Relaxed Everyday Wear",
                fabricNote = "Linen-Touch Cotton",
                sizesCsv = "S,M,L,XL",
                swatchHex = 0xFFD9C3A5,
                imageKey = "WOMENS_SHOWCASE",
                isNewArrival = false
            )
        )

        private fun defaultOffers(): List<OfferEntity> = listOf(
            OfferEntity(
                title = "Men's Casual Shirt Value Combo",
                subtitle = "Pick any 2 everyday men's casual or formal shirts in-store and earn double loyalty stamps.",
                discountTag = "2X STAMPS",
                promoCode = "BONFREE2X",
                segment = "MEN",
                colorKey = "BURGUNDY",
                validUntil = "In-Store Offer • Active"
            ),
            OfferEntity(
                title = "Denim & Tee Everyday Bundle",
                subtitle = "Pair any men's stretch denim jeans with a crew-neck or polo tee at special store bundle value.",
                discountTag = "COMBO DEAL",
                promoCode = "DENIMTEE",
                segment = "MEN",
                colorKey = "TEAL",
                validUntil = "Weekend Special"
            ),
            OfferEntity(
                title = "Women's Cotton Kurti Showcase",
                subtitle = "Fresh breathable kurtis and everyday tops now available in store — earn a bonus stamp on 2+ pieces.",
                discountTag = "+1 STAMP",
                promoCode = "KURTICLUB",
                segment = "WOMEN",
                colorKey = "ORANGE",
                validUntil = "Limited Store Run"
            ),
            OfferEntity(
                title = "Rewards Club Store QR Welcome",
                subtitle = "Join BONFREE HUB Rewards using the counter QR code BONFREE-STORE-01 for an instant bonus stamp.",
                discountTag = "WELCOME GIFT",
                promoCode = "BONFREE-STORE-01",
                segment = "ALL",
                colorKey = "NAVY",
                validUntil = "Always On"
            )
        )

        private fun defaultRewards(): List<RewardEntity> = listOf(
            RewardEntity(
                title = "₹200 Everyday Style Voucher",
                description = "Redeemable on any men's or women's apparel purchase at the billing counter.",
                stampsRequired = 5,
                badgeText = "5 STAMPS",
                colorKey = "TEAL"
            ),
            RewardEntity(
                title = "Free Crew-Neck Tee or Cotton Top",
                description = "Choose any everyday cotton t-shirt or casual top from our regular collection.",
                stampsRequired = 10,
                badgeText = "10 STAMPS",
                colorKey = "BURGUNDY"
            ),
            RewardEntity(
                title = "25% Off Complete Outfit",
                description = "Save 25% when pairing a shirt or kurti with jeans, chinos, or trousers.",
                stampsRequired = 15,
                badgeText = "15 STAMPS",
                colorKey = "ORANGE"
            )
        )
    }
}
