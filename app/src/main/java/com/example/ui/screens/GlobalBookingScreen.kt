package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.AppStrings
import com.example.core.model.BookingCatalog
import com.example.core.model.BookingGroup
import com.example.core.model.BookingListing
import com.example.core.model.BookingServiceType
import com.example.core.model.BookingStatus
import com.example.data.local.BookingEntity
import com.example.data.local.UserEntity
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralRose
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.TealAccent
import com.example.ui.theme.WarmOrange

private fun groupAccentColor(group: BookingGroup): Color = when (group) {
    BookingGroup.ALL -> SkyAzure
    BookingGroup.STAYS -> SkyAzure
    BookingGroup.TRAVEL -> RoyalViolet
    BookingGroup.HEALTH -> EmeraldSuccess
    BookingGroup.FOOD_LIFESTYLE -> CoralRose
    BookingGroup.EVENTS -> WarmOrange
    BookingGroup.EDUCATION_HOME -> TealAccent
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalBookingScreen(
    user: UserEntity?,
    bookings: List<BookingEntity>,
    bookingFeedback: String?,
    initialServiceId: String?,
    strings: AppStrings,
    language: AppLanguage,
    onClearFeedback: () -> Unit,
    onConsumeInitialService: () -> Unit,
    onSubmitBooking: (
        listing: BookingListing,
        scheduledDate: String,
        scheduledSlot: String,
        quantity: Int,
        customerName: String,
        customerContact: String,
        notes: String,
        paymentMode: String,
        onCreated: () -> Unit
    ) -> Unit,
    onVerifyBooking: (bookingId: String, code: String, onVerified: () -> Unit) -> Unit,
    onCancelBooking: (bookingId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BENGALI
    var activeTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedGroup by rememberSaveable { mutableStateOf(BookingGroup.ALL) }
    var selectedServiceId by rememberSaveable { mutableStateOf<String?>(null) }

    var bookingTargetListing by remember { mutableStateOf<BookingListing?>(null) }
    var verifyTargetBooking by remember { mutableStateOf<BookingEntity?>(null) }
    var slipTargetBooking by remember { mutableStateOf<BookingEntity?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(initialServiceId) {
        if (!initialServiceId.isNullOrBlank()) {
            val matched = BookingCatalog.serviceTypes.firstOrNull { it.id == initialServiceId }
            if (matched != null) {
                selectedGroup = matched.group
                selectedServiceId = matched.id
                activeTabIndex = 0
            }
            onConsumeInitialService()
        }
    }

    LaunchedEffect(bookingFeedback) {
        if (!bookingFeedback.isNullOrBlank()) {
            snackbarHostState.showSnackbar(bookingFeedback)
            onClearFeedback()
        }
    }

    val visibleServices = BookingCatalog.serviceTypes.filter { svc ->
        selectedGroup == BookingGroup.ALL || svc.group == selectedGroup
    }

    val filteredListings = BookingCatalog.listings.filter { item ->
        val matchesGroup = selectedGroup == BookingGroup.ALL || item.group == selectedGroup
        val matchesService = selectedServiceId == null || item.serviceId == selectedServiceId
        val q = searchQuery.trim()
        val matchesQuery = q.isEmpty() ||
            item.titleBn.contains(q, ignoreCase = true) ||
            item.titleEn.contains(q, ignoreCase = true) ||
            item.locationBn.contains(q, ignoreCase = true) ||
            item.locationEn.contains(q, ignoreCase = true) ||
            item.serviceId.contains(q, ignoreCase = true)
        matchesGroup && matchesService && matchesQuery
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("global_booking_screen"),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.bookingTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = if (isBn) "স্যান্ডবক্স • OTP: 1234" else "Sandbox • OTP: 1234",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    PrimaryTabRow(selectedTabIndex = activeTabIndex) {
                        Tab(
                            selected = activeTabIndex == 0,
                            onClick = { activeTabIndex = 0 },
                            text = { Text(strings.bookingTabExplore) },
                            modifier = Modifier.testTag("booking_tab_explore")
                        )
                        Tab(
                            selected = activeTabIndex == 1,
                            onClick = { activeTabIndex = 1 },
                            text = { Text("${strings.bookingTabMyBookings} (${bookings.size})") },
                            modifier = Modifier.testTag("booking_tab_my_bookings")
                        )
                    }
                }
            }

            if (activeTabIndex == 0) {
                ExploreBookingContent(
                    isBn = isBn,
                    strings = strings,
                    searchQuery = searchQuery,
                    onSearchChange = { searchQuery = it },
                    selectedGroup = selectedGroup,
                    onSelectGroup = { grp ->
                        selectedGroup = grp
                        selectedServiceId = null
                    },
                    visibleServices = visibleServices,
                    selectedServiceId = selectedServiceId,
                    onSelectService = { svcId ->
                        selectedServiceId = if (selectedServiceId == svcId) null else svcId
                    },
                    listings = filteredListings,
                    onResetFilters = {
                        searchQuery = ""
                        selectedGroup = BookingGroup.ALL
                        selectedServiceId = null
                    },
                    onBookListing = { bookingTargetListing = it },
                    onBookCustomService = { svc ->
                        bookingTargetListing = BookingListing(
                            id = "custom_${svc.id}",
                            serviceId = svc.id,
                            group = svc.group,
                            titleBn = "${svc.titleBn} (কাস্টম বুকিং)",
                            titleEn = "${svc.titleEn} (Custom Request)",
                            providerName = "RAJ Global Partner Network",
                            locationBn = "আপনার নির্বাচিত এলাকা",
                            locationEn = "Your Selected Area",
                            priceDisplayBn = "৳৫০০ (প্রাথমিক ফি)",
                            priceDisplayEn = "৳500 (Base Estimate)",
                            unitPriceBdt = 500L,
                            rating = 4.8,
                            badgeBn = "কাস্টম সেবা",
                            badgeEn = "Custom Service"
                        )
                    }
                )
            } else {
                MyBookingsContent(
                    isBn = isBn,
                    strings = strings,
                    bookings = bookings,
                    onVerifyClick = { verifyTargetBooking = it },
                    onCancelClick = { onCancelBooking(it.id) },
                    onSlipClick = { slipTargetBooking = it },
                    onExploreClick = { activeTabIndex = 0 }
                )
            }
        }
    }

    bookingTargetListing?.let { target ->
        BookingRequestSheet(
            listing = target,
            user = user,
            isBn = isBn,
            strings = strings,
            onDismiss = { bookingTargetListing = null },
            onSubmit = { date, slot, qty, name, contact, notes, payMode ->
                onSubmitBooking(
                    target,
                    date,
                    slot,
                    qty,
                    name,
                    contact,
                    notes,
                    payMode
                ) {
                    bookingTargetListing = null
                    activeTabIndex = 1
                }
            }
        )
    }

    verifyTargetBooking?.let { booking ->
        VerifyBookingOtpDialog(
            booking = booking,
            isBn = isBn,
            strings = strings,
            onDismiss = { verifyTargetBooking = null },
            onVerify = { code ->
                onVerifyBooking(booking.id, code) {
                    verifyTargetBooking = null
                }
            }
        )
    }

    slipTargetBooking?.let { booking ->
        DigitalBookingSlipDialog(
            booking = booking,
            isBn = isBn,
            strings = strings,
            onDismiss = { slipTargetBooking = null }
        )
    }
}

