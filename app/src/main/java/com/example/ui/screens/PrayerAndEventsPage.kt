package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AddAlarm
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.core.calendar.BangladeshCity
import com.example.core.calendar.IslamicCalendarEngine
import com.example.core.calendar.PrayerTimes
import com.example.core.i18n.AppLanguage
import com.example.data.local.CalendarEventEntity
import com.example.ui.theme.CoralRose
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.WarmOrange
import java.util.Calendar

private data class WaqtRow(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val nameAr: String,
    val timeMin: Int
)

@Composable
fun PrayerAndEventsPage(
    todayYear: Int,
    todayMonth: Int,
    todayDay: Int,
    hour24: Int,
    minute: Int,
    second: Int,
    hijriOffsetDays: Int,
    use24Hour: Boolean,
    city: BangladeshCity,
    prayerTimes: PrayerTimes,
    events: List<CalendarEventEntity>,
    hasNotificationPermission: Boolean,
    language: AppLanguage,
    onRequestNotificationPermission: () -> Unit,
    onAddEvent: (
        title: String,
        category: String,
        year: Int,
        month: Int,
        day: Int,
        hour24: Int,
        minute: Int,
        notifyEnabled: Boolean,
        isRecurringYearly: Boolean
    ) -> Unit,
    onToggleNotify: (CalendarEventEntity) -> Unit,
    onToggleCompleted: (CalendarEventEntity) -> Unit,
    onDeleteEvent: (String) -> Unit,
    onSendTestNotification: (String, String) -> Unit
) {
    val waqts = listOf(
        WaqtRow("fajr", "ফজর", "Fajr", "الفجر", prayerTimes.fajrMin),
        WaqtRow("sunrise", "সূর্যোদয়", "Sunrise", "الشروق", prayerTimes.sunriseMin),
        WaqtRow("dhuhr", "জোহর", "Dhuhr", "الظهر", prayerTimes.dhuhrMin),
        WaqtRow("asr", "আসর (হানাফি)", "Asr (Hanafi)", "العصر", prayerTimes.asrMin),
        WaqtRow("maghrib", "মাগরিব", "Maghrib", "المغرب", prayerTimes.maghribMin),
        WaqtRow("isha", "এশা", "Isha", "العشاء", prayerTimes.ishaMin)
    )
    val nowSecOfDay = (hour24 * 3600L) + (minute * 60L) + second
    val nextWaqt = waqts.firstOrNull { (it.timeMin * 60L) > nowSecOfDay }

    // Daily Monthly Calendar Grid state
    var calYear by rememberSaveable { mutableIntStateOf(todayYear) }
    var calMonth by rememberSaveable { mutableIntStateOf(todayMonth) }
    var selectedDay by rememberSaveable { mutableIntStateOf(todayDay) }

    val daysInMonth = IslamicCalendarEngine.daysInGregorianMonth(calYear, calMonth)
    val safeSelectedDay = selectedDay.coerceAtMost(daysInMonth)
    val firstDayOfMonthCal = Calendar.getInstance(IslamicCalendarEngine.bangladeshTimeZone).apply {
        set(calYear, calMonth - 1, 1, 12, 0, 0)
    }
    val leadingBlanks = firstDayOfMonthCal.get(Calendar.DAY_OF_WEEK) - 1 // Sunday=0 .. Saturday=6

    val selectedBangla = IslamicCalendarEngine.toBanglaDate(calYear, calMonth, safeSelectedDay)
    val selectedHijri = IslamicCalendarEngine.toHijriDate(calYear, calMonth, safeSelectedDay, hijriOffsetDays)
    val selectedDayPrayers = IslamicCalendarEngine.calculatePrayerTimes(calYear, calMonth, safeSelectedDay, city)

    var eventFilter by rememberSaveable { mutableStateOf("ALL") }
    var showAddEventDialog by rememberSaveable { mutableStateOf(false) }

    val filteredEvents = events.filter { ev ->
        eventFilter == "ALL" || ev.category == eventFilter
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("prayer_events_page"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Bangladesh Prayer Times Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MidnightNavy),
                border = BorderStroke(1.2.dp, ElectricCyan.copy(alpha = 0.45f))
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
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = RoyalGold)
                            Text(
                                text = tri(
                                    language,
                                    bn = "নামাজের সময়সূচি (${city.nameBn})",
                                    ar = "مواقيت الصلاة (${city.nameAr})",
                                    en = "Prayer Times (${city.nameEn})"
                                ),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        LiveNextPrayerPill(
                            waqts = waqts,
                            fajrMin = prayerTimes.fajrMin,
                            language = language
                        )
                    }

                    waqts.chunked(3).forEach { rowWaqts ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowWaqts.forEach { w ->
                                val isNext = nextWaqt?.id == w.id
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isNext) ElectricCyan.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.08f),
                                    border = if (isNext) BorderStroke(1.dp, ElectricCyan) else null
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = tri(language, w.nameBn, w.nameAr, w.nameEn),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isNext) ElectricCyan else Color.White.copy(alpha = 0.8f)
                                        )
                                        Text(
                                            text = IslamicCalendarEngine.formatTime(w.timeMin, use24Hour, language),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Daily Monthly Interactive Calendar
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = tri(language, "দৈনিক ক্যালেন্ডার", "التقويم اليومي", "Daily Calendar"),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        TextButton(onClick = {
                            calYear = todayYear
                            calMonth = todayMonth
                            selectedDay = todayDay
                        }) {
                            Text(tri(language, "আজ", "اليوم", "Today"))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            if (calMonth == 1) { calYear--; calMonth = 12 } else calMonth--
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous month")
                        }
                        Text(
                            text = IslamicCalendarEngine.formatGregorianDate(calYear, calMonth, safeSelectedDay, language),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                        )
                        IconButton(onClick = {
                            if (calMonth == 12) { calYear++; calMonth = 1 } else calMonth++
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next month")
                        }
                    }

                    val shortWeekdays = listOf(
                        tri(language, "রবি", "ح", "Sun"),
                        tri(language, "সোম", "ن", "Mon"),
                        tri(language, "মঙ্গল", "ث", "Tue"),
                        tri(language, "বুধ", "ر", "Wed"),
                        tri(language, "বৃহঃ", "خ", "Thu"),
                        tri(language, "শুক্র", "ج", "Fri"),
                        tri(language, "শনি", "س", "Sat")
                    )
                    Row(modifier = Modifier.fillMaxWidth()) {
                        shortWeekdays.forEachIndexed { idx, label ->
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (idx == 5) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    val cells = List(leadingBlanks) { null } + (1..daysInMonth).toList()
                    val gridRows = cells.chunked(7)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        gridRows.forEach { rowCells ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                rowCells.forEachIndexed { idx, dNum ->
                                    if (dNum == null) {
                                        Spacer(modifier = Modifier.weight(1f).height(38.dp))
                                    } else {
                                        val isToday = calYear == todayYear && calMonth == todayMonth && dNum == todayDay
                                        val isSelected = dNum == safeSelectedDay
                                        val hasEvent = events.any {
                                            (it.month == calMonth && it.day == dNum && (it.isRecurringYearly || it.year == calYear))
                                        }
                                        val isFriday = idx == 5
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(38.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    when {
                                                        isSelected -> MaterialTheme.colorScheme.primary
                                                        isToday -> RoyalGold.copy(alpha = 0.25f)
                                                        isFriday -> EmeraldSuccess.copy(alpha = 0.10f)
                                                        else -> Color.Transparent
                                                    }
                                                )
                                                .clickable { selectedDay = dNum },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = IslamicCalendarEngine.localizedDigits("$dNum", language),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (isSelected || isToday) FontWeight.ExtraBold else FontWeight.Medium,
                                                    color = when {
                                                        isSelected -> MaterialTheme.colorScheme.onPrimary
                                                        isFriday -> EmeraldSuccess
                                                        else -> MaterialTheme.colorScheme.onSurface
                                                    }
                                                )
                                                if (hasEvent) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(5.dp)
                                                            .clip(CircleShape)
                                                            .background(if (isSelected) Color.White else WarmOrange)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                repeat(7 - rowCells.size) {
                                    Spacer(modifier = Modifier.weight(1f).height(38.dp))
                                }
                            }
                        }
                    }

                    // Selected date detail card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = IslamicCalendarEngine.localizedDigits(
                                    tri(
                                        language,
                                        bn = "বাংলা: ${selectedBangla.day} ${selectedBangla.monthNameBn} ${selectedBangla.year} • হিজরি: ${selectedHijri.day} ${selectedHijri.monthNameBn} ${selectedHijri.year}",
                                        ar = "البنغالي: ${selectedBangla.day} ${selectedBangla.monthNameAr} ${selectedBangla.year} • الهجري: ${selectedHijri.day} ${selectedHijri.monthNameAr} ${selectedHijri.year}",
                                        en = "Bangla: ${selectedBangla.day} ${selectedBangla.monthNameEn} ${selectedBangla.year} • Hijri: ${selectedHijri.day} ${selectedHijri.monthNameEn} ${selectedHijri.year}"
                                    ),
                                    language
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = tri(
                                    language,
                                    bn = "ফজর: ${IslamicCalendarEngine.formatTime(selectedDayPrayers.fajrMin, use24Hour, language)} • মাগরিব: ${IslamicCalendarEngine.formatTime(selectedDayPrayers.maghribMin, use24Hour, language)}",
                                    ar = "الفجر: ${IslamicCalendarEngine.formatTime(selectedDayPrayers.fajrMin, use24Hour, language)} • المغرب: ${IslamicCalendarEngine.formatTime(selectedDayPrayers.maghribMin, use24Hour, language)}",
                                    en = "Fajr: ${IslamicCalendarEngine.formatTime(selectedDayPrayers.fajrMin, use24Hour, language)} • Maghrib: ${IslamicCalendarEngine.formatTime(selectedDayPrayers.maghribMin, use24Hour, language)}"
                                ),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        // 3. Alarms, Birthdays & Important Dates Header + Notification Actions
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tri(
                                    language,
                                    bn = "অ্যালার্ম, জন্মদিন ও গুরুত্বপূর্ণ তারিখ (${events.size})",
                                    ar = "المنبهات وأعياد الميلاد والمواعيد (${events.size})",
                                    en = "Alarms, Birthdays & Special Dates (${events.size})"
                                ),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = if (hasNotificationPermission) {
                                    tri(language, "নোটিফিকেশন সক্রিয় ✓", "الإشعارات مفعلة ✓", "Notifications Enabled ✓")
                                } else {
                                    tri(language, "নোটিফিকেশন চালু করতে অনুমতি দিন", "اسمح بالإشعارات لتنبيهات أعياد الميلاد", "Allow notification permission for alerts")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (hasNotificationPermission) EmeraldSuccess else WarmOrange
                            )
                        }
                        if (!hasNotificationPermission) {
                            OutlinedButton(onClick = onRequestNotificationPermission) {
                                Text(tri(language, "অনুমতি দিন", "السماح", "Allow"))
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { showAddEventDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("add_calendar_event_button")
                        ) {
                            Icon(Icons.Rounded.AddAlarm, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tri(language, "নতুন যোগ করুন", "إضافة موعد", "Add Alarm / Date"), fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                if (!hasNotificationPermission) {
                                    onRequestNotificationPermission()
                                }
                                onSendTestNotification(
                                    tri(language, "RAJ ক্যালেন্ডার রিমাইন্ডার", "تذكير تقويم RAJ", "RAJ Calendar Alert"),
                                    tri(
                                        language,
                                        bn = "আজকের সেহরি: ${IslamicCalendarEngine.formatTime(prayerTimes.sehriEndMin, use24Hour, language)} • ইফতার: ${IslamicCalendarEngine.formatTime(prayerTimes.iftarMin, use24Hour, language)}",
                                        ar = "السحور: ${IslamicCalendarEngine.formatTime(prayerTimes.sehriEndMin, use24Hour, language)} • الإفطار: ${IslamicCalendarEngine.formatTime(prayerTimes.iftarMin, use24Hour, language)}",
                                        en = "Today Sehri: ${IslamicCalendarEngine.formatTime(prayerTimes.sehriEndMin, use24Hour, language)} • Iftar: ${IslamicCalendarEngine.formatTime(prayerTimes.iftarMin, use24Hour, language)}"
                                    )
                                )
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("test_calendar_notification_button")
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(tri(language, "টেস্ট অ্যালার্ট", "اختبار", "Test Alert"))
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "ALL" to tri(language, "সব", "الكل", "All"),
                            "ALARM" to tri(language, "অ্যালার্ম", "منبه", "Alarm"),
                            "BIRTHDAY" to tri(language, "জন্মদিন", "عيد ميلاد", "Birthday"),
                            "IMPORTANT" to tri(language, "গুরুত্বপূর্ণ", "مهم", "Important"),
                            "ISLAMIC" to tri(language, "ইসলামিক", "إسلامي", "Islamic")
                        ).forEach { (key, label) ->
                            FilterChip(
                                selected = eventFilter == key,
                                onClick = { eventFilter = key },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        }

        if (filteredEvents.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = tri(
                            language,
                            bn = "এখনো কোনো অ্যালার্ম, জন্মদিন বা তারিখ সংরক্ষণ করা হয়নি। উপরের 'নতুন যোগ করুন' বাটনে চাপ দিন।",
                            ar = "لا توجد مواعيد أو أعياد ميلاد محفوظة بعد.",
                            en = "No alarms, birthdays, or dates saved yet. Tap 'Add Alarm / Date' above."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(filteredEvents, key = { it.id }) { ev ->
                val dateStr = IslamicCalendarEngine.formatGregorianDate(ev.year, ev.month, ev.day, language)
                val timeStr = IslamicCalendarEngine.formatTime((ev.hour24 * 60) + ev.minute, use24Hour, language)
                val daysLeft = if (ev.isRecurringYearly) {
                    IslamicCalendarEngine.daysUntilNextAnnualDate(todayYear, todayMonth, todayDay, ev.month, ev.day)
                } else {
                    val evJdn = IslamicCalendarEngine.gregorianToJdn(ev.year, ev.month, ev.day)
                    val todayJdn = IslamicCalendarEngine.gregorianToJdn(todayYear, todayMonth, todayDay)
                    evJdn - todayJdn
                }
                val countdownBadge = when {
                    daysLeft == 0 -> tri(language, "আজ!", "اليوم!", "Today!")
                    daysLeft > 0 -> IslamicCalendarEngine.localizedDigits(
                        tri(language, "$daysLeft দিন বাকি", "بعد $daysLeft يوم", "In $daysLeft d"),
                        language
                    )
                    else -> tri(language, "অতীত", "سابق", "Past")
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (ev.category == "BIRTHDAY") CoralRose.copy(alpha = 0.45f) else SkyAzure.copy(alpha = 0.4f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = ev.isCompleted,
                            onCheckedChange = { onToggleCompleted(ev) }
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (ev.category == "BIRTHDAY") {
                                    Icon(Icons.Rounded.Cake, contentDescription = null, tint = CoralRose, modifier = Modifier.size(16.dp))
                                }
                                Text(
                                    text = ev.title,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = if (ev.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                )
                            }
                            Text(
                                text = "$dateStr • $timeStr • $countdownBadge",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onToggleNotify(ev) }) {
                            Icon(
                                imageVector = if (ev.notifyEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                                contentDescription = "Toggle alert",
                                tint = if (ev.notifyEnabled) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteEvent(ev.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete event",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddEventDialog) {
        AddCalendarEventDialog(
            defaultYear = calYear,
            defaultMonth = calMonth,
            defaultDay = safeSelectedDay,
            language = language,
            onDismiss = { showAddEventDialog = false },
            onSave = { title, cat, y, m, d, h, min, notify, yearly ->
                onAddEvent(title, cat, y, m, d, h, min, notify, yearly)
                showAddEventDialog = false
            }
        )
    }
}

@Composable
private fun AddCalendarEventDialog(
    defaultYear: Int,
    defaultMonth: Int,
    defaultDay: Int,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (String, String, Int, Int, Int, Int, Int, Boolean, Boolean) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("BIRTHDAY") }
    var yearStr by rememberSaveable { mutableStateOf(defaultYear.toString()) }
    var monthStr by rememberSaveable { mutableStateOf(defaultMonth.toString()) }
    var dayStr by rememberSaveable { mutableStateOf(defaultDay.toString()) }
    var hourStr by rememberSaveable { mutableStateOf("08") }
    var minuteStr by rememberSaveable { mutableStateOf("00") }
    var notifyEnabled by rememberSaveable { mutableStateOf(true) }
    var yearlyRecurring by rememberSaveable { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(tri(language, "নতুন তারিখ, জন্মদিন বা অ্যালার্ম", "إضافة موعد أو منبه", "Add Alarm, Birthday or Date"))
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(tri(language, "শিরোনাম (যেমন: মায়ের জন্মদিন)", "العنوان", "Title (e.g., Birthday / Fajr Alarm)")) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calendar_event_title_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "BIRTHDAY" to tri(language, "জন্মদিন", "عيد ميلاد", "Birthday"),
                        "ALARM" to tri(language, "অ্যালার্ম", "منبه", "Alarm"),
                        "IMPORTANT" to tri(language, "গুরুত্বপূর্ণ দিন", "تاريخ مهم", "Important"),
                        "ISLAMIC" to tri(language, "ইসলামিক আমল", "إسلامي", "Islamic")
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = category == key,
                            onClick = {
                                category = key
                                yearlyRecurring = key == "BIRTHDAY"
                            },
                            label = { Text(label) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = yearStr,
                        onValueChange = { yearStr = it.filter(Char::isDigit).take(4) },
                        label = { Text(tri(language, "বছর", "سنة", "Year")) },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                    OutlinedTextField(
                        value = monthStr,
                        onValueChange = { monthStr = it.filter(Char::isDigit).take(2) },
                        label = { Text(tri(language, "মাস", "شهر", "Mon")) },
                        singleLine = true,
                        modifier = Modifier.weight(0.9f)
                    )
                    OutlinedTextField(
                        value = dayStr,
                        onValueChange = { dayStr = it.filter(Char::isDigit).take(2) },
                        label = { Text(tri(language, "দিন", "يوم", "Day")) },
                        singleLine = true,
                        modifier = Modifier.weight(0.9f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = hourStr,
                        onValueChange = { hourStr = it.filter(Char::isDigit).take(2) },
                        label = { Text(tri(language, "ঘণ্টা (0-23)", "ساعة", "Hour (0-23)")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minuteStr,
                        onValueChange = { minuteStr = it.filter(Char::isDigit).take(2) },
                        label = { Text(tri(language, "মিনিট (0-59)", "دقيقة", "Min (0-59)")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tri(language, "নোটিফিকেশন অ্যালার্ট", "تفعيل الإشعار", "Enable Notification"))
                    Switch(checked = notifyEnabled, onCheckedChange = { notifyEnabled = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tri(language, "প্রতি বছর রিপিট (জন্মদিন)", "تكرار سنوي", "Repeat Yearly"))
                    Switch(checked = yearlyRecurring, onCheckedChange = { yearlyRecurring = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val y = (yearStr.toIntOrNull() ?: defaultYear).coerceIn(1900, 2100)
                    val m = (monthStr.toIntOrNull() ?: defaultMonth).coerceIn(1, 12)
                    val maxD = IslamicCalendarEngine.daysInGregorianMonth(y, m)
                    val d = (dayStr.toIntOrNull() ?: defaultDay).coerceIn(1, maxD)
                    val h = (hourStr.toIntOrNull() ?: 8).coerceIn(0, 23)
                    val min = (minuteStr.toIntOrNull() ?: 0).coerceIn(0, 59)
                    onSave(title, category, y, m, d, h, min, notifyEnabled, yearlyRecurring)
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("save_calendar_event_button")
            ) {
                Text(tri(language, "সংরক্ষণ করুন", "حفظ", "Save"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tri(language, "বাতিল", "إلغاء", "Cancel"))
            }
        }
    )
}

@Composable
private fun LiveNextPrayerPill(
    waqts: List<WaqtRow>,
    fajrMin: Int,
    language: AppLanguage
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000L)
            nowMillis = System.currentTimeMillis()
        }
    }
    val cal = remember(nowMillis) { IslamicCalendarEngine.nowBangladeshCalendar(nowMillis) }
    val nowSecOfDay = (cal.get(Calendar.HOUR_OF_DAY) * 3600L) +
        (cal.get(Calendar.MINUTE) * 60L) +
        cal.get(Calendar.SECOND)
    val nextWaqt = waqts.firstOrNull { (it.timeMin * 60L) > nowSecOfDay }
    val nextCountdownSec = if (nextWaqt != null) {
        (nextWaqt.timeMin * 60L) - nowSecOfDay
    } else {
        (86400L - nowSecOfDay) + (fajrMin * 60L)
    }
    val nextLabel = nextWaqt?.let { tri(language, it.nameBn, it.nameAr, it.nameEn) }
        ?: tri(language, "ফজর (আগামীকাল)", "الفجر (غداً)", "Fajr (Tomorrow)")

    Surface(shape = CircleShape, color = RoyalGold.copy(alpha = 0.18f)) {
        Text(
            text = "$nextLabel • ${IslamicCalendarEngine.formatCountdown(nextCountdownSec, language)}",
            style = MaterialTheme.typography.labelSmall,
            color = RoyalGold,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
