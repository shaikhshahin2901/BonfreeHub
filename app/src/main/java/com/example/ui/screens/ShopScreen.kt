package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ApparelGender
import com.example.data.local.ProductEntity
import com.example.ui.BagItem
import com.example.ui.ShopFilterState
import com.example.ui.components.SampleProductCard
import com.example.ui.components.productDrawableRes
import com.example.ui.theme.Burgundy
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.TealAccent
import com.example.ui.theme.WarmBeige

@Composable
fun ShopScreen(
    products: List<ProductEntity>,
    filter: ShopFilterState,
    onGenderChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onNewArrivalsToggle: (Boolean) -> Unit,
    onProductClick: (ProductEntity) -> Unit,
    onQuickAddProduct: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryOptions = remember(filter.selectedGender) {
        when (filter.selectedGender) {
            ApparelGender.MEN -> listOf(
                "All", "Casual Shirts", "Formal Shirts", "T-Shirts", "Jeans", "Trousers", "Traditional Wear"
            )
            ApparelGender.WOMEN -> listOf(
                "All", "Kurtis", "Tops", "Dresses", "Casual Wear"
            )
            else -> listOf(
                "All", "Casual Shirts", "Formal Shirts", "T-Shirts", "Jeans", "Trousers", "Traditional Wear",
                "Kurtis", "Tops", "Dresses", "Casual Wear"
            )
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Collections & New Arrivals",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Burgundy
                )
                Surface(
                    color = OrangeAccent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.sample_catalog_notice),
                        style = MaterialTheme.typography.labelSmall,
                        color = Burgundy,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = filter.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search shirts, jeans, kurtis, fabrics...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (filter.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shop_search_input")
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple(ApparelGender.MEN, "Men's (Main)", TealAccent),
                    Triple(ApparelGender.WOMEN, "Women's", Burgundy),
                    Triple("ALL", "All", NavyBlue)
                ).forEach { (key, label, activeColor) ->
                    val selected = filter.selectedGender == key
                    FilterChip(
                        selected = selected,
                        onClick = { onGenderChange(key) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = activeColor,
                            selectedLabelColor = CrispWhite
                        ),
                        modifier = Modifier.testTag("gender_chip_$key")
                    )
                }

                FilterChip(
                    selected = filter.newArrivalsOnly,
                    onClick = { onNewArrivalsToggle(!filter.newArrivalsOnly) },
                    label = { Text("New") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.NewReleases,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = OrangeAccent,
                        selectedLabelColor = CrispWhite,
                        selectedLeadingIconColor = CrispWhite
                    ),
                    modifier = Modifier.testTag("new_arrivals_chip")
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categoryOptions) { cat ->
                    val selected = filter.selectedCategory.equals(cat, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { onCategoryChange(cat) },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyBlue,
                            selectedLabelColor = CrispWhite
                        )
                    )
                }
            }
        }

        if (products.isEmpty()) {
            item {
                Surface(
                    color = CrispWhite,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "No matching items",
                            style = MaterialTheme.typography.titleLarge,
                            color = NavyBlue
                        )
                        Text(
                            text = "Try clearing your search or switching category filters.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = {
                            onSearchChange("")
                            onCategoryChange("All")
                            onNewArrivalsToggle(false)
                        }) {
                            Text("Reset Filters", color = Burgundy)
                        }
                    }
                }
            }
        } else {
            items(products.chunked(2)) { pair ->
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
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProductDetailBottomSheet(
    product: ProductEntity,
    onAddToBag: (ProductEntity, String) -> Unit,
    onDismiss: () -> Unit
) {
    val sizes = remember(product.sizesCsv) {
        product.sizesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
    var selectedSize by remember(product.id) { mutableStateOf(sizes.firstOrNull() ?: "M") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CrispWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = productDrawableRes(product.imageKey)),
                contentDescription = product.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(18.dp)),
                contentScale = ContentScale.Crop
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = WarmBeige,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "${product.gender} • ${product.category}",
                        style = MaterialTheme.typography.labelLarge,
                        color = NavyBlue,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(product.swatchHex))
                        .border(1.5.dp, NavyBlue.copy(alpha = 0.25f), CircleShape)
                )
            }

            Text(
                text = product.name,
                style = MaterialTheme.typography.headlineMedium,
                color = NavyBlue
            )

            Text(
                text = "${product.samplePriceLabel}  •  ${product.sampleStockLabel}",
                style = MaterialTheme.typography.titleMedium,
                color = Burgundy
            )

            Text(
                text = "Fit: ${product.fitNote}\nFabric: ${product.fabricNote}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Select Sample Size",
                style = MaterialTheme.typography.labelLarge,
                color = NavyBlue
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                sizes.forEach { size ->
                    val isSelected = selectedSize == size
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedSize = size },
                        label = { Text(size) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Burgundy,
                            selectedLabelColor = CrispWhite
                        )
                    )
                }
            }

            Button(
                onClick = {
                    onAddToBag(product, selectedSize)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Burgundy),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Text("Add to Shopping Bag ($selectedSize)")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingBagBottomSheet(
    bagItems: List<BagItem>,
    onUpdateQuantity: (Long, String, Int) -> Unit,
    onClearBag: () -> Unit,
    onReserveInStore: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CrispWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = Burgundy)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Shopping Bag (${bagItems.sumOf { it.quantity }})",
                        style = MaterialTheme.typography.headlineMedium,
                        color = NavyBlue
                    )
                }
                if (bagItems.isNotEmpty()) {
                    TextButton(onClick = onClearBag) {
                        Text("Clear", color = Burgundy)
                    }
                }
            }

            if (bagItems.isEmpty()) {
                Surface(
                    color = WarmBeige,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Your shopping bag is empty. Browse Men's & Women's collections to add styles you'd like to try in-store.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                bagItems.forEach { item ->
                    Surface(
                        color = WarmBeige,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.product.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = NavyBlue
                                )
                                Text(
                                    text = "Size ${item.selectedSize} • ${item.product.samplePriceLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Burgundy
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onUpdateQuantity(item.product.id, item.selectedSize, -1) }
                                ) {
                                    Icon(
                                        imageVector = if (item.quantity == 1) Icons.Default.DeleteOutline else Icons.Default.Remove,
                                        contentDescription = "Decrease quantity"
                                    )
                                }
                                Text(
                                    text = item.quantity.toString(),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                IconButton(
                                    onClick = { onUpdateQuantity(item.product.id, item.selectedSize, 1) }
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Increase quantity")
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "Note: Sample items are reserved as an in-store wishlist. Present this list & your Rewards QR at the BONFREE HUB counter to confirm stock & billing.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Keep Browsing")
                    }
                    Button(
                        onClick = onReserveInStore,
                        colors = ButtonDefaults.buttonColors(containerColor = Burgundy),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Text("Save In-Store Request")
                    }
                }
            }
        }
    }
}
