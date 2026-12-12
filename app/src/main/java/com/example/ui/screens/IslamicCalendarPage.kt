package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.calendar.BangladeshCity
import com.example.core.calendar.HijriDate
import com.example.core.calendar.IslamicCalendarEngine
import com.example.core.calendar.PrayerTimes
import com.example.core.i18n.AppLanguage
import com.example.data.local.FastingLogEntity
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SkyAzure

@Composable
fun IslamicCalendarPage(
    todayYear: Int,
    todayMonth: Int,
    todayDay: Int,
    hijriDate: HijriDate,
    hijriOffsetDays: Int,
    use24Hour: Boolean,
    city: BangladeshCity,
    prayerTimes: PrayerTimes,
    fastingLogs: List<FastingLogEntity>,
    language: AppLanguage,
    onOpenRamadanSpecial: () -> Unit
) {
    val targetRamadanYear = IslamicCalendarEngine.getTargetRamadanHijriYear(
        todayYear, todayMonth, todayDay, hijriOffsetDays
    )
    val ramadanStartG = IslamicCalendarEngine.hijriToGregorian(targetRamadanYear, 9, 1, hijriOffsetDays)
    val ramadanEndG = IslamicCalendarEngine.hijriToGregorian(targetRamadanYear, 9, 30, hijriOffsetDays)
    val ramadanStartJdn = IslamicCalendarEngine.gregorianToJdn(ramadanStartG.first, ramadanStartG.second, ramadanStartG.third)
    val todayJdn = IslamicCalendarEngine.gregorianToJdn(todayYear, todayMonth, todayDay)
    val daysToRamadan = (ramadanStartJdn - todayJdn).coerceAtLeast(0)

    val specialEvents = IslamicCalendarEngine.getSpecialIslamicEvents(
        todayYear, todayMonth, todayDay, hijriOffsetDays
    )
    val eidFitr = specialEvents.firstOrNull { it.id == "eid_ul_fitr" }
    val eidAdha = specialEvents.firstOrNull { it.id == "eid_ul_adha" }

    val hijriMonthName = when (language) {
        AppLanguage.BENGALI -> hijriDate.monthNameBn
        AppLanguage.ARABIC -> hijriDate.monthNameAr
        else -> hijriDate.monthNameEn
    }
    val fastedCount = fastingLogs.count { it.isFasted }
    val calendarRamadanDay = if (hijriDate.month == 9) hijriDate.day else 0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("islamic_calendar_page"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Hijri Date Hero Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MidnightNavy),
                border = BorderStroke(1.2.dp, RoyalGold.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.NightsStay, contentDescription = null, tint = RoyalGold)
                            Text(
                                text = tri(language, "হিজরি / ইসলামিক তারিখ", "التاريخ الهجري", "Hijri / Islamic Date"),
                                color = RoyalGold,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Surface(shape = CircleShape, color = ElectricCyan.copy(alpha = 0.18f)) {
                            Text(
                                text = "${city.nameBn} • ${city.nameEn}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = IslamicCalendarEngine.localizedDigits(
                            "${hijriDate.day} $hijriMonthName ${hijriDate.year}",
                            language
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "${hijriDate.day} ${hijriDate.monthNameAr} ${hijriDate.year} هـ",
                        style = MaterialTheme.typography.titleMedium,
                        color = RoyalGold
                    )
                    Text(
                        text = tri(
                            language,
                            bn = "আজকের সেহরি শেষ: ${IslamicCalendarEngine.formatTime(prayerTimes.sehriEndMin, use24Hour, language)} • ইফতার: ${IslamicCalendarEngine.formatTime(prayerTimes.iftarMin, use24Hour, language)}",
                            ar = "السحور اليوم: ${IslamicCalendarEngine.formatTime(prayerTimes.sehriEndMin, use24Hour, language)} • الإفطار: ${IslamicCalendarEngine.formatTime(prayerTimes.iftarMin, use24Hour, language)}",
                            en = "Today's Sehri Ends: ${IslamicCalendarEngine.formatTime(prayerTimes.sehriEndMin, use24Hour, language)} • Iftar: ${IslamicCalendarEngine.formatTime(prayerTimes.iftarMin, use24Hour, language)}"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = ElectricCyan
                    )
                }
            }
        }

        // 2. Ramadan Dedicated Highlight & Fasting Count Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, EmeraldSuccess.copy(alpha = 0.45f))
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
                            Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = EmeraldSuccess)
                            Text(
                                text = IslamicCalendarEngine.localizedDigits(
                                    tri(
                                        language,
                                        bn = "পবিত্র রমজান মাস ($targetRamadanYear হি.)",
                                        ar = "شهر رمضان المبارك ($targetRamadanYear هـ)",
                                        en = "Ramadan Section ($targetRamadanYear AH)"
                                    ),
                                    language
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = EmeraldSuccess.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = IslamicCalendarEngine.localizedDigits(
                                    if (calendarRamadanDay > 0) {
                                        tri(language, "$calendarRamadanDay তম রোজা", "اليوم $calendarRamadanDay", "Day $calendarRamadanDay")
                                    } else {
                                        tri(language, "$daysToRamadan দিন বাকি", "بعد $daysToRamadan يوم", "In $daysToRamadan d")
                                    },
                                    language
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSuccess,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = tri(
                            language,
                            bn = "সম্ভাব্য শুরু: ${IslamicCalendarEngine.formatGregorianDate(ramadanStartG.first, ramadanStartG.second, ramadanStartG.third, language)}\nসম্ভাব্য শেষ: ${IslamicCalendarEngine.formatGregorianDate(ramadanEndG.first, ramadanEndG.second, ramadanEndG.third, language)}",
                            ar = "البداية المتوقعة: ${IslamicCalendarEngine.formatGregorianDate(ramadanStartG.first, ramadanStartG.second, ramadanStartG.third, language)}\nالنهاية المتوقعة: ${IslamicCalendarEngine.formatGregorianDate(ramadanEndG.first, ramadanEndG.second, ramadanEndG.third, language)}",
                            en = "Est. Start: ${IslamicCalendarEngine.formatGregorianDate(ramadanStartG.first, ramadanStartG.second, ramadanStartG.third, language)}\nEst. End: ${IslamicCalendarEngine.formatGregorianDate(ramadanEndG.first, ramadanEndG.second, ramadanEndG.third, language)}"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = IslamicCalendarEngine.localizedDigits(
                            tri(
                                language,
                                bn = "আপনার রোজার হিসাব: $fastedCount / 30 টি রোজা সম্পন্ন",
                                ar = "حساب صيامك: $fastedCount / 30 يومًا",
                                en = "Your Fasting Count: $fastedCount / 30 fasts completed"
                            ),
                            language
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = EmeraldSuccess
                    )
                    LinearProgressIndicator(
                        progress = { (fastedCount / 30f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape),
                        color = EmeraldSuccess
                    )

                    Button(
                        onClick = onOpenRamadanSpecial,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            tri(
                                language,
                                bn = "রমজানের ৩০ দিনের সময়সূচি ও রোজা ট্র্যাকার খুলুন",
                                ar = "افتح جدول رمضان ٣٠ يومًا ومتتبع الصيام",
                                en = "Open 30-Day Ramadan Timetable & Tracker"
                            ),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 3. Eid-ul-Fitr & Eid-ul-Adha Highlight Row
        if (eidFitr != null && eidAdha != null) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    EidHighlightCard(
                        title = tri(language, "ঈদুল ফিতর", "عيد الفطر", "Eid al-Fitr"),
                        dateText = IslamicCalendarEngine.formatGregorianDate(
                            eidFitr.gregorianYear, eidFitr.gregorianMonth, eidFitr.gregorianDay, language
                        ),
                        daysLeft = eidFitr.daysRemaining,
                        accent = RoyalGold,
                        language = language,
                        modifier = Modifier.weight(1f)
                    )
                    EidHighlightCard(
                        title = tri(language, "ঈদুল আজহা", "عيد الأضحى", "Eid al-Adha"),
                        dateText = IslamicCalendarEngine.formatGregorianDate(
                            eidAdha.gregorianYear, eidAdha.gregorianMonth, eidAdha.gregorianDay, language
                        ),
                        daysLeft = eidAdha.daysRemaining,
                        accent = RoyalViolet,
                        language = language,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. All 12 Islamic Months
        item {
            Text(
                text = tri(
                    language,
                    bn = "১২টি ইসলামিক (হিজরি) মাসের তালিকা",
                    ar = "الأشهر الهجرية الاثنا عشر",
                    en = "All 12 Islamic (Hijri) Months"
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val cols = if (maxWidth >= 600.dp) 3 else 2
                val rows = IslamicCalendarEngine.islamicMonths.chunked(cols)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { rowMonths ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowMonths.forEach { m ->
                                val isCurrent = m.number == hijriDate.month
                                val isRamadan = m.number == 9
                                Card(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                        else MaterialTheme.colorScheme.surface
                                    ),
                                    border = BorderStroke(
                                        width = if (isCurrent) 1.5.dp else 1.dp,
                                        color = when {
                                            isCurrent -> MaterialTheme.colorScheme.primary
                                            isRamadan -> EmeraldSuccess.copy(alpha = 0.6f)
                                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                        }
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = IslamicCalendarEngine.localizedDigits("${m.number}. ", language) +
                                                tri(language, m.nameBn, m.nameAr, m.nameEn),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = m.nameAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RoyalGold
                                        )
                                        Text(
                                            text = if (language == AppLanguage.BENGALI) m.noteBn else m.noteEn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            repeat(cols - rowMonths.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // 5. Special Islamic Days List (Shab-e-Barat, Shab-e-Qadr, Ashura, etc.)
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.EventAvailable, contentDescription = null, tint = SkyAzure)
                Text(
                    text = tri(
                        language,
                        bn = "শবে বরাত, শবে কদর, আশুরা ও বিশেষ ইসলামিক দিন",
                        ar = "الأيام والمناسبات الإسلامية المباركة",
                        en = "Special Islamic Days & Events"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        items(specialEvents, key = { it.id }) { ev ->
            val gDateStr = IslamicCalendarEngine.formatGregorianDate(
                ev.gregorianYear, ev.gregorianMonth, ev.gregorianDay, language
            )
            val hMonthInfo = IslamicCalendarEngine.islamicMonths.getOrElse(ev.hijriMonth - 1) {
                IslamicCalendarEngine.islamicMonths.first()
            }
            val hijriStr = IslamicCalendarEngine.localizedDigits(
                "${ev.hijriDay} ${tri(language, hMonthInfo.nameBn, hMonthInfo.nameAr, hMonthInfo.nameEn)} ${ev.hijriYear}",
                language
            )
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = tri(language, ev.titleBn, ev.titleAr, ev.titleEn),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = tri(language, ev.subtitleBn, ev.subtitleAr, ev.subtitleEn),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$gDateStr • $hijriStr",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = IslamicCalendarEngine.localizedDigits(
                                if (ev.daysRemaining == 0) tri(language, "আজ", "اليوم", "Today")
                                else tri(language, "${ev.daysRemaining} দিন", "${ev.daysRemaining} يوم", "${ev.daysRemaining}d"),
                                language
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EidHighlightCard(
    title: String,
    dateText: String,
    daysLeft: Int,
    accent: Color,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Celebration, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            }
            Text(dateText, style = MaterialTheme.typography.bodySmall)
            Text(
                text = IslamicCalendarEngine.localizedDigits(
                    tri(language, "$daysLeft দিন বাকি", "بعد $daysLeft يوم", "In $daysLeft days"),
                    language
                ),
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
