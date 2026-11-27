package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ApparelGender
import com.example.data.local.LoyaltyRuleEntity
import com.example.data.local.OfferEntity
import com.example.data.local.RewardEntity
import com.example.data.local.StampTransactionEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.ui.AdminReportSummary
import com.example.ui.components.CameraQrScannerDialog
import com.example.ui.theme.Burgundy
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.GreenAccent
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.TealAccent
import com.example.ui.theme.WarmBeige

@Composable
fun AdminDashboardScreen(
    currentUser: UserEntity?,
    customers: List<UserEntity>,
    selectedCustomer: UserEntity?,
    recentTransactions: List<StampTransactionEntity>,
    rewards: List<RewardEntity>,
    offers: List<OfferEntity>,
    rules: LoyaltyRuleEntity,
    reportSummary: AdminReportSummary,
    onBack: () -> Unit,
    onSelectCustomer: (UserEntity?) -> Unit,
    onLookupCustomerQr: (String) -> Unit,
    onAdjustStamps: (customerId: Long, deltaStamps: Int, purchaseAmountInr: Double, note: String) -> Unit,
    onSaveReward: (RewardEntity) -> Unit,
    onDeleteReward: (Long) -> Unit,
    onSaveOffer: (OfferEntity) -> Unit,
    onDeleteOffer: (Long) -> Unit,
    onUpdateRules: (LoyaltyRuleEntity) -> Unit,
    onAddCatalogProduct: (
        name: String,
        gender: String,
        category: String,
        priceLabel: String,
        stockLabel: String,
        fitNote: String,
        fabricNote: String,
        isNewArrival: Boolean
    ) -> Unit
) {
    BackHandler { onBack() }

    if (currentUser?.role != UserRole.ADMIN) {
        Scaffold(containerColor = WarmBeige) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Unauthorized Access", style = MaterialTheme.typography.headlineMedium, color = Burgundy)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Customer accounts cannot access the Private Admin Panel.")
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onBack) { Text("Return to Store") }
            }
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var showQrScanner by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = WarmBeige,
        topBar = {
            Surface(color = NavyBlue, shadowElevation = 4.dp) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to Store",
                                    tint = CrispWhite
                                )
                            }
                            Column {
                                Text(
                                    text = "BONFREE HUB ADMIN",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CrispWhite
                                )
                                Text(
                                    text = "Private Store Dashboard",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OrangeAccent
                                )
                            }
                        }

                        Button(
                            onClick = { showQrScanner = true },
                            colors = ButtonDefaults.buttonColors(containerColor = TealAccent),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("admin_scan_qr_button")
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Scan QR")
                        }
                    }

                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = NavyBlue,
                        contentColor = CrispWhite,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = OrangeAccent
                            )
                        }
                    ) {
                        listOf("Reports", "Customers", "Rewards", "Offers").forEachIndexed { idx, title ->
                            Tab(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                text = { Text(title, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> AdminReportsTab(
                summary = reportSummary,
                transactions = recentTransactions,
                onScanQr = { showQrScanner = true },
                modifier = Modifier.padding(innerPadding)
            )
            1 -> AdminCustomersTab(
                customers = customers,
                onSelectCustomer = onSelectCustomer,
                onScanQr = { showQrScanner = true },
                modifier = Modifier.padding(innerPadding)
            )
            2 -> AdminRewardsAndRulesTab(
                rewards = rewards,
                rules = rules,
                onSaveReward = onSaveReward,
                onDeleteReward = onDeleteReward,
                onUpdateRules = onUpdateRules,
                modifier = Modifier.padding(innerPadding)
            )
            3 -> AdminOffersAndCatalogTab(
                offers = offers,
                onSaveOffer = onSaveOffer,
                onDeleteOffer = onDeleteOffer,
                onAddProduct = onAddCatalogProduct,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }

    if (showQrScanner) {
        val sampleQr = customers.firstOrNull()?.qrPayload ?: "BFH-2026-1042"
        CameraQrScannerDialog(
            title = "Scan Customer QR Pass",
            helperHint = "Scan a customer's digital loyalty QR code or enter their Membership ID (e.g. BFH-2026-1042).",
            quickTestQrValue = sampleQr,
            quickTestLabel = "Sample Member",
            onResult = { code ->
                showQrScanner = false
                onLookupCustomerQr(code)
            },
            onDismiss = { showQrScanner = false }
        )
    }

    if (selectedCustomer != null) {
        AdminStampAdjustDialog(
            customer = selectedCustomer,
            rules = rules,
            onApply = { delta, amount, note ->
                onAdjustStamps(selectedCustomer.id, delta, amount, note)
            },
            onDismiss = { onSelectCustomer(null) }
        )
    }
}

@Composable
private fun AdminReportsTab(
    summary: AdminReportSummary,
    transactions: List<StampTransactionEntity>,
    onScanQr: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricCard("Customers", summary.totalCustomers.toString(), NavyBlue, Modifier.weight(1f))
                MetricCard("Active Stamps", summary.totalActiveStamps.toString(), TealAccent, Modifier.weight(1f))
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricCard("Recorded Sales", "₹${summary.totalRecordedSalesInr.toInt()}", Burgundy, Modifier.weight(1f))
                MetricCard("Redemptions", summary.totalRedemptions.toString(), OrangeAccent, Modifier.weight(1f))
            }
        }
        item {
            Button(
                onClick = onScanQr,
                colors = ButtonDefaults.buttonColors(containerColor = Burgundy),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Scan Customer QR to Issue Stamps")
            }
        }
        item {
            Text(
                text = "Recent Customer Activity",
                style = MaterialTheme.typography.titleLarge,
                color = NavyBlue
            )
        }
        items(transactions, key = { it.id }) { tx ->
            Surface(
                color = CrispWhite,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${tx.customerName} (${tx.membershipId})",
                            style = MaterialTheme.typography.titleMedium,
                            color = NavyBlue
                        )
                        Text(
                            text = "${tx.note} • ${tx.issuedByAdmin}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = if (tx.deltaStamps >= 0) "+${tx.deltaStamps}" else "${tx.deltaStamps}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (tx.deltaStamps >= 0) GreenAccent else OrangeAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CrispWhite)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = accent)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, style = MaterialTheme.typography.headlineMedium, color = NavyBlue)
        }
    }
}

