package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.LoyaltyRuleEntity
import com.example.data.local.OfferEntity
import com.example.data.local.RewardEntity
import com.example.data.local.StampTransactionEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.ui.AuthUiState
import com.example.ui.components.AnimatedLoyaltyStampCard
import com.example.ui.components.CameraQrScannerDialog
import com.example.ui.components.MemberQrPassCard
import com.example.ui.theme.Burgundy
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.GreenAccent
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.TealAccent
import com.example.ui.theme.WarmBeige
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RewardsScreen(
    currentUser: UserEntity?,
    transactions: List<StampTransactionEntity>,
    rewards: List<RewardEntity>,
    offers: List<OfferEntity>,
    rules: LoyaltyRuleEntity,
    authState: AuthUiState,
    onClearAuthError: () -> Unit,
    onLogin: (email: String, password: String) -> Unit,
    onRegister: (name: String, email: String, phone: String, password: String, storeQr: String?) -> Unit,
    onRedeemReward: (RewardEntity) -> Unit,
    onOpenOffers: () -> Unit,
    onOpenAdminPortal: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (currentUser == null) {
        CustomerAuthPortal(
            rules = rules,
            authState = authState,
            onClearError = onClearAuthError,
            onLogin = onLogin,
            onRegister = onRegister,
            modifier = modifier
        )
    } else if (currentUser.role == UserRole.ADMIN) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CrispWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = null,
                        tint = Burgundy,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "Staff Admin Session Active",
                        style = MaterialTheme.typography.headlineMedium,
                        color = NavyBlue
                    )
                    Text(
                        text = "You are currently signed in as ${currentUser.fullName}. Use the Private Admin Panel to scan customer QR codes, manage stamps, offers, and rules.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onOpenAdminPortal,
                        colors = ButtonDefaults.buttonColors(containerColor = Burgundy),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Open Admin Dashboard")
                    }
                }
            }
        }
    } else {
        CustomerLoyaltyDashboard(
            customer = currentUser,
            transactions = transactions,
            rewards = rewards,
            offers = offers,
            rules = rules,
            onRedeemReward = onRedeemReward,
            onOpenOffers = onOpenOffers,
            modifier = modifier
        )
    }
}

@Composable
private fun CustomerAuthPortal(
    rules: LoyaltyRuleEntity,
    authState: AuthUiState,
    onClearError: () -> Unit,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String, String, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Sign In, 1 = Create Account, 2 = Store QR Join
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var storeQrCode by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showStoreQrScanner by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = NavyBlue),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "BONFREE HUB REWARDS CLUB",
                        style = MaterialTheme.typography.labelLarge,
                        color = OrangeAccent
                    )
                    Text(
                        text = "Your Digital Stamp Card & QR Pass",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CrispWhite
                    )
                    Text(
                        text = "Sign in or register using our store QR code (${rules.storeQrCode}) to receive ${rules.welcomeBonusStamps} welcome stamp(s).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmBeige
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CrispWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = CrispWhite,
                        contentColor = Burgundy,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = Burgundy
                            )
                        }
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0; onClearError() },
                            text = { Text("Sign In") }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1; onClearError() },
                            text = { Text("Join") }
                        )
                        Tab(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2; onClearError() },
                            text = { Text("Store QR") }
                        )
                    }

                    if (authState is AuthUiState.Error) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = authState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    if (selectedTab != 0) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Full Name") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_name_input")
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Mobile Number") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_phone_input")
                        )
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_email_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password visibility"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input")
                    )

                    if (selectedTab == 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = storeQrCode,
                                onValueChange = { storeQrCode = it },
                                label = { Text("Store QR Code") },
                                placeholder = { Text(rules.storeQrCode) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("store_qr_input")
                            )
                            OutlinedButton(
                                onClick = { showStoreQrScanner = true },
                                modifier = Modifier.height(54.dp)
                            ) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan Store QR")
                            }
                        }
                    }

                    val isLoading = authState is AuthUiState.Loading
                    Button(
                        onClick = {
                            when (selectedTab) {
                                0 -> onLogin(email, password)
                                1 -> onRegister(fullName, email, phone, password, null)
                                else -> onRegister(fullName, email, phone, password, storeQrCode.ifBlank { rules.storeQrCode })
                            }
                        },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = Burgundy),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("auth_submit_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = CrispWhite,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = when (selectedTab) {
                                    0 -> "Sign In to Loyalty Card"
                                    1 -> "Create Loyalty Account"
                                    else -> "Register via Store QR (+${rules.welcomeBonusStamps} Stamp)"
                                }
                            )
                        }
                    }

                    if (selectedTab == 0) {
                        TextButton(
                            onClick = {
                                email = "arjun@bonfreehub.com"
                                password = "Shopper#123"
                            },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = "Use Demo Shopper Account (arjun@bonfreehub.com)",
                                color = TealAccent
                            )
                        }
                    }
                }
            }
        }
    }

    if (showStoreQrScanner) {
        CameraQrScannerDialog(
            title = "Scan Store Counter QR",
            helperHint = "Point at the BONFREE HUB billing counter QR stand (${rules.storeQrCode}).",
            quickTestQrValue = rules.storeQrCode,
            quickTestLabel = "Use Counter QR",
            onResult = { code ->
                storeQrCode = code
                showStoreQrScanner = false
            },
            onDismiss = { showStoreQrScanner = false }
        )
    }
}

