package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import java.util.Calendar
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.calendar.BanglaDate
import com.example.core.calendar.BangladeshCity
import com.example.core.calendar.HijriDate
import com.example.core.calendar.IslamicCalendarEngine
import com.example.core.calendar.PrayerTimes
import com.example.core.i18n.AppLanguage
import com.example.ui.theme.DeepSapphire
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.WarmOrange

@Composable
fun CalendarLiveTimePage(
    year: Int,
    month: Int,
    day: Int,
    hour24: Int,
    minute: Int,
    second: Int,
    weekdayIndex: Int,
    use24Hour: Boolean,
    hijriOffsetDays: Int,
    city: BangladeshCity,
    banglaDate: BanglaDate,
    hijriDate: HijriDate,
    prayerTimes: PrayerTimes,
    language: AppLanguage,
    onToggleClockFormat: (Boolean) -> Unit,
    onChangeHijriOffset: (Int) -> Unit,
    onOpenIslamicPage: () -> Unit,
    onOpenRamadanPage: () -> Unit
) {
    val weekdayName = IslamicCalendarEngine.formatWeekday(weekdayIndex, language)
    val gregorianStr = IslamicCalendarEngine.formatGregorianDate(year, month, day, language)
    val banglaDayStr = IslamicCalendarEngine.localizedDigits("${banglaDate.day}", language)
    val banglaYearStr = IslamicCalendarEngine.localizedDigits("${banglaDate.year}", language)
    val hijriDayStr = IslamicCalendarEngine.localizedDigits("${hijriDate.day}", language)
    val hijriYearStr = IslamicCalendarEngine.localizedDigits("${hijriDate.year}", language)

    // Date duration calculator state
    var calcStartYear by rememberSaveable { mutableIntStateOf(year) }
    var calcStartMonth by rememberSaveable { mutableIntStateOf(month) }
    var calcStartDay by rememberSaveable { mutableIntStateOf(day) }
    var calcEndYear by rememberSaveable { mutableIntStateOf(year + 1) }
    var calcEndMonth by rememberSaveable { mutableIntStateOf(1) }
    var calcEndDay by rememberSaveable { mutableIntStateOf(1) }

    val duration = IslamicCalendarEngine.calculateDateDuration(
        calcStartYear, calcStartMonth, calcStartDay,
        calcEndYear, calcEndMonth, calcEndDay
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("calendar_live_time_page"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Live GMT+6 Digital Clock Hero
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MidnightNavy),
                border = BorderStroke(1.2.dp, ElectricCyan.copy(alpha = 0.4f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(MidnightNavy, DeepSapphire.copy(alpha = 0.85f))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Public, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                                Text(
                                    text = tri(
                                        language,
                                        bn = "বাংলাদেশ স্ট্যান্ডার্ড সময় (GMT+6) • ${city.nameBn}",
                                        ar = "توقيت بنغلاديش (GMT+6) • ${city.nameAr}",
                                        en = "Bangladesh Time (GMT+6) • ${city.nameEn}"
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ElectricCyan,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = RoyalGold.copy(alpha = 0.20f)
                            ) {
                                Text(
                                    text = weekdayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RoyalGold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            LiveDigitalClockReadout(
                                use24Hour = use24Hour,
                                language = language
                            )
                            FilterChip(
                                selected = use24Hour,
                                onClick = { onToggleClockFormat(!use24Hour) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.AccessTime, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = {
                                    Text(
                                        if (use24Hour) tri(language, "২৪ ঘণ্টা", "٢٤ ساعة", "24H")
                                        else tri(language, "১২ ঘণ্টা", "١٢ ساعة", "12H"),
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                modifier = Modifier.testTag("toggle_clock_format_chip")
                            )
                        }

                        Text(
                            text = gregorianStr,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.90f),
                            fontWeight = FontWeight.SemiBold
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onOpenIslamicPage,
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = MidnightNavy),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text(
                                    tri(language, "ইসলামিক ক্যালেন্ডার", "التقويم الهجري", "Islamic Calendar"),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = onOpenRamadanPage,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text(
                                    tri(language, "রমজান স্পেশাল", "رمضان الخاص", "Ramadan Special"),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Triple Calendar System (Bangla, English, Hijri)
        item {
            Text(
                text = tri(
                    language,
                    bn = "বাংলা, ইংরেজি ও আরবি (হিজরি) ক্যালেন্ডার",
                    ar = "التقويم البنغالي والميلادي والهجري",
                    en = "Bangla, English & Hijri Calendars"
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val useRow = maxWidth >= 600.dp
                val banglaMonth = when (language) {
                    AppLanguage.BENGALI -> banglaDate.monthNameBn
                    AppLanguage.ARABIC -> banglaDate.monthNameAr
                    else -> banglaDate.monthNameEn
                }
                val banglaSeason = when (language) {
                    AppLanguage.BENGALI -> banglaDate.seasonBn
                    AppLanguage.ARABIC -> banglaDate.seasonAr
                    else -> banglaDate.seasonEn
                }
                val hijriMonth = when (language) {
                    AppLanguage.BENGALI -> hijriDate.monthNameBn
                    AppLanguage.ARABIC -> hijriDate.monthNameAr
                    else -> hijriDate.monthNameEn
                }

                if (useRow) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CalendarSummaryCard(
                            badge = tri(language, "ইংরেজি", "ميلادي", "Gregorian"),
                            headline = gregorianStr,
                            subline = weekdayName,
                            accent = SkyAzure,
                            modifier = Modifier.weight(1f)
                        )
                        CalendarSummaryCard(
                            badge = tri(language, "বাংলা সন", "التقويم البنغالي", "Bangla Calendar"),
                            headline = "$banglaDayStr $banglaMonth $banglaYearStr",
                            subline = tri(language, "ঋতু: $banglaSeason", "الفصل: $banglaSeason", "Season: $banglaSeason"),
                            accent = EmeraldSuccess,
                            modifier = Modifier.weight(1f)
                        )
                        CalendarSummaryCard(
                            badge = tri(language, "আরবি / হিজরি", "هجري", "Hijri Calendar"),
                            headline = "$hijriDayStr $hijriMonth $hijriYearStr",
                            subline = tri(language, "চাঁদ দেখা অফসেট: $hijriOffsetDays দিন", "تعديل الهلال: $hijriOffsetDays", "Moon offset: $hijriOffsetDays d"),
                            accent = RoyalGold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        CalendarSummaryCard(
                            badge = tri(language, "ইংরেজি ক্যালেন্ডার", "التقويم الميلادي", "Gregorian Calendar"),
                            headline = gregorianStr,
                            subline = weekdayName,
                            accent = SkyAzure,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CalendarSummaryCard(
                                badge = tri(language, "বাংলা সন", "البنغالي", "Bangla"),
                                headline = "$banglaDayStr $banglaMonth $banglaYearStr",
                                subline = banglaSeason,
                                accent = EmeraldSuccess,
                                modifier = Modifier.weight(1f)
                            )
                            CalendarSummaryCard(
                                badge = tri(language, "হিজরি সন", "الهجري", "Hijri"),
                                headline = "$hijriDayStr $hijriMonth $hijriYearStr",
                                subline = tri(language, "অফসেট: $hijriOffsetDays", "التعديل: $hijriOffsetDays", "Offset: $hijriOffsetDays"),
                                accent = RoyalGold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Moon-sighting offset control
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tri(
                                language,
                                bn = "বাংলাদেশে চাঁদ দেখা অনুযায়ী হিজরি তারিখ সমন্বয়",
                                ar = "تعديل التاريخ الهجري حسب رؤية الهلال",
                                en = "Hijri Moon-Sighting Adjustment"
                            ),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = tri(
                                language,
                                bn = "চাঁদ দেখার ভিত্তিতে ১-২ দিন আগে বা পরে করতে পারেন।",
                                ar = "اضبط يومًا أو يومين حسب رؤية الهلال المحلية.",
                                en = "Adjust -2 to +2 days if local crescent sighting differs."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onChangeHijriOffset(hijriOffsetDays - 1) }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease offset")
                        }
                        Text(
                            text = if (hijriOffsetDays > 0) "+$hijriOffsetDays" else "$hijriOffsetDays",
                            fontWeight = FontWeight.ExtraBold
                        )
                        IconButton(onClick = { onChangeHijriOffset(hijriOffsetDays + 1) }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase offset")
                        }
                    }
                }
            }
        }

        // 3. Today's Sun, Sehri & Iftar Snapshot
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SunSnapshotCard(
                    title = tri(language, "সেহরি শেষ", "نهاية السحور", "Sehri Ends"),
                    time = IslamicCalendarEngine.formatTime(prayerTimes.sehriEndMin, use24Hour, language),
                    icon = Icons.Rounded.WbTwilight,
                    accent = SkyAzure,
                    modifier = Modifier.weight(1f)
                )
                SunSnapshotCard(
                    title = tri(language, "সূর্যোদয়", "الشروق", "Sunrise"),
                    time = IslamicCalendarEngine.formatTime(prayerTimes.sunriseMin, use24Hour, language),
                    icon = Icons.Rounded.WbSunny,
                    accent = RoyalGold,
                    modifier = Modifier.weight(1f)
                )
                SunSnapshotCard(
                    title = tri(language, "ইফতার / মাগরিব", "الإفطار", "Iftar"),
                    time = IslamicCalendarEngine.formatTime(prayerTimes.iftarMin, use24Hour, language),
                    icon = Icons.Rounded.WbTwilight,
                    accent = WarmOrange,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 4. Day, Week, Month & Year Calculator
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = tri(
                                language,
                                bn = "দিন, সপ্তাহ, মাস ও বছর গণনা ক্যালকুলেটর",
                                ar = "حاسبة الأيام والأسابيع والأشهر والسنوات",
                                en = "Day, Week, Month & Year Calculator"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = calcEndYear == year && calcEndMonth == 12 && calcEndDay == 31,
                            onClick = {
                                calcStartYear = year; calcStartMonth = month; calcStartDay = day
                                calcEndYear = year; calcEndMonth = 12; calcEndDay = 31
                            },
                            label = { Text(tri(language, "বছর শেষ পর্যন্ত", "نهاية السنة", "End of Year")) }
                        )
                        FilterChip(
                            selected = false,
                            onClick = {
                                val ramadanYr = IslamicCalendarEngine.getTargetRamadanHijriYear(year, month, day, hijriOffsetDays)
                                val r1 = IslamicCalendarEngine.hijriToGregorian(ramadanYr, 9, 1, hijriOffsetDays)
                                calcStartYear = year; calcStartMonth = month; calcStartDay = day
                                calcEndYear = r1.first; calcEndMonth = r1.second; calcEndDay = r1.third
                            },
                            label = { Text(tri(language, "রমজান পর্যন্ত", "حتى رمضان", "Until Ramadan")) }
                        )
                    }

                    Text(
                        text = tri(language, "শুরুর তারিখ (YYYY-MM-DD)", "تاريخ البداية", "Start Date"),
                        style = MaterialTheme.typography.labelLarge
                    )
                    DateStepperRow(
                        year = calcStartYear,
                        month = calcStartMonth,
                        day = calcStartDay,
                        onUpdate = { y, m, d -> calcStartYear = y; calcStartMonth = m; calcStartDay = d },
                        language = language
                    )

                    Text(
                        text = tri(language, "শেষের তারিখ (YYYY-MM-DD)", "تاريخ النهاية", "End Date"),
                        style = MaterialTheme.typography.labelLarge
                    )
                    DateStepperRow(
                        year = calcEndYear,
                        month = calcEndMonth,
                        day = calcEndDay,
                        onUpdate = { y, m, d -> calcEndYear = y; calcEndMonth = m; calcEndDay = d },
                        language = language
                    )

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
                                        bn = "মোট পার্থক্য: ${duration.years} বছর, ${duration.months} মাস, ${duration.days} দিন",
                                        ar = "الفرق: ${duration.years} سنة، ${duration.months} شهر، ${duration.days} يوم",
                                        en = "Duration: ${duration.years} Years, ${duration.months} Months, ${duration.days} Days"
                                    ),
                                    language
                                ),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = IslamicCalendarEngine.localizedDigits(
                                    tri(
                                        language,
                                        bn = "মোট ${duration.totalDays} দিন • ${duration.totalWeeks} সপ্তাহ ${duration.remainingDaysAfterWeeks} দিন • ${duration.totalHours} ঘণ্টা",
                                        ar = "المجموع: ${duration.totalDays} يوم • ${duration.totalWeeks} أسبوع و ${duration.remainingDaysAfterWeeks} يوم • ${duration.totalHours} ساعة",
                                        en = "Total ${duration.totalDays} days • ${duration.totalWeeks} weeks ${duration.remainingDaysAfterWeeks} days • ${duration.totalHours} hours"
                                    ),
                                    language
                                ),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            val sy = calcStartYear; val sm = calcStartMonth; val sd = calcStartDay
                            calcStartYear = calcEndYear; calcStartMonth = calcEndMonth; calcStartDay = calcEndDay
                            calcEndYear = sy; calcEndMonth = sm; calcEndDay = sd
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(tri(language, "তারিখ অদলবদল", "تبديل", "Swap Dates"))
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarSummaryCard(
    badge: String,
    headline: String,
    subline: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(shape = CircleShape, color = accent.copy(alpha = 0.14f)) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Text(
                text = headline,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subline,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SunSnapshotCard(
    title: String,
    time: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Text(title, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(time, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun DateStepperRow(
    year: Int,
    month: Int,
    day: Int,
    onUpdate: (Int, Int, Int) -> Unit,
    language: AppLanguage
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        OutlinedTextField(
            value = year.toString(),
            onValueChange = { raw ->
                val v = raw.filter(Char::isDigit).toIntOrNull()
                if (v != null && v in 1900..2100) {
                    val maxD = IslamicCalendarEngine.daysInGregorianMonth(v, month)
                    onUpdate(v, month, day.coerceAtMost(maxD))
                }
            },
            label = { Text(tri(language, "বছর", "سنة", "Year")) },
            singleLine = true,
            modifier = Modifier.weight(1.2f)
        )
        OutlinedTextField(
            value = month.toString(),
            onValueChange = { raw ->
                val v = raw.filter(Char::isDigit).toIntOrNull()
                if (v != null && v in 1..12) {
                    val maxD = IslamicCalendarEngine.daysInGregorianMonth(year, v)
                    onUpdate(year, v, day.coerceAtMost(maxD))
                }
            },
            label = { Text(tri(language, "মাস", "شهر", "Mon")) },
            singleLine = true,
            modifier = Modifier.weight(0.9f)
        )
        OutlinedTextField(
            value = day.toString(),
            onValueChange = { raw ->
                val v = raw.filter(Char::isDigit).toIntOrNull()
                val maxD = IslamicCalendarEngine.daysInGregorianMonth(year, month)
                if (v != null && v in 1..maxD) {
                    onUpdate(year, month, v)
                }
            },
            label = { Text(tri(language, "দিন", "يوم", "Day")) },
            singleLine = true,
            modifier = Modifier.weight(0.9f)
        )
    }
}

@Composable
private fun LiveDigitalClockReadout(
    use24Hour: Boolean,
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
    val (clockDigits, periodBadge) = IslamicCalendarEngine.formatDigitalClock(
        hour24 = cal.get(Calendar.HOUR_OF_DAY),
        minute = cal.get(Calendar.MINUTE),
        second = cal.get(Calendar.SECOND),
        use24Hour = use24Hour,
        language = language
    )
    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = clockDigits,
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            modifier = Modifier.testTag("live_digital_clock")
        )
        Text(
            text = periodBadge,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = RoyalGold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
    }
}

internal fun tri(language: AppLanguage, bn: String, ar: String, en: String): String = when (language) {
    AppLanguage.BENGALI -> bn
    AppLanguage.ARABIC -> ar
    else -> en
}
