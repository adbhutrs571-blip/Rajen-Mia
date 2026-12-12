package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.i18n.AppLanguage
import com.example.core.model.ExtendedCatalog
import com.example.core.model.MarketCategory
import com.example.core.model.MarketProduct
import com.example.data.local.MarketOrderEntity
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalGold
import com.example.ui.viewmodel.EcosystemViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceScreen(
    viewModel: EcosystemViewModel,
    language: AppLanguage,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    userCountry: String = "Bangladesh"
) {
    val isBn = language == AppLanguage.BENGALI
    val cart by viewModel.cart.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()

    var subTab by rememberSaveable { mutableIntStateOf(0) }
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf(MarketCategory.ALL) }
    var showCartDialog by remember { mutableStateOf(false) }
    var verifyOrderTarget by remember { mutableStateOf<MarketOrderEntity?>(null) }

    BackHandler(onBack = onBack)

    val cartItems = cart.entries.mapNotNull { (id, qty) ->
        ExtendedCatalog.marketProducts.firstOrNull { it.id == id }?.let { it to qty }
    }
    val cartCount = cartItems.sumOf { it.second }
    val cartTotalBdt = cartItems.sumOf { (p, q) -> p.priceBdt * q }

    val filteredProducts = ExtendedCatalog.marketProducts.filter { product ->
        val matchesCat = selectedCategory == MarketCategory.ALL || product.category == selectedCategory
        val q = query.trim()
        val matchesQ = q.isEmpty() ||
            product.titleBn.contains(q, ignoreCase = true) ||
            product.titleEn.contains(q, ignoreCase = true) ||
            product.sellerName.contains(q, ignoreCase = true)
        matchesCat && matchesQ
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(if (isBn) "গ্লোবাল মার্কেটপ্লেস" else "Global Marketplace") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("marketplace_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (cartCount > 0) {
                        Button(
                            onClick = { showCartDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = MidnightNavy),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("open_cart_button")
                        ) {
                            Icon(Icons.Rounded.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("$cartCount • ৳$cartTotalBdt", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryTabRow(selectedTabIndex = subTab) {
                Tab(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    text = { Text(if (isBn) "শপিং" else "Shop") },
                    modifier = Modifier.testTag("tab_market_shop")
                )
                Tab(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    text = { Text(if (isBn) "অর্ডার ও ট্র্যাকিং (${orders.size})" else "Orders & Tracking (${orders.size})") },
                    modifier = Modifier.testTag("tab_market_orders")
                )
            }

            if (subTab == 0) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val columns = if (maxWidth >= 600.dp) 2 else 1
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            OutlinedTextField(
                                value = query,
                                onValueChange = { query = it },
                                placeholder = { Text(if (isBn) "ইলেকট্রনিকস, পোশাক, গ্রোসারি খুঁজুন..." else "Search electronics, fashion, grocery...") },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                trailingIcon = {
                                    if (query.isNotEmpty()) {
                                        IconButton(onClick = { query = "" }) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("market_search_input")
                            )
                        }
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MarketCategory.entries.forEach { cat ->
                                    FilterChip(
                                        selected = selectedCategory == cat,
                                        onClick = { selectedCategory = cat },
                                        label = { Text(if (isBn) cat.titleBn else cat.titleEn) }
                                    )
                                }
                            }
                        }
                        if (filteredProducts.isEmpty()) {
                            item {
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.SearchOff,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(42.dp)
                                        )
                                        Text(
                                            text = if (isBn) "কোনো পণ্য পাওয়া যায়নি" else "No matching products",
                                            fontWeight = FontWeight.Bold
                                        )
                                        OutlinedButton(onClick = {
                                            query = ""
                                            selectedCategory = MarketCategory.ALL
                                        }) {
                                            Text(if (isBn) "সব পণ্য দেখুন" else "Show All Products")
                                        }
                                    }
                                }
                            }
                        } else {
                            val rows = filteredProducts.chunked(columns)
                            items(rows) { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowItems.forEach { product ->
                                        ProductCard(
                                            product = product,
                                            qtyInCart = cart[product.id] ?: 0,
                                            isBn = isBn,
                                            onAdd = { viewModel.addToCart(product.id) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(columns - rowItems.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                        ) {
                            Text(
                                text = if (isBn) {
                                    "নিরাপদ স্যান্ডবক্স অর্ডার: নতুন অর্ডার 'Pending Verification' অবস্থায় থাকে। OTP 1234 দিয়ে যাচাই করলে অর্ডার ও ৬% মার্কেটপ্লেস কমিশন নিশ্চিত হয়।"
                                } else {
                                    "Verified Sandbox Orders: New orders start in Pending Verification. Confirm with OTP 1234 to unlock Sandbox Confirmed status and 6% marketplace commission."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    if (orders.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.ShoppingBag,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Text(
                                        text = if (isBn) "এখনো কোনো অর্ডার নেই" else "No orders yet",
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isBn) "শপিং ট্যাব থেকে পছন্দের পণ্য কার্টে যোগ করে অর্ডার দিন।" else "Add items to your cart from the Shop tab to place a sandbox order.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Button(onClick = { subTab = 0 }) {
                                        Text(if (isBn) "শপিং দেখুন" else "Browse Shop")
                                    }
                                }
                            }
                        }
                    } else {
                        items(orders, key = { it.id }) { order ->
                            OrderTrackingCard(
                                order = order,
                                isBn = isBn,
                                onVerifyClick = { verifyOrderTarget = order },
                                onRefundClick = { viewModel.requestOrderRefund(order.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCartDialog) {
        val defaultAddress = if (userCountry.isBlank() || userCountry.equals("Bangladesh", ignoreCase = true)) {
            "Dhaka, Bangladesh"
        } else {
            userCountry
        }
        CartCheckoutDialog(
            cartItems = cartItems,
            totalBdt = cartTotalBdt,
            defaultAddress = defaultAddress,
            isBn = isBn,
            onDismiss = { showCartDialog = false },
            onUpdateQty = { id, delta -> viewModel.updateCartQuantity(id, delta) },
            onPlaceOrder = { gateway, address ->
                viewModel.placeOrder(gateway, address) {
                    showCartDialog = false
                    subTab = 1
                }
            }
        )
    }

    verifyOrderTarget?.let { order ->
        var otp by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { verifyOrderTarget = null },
            title = { Text(if (isBn) "অর্ডার যাচাই (OTP)" else "Verify Sandbox Order") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${order.orderRef} • ৳${order.totalAmountBdt}")
                    Text(
                        text = if (isBn) "স্যান্ডবক্স যাচাই কোড: 1234" else "Sandbox Verification OTP: 1234",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = otp,
                        onValueChange = { otp = it },
                        label = { Text("OTP") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("order_otp_input")
                    )
                    AssistChip(
                        onClick = { otp = "1234" },
                        leadingIcon = { Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(if (isBn) "ডেমো কোড বসান (1234)" else "Fill Demo Code (1234)") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.verifyMarketplaceOrder(order.id, otp) {
                            verifyOrderTarget = null
                        }
                    },
                    modifier = Modifier.testTag("confirm_order_otp_button")
                ) {
                    Text(if (isBn) "যাচাই করুন" else "Verify")
                }
            },
            dismissButton = {
                TextButton(onClick = { verifyOrderTarget = null }) {
                    Text(if (isBn) "বাতিল" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun ProductCard(
    product: MarketProduct,
    qtyInCart: Int,
    isBn: Boolean,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    shape = CircleShape
                ) {
                    Text(
                        text = if (isBn) product.category.titleBn else product.category.titleEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(16.dp))
                    Text(" ${product.rating}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }

            Text(
                text = if (isBn) product.titleBn else product.titleEn,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isBn) "${product.sellerName} • স্টক: ${product.stockCount}" else "${product.sellerName} • Stock: ${product.stockCount}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val discountPct = if (product.originalPriceBdt > product.priceBdt) {
                (((product.originalPriceBdt - product.priceBdt) * 100) / product.originalPriceBdt).toInt()
            } else 0
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "৳${product.priceBdt}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "৳${product.originalPriceBdt}",
                    style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.LineThrough),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (discountPct > 0) {
                    Surface(
                        shape = CircleShape,
                        color = EmeraldSuccess.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "-$discountPct%",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSuccess,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Button(
                onClick = onAdd,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("add_cart_${product.id}")
            ) {
                Icon(Icons.Rounded.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (qtyInCart > 0) (if (isBn) "কার্টে আছে ($qtyInCart)" else "In Cart ($qtyInCart)")
                    else (if (isBn) "কার্টে যোগ করুন" else "Add to Cart")
                )
            }
        }
    }
}

@Composable
private fun CartCheckoutDialog(
    cartItems: List<Pair<MarketProduct, Int>>,
    totalBdt: Long,
    defaultAddress: String,
    isBn: Boolean,
    onDismiss: () -> Unit,
    onUpdateQty: (String, Int) -> Unit,
    onPlaceOrder: (String, String) -> Unit
) {
    var address by remember(defaultAddress) { mutableStateOf(defaultAddress) }
    var selectedGateway by remember { mutableStateOf(ExtendedCatalog.paymentGateways.first().name) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isBn) "কার্ট ও স্যান্ডবক্স চেকআউট" else "Cart & Sandbox Checkout") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                cartItems.forEach { (product, qty) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBn) product.titleBn else product.titleEn,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text("৳${product.priceBdt * qty}", style = MaterialTheme.typography.bodySmall)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onUpdateQty(product.id, -1) }) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease")
                            }
                            Text("$qty", fontWeight = FontWeight.Bold)
                            IconButton(onClick = { onUpdateQty(product.id, 1) }) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase")
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(if (isBn) "ডেলিভারি ঠিকানা" else "Delivery Address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = if (isBn) "পেমেন্ট গেটওয়ে (Sandbox):" else "Payment Gateway (Sandbox):",
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ExtendedCatalog.paymentGateways.forEach { gw ->
                        FilterChip(
                            selected = selectedGateway == gw.name,
                            onClick = { selectedGateway = gw.name },
                            label = { Text(gw.name) }
                        )
                    }
                }
                Text(
                    text = "${if (isBn) "মোট:" else "Total:"} ৳$totalBdt",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onPlaceOrder(selectedGateway, address) },
                enabled = cartItems.isNotEmpty() && address.isNotBlank(),
                modifier = Modifier.testTag("place_order_button")
            ) {
                Text(if (isBn) "অর্ডার জমা দিন" else "Place Order")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isBn) "বাতিল" else "Cancel")
            }
        }
    )
}

@Composable
private fun OrderTrackingCard(
    order: MarketOrderEntity,
    isBn: Boolean,
    onVerifyClick: () -> Unit,
    onRefundClick: () -> Unit
) {
    val isPending = order.status == "PENDING_VERIFICATION"
    val isConfirmed = order.status == "SANDBOX_CONFIRMED"
    val isRefunded = order.status == "RETURN_REQUESTED"

    val progress = when {
        isRefunded -> 1f
        isConfirmed -> 0.72f
        else -> 0.30f
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(order.orderRef, fontWeight = FontWeight.Bold)
                Surface(
                    shape = CircleShape,
                    color = when {
                        isConfirmed -> EmeraldSuccess.copy(alpha = 0.14f)
                        isRefunded -> CrimsonError.copy(alpha = 0.14f)
                        else -> AmberWarning.copy(alpha = 0.14f)
                    }
                ) {
                    Text(
                        text = when {
                            isConfirmed -> if (isBn) "যাচাইকৃত ✓" else "Verified ✓"
                            isRefunded -> if (isBn) "রিটার্ন অনুরোধ" else "Return Requested"
                            else -> if (isBn) "যাচাই বাকি" else "Pending OTP"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            isConfirmed -> EmeraldSuccess
                            isRefunded -> CrimsonError
                            else -> AmberWarning
                        },
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Text(order.itemsSummary, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "৳${order.totalAmountBdt} • ${order.paymentGateway} • ${order.deliveryAddress}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = when {
                        isRefunded -> if (isBn) "রিটার্ন ও রিফান্ড প্রক্রিয়াধীন" else "Return & Refund Logged"
                        isConfirmed -> if (isBn) "ডেলিভারি ট্র্যাকিং: প্যাকিং ও ডিসপ্যাচ প্রস্তুত" else "Tracking: Verified & Packed (Sandbox)"
                        else -> if (isBn) "ডেলিভারি ট্র্যাকিং: OTP যাচাই বাকি" else "Tracking: Awaiting OTP Verification"
                    },
                    style = MaterialTheme.typography.labelMedium
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = if (isRefunded) CrimsonError else if (isConfirmed) EmeraldSuccess else AmberWarning
            )

            if (!isRefunded) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isPending) {
                        Button(
                            onClick = onVerifyClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("verify_order_${order.id}")
                        ) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isBn) "OTP 1234 যাচাই" else "Verify OTP 1234")
                        }
                    }
                    OutlinedButton(
                        onClick = onRefundClick,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonError),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(if (isBn) "রিটার্ন / রিফান্ড" else "Return / Refund")
                    }
                }
            }
        }
    }
}
