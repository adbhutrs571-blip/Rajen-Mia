package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.calendar.IslamicCalendarEngine
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.AppStrings
import com.example.core.model.ModuleId
import com.example.core.model.ModuleStatus
import kotlinx.coroutines.delay
import java.util.Calendar
import com.example.core.model.SuperAppCatalog
import com.example.core.model.SuperAppModule
import com.example.data.local.UserEntity
import com.example.ui.components.LanguageQuickToggle
import com.example.ui.components.ModuleStatusBadge
import com.example.ui.components.RajBrandLogo
import com.example.ui.theme.DeepSapphire
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.WarmOrange

@Composable
fun HomeScreen(
    user: UserEntity?,
    strings: AppStrings,
    language: AppLanguage,
    dataSaverEnabled: Boolean,
    verifiedEarningsBdt: Long,
    pendingEarningsBdt: Long,
    bookingsCount: Int = 0,
    pendingBookingsCount: Int = 0,
    calendarCityId: String = "dhaka",
    use24HourClock: Boolean = false,
    hijriOffsetDays: Int = 0,
    onToggleLanguage: () -> Unit,
    onOpenAiChat: () -> Unit,
    onOpenBooking: (String?) -> Unit,
    onOpenModulesHub: () -> Unit,
    onOpenModule: (ModuleId) -> Unit,
    onOpenCalendarPage: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BENGALI
    var showGuideDialog by rememberSaveable { mutableStateOf(false) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = when {
            maxWidth >= 900.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_screen"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Clean Top Header Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        RajBrandLogo(size = 46.dp)
                        Column {
                            Text(
                                text = strings.homeGreetingPrefix,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = user?.fullName ?: strings.appTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { showGuideDialog = true }
                                .testTag("home_guide_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HelpOutline,
                                contentDescription = if (isBn) "ব্যবহার নির্দেশিকা" else "App Guide",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(20.dp)
                            )
                        }
                        LanguageQuickToggle(
                            currentLanguage = language,
                            onToggle = onToggleLanguage
                        )
                    }
                }
            }

            // 2. Atmospheric Hero Card with Dual CTAs & Stats Pills
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = MidnightNavy),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.25f))
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (!dataSaverEnabled) {
                            Image(
                                painter = painterResource(id = R.drawable.img_raj_hero_banner_1797097371986),
                                contentDescription = stringResource(id = R.string.hero_banner_description),
                                modifier = Modifier.matchParentSize(),
                                contentScale = ContentScale.Crop,
                                alpha = 0.50f
                            )
                        }
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            MidnightNavy.copy(alpha = 0.95f),
                                            DeepSapphire.copy(alpha = 0.78f),
                                            MidnightNavy.copy(alpha = 0.62f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = strings.freeTierBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyan,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            Text(
                                text = strings.homeHeroTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = strings.homeHeroSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.88f)
                            )

                            // Quick clarity chips
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                HeroStatChip(if (isBn) "৩২+ বুকিং" else "32+ Booking")
                                HeroStatChip(if (isBn) "১৪টি মডিউল" else "14 Modules")
                                HeroStatChip(if (isBn) "৬টি ভাষা" else "6 Languages")
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onOpenAiChat,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RoyalGold,
                                        contentColor = MidnightNavy
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("home_hero_ai_cta")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = strings.homeHeroCta,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                OutlinedButton(
                                    onClick = { onOpenBooking(null) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("home_hero_booking_cta")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.TravelExplore,
                                        contentDescription = null,
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = strings.navBooking,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. 4-Tile Quick Launch Dock
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickDockTile(
                        title = strings.navBooking,
                        icon = Icons.Rounded.TravelExplore,
                        accent = SkyAzure,
                        badge = if (bookingsCount > 0) "$bookingsCount" else null,
                        onClick = { onOpenBooking(null) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickDockTile(
                        title = if (isBn) "মেসেঞ্জার" else "Chat",
                        icon = Icons.AutoMirrored.Rounded.Chat,
                        accent = ElectricCyan,
                        badge = null,
                        onClick = { onOpenModule(ModuleId.RAJ_MESSENGER) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickDockTile(
                        title = if (isBn) "শপিং" else "Shop",
                        icon = Icons.Rounded.ShoppingBag,
                        accent = WarmOrange,
                        badge = null,
                        onClick = { onOpenModule(ModuleId.MARKETPLACE) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickDockTile(
                        title = if (isBn) "আয় ও চার্ট" else "Earnings",
                        icon = Icons.Rounded.TrendingUp,
                        accent = RoyalGold,
                        badge = null,
                        onClick = { onOpenModule(ModuleId.OWNER_EARNING_CENTER) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 3B. Live Bangladesh Clock, Bangla & Hijri Islamic Calendar Spotlight (isolated recomposition)
            item {
                HomeLiveCalendarSpotlightCard(
                    language = language,
                    calendarCityId = calendarCityId,
                    use24HourClock = use24HourClock,
                    hijriOffsetDays = hijriOffsetDays,
                    onOpenCalendarPage = onOpenCalendarPage
                )
            }

            // 4. Owner Earning Spotlight + Live Booking Counter
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onOpenModule(ModuleId.OWNER_EARNING_CENTER) }
                        .testTag("home_earning_spotlight"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MidnightNavy),
                    border = BorderStroke(1.5.dp, RoyalGold.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.TrendingUp,
                                    contentDescription = null,
                                    tint = RoyalGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isBn) "আয় ও কমিশন ড্যাশবোর্ড" else "OWNER EARNING CENTER",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RoyalGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = if (isBn) {
                                    "যাচাইকৃত: ৳$verifiedEarningsBdt • অপেক্ষমাণ: ৳$pendingEarningsBdt"
                                } else {
                                    "Verified: ৳$verifiedEarningsBdt • Pending: ৳$pendingEarningsBdt"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isBn) {
                                    "মোট বুকিং: $bookingsCount টি ($pendingBookingsCount টি যাচাই বাকি) • চার্ট খুলুন →"
                                } else {
                                    "Bookings: $bookingsCount ($pendingBookingsCount pending) • Open live chart →"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = ElectricCyan
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = RoyalGold.copy(alpha = 0.18f)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = RoyalGold,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            // 5. Easy Guide & Sandbox Clarity Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = EmeraldSuccess.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { showGuideDialog = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = EmeraldSuccess.copy(alpha = 0.18f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = EmeraldSuccess,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(20.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = strings.homeSecurityBannerTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = strings.homeSecurityBannerBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 6. Quick Booking Categories Carousel
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.homeQuickBookingTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { onOpenBooking(null) }) {
                        Text(strings.homeSeeAll)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(SuperAppCatalog.quickBookingCategories, key = { it.id }) { cat ->
                        Card(
                            modifier = Modifier
                                .width(156.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    val mappedService = when (cat.id) {
                                        "ride" -> "taxi"
                                        "food" -> "restaurant"
                                        "repair" -> "home_repair"
                                        else -> cat.id
                                    }
                                    onOpenBooking(mappedService)
                                }
                                .testTag("booking_cat_${cat.id}"),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, cat.accentColor.copy(alpha = 0.35f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(cat.accentColor.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = cat.icon,
                                        contentDescription = null,
                                        tint = cat.accentColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Text(
                                    text = if (isBn) cat.titleBn else cat.titleEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isBn) cat.subtitleBn else cat.subtitleEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 7. Super App Ecosystem Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.homeAllModulesTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(
                        onClick = onOpenModulesHub,
                        modifier = Modifier.testTag("home_see_all_modules")
                    ) {
                        Text(strings.homeSeeAll)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            val rows = SuperAppCatalog.modules.chunked(columns)
            items(rows) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { module ->
                        SuperAppModuleCard(
                            module = module,
                            isBn = isBn,
                            strings = strings,
                            onClick = { onOpenModule(module.id) },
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

    if (showGuideDialog) {
        AlertDialog(
            onDismissRequest = { showGuideDialog = false },
            title = {
                Text(
                    text = if (isBn) "অ্যাপটি সহজে ব্যবহার করার গাইড" else "How to Use RAJ BOOKING ULTRA",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GuideStepRow("১", if (isBn) "গ্লোবাল বুকিং ও শপিং: হোটেল, ফ্লাইট, ডাক্তার বা পণ্য বেছে রিকোয়েস্ট দিন।" else "Booking & Shop: Pick any of 32+ services or marketplace items.")
                    GuideStepRow("২", if (isBn) "OTP 1234 যাচাই: যেকোনো বুকিং, অর্ডার বা পেমেন্ট কনফার্ম করতে ডেমো কোড 1234 ব্যবহার করুন।" else "Verify with 1234: Confirm any booking, order, or payment with demo code 1234.")
                    GuideStepRow("৩", if (isBn) "চ্যাট, শর্টস ও আয়: মেসেঞ্জার, কল, সোশ্যাল ফিড এবং আয় ক্যালকুলেটর সবসময় চালু আছে।" else "Chat, Shorts & Earnings: Explore Messenger, Calls, Social, and Owner Earnings.")
                    GuideStepRow("৪", if (isBn) "ভাষা ও থিম: প্রোফাইল থেকে ৬টি ভাষা ও লাইট/ডার্ক মোড বদলাতে পারবেন।" else "Language & Theme: Switch among 6 languages & Light/Dark mode in Profile.")
                }
            },
            confirmButton = {
                Button(onClick = { showGuideDialog = false }) {
                    Text(if (isBn) "বুঝেছি" else "Got It")
                }
            }
        )
    }
}

@Composable
private fun HeroStatChip(label: String) {
    Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.12f)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun QuickDockTile(
    title: String,
    icon: ImageVector,
    accent: Color,
    badge: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.40f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = if (badge != null) "$title ($badge)" else title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun GuideStepRow(stepNum: String, text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary
        ) {
            Text(
                text = stepNum,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun SuperAppModuleCard(
    module: SuperAppModule,
    isBn: Boolean,
    strings: AppStrings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isActive = module.status == ModuleStatus.ACTIVE
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("module_card_${module.id.name.lowercase()}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.2.dp,
            color = module.accentColor.copy(alpha = if (isActive) 0.42f else 0.25f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isActive) 2.dp else 1.dp)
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
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(module.accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = module.icon,
                        contentDescription = null,
                        tint = module.accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                ModuleStatusBadge(
                    status = module.status,
                    activeLabel = strings.homeStatusActive,
                    comingSoonLabel = strings.homeStatusComingSoon
                )
            }

            Text(
                text = if (isBn) module.titleBn else module.titleEn,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = if (isBn) module.summaryBn else module.summaryEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isBn) module.phaseLabelBn else module.phaseLabelEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = module.accentColor,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = module.accentColor,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun HomeLiveCalendarSpotlightCard(
    language: AppLanguage,
    calendarCityId: String,
    use24HourClock: Boolean,
    hijriOffsetDays: Int,
    onOpenCalendarPage: (Int) -> Unit
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val bdCal = remember(nowMillis) { IslamicCalendarEngine.nowBangladeshCalendar(nowMillis) }
    val bdYear = bdCal.get(Calendar.YEAR)
    val bdMonth = bdCal.get(Calendar.MONTH) + 1
    val bdDay = bdCal.get(Calendar.DAY_OF_MONTH)
    val bdHour = bdCal.get(Calendar.HOUR_OF_DAY)
    val bdMinute = bdCal.get(Calendar.MINUTE)
    val bdSecond = bdCal.get(Calendar.SECOND)
    val bdWeekday = bdCal.get(Calendar.DAY_OF_WEEK)
    val bdCity = remember(calendarCityId) { IslamicCalendarEngine.cityById(calendarCityId) }
    val banglaToday = remember(bdYear, bdMonth, bdDay) {
        IslamicCalendarEngine.toBanglaDate(bdYear, bdMonth, bdDay)
    }
    val hijriToday = remember(bdYear, bdMonth, bdDay, hijriOffsetDays) {
        IslamicCalendarEngine.toHijriDate(bdYear, bdMonth, bdDay, hijriOffsetDays)
    }
    val todayPrayers = remember(bdYear, bdMonth, bdDay, bdCity.id) {
        IslamicCalendarEngine.calculatePrayerTimes(bdYear, bdMonth, bdDay, bdCity)
    }
    val (clockDigits, clockPeriod) = IslamicCalendarEngine.formatDigitalClock(
        bdHour, bdMinute, bdSecond, use24HourClock, language
    )

    val banglaM = when (language) {
        AppLanguage.BENGALI -> banglaToday.monthNameBn
        AppLanguage.ARABIC -> banglaToday.monthNameAr
        else -> banglaToday.monthNameEn
    }
    val hijriM = when (language) {
        AppLanguage.BENGALI -> hijriToday.monthNameBn
        AppLanguage.ARABIC -> hijriToday.monthNameAr
        else -> hijriToday.monthNameEn
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable { onOpenCalendarPage(0) }
            .testTag("home_islamic_calendar_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, EmeraldSuccess.copy(alpha = 0.50f))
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = EmeraldSuccess,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = tri(
                            language,
                            bn = "লাইভ সময় ও ইসলামিক ক্যালেন্ডার",
                            ar = "الوقت والتقويم الهجري",
                            en = "Live Time & Islamic Calendar"
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldSuccess
                    )
                }
                Surface(shape = CircleShape, color = EmeraldSuccess.copy(alpha = 0.14f)) {
                    Text(
                        text = "$clockDigits $clockPeriod",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldSuccess,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = IslamicCalendarEngine.localizedDigits(
                    "${IslamicCalendarEngine.formatWeekday(bdWeekday, language)} • ${IslamicCalendarEngine.formatGregorianDate(bdYear, bdMonth, bdDay, language)}",
                    language
                ),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = IslamicCalendarEngine.localizedDigits(
                    tri(
                        language,
                        bn = "বাংলা: ${banglaToday.day} $banglaM ${banglaToday.year} • হিজরি: ${hijriToday.day} $hijriM ${hijriToday.year}",
                        ar = "البنغالي: ${banglaToday.day} $banglaM ${banglaToday.year} • الهجري: ${hijriToday.day} $hijriM ${hijriToday.year}",
                        en = "Bangla: ${banglaToday.day} $banglaM ${banglaToday.year} • Hijri: ${hijriToday.day} $hijriM ${hijriToday.year}"
                    ),
                    language
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = tri(
                    language,
                    bn = "${bdCity.nameBn}: সেহরি ${IslamicCalendarEngine.formatTime(todayPrayers.sehriEndMin, use24HourClock, language)} • ইফতার ${IslamicCalendarEngine.formatTime(todayPrayers.iftarMin, use24HourClock, language)}",
                    ar = "${bdCity.nameAr}: السحور ${IslamicCalendarEngine.formatTime(todayPrayers.sehriEndMin, use24HourClock, language)} • الإفطار ${IslamicCalendarEngine.formatTime(todayPrayers.iftarMin, use24HourClock, language)}",
                    en = "${bdCity.nameEn}: Sehri ${IslamicCalendarEngine.formatTime(todayPrayers.sehriEndMin, use24HourClock, language)} • Iftar ${IslamicCalendarEngine.formatTime(todayPrayers.iftarMin, use24HourClock, language)}"
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onOpenCalendarPage(0) },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("home_open_calendar_button")
                ) {
                    Text(
                        tri(language, "ঘড়ি ও ক্যালেন্ডার", "التقويم والساعة", "Open Calendar"),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = { onOpenCalendarPage(2) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("home_open_ramadan_button")
                ) {
                    Icon(Icons.Rounded.NightsStay, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        tri(language, "রমজান ও নামাজ", "رمضان والصلاة", "Ramadan & Prayer"),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
