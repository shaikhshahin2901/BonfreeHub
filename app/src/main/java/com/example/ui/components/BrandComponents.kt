package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.Burgundy
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.GreenAccent
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.TealAccent
import com.example.ui.theme.WarmBeige

@Composable
fun AnnouncementBanner(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "announcementShimmer")
    val shift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bannerGradient"
    )
    val startColor = if (shift < 0.5f) NavyBlue else Color(0xFF1D3557)
    val endColor = if (shift < 0.5f) Burgundy else Color(0xFF66182A)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(startColor, endColor)))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.announcement_bar_text),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.sp,
                letterSpacing = 0.3.sp
            ),
            color = CrispWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun BonfreeBrandLogo(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_bonfree_icon_fg),
            contentDescription = "BONFREE HUB logo",
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.5.dp, OrangeAccent.copy(alpha = 0.7f), RoundedCornerShape(10.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = "BONFREE HUB",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                ),
                color = CrispWhite
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.size(10.dp, 3.dp).background(OrangeAccent, CircleShape))
                Box(Modifier.size(10.dp, 3.dp).background(TealAccent, CircleShape))
                Box(Modifier.size(10.dp, 3.dp).background(GreenAccent, CircleShape))
                Box(Modifier.size(10.dp, 3.dp).background(WarmBeige, CircleShape))
            }
        }
    }
}

@Composable
fun StickyTopNavbar(
    bagCount: Int,
    isSignedIn: Boolean,
    isAdmin: Boolean,
    onLogoClick: () -> Unit,
    onSearchClick: () -> Unit,
    onAccountClick: () -> Unit,
    onBagClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = NavyBlue,
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            AnnouncementBanner()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BonfreeBrandLogo(
                    onClick = onLogoClick,
                    modifier = Modifier.testTag("navbar_logo")
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onSearchClick,
                        modifier = Modifier.testTag("navbar_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search clothing",
                            tint = CrispWhite
                        )
                    }

                    IconButton(
                        onClick = onAccountClick,
                        modifier = Modifier.testTag("navbar_account_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (isSignedIn) {
                                    Badge(
                                        containerColor = if (isAdmin) OrangeAccent else GreenAccent
                                    )
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Customer Account",
                                tint = CrispWhite
                            )
                        }
                    }

                    IconButton(
                        onClick = onBagClick,
                        modifier = Modifier.testTag("navbar_bag_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (bagCount > 0) {
                                    Badge(
                                        containerColor = OrangeAccent,
                                        contentColor = CrispWhite
                                    ) {
                                        Text(text = bagCount.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingBag,
                                contentDescription = "Shopping Bag",
                                tint = CrispWhite
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StoreFooterSection(
    onNavigateShopMen: () -> Unit,
    onNavigateShopWomen: () -> Unit,
    onNavigateRewards: () -> Unit,
    onNavigateOffers: () -> Unit,
    onOpenContact: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeLegalDialog by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = NavyBlue,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BonfreeBrandLogo(onClick = {})
                Surface(
                    color = Burgundy,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "Everyday Fashion",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrispWhite,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Text(
                text = "BONFREE HUB is your neighbourhood retail clothing store for comfortable, everyday men's and women's wear at honest value.",
                style = MaterialTheme.typography.bodyMedium,
                color = CrispWhite.copy(alpha = 0.85f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Collections",
                        style = MaterialTheme.typography.labelLarge,
                        color = OrangeAccent
                    )
                    FooterLink("Men's Collection", onNavigateShopMen)
                    FooterLink("Women's Collection", onNavigateShopWomen)
                    FooterLink("Special Offers", onNavigateOffers)
                    FooterLink("Rewards Club", onNavigateRewards)
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Customer Support",
                        style = MaterialTheme.typography.labelLarge,
                        color = TealAccent
                    )
                    FooterLink("Contact Store", onOpenContact)
                    FooterLink("Privacy Policy") { activeLegalDialog = "privacy" }
                    FooterLink("Terms & Conditions") { activeLegalDialog = "terms" }
                }
            }

            HorizontalDivider(color = CrispWhite.copy(alpha = 0.14f))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = OrangeAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.store_address_placeholder),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrispWhite.copy(alpha = 0.85f)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Phone,
                        contentDescription = null,
                        tint = TealAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.store_phone_placeholder),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrispWhite.copy(alpha = 0.85f)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Email,
                        contentDescription = null,
                        tint = TealAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${stringResource(R.string.store_email_placeholder)}  •  Instagram: ${stringResource(R.string.store_instagram_handle)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrispWhite.copy(alpha = 0.85f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "© 2026 BONFREE HUB. All rights reserved.",
                    style = MaterialTheme.typography.labelSmall,
                    color = CrispWhite.copy(alpha = 0.6f)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Storefront,
                        contentDescription = null,
                        tint = WarmBeige.copy(alpha = 0.7f),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Open 10 AM – 9:30 PM",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrispWhite.copy(alpha = 0.65f)
                    )
                }
            }
        }
    }

    AnimatedVisibility(visible = activeLegalDialog != null) {
        val isPrivacy = activeLegalDialog == "privacy"
        AlertDialog(
            onDismissRequest = { activeLegalDialog = null },
            title = {
                Text(
                    text = if (isPrivacy) "Privacy Policy" else "Terms & Conditions",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = if (isPrivacy) {
                        "BONFREE HUB collects your name, phone number, email, and loyalty stamp history solely to operate your digital Rewards Club card and verify in-store redemptions. Passwords are stored securely hashed and never shared with third parties."
                    } else {
                        "BONFREE HUB digital loyalty stamps are issued by authorized store staff at checkout based on store stamp rules. Sample catalog items marked 'Sample Product' represent style previews; final in-store pricing and availability are confirmed at the store counter."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { activeLegalDialog = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun FooterLink(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = CrispWhite.copy(alpha = 0.85f),
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 3.dp)
    )
}
