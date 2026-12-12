package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import java.util.Calendar
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.WarmOrange
import kotlin.math.roundToLong

@Composable
fun RamadanSpecialPage(
    todayYear: Int,
    todayMonth: Int,
    todayDay: Int,
    hour24: Int,
    minute: Int,
    second: Int,
    hijriDate: HijriDate,
    hijriOffsetDays: Int,
    use24Hour: Boolean,
    city: BangladeshCity,
    prayerTimes: PrayerTimes,
    fastingLogs: List<FastingLogEntity>,
    language: AppLanguage,
    onToggleFastingDay: (hijriYear: Int, day: Int, currentlyFasted: Boolean) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val targetRamadanYear = IslamicCalendarEngine.getTargetRamadanHijriYear(
        todayYear, todayMonth, todayDay, hijriOffsetDays
    )
    val schedule = remember(targetRamadanYear, hijriOffsetDays, city.id) {
        IslamicCalendarEngine.generateRamadanSchedule(targetRamadanYear, hijriOffsetDays, city)
    }

    val fastedMap = fastingLogs.associate { it.ramadanDay to it.isFasted }
    val fastedCount = fastedMap.values.count { it }

    // Zakat & Fitrah state
    var cashInput by rememberSaveable { mutableStateOf("150000") }
    var goldSilverInput by rememberSaveable { mutableStateOf("80000") }
    var businessInput by rememberSaveable { mutableStateOf("50000") }
    var debtInput by rememberSaveable { mutableStateOf("20000") }
    var familyMembersInput by rememberSaveable { mutableStateOf("4") }
    var fitrahPerPersonInput by rememberSaveable { mutableStateOf("115") }

    val totalAssets = (cashInput.toLongOrNull() ?: 0L) +
        (goldSilverInput.toLongOrNull() ?: 0L) +
        (businessInput.toLongOrNull() ?: 0L)
    val netZakatWealth = (totalAssets - (debtInput.toLongOrNull() ?: 0L)).coerceAtLeast(0L)
    val nisabThresholdBdt = 95_000L
    val isZakatEligible = netZakatWealth >= nisabThresholdBdt
    val zakatDue = if (isZakatEligible) (netZakatWealth * 0.025).roundToLong() else 0L
    val fitrahMembers = (familyMembersInput.toIntOrNull() ?: 1).coerceAtLeast(1)
    val fitrahRate = (fitrahPerPersonInput.toLongOrNull() ?: 115L).coerceAtLeast(0L)
    val totalFitrah = fitrahMembers * fitrahRate

    var showAllDuas by rememberSaveable { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ramadan_special_page"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Live Sehri & Iftar Countdown (isolated 1s recomposition)
        item {
            LiveRamadanCountdownHero(
                todayYear = todayYear,
                todayMonth = todayMonth,
                todayDay = todayDay,
                use24Hour = use24Hour,
                city = city,
                prayerTimes = prayerTimes,
                language = language
            )
        }

        // 2. Interactive 30-Day Fasting Tracker
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.45f))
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
                        Column {
                            Text(
                                text = tri(
                                    language,
                                    bn = "প্রতিদিনের রোজার হিসাব (১–৩০)",
                                    ar = "متابعة الصيام اليومي (١–٣٠)",
                                    en = "Daily Fasting Tracker (1–30)"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = tri(
                                    language,
                                    bn = "প্রতিদিন রোজা রেখে তারিখে ট্যাপ করুন",
                                    ar = "اضغط على اليوم لتسجيل صيامك",
                                    en = "Tap any day to mark/unmark fast completed"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(shape = CircleShape, color = EmeraldSuccess.copy(alpha = 0.14f)) {
                            Text(
                                text = IslamicCalendarEngine.localizedDigits("$fastedCount/30", language),
                                fontWeight = FontWeight.ExtraBold,
                                color = EmeraldSuccess,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (fastedCount / 30f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = EmeraldSuccess
                    )

                    val dayRows = (1..30).chunked(6)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        dayRows.forEach { rowDays ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowDays.forEach { d ->
                                    val isFasted = fastedMap[d] == true
                                    val isTodayRamadan = hijriDate.month == 9 && hijriDate.day == d
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onToggleFastingDay(targetRamadanYear, d, isFasted) }
                                            .testTag("fast_day_$d"),
                                        shape = RoundedCornerShape(10.dp),
                                        color = when {
                                            isFasted -> EmeraldSuccess
                                            isTodayRamadan -> RoyalGold.copy(alpha = 0.22f)
                                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                        },
                                        border = if (isTodayRamadan) BorderStroke(1.5.dp, RoyalGold) else null
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = IslamicCalendarEngine.localizedDigits("$d", language) +
                                                    if (isFasted) " ✓" else "",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isFasted) Color.White else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Ramadan Duas, Sehri Niyyah, Iftar Dua & Amol
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = tri(
                            language,
                            bn = "রোজার নিয়ত, ইফতারের দোয়া ও আমল",
                            ar = "نية الصيام ودعاء الإفطار والأعمال",
                            en = "Sehri Niyyah, Iftar Dua & Ramadan Deeds"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedButton(onClick = { showAllDuas = !showAllDuas }) {
                    Text(if (showAllDuas) tri(language, "ভাঁজ করুন", "طي", "Collapse") else tri(language, "দেখুন", "عرض", "Expand"))
                }
            }
        }

        if (showAllDuas) {
            items(IslamicCalendarEngine.ramadanDuas, key = { it.id }) { dua ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tri(language, dua.titleBn, dua.titleAr, dua.titleEn),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = {
                                val textToCopy = "${dua.arabicText}\n\n${tri(language, dua.meaningBn, dua.meaningAr, dua.meaningEn)}"
                                clipboard.setText(AnnotatedString(textToCopy))
                                onShowMessage(tri(language, "দোয়া কপি করা হয়েছে!", "تم نسخ الدعاء!", "Dua copied!"))
                            }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy Dua", modifier = Modifier.size(18.dp))
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MidnightNavy.copy(alpha = 0.06f)
                        ) {
                            Text(
                                text = dua.arabicText,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.End,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp)
                            )
                        }
                        if (language != AppLanguage.ARABIC) {
                            Text(
                                text = if (language == AppLanguage.BENGALI) dua.transliterationBn else dua.transliterationEn,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = tri(language, dua.meaningBn, dua.meaningAr, dua.meaningEn),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 4. Zakat & Fitrah Calculator
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, RoyalGold.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Calculate, contentDescription = null, tint = RoyalGold)
                        Text(
                            text = tri(
                                language,
                                bn = "যাকাত ও ফিতরা ক্যালকুলেটর",
                                ar = "حاسبة الزكاة وزكاة الفطر",
                                en = "Zakat & Fitrah Calculator"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = cashInput,
                            onValueChange = { cashInput = it.filter(Char::isDigit) },
                            label = { Text(tri(language, "নগদ ও ব্যাংক (৳)", "النقد", "Cash & Bank (৳)")) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = goldSilverInput,
                            onValueChange = { goldSilverInput = it.filter(Char::isDigit) },
                            label = { Text(tri(language, "স্বর্ণ ও রুপা (৳)", "الذهب والفضة", "Gold & Silver (৳)")) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = businessInput,
                            onValueChange = { businessInput = it.filter(Char::isDigit) },
                            label = { Text(tri(language, "ব্যবসা/বিনিয়োগ (৳)", "التجارة", "Business/Assets")) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = debtInput,
                            onValueChange = { debtInput = it.filter(Char::isDigit) },
                            label = { Text(tri(language, "ঋণ বিয়োগ (৳)", "الديون", "Debts Deduct (৳)")) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = familyMembersInput,
                            onValueChange = { familyMembersInput = it.filter(Char::isDigit) },
                            label = { Text(tri(language, "পরিবারের সদস্য", "أفراد الأسرة", "Family Members")) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = fitrahPerPersonInput,
                            onValueChange = { fitrahPerPersonInput = it.filter(Char::isDigit) },
                            label = { Text(tri(language, "জনপ্রতি ফিতরা (৳)", "الفطرة للفرد", "Fitrah / Person")) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = EmeraldSuccess.copy(alpha = 0.10f)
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
                                        bn = "নিট যাকাতযোগ্য সম্পদ: ৳$netZakatWealth (${if (isZakatEligible) "নিসাব পূর্ণ ✓" else "নিসাবের নিচে (৳৯৫,০০০+)"})",
                                        ar = "صافي المال: ৳$netZakatWealth (${if (isZakatEligible) "بلغ النصاب ✓" else "أقل من النصاب"})",
                                        en = "Net Zakatable Wealth: ৳$netZakatWealth (${if (isZakatEligible) "Above Nisab ✓" else "Below ৳95,000 Nisab"})"
                                    ),
                                    language
                                ),
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = IslamicCalendarEngine.localizedDigits(
                                    tri(
                                        language,
                                        bn = "মোট যাকাত (২.৫%): ৳$zakatDue",
                                        ar = "الزكاة الواجبة (٢.٥٪): ৳$zakatDue",
                                        en = "Total Zakat (2.5%): ৳$zakatDue"
                                    ),
                                    language
                                ),
                                fontWeight = FontWeight.ExtraBold,
                                color = EmeraldSuccess
                            )
                            Text(
                                text = IslamicCalendarEngine.localizedDigits(
                                    tri(
                                        language,
                                        bn = "মোট ফিতরা ($fitrahMembers জন × ৳$fitrahRate): ৳$totalFitrah • সর্বমোট: ৳${zakatDue + totalFitrah}",
                                        ar = "إجمالي زكاة الفطر: ৳$totalFitrah • المجموع الكلي: ৳${zakatDue + totalFitrah}",
                                        en = "Total Fitrah ($fitrahMembers × ৳$fitrahRate): ৳$totalFitrah • Combined: ৳${zakatDue + totalFitrah}"
                                    ),
                                    language
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 5. Full 30-Day Ramadan Sehri & Iftar Timetable
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = SkyAzure)
                Text(
                    text = IslamicCalendarEngine.localizedDigits(
                        tri(
                            language,
                            bn = "৩০ দিনের পূর্ণাঙ্গ রমজান সময়সূচি (${city.nameBn}, $targetRamadanYear হি.)",
                            ar = "جدول رمضان ٣٠ يومًا (${city.nameAr})",
                            en = "30-Day Ramadan Timetable (${city.nameEn}, $targetRamadanYear AH)"
                        ),
                        language
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MidnightNavy
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(tri(language, "রোজা", "اليوم", "Day"), color = RoyalGold, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.7f))
                    Text(tri(language, "তারিখ", "التاريخ", "Date"), color = RoyalGold, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.4f))
                    Text(tri(language, "সেহরি", "السحور", "Sehri"), color = ElectricCyan, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text(tri(language, "ইফতার", "الإفطار", "Iftar"), color = WarmOrange, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                }
            }
        }

        items(schedule, key = { it.ramadanDay }) { row ->
            val isTodayRamadan = hijriDate.month == 9 && hijriDate.day == row.ramadanDay
            val gStr = IslamicCalendarEngine.formatGregorianDate(
                row.gregorianYear, row.gregorianMonth, row.gregorianDay, language
            )
            val wStr = IslamicCalendarEngine.formatWeekday(row.weekdayIndex, language)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isTodayRamadan) EmeraldSuccess.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (isTodayRamadan) 1.5.dp else 0.7.dp,
                    color = if (isTodayRamadan) EmeraldSuccess else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(0.7f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = IslamicCalendarEngine.localizedDigits("${row.ramadanDay}", language),
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isTodayRamadan) EmeraldSuccess else MaterialTheme.colorScheme.onSurface
                        )
                        if (fastedMap[row.ramadanDay] == true) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(14.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1.4f)) {
                        Text(gStr, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text(wStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        text = IslamicCalendarEngine.formatTime(row.sehriEndMin, use24Hour, language),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = IslamicCalendarEngine.formatTime(row.iftarMin, use24Hour, language),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = WarmOrange,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveRamadanCountdownHero(
    todayYear: Int,
    todayMonth: Int,
    todayDay: Int,
    use24Hour: Boolean,
    city: BangladeshCity,
    prayerTimes: PrayerTimes,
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
    val sehriSec = prayerTimes.sehriEndMin * 60L
    val iftarSec = prayerTimes.iftarMin * 60L

    val (countdownTitle, countdownSeconds, activeTargetTime) = when {
        nowSecOfDay < sehriSec -> Triple(
            tri(language, "সেহরি শেষ হতে বাকি", "الوقت المتبقي للسحور", "Time Left Until Sehri Ends"),
            sehriSec - nowSecOfDay,
            IslamicCalendarEngine.formatTime(prayerTimes.sehriEndMin, use24Hour, language)
        )
        nowSecOfDay < iftarSec -> Triple(
            tri(language, "ইফতারের বাকি", "الوقت المتبقي للإفطار", "Countdown to Iftar"),
            iftarSec - nowSecOfDay,
            IslamicCalendarEngine.formatTime(prayerTimes.iftarMin, use24Hour, language)
        )
        else -> {
            val nextJdn = IslamicCalendarEngine.gregorianToJdn(todayYear, todayMonth, todayDay) + 1
            val nextG = IslamicCalendarEngine.jdnToGregorian(nextJdn)
            val nextPrayer = IslamicCalendarEngine.calculatePrayerTimes(nextG.first, nextG.second, nextG.third, city)
            val remainingSec = (86400L - nowSecOfDay) + (nextPrayer.sehriEndMin * 60L)
            Triple(
                tri(language, "আগামীকালের সেহরি বাকি", "الوقت المتبقي لسحور الغد", "Next Sehri Countdown"),
                remainingSec,
                IslamicCalendarEngine.formatTime(nextPrayer.sehriEndMin, use24Hour, language)
            )
        }
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MidnightNavy),
        border = BorderStroke(1.2.dp, RoyalGold.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.NightsStay, contentDescription = null, tint = RoyalGold)
                    Text(
                        text = countdownTitle,
                        color = RoyalGold,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                Text(
                    text = "${city.nameBn} • ${city.nameEn}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan
                )
            }

            Text(
                text = IslamicCalendarEngine.formatCountdown(countdownSeconds, language),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                modifier = Modifier.testTag("sehri_iftar_countdown")
            )

            Text(
                text = tri(
                    language,
                    bn = "লক্ষ্য সময়: $activeTargetTime • আজকের সেহরি: ${IslamicCalendarEngine.formatTime(prayerTimes.sehriEndMin, use24Hour, language)} • ইফতার: ${IslamicCalendarEngine.formatTime(prayerTimes.iftarMin, use24Hour, language)}",
                    ar = "الوقت المستهدف: $activeTargetTime • السحور: ${IslamicCalendarEngine.formatTime(prayerTimes.sehriEndMin, use24Hour, language)} • الإفطار: ${IslamicCalendarEngine.formatTime(prayerTimes.iftarMin, use24Hour, language)}",
                    en = "Target: $activeTargetTime • Today Sehri: ${IslamicCalendarEngine.formatTime(prayerTimes.sehriEndMin, use24Hour, language)} • Iftar: ${IslamicCalendarEngine.formatTime(prayerTimes.iftarMin, use24Hour, language)}"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = ElectricCyan
            )
        }
    }
}
