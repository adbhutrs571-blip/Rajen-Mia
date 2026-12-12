package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.calendar.CalendarNotificationHelper
import com.example.core.calendar.IslamicCalendarEngine
import com.example.core.i18n.AppLanguage
import com.example.ui.viewmodel.CalendarViewModel
import kotlinx.coroutines.delay
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarSystemHubScreen(
    viewModel: CalendarViewModel,
    language: AppLanguage,
    initialPage: Int = 0,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs by viewModel.sessionPrefs.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val fastingLogs by viewModel.fastingLogs.collectAsStateWithLifecycle()
    val feedback by viewModel.feedback.collectAsStateWithLifecycle()

    var currentPage by rememberSaveable { mutableIntStateOf(initialPage.coerceIn(0, 3)) }
    var minuteEpoch by remember { mutableLongStateOf(System.currentTimeMillis() / 60_000L) }
    var hasNotifPerm by remember {
        mutableStateOf(CalendarNotificationHelper.hasNotificationPermission(context))
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPerm = granted
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(language) {
        viewModel.syncLanguage(language)
    }

    LaunchedEffect(Unit) {
        while (true) {
            val now = System.currentTimeMillis()
            val nextBucket = (now / 60_000L) + 1L
            val waitMs = ((nextBucket * 60_000L) - now).coerceIn(1_000L, 60_000L)
            delay(waitMs)
            minuteEpoch = System.currentTimeMillis() / 60_000L
        }
    }

    LaunchedEffect(feedback) {
        val msg = feedback
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    BackHandler(onBack = onBack)

    val bdCal = remember(minuteEpoch) { IslamicCalendarEngine.nowBangladeshCalendar(minuteEpoch * 60_000L) }
    val year = bdCal.get(Calendar.YEAR)
    val month = bdCal.get(Calendar.MONTH) + 1
    val day = bdCal.get(Calendar.DAY_OF_MONTH)
    val hour24 = bdCal.get(Calendar.HOUR_OF_DAY)
    val minute = bdCal.get(Calendar.MINUTE)
    val second = bdCal.get(Calendar.SECOND)
    val weekdayIndex = bdCal.get(Calendar.DAY_OF_WEEK)

    val city = IslamicCalendarEngine.cityById(prefs.calendarCityId)
    val banglaDate = remember(year, month, day) { IslamicCalendarEngine.toBanglaDate(year, month, day) }
    val hijriDate = remember(year, month, day, prefs.hijriOffsetDays) {
        IslamicCalendarEngine.toHijriDate(year, month, day, prefs.hijriOffsetDays)
    }
    val prayerTimes = remember(year, month, day, city.id) {
        IslamicCalendarEngine.calculatePrayerTimes(year, month, day, city)
    }

    fun requestNotifPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPerm) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("calendar_hub_screen"),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        tri(
                            language,
                            bn = "তারিখ, সময় ও ইসলামিক ক্যালেন্ডার",
                            ar = "التاريخ والوقت والتقويم الهجري",
                            en = "Date, Time & Islamic Calendar"
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("calendar_hub_back_button")) {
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
            // Bangladesh Division Selector Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IslamicCalendarEngine.bangladeshCities.forEach { bdCity ->
                    FilterChip(
                        selected = city.id == bdCity.id,
                        onClick = { viewModel.selectCity(bdCity.id) },
                        leadingIcon = if (city.id == bdCity.id) {
                            { Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        label = {
                            Text(
                                text = tri(language, bdCity.nameBn, bdCity.nameAr, bdCity.nameEn),
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.testTag("city_chip_${bdCity.id}")
                    )
                }
            }

            PrimaryScrollableTabRow(selectedTabIndex = currentPage, edgePadding = 12.dp) {
                Tab(
                    selected = currentPage == 0,
                    onClick = { currentPage = 0 },
                    text = { Text(tri(language, "লাইভ সময়", "الوقت المباشر", "Live Time")) },
                    modifier = Modifier.testTag("tab_cal_live")
                )
                Tab(
                    selected = currentPage == 1,
                    onClick = { currentPage = 1 },
                    text = { Text(tri(language, "ইসলামিক ক্যালেন্ডার", "التقويم الهجري", "Islamic Calendar")) },
                    modifier = Modifier.testTag("tab_cal_islamic")
                )
                Tab(
                    selected = currentPage == 2,
                    onClick = { currentPage = 2 },
                    text = { Text(tri(language, "রমজান স্পেশাল", "رمضان", "Ramadan Special")) },
                    modifier = Modifier.testTag("tab_cal_ramadan")
                )
                Tab(
                    selected = currentPage == 3,
                    onClick = { currentPage = 3 },
                    text = { Text(tri(language, "নামাজ ও ইভেন্ট", "الصلاة والمواعيد", "Prayers & Events")) },
                    modifier = Modifier.testTag("tab_cal_prayers")
                )
            }

            when (currentPage) {
                0 -> CalendarLiveTimePage(
                    year = year,
                    month = month,
                    day = day,
                    hour24 = hour24,
                    minute = minute,
                    second = second,
                    weekdayIndex = weekdayIndex,
                    use24Hour = prefs.use24HourClock,
                    hijriOffsetDays = prefs.hijriOffsetDays,
                    city = city,
                    banglaDate = banglaDate,
                    hijriDate = hijriDate,
                    prayerTimes = prayerTimes,
                    language = language,
                    onToggleClockFormat = { viewModel.toggleClockFormat(it) },
                    onChangeHijriOffset = { viewModel.setHijriOffset(it) },
                    onOpenIslamicPage = { currentPage = 1 },
                    onOpenRamadanPage = { currentPage = 2 }
                )

                1 -> IslamicCalendarPage(
                    todayYear = year,
                    todayMonth = month,
                    todayDay = day,
                    hijriDate = hijriDate,
                    hijriOffsetDays = prefs.hijriOffsetDays,
                    use24Hour = prefs.use24HourClock,
                    city = city,
                    prayerTimes = prayerTimes,
                    fastingLogs = fastingLogs,
                    language = language,
                    onOpenRamadanSpecial = { currentPage = 2 }
                )

                2 -> RamadanSpecialPage(
                    todayYear = year,
                    todayMonth = month,
                    todayDay = day,
                    hour24 = hour24,
                    minute = minute,
                    second = second,
                    hijriDate = hijriDate,
                    hijriOffsetDays = prefs.hijriOffsetDays,
                    use24Hour = prefs.use24HourClock,
                    city = city,
                    prayerTimes = prayerTimes,
                    fastingLogs = fastingLogs,
                    language = language,
                    onToggleFastingDay = { hy, d, cur -> viewModel.toggleFastingDay(hy, d, cur) },
                    onShowMessage = { msg -> viewModel.triggerInstantNotification("RAJ Ramadan", msg) }
                )

                else -> PrayerAndEventsPage(
                    todayYear = year,
                    todayMonth = month,
                    todayDay = day,
                    hour24 = hour24,
                    minute = minute,
                    second = second,
                    hijriOffsetDays = prefs.hijriOffsetDays,
                    use24Hour = prefs.use24HourClock,
                    city = city,
                    prayerTimes = prayerTimes,
                    events = events,
                    hasNotificationPermission = hasNotifPerm,
                    language = language,
                    onRequestNotificationPermission = { requestNotifPermissionIfNeeded() },
                    onAddEvent = { title, cat, y, m, d, h, min, notify, yearly ->
                        if (notify) requestNotifPermissionIfNeeded()
                        viewModel.addCalendarEvent(title, cat, y, m, d, h, min, notify, yearly)
                    },
                    onToggleNotify = { ev ->
                        if (!ev.notifyEnabled) requestNotifPermissionIfNeeded()
                        viewModel.toggleEventNotify(ev)
                    },
                    onToggleCompleted = { ev -> viewModel.toggleEventCompleted(ev) },
                    onDeleteEvent = { id -> viewModel.deleteEvent(id) },
                    onSendTestNotification = { t, b ->
                        requestNotifPermissionIfNeeded()
                        viewModel.triggerInstantNotification(t, b)
                    }
                )
            }
        }
    }
}