@Composable
private fun AdminCustomersTab(
    customers: List<UserEntity>,
    onSelectCustomer: (UserEntity) -> Unit,
    onScanQr: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(customers, query) {
        val q = query.trim()
        if (q.isEmpty()) customers
        else customers.filter {
            it.fullName.contains(q, ignoreCase = true) ||
                it.membershipId.contains(q, ignoreCase = true) ||
                it.phone.contains(q, ignoreCase = true) ||
                it.email.contains(q, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search name, phone, or BFH ID") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = onScanQr,
                    modifier = Modifier.height(54.dp)
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan Customer QR")
                }
            }
        }

        items(filtered, key = { it.id }) { customer ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CrispWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectCustomer(customer) }
                    .testTag("admin_customer_${customer.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = customer.fullName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NavyBlue
                        )
                        Text(
                            text = "${customer.membershipId} • ${customer.phone}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Recorded Spend: ₹${customer.totalSpentInr.toInt()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TealAccent
                        )
                    }
                    Surface(
                        color = Burgundy,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "${customer.stampsCount} Stamps",
                            style = MaterialTheme.typography.labelLarge,
                            color = CrispWhite,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStampAdjustDialog(
    customer: UserEntity,
    rules: LoyaltyRuleEntity,
    onApply: (delta: Int, amount: Double, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    var deltaStamps by remember(customer.id) { mutableIntStateOf(1) }
    var purchaseAmountText by remember(customer.id) { mutableStateOf("") }
    var note by remember(customer.id) { mutableStateOf("In-store apparel purchase") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CrispWhite,
        title = {
            Column {
                Text(customer.fullName, style = MaterialTheme.typography.titleLarge, color = NavyBlue)
                Text(
                    text = "${customer.membershipId} • Current Balance: ${customer.stampsCount} stamps",
                    style = MaterialTheme.typography.labelSmall,
                    color = Burgundy
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Stamp Rule: 1 stamp per ₹${rules.minPurchaseForStampInr} purchase",
                    style = MaterialTheme.typography.labelSmall,
                    color = TealAccent
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Stamp Adjustment", style = MaterialTheme.typography.titleMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { deltaStamps -= 1 }) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease stamps")
                        }
                        Text(
                            text = if (deltaStamps >= 0) "+$deltaStamps" else "$deltaStamps",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (deltaStamps >= 0) GreenAccent else Burgundy
                        )
                        IconButton(onClick = { deltaStamps += 1 }) {
                            Icon(Icons.Default.Add, contentDescription = "Increase stamps")
                        }
                    }
                }

                OutlinedTextField(
                    value = purchaseAmountText,
                    onValueChange = { purchaseAmountText = it },
                    label = { Text("Purchase Amount (₹, optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Transaction Note") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = purchaseAmountText.toDoubleOrNull() ?: 0.0
                    onApply(deltaStamps, amount, note)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Burgundy),
                modifier = Modifier.testTag("admin_apply_stamps_button")
            ) {
                Text("Update Stamps")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )
}

@Composable
private fun AdminRewardsAndRulesTab(
    rewards: List<RewardEntity>,
    rules: LoyaltyRuleEntity,
    onSaveReward: (RewardEntity) -> Unit,
    onDeleteReward: (Long) -> Unit,
    onUpdateRules: (LoyaltyRuleEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var stampsPerReward by remember(rules) { mutableStateOf(rules.stampsPerReward.toString()) }
    var minPurchase by remember(rules) { mutableStateOf(rules.minPurchaseForStampInr.toString()) }
    var welcomeBonus by remember(rules) { mutableStateOf(rules.welcomeBonusStamps.toString()) }
    var programActive by remember(rules) { mutableStateOf(rules.programActive) }

    var newTitle by remember { mutableStateOf("") }
    var newDesc by remember { mutableStateOf("") }
    var newStamps by remember { mutableStateOf("8") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CrispWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Stamp Program Rules", style = MaterialTheme.typography.titleLarge, color = NavyBlue)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Loyalty Program Active", style = MaterialTheme.typography.bodyLarge)
                        Switch(checked = programActive, onCheckedChange = { programActive = it })
                    }
                    OutlinedTextField(
                        value = stampsPerReward,
                        onValueChange = { stampsPerReward = it },
                        label = { Text("Stamps Per Card Goal") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = minPurchase,
                        onValueChange = { minPurchase = it },
                        label = { Text("Min Purchase per Stamp (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = welcomeBonus,
                        onValueChange = { welcomeBonus = it },
                        label = { Text("Store QR Welcome Stamps") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onUpdateRules(
                                rules.copy(
                                    stampsPerReward = stampsPerReward.toIntOrNull() ?: 10,
                                    minPurchaseForStampInr = minPurchase.toIntOrNull() ?: 500,
                                    welcomeBonusStamps = welcomeBonus.toIntOrNull() ?: 1,
                                    programActive = programActive
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TealAccent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Stamp Rules")
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CrispWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Add New Reward Tier", style = MaterialTheme.typography.titleLarge, color = NavyBlue)
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Reward Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newDesc,
                        onValueChange = { newDesc = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newStamps,
                        onValueChange = { newStamps = it },
                        label = { Text("Stamps Required") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            val req = newStamps.toIntOrNull() ?: 10
                            onSaveReward(
                                RewardEntity(
                                    title = newTitle.trim(),
                                    description = newDesc.trim().ifBlank { "Redeemable in store" },
                                    stampsRequired = req,
                                    badgeText = "$req STAMPS",
                                    colorKey = "BURGUNDY"
                                )
                            )
                            newTitle = ""
                            newDesc = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Burgundy),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Create Reward")
                    }
                }
            }
        }

        items(rewards, key = { it.id }) { reward ->
            Surface(
                color = CrispWhite,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(reward.title, style = MaterialTheme.typography.titleMedium, color = NavyBlue)
                        Text("${reward.stampsRequired} Stamps • ${reward.description}", style = MaterialTheme.typography.labelSmall)
                    }
                    IconButton(onClick = { onDeleteReward(reward.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete reward", tint = Burgundy)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminOffersAndCatalogTab(
    offers: List<OfferEntity>,
    onSaveOffer: (OfferEntity) -> Unit,
    onDeleteOffer: (Long) -> Unit,
    onAddProduct: (String, String, String, String, String, String, String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var offerTitle by remember { mutableStateOf("") }
    var offerSub by remember { mutableStateOf("") }
    var offerTag by remember { mutableStateOf("SPECIAL OFFER") }
    var offerCode by remember { mutableStateOf("") }

    var prodName by remember { mutableStateOf("") }
    var prodGender by remember { mutableStateOf(ApparelGender.MEN) }
    var prodCategory by remember { mutableStateOf("Casual Shirts") }
    var prodPrice by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CrispWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Create Store Offer", style = MaterialTheme.typography.titleLarge, color = NavyBlue)
                    OutlinedTextField(
                        value = offerTitle,
                        onValueChange = { offerTitle = it },
                        label = { Text("Offer Headline") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = offerSub,
                        onValueChange = { offerSub = it },
                        label = { Text("Offer Details") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = offerTag,
                            onValueChange = { offerTag = it },
                            label = { Text("Badge") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = offerCode,
                            onValueChange = { offerCode = it },
                            label = { Text("Promo Code") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = {
                            onSaveOffer(
                                OfferEntity(
                                    title = offerTitle.trim(),
                                    subtitle = offerSub.trim().ifBlank { "Valid on everyday store purchases." },
                                    discountTag = offerTag.trim().ifBlank { "STORE OFFER" },
                                    promoCode = offerCode.trim().uppercase().ifBlank { "BONFREE" },
                                    segment = "ALL",
                                    colorKey = "ORANGE",
                                    validUntil = "Active Store Offer"
                                )
                            )
                            offerTitle = ""
                            offerSub = ""
                            offerCode = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Publish Offer")
                    }
                }
            }
        }

        items(offers, key = { it.id }) { offer ->
            Surface(
                color = CrispWhite,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(offer.title, style = MaterialTheme.typography.titleMedium, color = NavyBlue)
                        Text("${offer.discountTag} • ${offer.promoCode}", style = MaterialTheme.typography.labelSmall, color = TealAccent)
                    }
                    IconButton(onClick = { onDeleteOffer(offer.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete offer", tint = Burgundy)
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CrispWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Add Live Inventory Item", style = MaterialTheme.typography.titleLarge, color = NavyBlue)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = prodGender == ApparelGender.MEN,
                            onClick = { prodGender = ApparelGender.MEN; prodCategory = "Casual Shirts" },
                            label = { Text("Men's") }
                        )
                        FilterChip(
                            selected = prodGender == ApparelGender.WOMEN,
                            onClick = { prodGender = ApparelGender.WOMEN; prodCategory = "Kurtis" },
                            label = { Text("Women's") }
                        )
                    }
                    OutlinedTextField(
                        value = prodName,
                        onValueChange = { prodName = it },
                        label = { Text("Product Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = prodCategory,
                        onValueChange = { prodCategory = it },
                        label = { Text("Category") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = prodPrice,
                        onValueChange = { prodPrice = it },
                        label = { Text("Store Price (e.g. ₹899)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onAddProduct(
                                prodName,
                                prodGender,
                                prodCategory,
                                prodPrice.ifBlank { "In-Store Price" },
                                "In Stock",
                                "Everyday Comfort Fit",
                                "100% Cotton",
                                true
                            )
                            prodName = ""
                            prodPrice = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Burgundy),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add to Store Catalog")
                    }
                }
            }
        }
    }
}
