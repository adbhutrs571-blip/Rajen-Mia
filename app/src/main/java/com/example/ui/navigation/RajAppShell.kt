package com.example.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.AppStrings
import com.example.core.model.ModuleId
import com.example.core.model.SuperAppModule
import com.example.ui.components.ModulePreviewSheet
import com.example.ui.components.RajBrandLogo
import com.example.ui.screens.BusinessAndAdminScreen
import com.example.ui.screens.CalendarSystemHubScreen
import com.example.ui.screens.ExtraToolsScreen
import com.example.ui.screens.GlobalBookingScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.MessengerAndCallScreen
import com.example.ui.screens.ModulesHubScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RajAiScreen
import com.example.ui.screens.SocialAndShortsScreen
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.CalendarViewModel
import com.example.ui.viewmodel.EcosystemViewModel

enum class MainTab(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", Icons.Rounded.Home, Icons.Outlined.Home),
    BOOKING("booking", Icons.Rounded.TravelExplore, Icons.Outlined.TravelExplore),
    MODULES("modules", Icons.Rounded.Apps, Icons.Outlined.Apps),
    AI("raj_ai", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    PROFILE("profile", Icons.Rounded.Person, Icons.Outlined.Person)
}

private enum class SubScreen {
    NONE,
    MESSENGER,
    CALLS,
    SOCIAL,
    SHORTS,
    MARKETPLACE,
    EARNING,
    BUSINESS,
    PAYMENT,
    ADMIN,
    EXTRA_TOOLS,
    ISLAMIC_CALENDAR
}

@Composable
fun RajAppShell(
    viewModel: AppViewModel,
    strings: AppStrings,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val sessionPrefs by viewModel.sessionPrefs.collectAsStateWithLifecycle()
    val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
    val isAiGenerating by viewModel.isAiGenerating.collectAsStateWithLifecycle()
    val aiError by viewModel.aiError.collectAsStateWithLifecycle()
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()
    val bookingFeedback by viewModel.bookingFeedback.collectAsStateWithLifecycle()

    val activeUid = currentUser?.id ?: "guest"
    val activeName = currentUser?.fullName ?: "RAJ Member"
    val activeCountry = currentUser?.country ?: "Bangladesh"
    val memberCode = currentUser?.memberCode ?: "RBU-001"
    val ecosystemViewModel: EcosystemViewModel = viewModel(
        key = "eco_$activeUid",
        factory = EcosystemViewModel.factory(context, activeUid, activeName)
    )
    val calendarViewModel: CalendarViewModel = viewModel(
        key = "cal_$activeUid",
        factory = CalendarViewModel.factory(context, activeUid)
    )
    LaunchedEffect(activeName, language) {
        ecosystemViewModel.syncUserContext(activeName, language)
        calendarViewModel.syncLanguage(language)
    }
    val ledgerEntries by ecosystemViewModel.ledgerEntries.collectAsStateWithLifecycle()
    val ecoFeedback by ecosystemViewModel.feedbackMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(ecoFeedback) {
        val msg = ecoFeedback
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            ecosystemViewModel.clearFeedback()
        }
    }

    var currentTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    var subScreen by rememberSaveable { mutableStateOf(SubScreen.NONE) }
    var initialCalendarPage by remember { mutableStateOf(0) }
    var initialBookingServiceId by remember { mutableStateOf<String?>(null) }
    var selectedPreviewModule by remember { mutableStateOf<SuperAppModule?>(null) }

    if (subScreen != SubScreen.NONE) {
        BackHandler {
            subScreen = SubScreen.NONE
        }
    } else if (currentTab != MainTab.HOME) {
        BackHandler {
            currentTab = MainTab.HOME
        }
    }

    fun openBooking(serviceId: String? = null) {
        subScreen = SubScreen.NONE
        initialBookingServiceId = serviceId
        currentTab = MainTab.BOOKING
    }

    fun openModule(moduleId: ModuleId) {
        when (moduleId) {
            ModuleId.GLOBAL_BOOKING -> openBooking(null)
            ModuleId.RAJ_AI_ULTRA -> {
                subScreen = SubScreen.NONE
                currentTab = MainTab.AI
            }
            ModuleId.CUSTOMER_ACCOUNT -> {
                subScreen = SubScreen.NONE
                currentTab = MainTab.PROFILE
            }
            ModuleId.RAJ_MESSENGER -> subScreen = SubScreen.MESSENGER
            ModuleId.AUDIO_VIDEO_CALL -> subScreen = SubScreen.CALLS
            ModuleId.RAJ_SOCIAL -> subScreen = SubScreen.SOCIAL
            ModuleId.RAJ_SHORTS_LIVE -> subScreen = SubScreen.SHORTS
            ModuleId.MARKETPLACE -> subScreen = SubScreen.MARKETPLACE
            ModuleId.OWNER_EARNING_CENTER -> subScreen = SubScreen.EARNING
            ModuleId.BUSINESS_CENTER -> subScreen = SubScreen.BUSINESS
            ModuleId.PAYMENT_SYSTEM -> subScreen = SubScreen.PAYMENT
            ModuleId.ADMIN_CONTROL_CENTER -> subScreen = SubScreen.ADMIN
            ModuleId.EXTRA_FEATURES -> subScreen = SubScreen.EXTRA_TOOLS
            ModuleId.DATE_ISLAMIC_CALENDAR -> {
                initialCalendarPage = 0
                subScreen = SubScreen.ISLAMIC_CALENDAR
            }
        }
    }

    fun tabLabel(tab: MainTab): String = when (tab) {
        MainTab.HOME -> strings.navHome
        MainTab.BOOKING -> strings.navBooking
        MainTab.MODULES -> strings.navModules
        MainTab.AI -> strings.navAi
        MainTab.PROFILE -> strings.navProfile
    }

    val verifiedEarnings = ledgerEntries.filter { it.status == "VERIFIED_SANDBOX" }.sumOf { it.netCommissionBdt }
    val pendingEarnings = ledgerEntries.filter { it.status == "PENDING_VERIFICATION" }.sumOf { it.netCommissionBdt }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail && subScreen == SubScreen.NONE) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tabLabel(tab)
                                    )
                                },
                                label = {
                                    Text(
                                        text = tabLabel(tab),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && subScreen == SubScreen.NONE) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface,
                        header = {
                            Spacer(modifier = Modifier.height(12.dp))
                            RajBrandLogo(size = 42.dp)
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tabLabel(tab)
                                    )
                                },
                                label = { Text(tabLabel(tab)) },
                                modifier = Modifier.testTag("rail_tab_${tab.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 1040.dp)

                    when (subScreen) {
                        SubScreen.MESSENGER -> MessengerAndCallScreen(
                            viewModel = ecosystemViewModel,
                            language = language,
                            initialSubTab = 0,
                            onBack = { subScreen = SubScreen.NONE },
                            modifier = contentModifier
                        )

                        SubScreen.CALLS -> MessengerAndCallScreen(
                            viewModel = ecosystemViewModel,
                            language = language,
                            initialSubTab = 1,
                            onBack = { subScreen = SubScreen.NONE },
                            modifier = contentModifier
                        )

                        SubScreen.SOCIAL -> SocialAndShortsScreen(
                            viewModel = ecosystemViewModel,
                            language = language,
                            initialSubTab = 0,
                            onBack = { subScreen = SubScreen.NONE },
                            modifier = contentModifier
                        )

                        SubScreen.SHORTS -> SocialAndShortsScreen(
                            viewModel = ecosystemViewModel,
                            language = language,
                            initialSubTab = 1,
                            onBack = { subScreen = SubScreen.NONE },
                            modifier = contentModifier
                        )

                        SubScreen.MARKETPLACE -> MarketplaceScreen(
                            viewModel = ecosystemViewModel,
                            userCountry = activeCountry,
                            language = language,
                            onBack = { subScreen = SubScreen.NONE },
                            modifier = contentModifier
                        )

                        SubScreen.EARNING -> BusinessAndAdminScreen(
                            viewModel = ecosystemViewModel,
                            bookings = bookings,
                            memberCode = memberCode,
                            language = language,
                            initialSubTab = 0,
                            onBack = { subScreen = SubScreen.NONE },
                            modifier = contentModifier
                        )

                        SubScreen.BUSINESS -> BusinessAndAdminScreen(
                            viewModel = ecosystemViewModel,
                            bookings = bookings,
                            memberCode = memberCode,
                            language = language,
                            initialSubTab = 1,
                            onBack = { subScreen = SubScreen.NONE },
                            modifier = contentModifier
                        )

                        SubScreen.PAYMENT -> BusinessAndAdminScreen(
                            viewModel = ecosystemViewModel,
                            bookings = bookings,
                            memberCode = memberCode,
                            language = language,
                            initialSubTab = 2,
                            onBack = { subScreen = SubScreen.NONE },
                            modifier = contentModifier
                        )

                        SubScreen.ADMIN -> BusinessAndAdminScreen(
                            viewModel = ecosystemViewModel,
                            bookings = bookings,
                            memberCode = memberCode,
                            language = language,
                            initialSubTab = 3,
                            onBack = { subScreen = SubScreen.NONE },
                            modifier = contentModifier
                        )

                        SubScreen.EXTRA_TOOLS -> ExtraToolsScreen(
                            viewModel = ecosystemViewModel,
                            memberCode = memberCode,
                            language = language,
                            onBack = { subScreen = SubScreen.NONE },
                            modifier = contentModifier
                        )

                        SubScreen.ISLAMIC_CALENDAR -> CalendarSystemHubScreen(
                            viewModel = calendarViewModel,
                            language = language,
                            initialPage = initialCalendarPage,
                            onBack = { subScreen = SubScreen.NONE },
                            modifier = contentModifier
                        )

                        SubScreen.NONE -> when (currentTab) {
                            MainTab.HOME -> HomeScreen(
                                user = currentUser,
                                strings = strings,
                                language = language,
                                dataSaverEnabled = sessionPrefs.dataSaverEnabled,
                                verifiedEarningsBdt = verifiedEarnings,
                                pendingEarningsBdt = pendingEarnings,
                                bookingsCount = bookings.size,
                                pendingBookingsCount = bookings.count { it.status == "PENDING_VERIFICATION" },
                                calendarCityId = sessionPrefs.calendarCityId,
                                use24HourClock = sessionPrefs.use24HourClock,
                                hijriOffsetDays = sessionPrefs.hijriOffsetDays,
                                onToggleLanguage = onToggleLanguage,
                                onOpenAiChat = { currentTab = MainTab.AI },
                                onOpenBooking = { serviceId -> openBooking(serviceId) },
                                onOpenModulesHub = { currentTab = MainTab.MODULES },
                                onOpenModule = { moduleId -> openModule(moduleId) },
                                onOpenCalendarPage = { page ->
                                    initialCalendarPage = page
                                    subScreen = SubScreen.ISLAMIC_CALENDAR
                                },
                                modifier = contentModifier
                            )

                            MainTab.BOOKING -> GlobalBookingScreen(
                                user = currentUser,
                                bookings = bookings,
                                bookingFeedback = bookingFeedback,
                                initialServiceId = initialBookingServiceId,
                                strings = strings,
                                language = language,
                                onClearFeedback = { viewModel.clearBookingFeedback() },
                                onConsumeInitialService = { initialBookingServiceId = null },
                                onSubmitBooking = { listing, date, slot, qty, name, contact, notes, payMode, onCreated ->
                                    viewModel.submitBookingRequest(
                                        listing = listing,
                                        scheduledDate = date,
                                        scheduledSlot = slot,
                                        quantity = qty,
                                        customerName = name,
                                        customerContact = contact,
                                        notes = notes,
                                        paymentMode = payMode,
                                        onCreated = { created ->
                                            ecosystemViewModel.recordPendingBookingCommission(created)
                                            onCreated()
                                        }
                                    )
                                },
                                onVerifyBooking = { bookingId, code, onVerified ->
                                    val target = bookings.firstOrNull { it.id == bookingId }
                                    viewModel.verifySandboxBooking(bookingId, code) {
                                        if (target != null) {
                                            ecosystemViewModel.recordVerifiedBookingCommission(target)
                                        }
                                        onVerified()
                                    }
                                },
                                onCancelBooking = { bookingId ->
                                    viewModel.cancelBooking(bookingId) {
                                        ecosystemViewModel.cancelBookingCommission(bookingId)
                                    }
                                },
                                modifier = contentModifier
                            )

                            MainTab.MODULES -> ModulesHubScreen(
                                strings = strings,
                                language = language,
                                onOpenModule = { moduleId -> openModule(moduleId) },
                                modifier = contentModifier
                            )

                            MainTab.AI -> RajAiScreen(
                                messages = aiMessages,
                                isGenerating = isAiGenerating,
                                aiError = aiError,
                                strings = strings,
                                language = language,
                                onSendPrompt = { viewModel.sendAiPrompt(it) },
                                onClearChat = { viewModel.clearAiChat() },
                                modifier = contentModifier
                            )

                            MainTab.PROFILE -> ProfileScreen(
                                user = currentUser,
                                strings = strings,
                                language = language,
                                themePreference = sessionPrefs.themePreference,
                                dataSaverEnabled = sessionPrefs.dataSaverEnabled,
                                onSelectLanguage = { viewModel.setLanguage(it) },
                                onSelectTheme = { viewModel.setThemePreference(it) },
                                onToggleDataSaver = { viewModel.setDataSaver(it) },
                                onUpdateProfile = { name, country, lang ->
                                    viewModel.updateProfile(name, country, lang)
                                },
                                onUpdateAvatar = { viewModel.updateAvatar(it) },
                                onLogout = { viewModel.logout() },
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }
        }
    }

    selectedPreviewModule?.let { module ->
        ModulePreviewSheet(
            module = module,
            language = language,
            strings = strings,
            onDismiss = { selectedPreviewModule = null }
        )
    }
}