@Composable
private fun ExploreBookingContent(
    isBn: Boolean,
    strings: AppStrings,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedGroup: BookingGroup,
    onSelectGroup: (BookingGroup) -> Unit,
    visibleServices: List<BookingServiceType>,
    selectedServiceId: String?,
    onSelectService: (String) -> Unit,
    listings: List<BookingListing>,
    onResetFilters: () -> Unit,
    onBookListing: (BookingListing) -> Unit,
    onBookCustomService: (BookingServiceType) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 680.dp) 2 else 1

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = strings.bookingSandboxNoticeTitle,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = strings.bookingSandboxNoticeBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text(strings.bookingSearchHint) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_search_input")
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BookingGroup.entries.forEach { grp ->
                        FilterChip(
                            selected = selectedGroup == grp,
                            onClick = { onSelectGroup(grp) },
                            label = { Text(if (isBn) grp.titleBn else grp.titleEn) },
                            modifier = Modifier.testTag("booking_group_${grp.id}")
                        )
                    }
                }
            }

            item {
                Text(
                    text = "${strings.bookingAllServicesTitle} (${visibleServices.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(visibleServices, key = { it.id }) { svc ->
                        val isSelected = selectedServiceId == svc.id
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectService(svc.id) },
                            leadingIcon = {
                                Icon(
                                    imageVector = svc.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(if (isBn) svc.titleBn else svc.titleEn) },
                            modifier = Modifier.testTag("booking_service_${svc.id}")
                        )
                    }
                }
            }

            if (selectedServiceId != null) {
                val activeSvc = BookingCatalog.serviceTypes.firstOrNull { it.id == selectedServiceId }
                if (activeSvc != null) {
                    item {
                        OutlinedButton(
                            onClick = { onBookCustomService(activeSvc) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("booking_custom_request_button")
                        ) {
                            Icon(activeSvc.icon, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "${if (isBn) activeSvc.titleBn else activeSvc.titleEn} — ${strings.bookingCustomRequestButton}"
                            )
                        }
                    }
                }
            }

            if (listings.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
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
                                imageVector = Icons.Rounded.SearchOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = if (isBn) "এই ফিল্টারে কোনো তালিকা পাওয়া যায়নি" else "No listings match this filter",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isBn) {
                                    "উপরের কাস্টম রিকোয়েস্ট ব্যবহার করুন অথবা সব ক্যাটাগরি দেখতে রিসেট করুন।"
                                } else {
                                    "Use Custom Request above or reset filters to browse all listings."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(onClick = onResetFilters) {
                                Text(if (isBn) "সব সেবা দেখুন" else "Reset Filters")
                            }
                        }
                    }
                }
            } else {
                val rows = listings.chunked(columns)
                items(rows) { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { item ->
                            BookingListingCard(
                                listing = item,
                                isBn = isBn,
                                strings = strings,
                                onBookClick = { onBookListing(item) },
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
}

@Composable
private fun BookingListingCard(
    listing: BookingListing,
    isBn: Boolean,
    strings: AppStrings,
    onBookClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val svcIcon = BookingCatalog.serviceTypes.firstOrNull { it.id == listing.serviceId }?.icon
        ?: Icons.Rounded.CalendarMonth
    val accent = groupAccentColor(listing.group)

    Card(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onBookClick)
            .testTag("booking_card_${listing.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = svcIcon,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = accent.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = if (isBn) listing.badgeBn else listing.badgeEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = RoyalGold.copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = RoyalGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = listing.rating.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text(
                text = if (isBn) listing.titleBn else listing.titleEn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "${if (isBn) listing.locationBn else listing.locationEn} • ${listing.providerName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isBn) listing.priceDisplayBn else listing.priceDisplayEn,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Button(
                    onClick = onBookClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("book_listing_${listing.id}")
                ) {
                    Text(strings.bookingRequestButton)
                }
            }
        }
    }
}

