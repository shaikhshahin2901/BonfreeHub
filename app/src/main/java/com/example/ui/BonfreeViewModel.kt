package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ApparelGender
import com.example.data.local.BonfreeDatabase
import com.example.data.local.LoyaltyRuleEntity
import com.example.data.local.OfferEntity
import com.example.data.local.ProductEntity
import com.example.data.local.RewardEntity
import com.example.data.local.StampTransactionEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.data.prefs.SessionPreferences
import com.example.data.repository.BonfreeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BagItem(
    val product: ProductEntity,
    val selectedSize: String,
    val quantity: Int = 1
)

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Error(val message: String) : AuthUiState
}

data class ShopFilterState(
    val selectedGender: String = "MEN", // MEN (75% spotlight default), WOMEN, ALL
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val newArrivalsOnly: Boolean = false
)

data class AdminReportSummary(
    val totalCustomers: Int = 0,
    val totalActiveStamps: Int = 0,
    val totalLifetimeStamps: Int = 0,
    val totalRecordedSalesInr: Double = 0.0,
    val totalRedemptions: Int = 0
)

class BonfreeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BonfreeRepository

    init {
        val db = BonfreeDatabase.getInstance(application)
        val prefs = SessionPreferences(application)
        repository = BonfreeRepository(db.bonfreeDao(), prefs)
        viewModelScope.launch {
            repository.seedInitialDataIfNeeded()
        }
    }

    val currentUser: StateFlow<UserEntity?> = repository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val customerTransactions: StateFlow<List<StampTransactionEntity>> =
        repository.currentCustomerTransactions
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProducts: StateFlow<List<ProductEntity>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeOffers: StateFlow<List<OfferEntity>> = repository.activeOffers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOffers: StateFlow<List<OfferEntity>> = repository.allOffers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeRewards: StateFlow<List<RewardEntity>> = repository.activeRewards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRewards: StateFlow<List<RewardEntity>> = repository.allRewards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val loyaltyRules: StateFlow<LoyaltyRuleEntity> = repository.loyaltyRules
        .combine(MutableStateFlow(LoyaltyRuleEntity())) { dbRule, defaultRule ->
            dbRule ?: defaultRule
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LoyaltyRuleEntity())

    val allCustomers: StateFlow<List<UserEntity>> = repository.allCustomers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentTransactions: StateFlow<List<StampTransactionEntity>> = repository.recentTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminReportSummary: StateFlow<AdminReportSummary> = combine(
        allCustomers,
        recentTransactions
    ) { customers, txs ->
        AdminReportSummary(
            totalCustomers = customers.size,
            totalActiveStamps = customers.sumOf { it.stampsCount },
            totalLifetimeStamps = customers.sumOf { it.lifetimeStamps },
            totalRecordedSalesInr = customers.sumOf { it.totalSpentInr },
            totalRedemptions = txs.count { it.type == "REDEEM" }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminReportSummary())

    private val _shopFilter = MutableStateFlow(ShopFilterState())
    val shopFilter: StateFlow<ShopFilterState> = _shopFilter.asStateFlow()

    val filteredProducts: StateFlow<List<ProductEntity>> = combine(
        allProducts,
        _shopFilter
    ) { products, filter ->
        products.filter { item ->
            val genderMatch = filter.selectedGender == "ALL" || item.gender == filter.selectedGender
            val catMatch = filter.selectedCategory == "All" ||
                item.category.equals(filter.selectedCategory, ignoreCase = true)
            val arrivalMatch = !filter.newArrivalsOnly || item.isNewArrival
            val query = filter.searchQuery.trim()
            val queryMatch = query.isEmpty() ||
                item.name.contains(query, ignoreCase = true) ||
                item.category.contains(query, ignoreCase = true) ||
                item.fabricNote.contains(query, ignoreCase = true)
            genderMatch && catMatch && arrivalMatch && queryMatch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _bagItems = MutableStateFlow<List<BagItem>>(emptyList())
    val bagItems: StateFlow<List<BagItem>> = _bagItems.asStateFlow()

    private val _authState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _unlockedRewardCelebration = MutableStateFlow<RewardEntity?>(null)
    val unlockedRewardCelebration: StateFlow<RewardEntity?> = _unlockedRewardCelebration.asStateFlow()

    private val _adminSelectedCustomer = MutableStateFlow<UserEntity?>(null)
    val adminSelectedCustomer: StateFlow<UserEntity?> = _adminSelectedCustomer.asStateFlow()

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun dismissCelebration() {
        _unlockedRewardCelebration.value = null
    }

    fun clearAuthError() {
        _authState.value = AuthUiState.Idle
    }

    fun setGenderFilter(gender: String) {
        _shopFilter.update {
            it.copy(
                selectedGender = gender,
                selectedCategory = "All"
            )
        }
    }

    fun setCategoryFilter(category: String) {
        _shopFilter.update { it.copy(selectedCategory = category) }
    }

    fun setSearchQuery(query: String) {
        _shopFilter.update { it.copy(searchQuery = query) }
    }

    fun setNewArrivalsOnly(onlyNew: Boolean) {
        _shopFilter.update { it.copy(newArrivalsOnly = onlyNew) }
    }

    fun selectCategoryFromHome(gender: String, category: String) {
        _shopFilter.value = ShopFilterState(
            selectedGender = gender,
            selectedCategory = category,
            searchQuery = "",
            newArrivalsOnly = false
        )
    }

    fun openNewArrivalsFromHome() {
        _shopFilter.value = ShopFilterState(
            selectedGender = "ALL",
            selectedCategory = "All",
            searchQuery = "",
            newArrivalsOnly = true
        )
    }

    fun addToBag(product: ProductEntity, size: String) {
        _bagItems.update { current ->
            val existing = current.indexOfFirst {
                it.product.id == product.id && it.selectedSize == size
            }
            if (existing >= 0) {
                current.mapIndexed { idx, item ->
                    if (idx == existing) item.copy(quantity = item.quantity + 1) else item
                }
            } else {
                current + BagItem(product = product, selectedSize = size, quantity = 1)
            }
        }
        _statusBanner.value = "Added ${product.name} ($size) to your Shopping Bag"
    }

    fun updateBagQuantity(productId: Long, size: String, delta: Int) {
        _bagItems.update { current ->
            current.mapNotNull { item ->
                if (item.product.id == productId && item.selectedSize == size) {
                    val next = item.quantity + delta
                    if (next <= 0) null else item.copy(quantity = next)
                } else {
                    item
                }
            }
        }
    }

    fun clearBag() {
        _bagItems.value = emptyList()
        _statusBanner.value = "Shopping Bag cleared"
    }

    fun registerCustomer(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        storeQrCode: String?
    ) {
        viewModelScope.launch {
            _authState.value = AuthUiState.Loading
            repository.registerCustomer(fullName, email, phone, password, storeQrCode)
                .onSuccess { user ->
                    _authState.value = AuthUiState.Idle
                    val qrMsg = if (user.registeredViaQr) " with Store QR Welcome Bonus!" else "!"
                    _statusBanner.value = "Welcome to BONFREE HUB Rewards, ${user.fullName}$qrMsg"
                }
                .onFailure { err ->
                    _authState.value = AuthUiState.Error(err.message ?: "Registration failed")
                }
        }
    }

    fun loginCustomer(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthUiState.Loading
            repository.login(email, password, requireAdmin = false)
                .onSuccess { user ->
                    _authState.value = AuthUiState.Idle
                    _statusBanner.value = "Signed in as ${user.fullName}"
                }
                .onFailure { err ->
                    _authState.value = AuthUiState.Error(err.message ?: "Sign in failed")
                }
        }
    }

    fun loginAdmin(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authState.value = AuthUiState.Loading
            repository.login(email, password, requireAdmin = true)
                .onSuccess { admin ->
                    _authState.value = AuthUiState.Idle
                    _statusBanner.value = "Admin Portal unlocked (${admin.fullName})"
                    onSuccess()
                }
                .onFailure { err ->
                    _authState.value = AuthUiState.Error(err.message ?: "Admin login failed")
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _adminSelectedCustomer.value = null
            _statusBanner.value = "Signed out safely"
        }
    }

    fun redeemReward(reward: RewardEntity) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.redeemReward(user.id, reward.id)
                .onSuccess {
                    _unlockedRewardCelebration.value = reward
                }
                .onFailure { err ->
                    _statusBanner.value = err.message ?: "Could not redeem reward"
                }
        }
    }

    // Admin actions (strictly validated against ADMIN role in repository)
    fun selectCustomerForAdmin(customer: UserEntity?) {
        _adminSelectedCustomer.value = customer
    }

    fun adminLookupCustomerByQr(rawQrOrId: String) {
        val admin = currentUser.value
        if (admin == null || admin.role != UserRole.ADMIN) {
            _statusBanner.value = "Admin sign-in required."
            return
        }
        viewModelScope.launch {
            repository.resolveCustomerFromQrOrId(admin.id, rawQrOrId)
                .onSuccess { customer ->
                    _adminSelectedCustomer.value = customer
                    _statusBanner.value = "Verified Member: ${customer.fullName} (${customer.membershipId})"
                }
                .onFailure { err ->
                    _statusBanner.value = err.message ?: "Invalid QR code"
                }
        }
    }

    fun adminAdjustCustomerStamps(
        customerId: Long,
        deltaStamps: Int,
        purchaseAmountInr: Double,
        note: String
    ) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            repository.adminAdjustStamps(
                adminUserId = admin.id,
                customerId = customerId,
                deltaStamps = deltaStamps,
                purchaseAmountInr = purchaseAmountInr,
                note = note
            ).onSuccess { updated ->
                _adminSelectedCustomer.value = updated
                val sign = if (deltaStamps >= 0) "+$deltaStamps" else "$deltaStamps"
                _statusBanner.value = "Updated ${updated.fullName}: $sign stamp(s) • Balance ${updated.stampsCount}"
            }.onFailure { err ->
                _statusBanner.value = err.message ?: "Failed to update stamps"
            }
        }
    }

    fun adminSaveReward(reward: RewardEntity) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            repository.adminSaveReward(admin.id, reward)
                .onSuccess { _statusBanner.value = "Saved reward: ${reward.title}" }
                .onFailure { _statusBanner.value = it.message ?: "Could not save reward" }
        }
    }

    fun adminDeleteReward(rewardId: Long) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            repository.adminDeleteReward(admin.id, rewardId)
                .onSuccess { _statusBanner.value = "Reward removed" }
                .onFailure { _statusBanner.value = it.message ?: "Could not delete reward" }
        }
    }

    fun adminSaveOffer(offer: OfferEntity) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            repository.adminSaveOffer(admin.id, offer)
                .onSuccess { _statusBanner.value = "Published offer: ${offer.title}" }
                .onFailure { _statusBanner.value = it.message ?: "Could not save offer" }
        }
    }

    fun adminDeleteOffer(offerId: Long) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            repository.adminDeleteOffer(admin.id, offerId)
                .onSuccess { _statusBanner.value = "Offer removed" }
                .onFailure { _statusBanner.value = it.message ?: "Could not delete offer" }
        }
    }

    fun adminUpdateLoyaltyRules(rules: LoyaltyRuleEntity) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            repository.adminUpdateRules(admin.id, rules)
                .onSuccess { _statusBanner.value = "Loyalty stamp rules updated" }
                .onFailure { _statusBanner.value = it.message ?: "Could not update rules" }
        }
    }

    fun adminAddCatalogProduct(
        name: String,
        gender: String,
        category: String,
        priceLabel: String,
        stockLabel: String,
        fitNote: String,
        fabricNote: String,
        isNewArrival: Boolean
    ) {
        val admin = currentUser.value ?: return
        val imageKey = if (gender == ApparelGender.MEN) "MENS_SHOWCASE" else "WOMENS_SHOWCASE"
        val swatch = if (gender == ApparelGender.MEN) 0xFF0F8B8D else 0xFF781C31
        viewModelScope.launch {
            repository.adminSaveProduct(
                admin.id,
                ProductEntity(
                    name = name.trim(),
                    gender = gender,
                    category = category.trim(),
                    samplePriceLabel = priceLabel.trim().ifBlank { "In-Store Price" },
                    sampleStockLabel = stockLabel.trim().ifBlank { "Available In-Store" },
                    isSampleItem = false,
                    fitNote = fitNote.trim().ifBlank { "Regular Everyday Fit" },
                    fabricNote = fabricNote.trim().ifBlank { "100% Cotton" },
                    sizesCsv = "S,M,L,XL",
                    swatchHex = swatch,
                    imageKey = imageKey,
                    isNewArrival = isNewArrival
                )
            ).onSuccess {
                _statusBanner.value = "Added store item: $name"
            }.onFailure {
                _statusBanner.value = it.message ?: "Could not add item"
            }
        }
    }

    fun showMessage(message: String) {
        _statusBanner.value = message
    }
}
