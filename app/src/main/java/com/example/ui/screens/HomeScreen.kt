package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ApparelGender
import com.example.data.local.LoyaltyRuleEntity
import com.example.data.local.OfferEntity
import com.example.data.local.ProductEntity
import com.example.ui.components.CategoryTileCard
import com.example.ui.components.SampleProductCard
import com.example.ui.components.StoreFooterSection
import com.example.ui.theme.Burgundy
import com.example.ui.theme.BurgundyDark
import com.example.ui.theme.BurgundySoft
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.GreenAccent
import com.example.ui.theme.GreenSoft
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.NavyBlueSoft
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.OrangeSoft
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TealSoft
import com.example.ui.theme.WarmBeige

private data class CategoryEntry(
    val title: String,
    val subtitle: String,
    val accent: Color
)

@Composable
fun HomeScreen(
    products: List<ProductEntity>,
    offers: List<OfferEntity>,
    rules: LoyaltyRuleEntity,
    isSignedIn: Boolean,
    onExploreMen: () -> Unit,
    onExploreWomen: () -> Unit,
    onCategorySelected: (gender: String, category: String) -> Unit,
    onSeeAllNewArrivals: () -> Unit,
    onProductClick: (ProductEntity) -> Unit,
    onQuickAddProduct: (ProductEntity) -> Unit,
    onOpenOffers: () -> Unit,
    onJoinRewards: () -> Unit,
    onOpenContact: () -> Unit,
    modifier: Modifier = Modifier
) {
    var heroVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { heroVisible = true }

    val menCategories = remember {
        listOf(
            CategoryEntry("Casual Shirts", "Checked & Oxford", TealAccent),
            CategoryEntry("Formal Shirts", "Crisp Office Wear", NavyBlue),
            CategoryEntry("T-Shirts", "Polos & Crew Necks", Burgundy),
            CategoryEntry("Jeans", "Stretch & Tapered", NavyBlue),
            CategoryEntry("Trousers", "Everyday Chinos", OrangeAccent),
            CategoryEntry("Traditional Wear", "Cotton Kurtas", GreenAccent)
        )
    }

    val womenCategories = remember {
        listOf(
            CategoryEntry("Kurtis", "Breathable Cotton", Burgundy),
            CategoryEntry("Tops", "Everyday Drapes", TealAccent),
            CategoryEntry("Dresses", "Comfort Midi", OrangeAccent),
            CategoryEntry("Casual Wear", "Daily Tunics", GreenAccent)
        )
    }

    val newArrivals = remember(products) {
        val highlighted = products.filter { it.isNewArrival }
        (if (highlighted.isNotEmpty()) highlighted else products).take(4)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // SECTION 2: HERO BANNER (Indian male models in everyday wear + animated entrance)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(26.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_menswear),
                    contentDescription = "Indian male models wearing BONFREE HUB everyday shirts and denim",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    NavyBlue.copy(alpha = 0.15f),
                                    NavyBlue.copy(alpha = 0.55f),
                                    NavyBlue.copy(alpha = 0.92f)
                                )
                            )
                        )
                )

                Surface(
                    color = OrangeAccent,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.TopStart)
                ) {
                    Text(
                        text = "MEN'S & WOMEN'S EVERYDAY STORE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CrispWhite,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnimatedVisibility(
                        visible = heroVisible,
                        enter = fadeIn(tween(450)) + slideInVertically(
                            initialOffsetY = { it / 2 },
                            animationSpec = spring(stiffness = Spring.StiffnessLow)
                        )
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = stringResource(R.string.hero_headline),
                                style = MaterialTheme.typography.displaySmall,
                                color = CrispWhite
                            )
                            Text(
                                text = stringResource(R.string.hero_subtitle),
                                style = MaterialTheme.typography.bodyLarge,
                                color = WarmBeige
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onExploreMen,
                            colors = ButtonDefaults.buttonColors(containerColor = Burgundy),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.25f)
                                .testTag("hero_explore_men_button")
                        ) {
                            Text(
                                text = stringResource(R.string.cta_explore_men),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = onExploreWomen,
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = CrispWhite.copy(alpha = 0.16f),
                                contentColor = CrispWhite
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hero_explore_women_button")
                        ) {
                            Text(
                                text = "Women's",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // SECTION 3: SHOP BY CATEGORY (75% Men's Spotlight, 25% Women's)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Shop by Category",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Burgundy
                        )
                        Text(
                            text = "Everyday wardrobe staples for work, weekend & family gatherings",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Men's Featured Banner (Primary 75% visual focus)
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CrispWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onExploreMen() }
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(165.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_mens_showcase),
                                contentDescription = "Men's collection racks at BONFREE HUB",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                NavyBlue.copy(alpha = 0.85f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    color = TealAccent,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "MAIN COLLECTION • MEN'S WEAR",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CrispWhite,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = "Men's Everyday Essentials",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = CrispWhite
                                )
                                Text(
                                    text = "Shirts, Tees, Jeans, Chinos & Kurtas",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = WarmBeige
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            menCategories.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { cat ->
                                        CategoryTileCard(
                                            title = cat.title,
                                            subtitle = cat.subtitle,
                                            accentColor = cat.accent,
                                            isFeaturedMen = true,
                                            onClick = { onCategorySelected(ApparelGender.MEN, cat.title) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Women's Secondary Section (25% balanced focus)
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CrispWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onExploreWomen() },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_womens_showcase),
                                contentDescription = "Women's everyday kurtis and tops",
                                modifier = Modifier
                                    .size(78.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    color = BurgundySoft,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "WOMEN'S COLLECTION",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Burgundy,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Kurtis, Tops & Everyday Dresses",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NavyBlue
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open Women's Collection",
                                tint = Burgundy
                            )
                        }

                        womenCategories.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { cat ->
                                    CategoryTileCard(
                                        title = cat.title,
                                        subtitle = cat.subtitle,
                                        accentColor = cat.accent,
                                        isFeaturedMen = false,
                                        onClick = { onCategorySelected(ApparelGender.WOMEN, cat.title) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // SECTION 4: NEW ARRIVALS (Clearly marked Sample Products)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "New Arrivals",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Burgundy
                        )
                        Text(
                            text = stringResource(R.string.sample_catalog_notice),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = onSeeAllNewArrivals) {
                        Text("View All", color = TealAccent)
                    }
                }

                newArrivals.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { product ->
                            SampleProductCard(
                                product = product,
                                onProductClick = onProductClick,
                                onQuickAddClick = onQuickAddProduct,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // SECTION 5: SPECIAL OFFERS (Colorful cards + floating animated badges)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Special Store Offers",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Burgundy
                    )
                    TextButton(onClick = onOpenOffers) {
                        Text("All Offers", color = OrangeAccent)
                    }
                }

                val floatAnim = rememberInfiniteTransition(label = "offerBadgeFloat")
                val badgeOffsetY by floatAnim.animateFloat(
                    initialValue = 0f,
                    targetValue = -4f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1400),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "badgeY"
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(offers, key = { it.id }) { offer ->
                        val cardBg = when (offer.colorKey) {
                            "BURGUNDY" -> Burgundy
                            "TEAL" -> TealAccent
                            "NAVY" -> NavyBlue
                            else -> OrangeAccent
                        }
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBg),
                            modifier = Modifier
                                .width(270.dp)
                                .clickable { onOpenOffers() }
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = CrispWhite,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.offset(y = badgeOffsetY.dp)
                                ) {
                                    Text(
                                        text = offer.discountTag,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = cardBg,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = offer.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CrispWhite,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = offer.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CrispWhite.copy(alpha = 0.9f),
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Code: ${offer.promoCode} • ${offer.validUntil}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmBeige
                                )
                            }
                        }
                    }
                }
            }
        }

        // SECTION 6: BONFREE HUB REWARDS CLUB
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(BurgundyDark, Burgundy, Color(0xFF91263F))
                            )
                        )
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = OrangeAccent,
                            shape = CircleShape,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.QrCode2,
                                    contentDescription = null,
                                    tint = CrispWhite
                                )
                            }
                        }
                        Text(
                            text = "BONFREE HUB REWARDS CLUB",
                            style = MaterialTheme.typography.labelLarge,
                            color = OrangeAccent
                        )
                    }

                    Text(
                        text = stringResource(R.string.rewards_headline),
                        style = MaterialTheme.typography.headlineMedium,
                        color = CrispWhite
                    )

                    Text(
                        text = "Collect 1 digital stamp on every qualifying purchase of ₹${rules.minPurchaseForStampInr}+. Reach ${rules.stampsPerReward} stamps on your personal QR pass to unlock free apparel & store vouchers.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmBeige
                    )

                    Button(
                        onClick = onJoinRewards,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrispWhite,
                            contentColor = Burgundy
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_join_rewards_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isSignedIn) "OPEN MY DIGITAL LOYALTY CARD" else stringResource(R.string.cta_join_rewards),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // SECTION 7: WHY SHOP WITH US
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Why Shop With Us",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Burgundy
                )
                val pillars = listOf(
                    Triple("Everyday Fashion", "Wearable shirts, jeans, tees & kurtis made for daily life.", Pair(Icons.Default.Checkroom, TealSoft to TealAccent)),
                    Triple("Comfortable Clothing", "Breathable cottons and easy fits selected for Indian weather.", Pair(Icons.Default.Favorite, BurgundySoft to Burgundy)),
                    Triple("Men's & Women's Collections", "Wide men's variety alongside curated women's everyday styles.", Pair(Icons.Default.Verified, NavyBlueSoft to NavyBlue)),
                    Triple("Special Offers", "Regular combo deals and festive stamp multipliers.", Pair(Icons.Default.LocalOffer, OrangeSoft to OrangeAccent)),
                    Triple("Customer Rewards", "Digital punch-card & QR pass that rewards every visit.", Pair(Icons.Default.Star, GreenSoft to GreenAccent))
                )
                pillars.forEach { (title, desc, visual) ->
                    Surface(
                        color = CrispWhite,
                        shape = RoundedCornerShape(16.dp),
                        tonalElevation = 1.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(visual.second.first),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = visual.first,
                                    contentDescription = null,
                                    tint = visual.second.second
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NavyBlue
                                )
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // SECTION 8: FOOTER
        item {
            StoreFooterSection(
                onNavigateShopMen = onExploreMen,
                onNavigateShopWomen = onExploreWomen,
                onNavigateRewards = onJoinRewards,
                onNavigateOffers = onOpenOffers,
                onOpenContact = onOpenContact
            )
        }
    }
}