@Composable
private fun CustomerLoyaltyDashboard(
    customer: UserEntity,
    transactions: List<StampTransactionEntity>,
    rewards: List<RewardEntity>,
    offers: List<OfferEntity>,
    rules: LoyaltyRuleEntity,
    onRedeemReward: (RewardEntity) -> Unit,
    onOpenOffers: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            AnimatedLoyaltyStampCard(
                stampsCount = customer.stampsCount,
                targetStamps = rules.stampsPerReward,
                lifetimeStamps = customer.lifetimeStamps,
                totalSpentInr = customer.totalSpentInr
            )
        }

        item {
            MemberQrPassCard(
                membershipId = customer.membershipId,
                qrPayload = customer.qrPayload,
                memberName = customer.fullName,
                registeredViaQr = customer.registeredViaQr
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = Burgundy)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Available Rewards",
                        style = MaterialTheme.typography.headlineMedium,
                        color = NavyBlue
                    )
                }
                TextButton(onClick = onOpenOffers) {
                    Text("${offers.size} Offers", color = TealAccent)
                }
            }
        }

        items(rewards, key = { it.id }) { reward ->
            val unlocked = customer.stampsCount >= reward.stampsRequired
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CrispWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            color = if (unlocked) GreenAccent.copy(alpha = 0.14f) else WarmBeige,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = reward.badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (unlocked) GreenAccent else Burgundy,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = reward.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NavyBlue
                        )
                        Text(
                            text = reward.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = { onRedeemReward(reward) },
                        enabled = unlocked,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (unlocked) GreenAccent else WarmBeige
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("redeem_reward_${reward.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Redeem,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (unlocked) "Redeem" else "${reward.stampsRequired - customer.stampsCount} left")
                    }
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.History, contentDescription = null, tint = TealAccent)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Stamp & Transaction History",
                    style = MaterialTheme.typography.headlineMedium,
                    color = NavyBlue
                )
            }
        }

        if (transactions.isEmpty()) {
            item {
                Surface(
                    color = CrispWhite,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No stamp transactions yet. Show your QR card at checkout to earn your first stamp!",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(transactions, key = { it.id }) { tx ->
                val isPositive = tx.deltaStamps >= 0
                Surface(
                    color = CrispWhite,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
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
                                text = tx.note,
                                style = MaterialTheme.typography.titleMedium,
                                color = NavyBlue
                            )
                            Text(
                                text = buildString {
                                    append(dateFormat.format(Date(tx.createdAt)))
                                    if (tx.purchaseAmountInr > 0) {
                                        append(" • ₹${tx.purchaseAmountInr.toInt()}")
                                    }
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = if (isPositive) GreenAccent.copy(alpha = 0.14f) else OrangeAccent.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = if (isPositive) "+${tx.deltaStamps} Stamps" else "${tx.deltaStamps} Stamps",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isPositive) GreenAccent else OrangeAccent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
