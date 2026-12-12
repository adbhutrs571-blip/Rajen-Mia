package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddBusiness
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Storefront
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.i18n.AppLanguage
import com.example.core.model.ExtendedCatalog
import com.example.core.model.PaymentGatewayOption
import com.example.data.local.BookingEntity
import com.example.data.local.BusinessListingEntity
import com.example.data.local.EarningLedgerEntity
import com.example.data.local.SupportTicketEntity
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalGold
import com.example.ui.viewmodel.EcosystemViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessAndAdminScreen(
    viewModel: EcosystemViewModel,
    memberCode: String,
    language: AppLanguage,
    initialSubTab: Int = 0,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    bookings: List<BookingEntity> = emptyList()
) {
    val isBn = language == AppLanguage.BENGALI
    val businesses by viewModel.businesses.collectAsStateWithLifecycle()
    val ledgerEntries by viewModel.ledgerEntries.collectAsStateWithLifecycle()
    val tickets by viewModel.supportTickets.collectAsStateWithLifecycle()

    var subTab by rememberSaveable { mutableIntStateOf(initialSubTab.coerceIn(0, 3)) }

    BackHandler(onBack = onBack)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (subTab) {
                            0 -> if (isBn) "OWNER EARNING CENTER" else "OWNER EARNING CENTER"
                            1 -> if (isBn) "বিজনেস ও মার্চেন্ট হাব" else "Business Center"
                            2 -> if (isBn) "পেমেন্ট সিস্টেম (Sandbox)" else "Payment System (Sandbox)"
                            else -> if (isBn) "ADMIN CONTROL CENTER" else "ADMIN CONTROL CENTER"
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("biz_admin_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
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
            PrimaryScrollableTabRow(selectedTabIndex = subTab, edgePadding = 12.dp) {
                Tab(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    text = { Text(if (isBn) "আয় ড্যাশবোর্ড" else "Owner Earning") },
                    modifier = Modifier.testTag("tab_owner_earning")
                )
                Tab(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    text = { Text(if (isBn) "বিজনেস (${businesses.size})" else "Business (${businesses.size})") },
                    modifier = Modifier.testTag("tab_business_center")
                )
                Tab(
                    selected = subTab == 2,
                    onClick = { subTab = 2 },
                    text = { Text(if (isBn) "পেমেন্ট ও পেআউট" else "Payments") },
                    modifier = Modifier.testTag("tab_payment_system")
                )
                Tab(
                    selected = subTab == 3,
                    onClick = { subTab = 3 },
                    text = { Text(if (isBn) "অ্যাডমিন প্যানেল" else "Admin Control") },
                    modifier = Modifier.testTag("tab_admin_center")
                )
            }

            when (subTab) {
                0 -> OwnerEarningDashboard(
                    ledgerEntries = ledgerEntries,
                    memberCode = memberCode,
                    isBn = isBn,
                    onRecordEvent = { s, t, g, r, gw, v ->
                        viewModel.recordSandboxEarningEvent(s, t, g, r, gw, v)
                    },
                    onVerifyEntry = { viewModel.verifyLedgerEntry(it) },
                    onRefundEntry = { viewModel.refundLedgerEntry(it) },
                    onNotify = { viewModel.postFeedback(it) }
                )

                1 -> BusinessCenterTab(
                    businesses = businesses,
                    bookings = bookings,
                    isBn = isBn,
                    onRegister = { name, country, item, cat, price ->
                        viewModel.registerBusiness(name, country, item, cat, price)
                    },
                    onOpenEarning = { subTab = 0 }
                )

                2 -> PaymentSystemTab(
                    ledgerEntries = ledgerEntries,
                    isBn = isBn,
                    onRunSandboxPayment = { gw, amount, verify ->
                        viewModel.recordSandboxEarningEvent(
                            streamId = "business_subscription",
                            title = "${gw.name} Sandbox Payment",
                            grossAmountBdt = amount,
                            commissionRatePercent = 100,
                            gatewayName = "${gw.name} Sandbox",
                            verifyNow = verify
                        )
                    },
                    onInvalidOtp = {
                        viewModel.postFeedback(if (isBn) "ভুল পিন/OTP (স্যান্ডবক্স কোড: 1234)" else "Invalid OTP (Sandbox: 1234)")
                    }
                )

                else -> AdminControlTab(
                    businesses = businesses,
                    ledgerEntries = ledgerEntries,
                    tickets = tickets,
                    isBn = isBn,
                    onSetBusinessVerified = { id, verified -> viewModel.setBusinessVerified(id, verified) },
                    onVerifyLedger = { viewModel.verifyLedgerEntry(it) },
                    onRefundLedger = { viewModel.refundLedgerEntry(it) }
                )
            }
        }
    }
}