@Composable
private fun MyBookingsContent(
    isBn: Boolean,
    strings: AppStrings,
    bookings: List<BookingEntity>,
    onVerifyClick: (BookingEntity) -> Unit,
    onCancelClick: (BookingEntity) -> Unit,
    onSlipClick: (BookingEntity) -> Unit,
    onExploreClick: () -> Unit
) {
    if (bookings.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(38.dp)
                    )
                }
                Text(
                    text = strings.bookingEmptyTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.bookingEmptyBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(onClick = onExploreClick) {
                    Text(strings.bookingTabExplore)
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(bookings, key = { it.id }) { booking ->
            val status = BookingStatus.fromCode(booking.status)
            val statusLabel = when (status) {
                BookingStatus.PENDING_VERIFICATION -> strings.bookingStatusPending
                BookingStatus.SANDBOX_CONFIRMED -> strings.bookingStatusConfirmed
                BookingStatus.CANCELLED -> strings.bookingStatusCancelled
            }
            val statusColor = when (status) {
                BookingStatus.PENDING_VERIFICATION -> AmberWarning
                BookingStatus.SANDBOX_CONFIRMED -> EmeraldSuccess
                BookingStatus.CANCELLED -> CrimsonError
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("my_booking_card_${booking.referenceCode}"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = booking.referenceCode,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            shape = CircleShape,
                            color = statusColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = statusColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                    .testTag("booking_status_${booking.referenceCode}")
                            )
                        }
                    }

                    Text(
                        text = booking.serviceTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = if (isBn) {
                            "${booking.scheduledDate} • ${booking.scheduledSlot} • সংখ্যা: ${booking.quantity}"
                        } else {
                            "${booking.scheduledDate} • ${booking.scheduledSlot} • Qty: ${booking.quantity}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = if (isBn) {
                            "আনুমানিক মোট: ৳${booking.totalAmountBdt} (${booking.paymentMode})"
                        } else {
                            "Estimated Total: ৳${booking.totalAmountBdt} (${booking.paymentMode})"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onSlipClick(booking) },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("slip_booking_${booking.referenceCode}")
                        ) {
                            Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.bookingSlipButton, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        if (status == BookingStatus.PENDING_VERIFICATION) {
                            Button(
                                onClick = { onVerifyClick(booking) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("verify_booking_${booking.referenceCode}")
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.bookingVerifyNow, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(
                                onClick = { onCancelClick(booking) },
                                modifier = Modifier
                                    .size(46.dp)
                                    .testTag("cancel_booking_${booking.referenceCode}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Cancel,
                                    contentDescription = strings.bookingCancelButton,
                                    tint = CrimsonError
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookingRequestSheet(
    listing: BookingListing,
    user: UserEntity?,
    isBn: Boolean,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSubmit: (
        date: String,
        slot: String,
        quantity: Int,
        name: String,
        contact: String,
        notes: String,
        paymentMode: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val datePresets = remember {
        val formatter = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        val cal = java.util.Calendar.getInstance()
        (0..3).map { offset ->
            val copy = cal.clone() as java.util.Calendar
            copy.add(java.util.Calendar.DAY_OF_YEAR, offset)
            formatter.format(copy.time)
        }
    }
    val flexibleSlotLabel = if (isBn) "সুবিধামতো" else "Flexible"
    val slotPresets = listOf("10:00 AM", "02:00 PM", "06:00 PM", flexibleSlotLabel)

    var selectedDate by rememberSaveable { mutableStateOf(datePresets.first()) }
    var selectedSlot by rememberSaveable { mutableStateOf(slotPresets.first()) }
    var quantity by rememberSaveable { mutableIntStateOf(1) }
    var customerName by rememberSaveable { mutableStateOf(user?.fullName.orEmpty()) }
    var customerContact by rememberSaveable { mutableStateOf(user?.identifier.orEmpty()) }
    var notes by rememberSaveable { mutableStateOf("") }
    var paymentMode by rememberSaveable { mutableStateOf(strings.bookingPaySandbox) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = strings.bookingFormTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isBn) listing.titleBn else listing.titleEn,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )

            Text(strings.bookingDateLabel, style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                datePresets.forEach { d ->
                    FilterChip(
                        selected = selectedDate == d,
                        onClick = { selectedDate = d },
                        label = { Text(d) }
                    )
                }
            }

            Text(strings.bookingTimeSlotLabel, style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                slotPresets.forEach { s ->
                    FilterChip(
                        selected = selectedSlot == s,
                        onClick = { selectedSlot = s },
                        label = { Text(s) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.bookingQuantityLabel, style = MaterialTheme.typography.labelLarge)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = { if (quantity > 1) quantity-- },
                        enabled = quantity > 1
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity")
                    }
                    Text(
                        text = quantity.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { if (quantity < 20) quantity++ }
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase quantity")
                    }
                }
            }

            OutlinedTextField(
                value = customerName,
                onValueChange = { customerName = it },
                label = { Text(strings.fullNameLabel) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("booking_customer_name_input")
            )

            OutlinedTextField(
                value = customerContact,
                onValueChange = { customerContact = it },
                label = { Text(strings.bookingContactLabel) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("booking_customer_contact_input")
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(strings.bookingNotesLabel) },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Text(strings.bookingPaymentModeLabel, style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(strings.bookingPaySandbox, strings.bookingPayAtVenue).forEach { mode ->
                    FilterChip(
                        selected = paymentMode == mode,
                        onClick = { paymentMode = mode },
                        label = { Text(mode) }
                    )
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.bookingTotalEstimated, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "৳${listing.unitPriceBdt * quantity}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Button(
                onClick = {
                    onSubmit(
                        selectedDate,
                        selectedSlot,
                        quantity,
                        customerName,
                        customerContact,
                        notes,
                        paymentMode
                    )
                },
                enabled = customerName.isNotBlank() && customerContact.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_booking_button")
            ) {
                Text(strings.bookingSubmitRequest)
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun VerifyBookingOtpDialog(
    booking: BookingEntity,
    isBn: Boolean,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onVerify: (String) -> Unit
) {
    var code by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.bookingVerifyDialogTitle} (${booking.referenceCode})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.bookingVerifyDialogHint,
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text(strings.bookingVerifyCodeLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("verify_otp_input")
                )
                AssistChip(
                    onClick = { code = "1234" },
                    leadingIcon = { Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = {
                        Text(if (isBn) "ডেমো কোড বসান (1234)" else "Fill Demo Code (1234)")
                    }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onVerify(code) },
                enabled = code.isNotBlank(),
                modifier = Modifier.testTag("verify_otp_submit")
            ) {
                Text(strings.bookingVerifySubmit)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}

@Composable
private fun DigitalBookingSlipDialog(
    booking: BookingEntity,
    isBn: Boolean,
    strings: AppStrings,
    onDismiss: () -> Unit
) {
    val status = BookingStatus.fromCode(booking.status)
    val statusLabel = when (status) {
        BookingStatus.PENDING_VERIFICATION -> strings.bookingStatusPending
        BookingStatus.SANDBOX_CONFIRMED -> strings.bookingStatusConfirmed
        BookingStatus.CANCELLED -> strings.bookingStatusCancelled
    }
    val statusColor = when (status) {
        BookingStatus.PENDING_VERIFICATION -> AmberWarning
        BookingStatus.SANDBOX_CONFIRMED -> EmeraldSuccess
        BookingStatus.CANCELLED -> CrimsonError
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.bookingSlipButton} • ${booking.referenceCode}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MidnightNavy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = booking.serviceTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${booking.scheduledDate} • ${booking.scheduledSlot}",
                            style = MaterialTheme.typography.bodySmall,
                            color = RoyalGold
                        )
                    }
                }
                Text(
                    text = if (isBn) "সেবাদাতা: ${booking.providerName}" else "Provider: ${booking.providerName}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = if (isBn) "অবস্থান: ${booking.location}" else "Location: ${booking.location}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = if (isBn) "গ্রাহক: ${booking.customerName} (${booking.customerContact})" else "Customer: ${booking.customerName} (${booking.customerContact})",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = if (isBn) "মোট: ৳${booking.totalAmountBdt} • ${booking.paymentMode}" else "Total: ৳${booking.totalAmountBdt} • ${booking.paymentMode}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isBn) "স্ট্যাটাস" else "Status",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Surface(
                        shape = CircleShape,
                        color = statusColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text(strings.close)
            }
        }
    )
}