@Composable
private fun BusinessCenterTab(
    businesses: List<BusinessListingEntity>,
    bookings: List<BookingEntity>,
    isBn: Boolean,
    onRegister: (String, String, String, String, Long) -> Unit,
    onOpenEarning: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MidnightNavy)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Storefront, contentDescription = null, tint = RoyalGold)
                        Text(
                            text = if (isBn) "ব্যবসা, কর্মচারী ও ক্যালেন্ডার ড্যাশবোর্ড" else "Merchant, Staff & Schedule Dashboard",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = if (isBn) {
                            "তালিকাভুক্ত ব্যবসা: ${businesses.size} • যাচাইকৃত: ${businesses.count { it.isVerified }} • মোট অর্ডার: ${businesses.sumOf { it.ordersHandled }}"
                        } else {
                            "Listed Businesses: ${businesses.size} • Verified: ${businesses.count { it.isVerified }} • Orders Handled: ${businesses.sumOf { it.ordersHandled }}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = ElectricCyan
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { showAddDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = MidnightNavy),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("add_business_button")
                        ) {
                            Icon(Icons.Rounded.AddBusiness, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isBn) "ব্যবসা নিবন্ধন" else "Add Business", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onOpenEarning,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(if (isBn) "আয়ের হিসাব" else "View Earnings")
                        }
                    }
                }
            }
        }

        // Live Directory & Booking Schedule Summary Row
        item {
            val verifiedBusinesses = businesses.count { it.isVerified }
            val pendingBookings = bookings.count { it.status == "PENDING_VERIFICATION" }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(if (isBn) "ব্যবসায়িক তালিকা" else "Merchant Directory", fontWeight = FontWeight.Bold)
                        Text(
                            text = if (isBn) {
                                "${verifiedBusinesses}টি যাচাইকৃত / মোট ${businesses.size}টি"
                            } else {
                                "$verifiedBusinesses Verified / ${businesses.size} Listed"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = EmeraldSuccess)
                        Text(if (isBn) "বুকিং ক্যালেন্ডার" else "Booking Schedule", fontWeight = FontWeight.Bold)
                        Text(
                            text = if (isBn) {
                                "মোট ${bookings.size}টি • ${pendingBookings}টি যাচাই বাকি"
                            } else {
                                "${bookings.size} Total • $pendingBookings Pending OTP"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(businesses, key = { it.id }) { biz ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(biz.businessName, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Surface(
                            shape = CircleShape,
                            color = if (biz.isVerified) EmeraldSuccess.copy(alpha = 0.14f) else AmberWarning.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = if (biz.isVerified) (if (isBn) "ভেরিফায়েড" else "Verified") else (if (isBn) "কিউতে আছে" else "Pending"),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (biz.isVerified) EmeraldSuccess else AmberWarning,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text("${biz.itemTitle} • ${biz.category}", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = if (isBn) "${biz.country} • ৳${biz.priceBdt} • ${biz.ordersHandled} অর্ডার" else "${biz.country} • ৳${biz.priceBdt} • ${biz.ordersHandled} orders",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        var bName by remember { mutableStateOf("") }
        var country by remember { mutableStateOf("Bangladesh") }
        var itemTitle by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Global Booking") }
        var priceText by remember { mutableStateOf("2500") }

        val categoryOptions = listOf(
            "Global Booking",
            "Marketplace",
            "Health & Clinic",
            "Food & Dining",
            "Home Service"
        )
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(if (isBn) "নতুন ব্যবসা ও সেবা যোগ করুন" else "Register Business & Listing") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 340.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = bName,
                        onValueChange = { bName = it },
                        label = { Text(if (isBn) "ব্যবসার নাম" else "Business Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = country,
                        onValueChange = { country = it },
                        label = { Text(if (isBn) "দেশ" else "Country") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = itemTitle,
                        onValueChange = { itemTitle = it },
                        label = { Text(if (isBn) "পণ্য বা সেবার নাম" else "Service / Product Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = if (isBn) "ক্যাটাগরি নির্বাচন করুন" else "Select Category",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categoryOptions.forEach { option ->
                            FilterChip(
                                selected = category == option,
                                onClick = { category = option },
                                label = { Text(option) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter(Char::isDigit) },
                        label = { Text(if (isBn) "মূল্য (BDT)" else "Price (BDT)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRegister(bName, country, itemTitle, category, priceText.toLongOrNull() ?: 1500L)
                        showAddDialog = false
                    },
                    enabled = bName.isNotBlank() && itemTitle.isNotBlank()
                ) {
                    Text(if (isBn) "জমা দিন" else "Submit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(if (isBn) "বাতিল" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun PaymentSystemTab(
    ledgerEntries: List<EarningLedgerEntity>,
    isBn: Boolean,
    onRunSandboxPayment: (PaymentGatewayOption, Long, Boolean) -> Unit,
    onInvalidOtp: () -> Unit
) {
    var selectedGateway by remember { mutableStateOf<PaymentGatewayOption?>(null) }
    var showAllPayments by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.09f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = if (isBn) {
                            "প্রথমে Demo/Sandbox মোডে bKash, Nagad, Rocket, ব্যাংক, Visa ও Mastercard পরীক্ষা করুন। অনুমোদনের পর লাইভ API যুক্ত হবে।"
                        } else {
                            "Test bKash, Nagad, Rocket, Bank, Visa & Mastercard in Sandbox mode first. Live merchant APIs activate upon approval."
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        items(ExtendedCatalog.paymentGateways, key = { it.id }) { gw ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(gw.name, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${if (isBn) gw.subtitleBn else gw.subtitleEn} • ${gw.region}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { selectedGateway = gw },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(if (isBn) "টেস্ট পে" else "Test Pay")
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isBn) "পেমেন্ট ও পেআউট ইতিহাস (${ledgerEntries.size})" else "Payment & Payout History (${ledgerEntries.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (ledgerEntries.size > 8) {
                    TextButton(onClick = { showAllPayments = !showAllPayments }) {
                        Text(
                            if (showAllPayments) (if (isBn) "কম দেখুন" else "Show Less")
                            else (if (isBn) "সব দেখুন" else "Show All")
                        )
                    }
                }
            }
        }

        val visiblePayments = if (showAllPayments) ledgerEntries else ledgerEntries.take(8)
        items(visiblePayments, key = { it.id }) { item ->
            val friendlyStatus = when (item.status) {
                "VERIFIED_SANDBOX" -> if (isBn) "যাচাইকৃত ✓" else "Verified ✓"
                "REFUNDED" -> if (isBn) "রিফান্ডকৃত" else "Refunded"
                else -> if (isBn) "যাচাই বাকি" else "Pending"
            }
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, fontWeight = FontWeight.SemiBold)
                        Text("${item.gatewayName} • $friendlyStatus", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("৳${item.netCommissionBdt}", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    selectedGateway?.let { gw ->
        var amount by remember { mutableStateOf("1500") }
        var otp by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { selectedGateway = null },
            title = { Text("${gw.name} Sandbox") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it.filter(Char::isDigit) },
                        label = { Text(if (isBn) "টাকার পরিমাণ (BDT)" else "Amount (BDT)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = if (isBn) "যাচাইয়ের জন্য Sandbox OTP 1234 দিন অথবা Pending রাখুন।" else "Enter Sandbox OTP 1234 to verify, or submit as Pending.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = otp,
                        onValueChange = { otp = it },
                        label = { Text("OTP (1234)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    AssistChip(
                        onClick = { otp = "1234" },
                        leadingIcon = { Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(if (isBn) "ডেমো কোড বসান (1234)" else "Fill Demo OTP (1234)") }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amt = amount.toLongOrNull() ?: 1500L
                    if (otp.trim() == "1234") {
                        onRunSandboxPayment(gw, amt, true)
                        selectedGateway = null
                    } else if (otp.isBlank()) {
                        onRunSandboxPayment(gw, amt, false)
                        selectedGateway = null
                    } else {
                        onInvalidOtp()
                    }
                }) {
                    Text(if (isBn) "জমা দিন" else "Submit")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedGateway = null }) {
                    Text(if (isBn) "বাতিল" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun AdminControlTab(
    businesses: List<BusinessListingEntity>,
    ledgerEntries: List<EarningLedgerEntity>,
    tickets: List<SupportTicketEntity>,
    isBn: Boolean,
    onSetBusinessVerified: (String, Boolean) -> Unit,
    onVerifyLedger: (String) -> Unit,
    onRefundLedger: (String) -> Unit
) {
    var showAllAdminLedger by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = RoyalGold.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Column {
                        Text(
                            text = if (isBn) "নিরাপদ অ্যাডমিন নীতি" else "Secure Production Admin Policy",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isBn) {
                                "প্রোডাকশনে Admin Access শুধু নিরাপদ ব্যাকএন্ড রোল দিয়ে নিয়ন্ত্রিত হবে। এটি লোকাল মডারেশন প্রিভিউ।"
                            } else {
                                "Production Admin Access is enforced strictly on a secure backend. Below is a local moderation preview."
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text(if (isBn) "সক্রিয় কমিশন কাঠামো" else "Active Commission Rules", fontWeight = FontWeight.Bold)
                        Text(
                            text = if (isBn) "বুকিং: ৮% • মার্কেটপ্লেস: ৬% • অ্যাফিলিয়েট: ৫%" else "Booking: 8% • Marketplace: 6% • Affiliate: 5%",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = if (isBn) "ব্যবসা ভেরিফিকেশন কিউ (${businesses.size})" else "Business Verification Queue (${businesses.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(businesses, key = { it.id }) { biz ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(biz.businessName, fontWeight = FontWeight.Bold)
                        Text("${biz.itemTitle} • ${biz.country}", style = MaterialTheme.typography.bodySmall)
                    }
                    Button(
                        onClick = { onSetBusinessVerified(biz.id, !biz.isVerified) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (biz.isVerified) AmberWarning else EmeraldSuccess
                        ),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (biz.isVerified) (if (isBn) "স্থগিত" else "Revoke") else (if (isBn) "অ্যাপ্রুভ" else "Approve"))
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isBn) "রিফান্ড ও আয় মডারেশন (${ledgerEntries.size})" else "Ledger & Refund Moderation (${ledgerEntries.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (ledgerEntries.size > 6) {
                    TextButton(onClick = { showAllAdminLedger = !showAllAdminLedger }) {
                        Text(
                            if (showAllAdminLedger) (if (isBn) "কম দেখুন" else "Show Less")
                            else (if (isBn) "সব দেখুন" else "Show All")
                        )
                    }
                }
            }
        }

        val visibleAdminLedger = if (showAllAdminLedger) ledgerEntries else ledgerEntries.take(6)
        items(visibleAdminLedger, key = { "adm_${it.id}" }) { entry ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val friendlyStatus = when (entry.status) {
                            "VERIFIED_SANDBOX" -> if (isBn) "যাচাইকৃত ✓" else "Verified ✓"
                            "REFUNDED" -> if (isBn) "রিফান্ডকৃত" else "Refunded"
                            else -> if (isBn) "যাচাই বাকি" else "Pending"
                        }
                        Text(entry.title, fontWeight = FontWeight.Bold)
                        Text("৳${entry.netCommissionBdt} • $friendlyStatus", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (entry.status == "PENDING_VERIFICATION") {
                            TextButton(onClick = { onVerifyLedger(entry.id) }) {
                                Text(if (isBn) "ভেরিফাই" else "Verify", color = EmeraldSuccess)
                            }
                        }
                        if (entry.status != "REFUNDED") {
                            TextButton(onClick = { onRefundLedger(entry.id) }) {
                                Text(if (isBn) "রিফান্ড" else "Refund", color = CrimsonError)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = if (isBn) "সাপোর্ট ও অভিযোগ (${tickets.size})" else "Support & Dispute Tickets (${tickets.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (tickets.isEmpty()) {
            item {
                Text(
                    text = if (isBn) "কোনো খোলা অভিযোগ বা টিকেট নেই।" else "No open dispute or support tickets.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(tickets, key = { it.id }) { ticket ->
                val ticketStatusText = when (ticket.status) {
                    "OPEN_REVIEW" -> if (isBn) "পর্যালোচনাধীন" else "Open Review"
                    else -> ticket.status
                }
                Card(shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(ticket.subject, fontWeight = FontWeight.Bold)
                        Text(ticket.message, style = MaterialTheme.typography.bodySmall)
                        Text(ticketStatusText, style = MaterialTheme.typography.labelSmall, color = AmberWarning)
                    }
                }
            }
        }
    }
}
