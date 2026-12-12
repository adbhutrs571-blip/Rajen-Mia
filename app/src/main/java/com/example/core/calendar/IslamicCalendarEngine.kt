package com.example.core.calendar

import com.example.core.i18n.AppLanguage
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

data class BangladeshCity(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val nameAr: String,
    val lat: Double,
    val lon: Double
)

data class BanglaDate(
    val day: Int,
    val monthIndex: Int, // 0..11
    val year: Int,
    val monthNameBn: String,
    val monthNameEn: String,
    val monthNameAr: String,
    val seasonBn: String,
    val seasonEn: String,
    val seasonAr: String
)

data class HijriDate(
    val day: Int,
    val month: Int, // 1..12
    val year: Int,
    val monthNameBn: String,
    val monthNameEn: String,
    val monthNameAr: String
)

data class PrayerTimes(
    val fajrMin: Int,
    val sunriseMin: Int,
    val dhuhrMin: Int,
    val asrMin: Int,
    val maghribMin: Int,
    val ishaMin: Int,
    val sehriEndMin: Int,
    val iftarMin: Int
)

data class RamadanDaySchedule(
    val ramadanDay: Int,
    val gregorianYear: Int,
    val gregorianMonth: Int,
    val gregorianDay: Int,
    val weekdayIndex: Int, // Calendar.SUNDAY..Calendar.SATURDAY (1..7)
    val sehriEndMin: Int,
    val fajrMin: Int,
    val iftarMin: Int
)

data class IslamicSpecialEvent(
    val id: String,
    val hijriMonth: Int,
    val hijriDay: Int,
    val hijriYear: Int,
    val gregorianYear: Int,
    val gregorianMonth: Int,
    val gregorianDay: Int,
    val daysRemaining: Int,
    val titleBn: String,
    val titleEn: String,
    val titleAr: String,
    val subtitleBn: String,
    val subtitleEn: String,
    val subtitleAr: String
)

data class RamadanDuaItem(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val titleAr: String,
    val arabicText: String,
    val transliterationBn: String,
    val transliterationEn: String,
    val meaningBn: String,
    val meaningEn: String,
    val meaningAr: String
)

data class DateDurationResult(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDays: Long,
    val totalWeeks: Long,
    val remainingDaysAfterWeeks: Int,
    val totalHours: Long
)

data class IslamicMonthInfo(
    val number: Int,
    val nameBn: String,
    val nameEn: String,
    val nameAr: String,
    val noteBn: String,
    val noteEn: String
)

object IslamicCalendarEngine {

    val bangladeshTimeZone: TimeZone = TimeZone.getTimeZone("Asia/Dhaka")

    val bangladeshCities: List<BangladeshCity> = listOf(
        BangladeshCity("dhaka", "ঢাকা", "Dhaka", "دكا", 23.8103, 90.4125),
        BangladeshCity("chattogram", "চট্টগ্রাম", "Chattogram", "شيتاغونغ", 22.3569, 91.7832),
        BangladeshCity("sylhet", "সিলেট", "Sylhet", "سيلهيت", 24.8949, 91.8687),
        BangladeshCity("rajshahi", "রাজশাহী", "Rajshahi", "راجشاهي", 24.3745, 88.6042),
        BangladeshCity("khulna", "খুলনা", "Khulna", "خولنا", 22.8456, 89.5403),
        BangladeshCity("barishal", "বরিশাল", "Barishal", "باريشال", 22.7010, 90.3535),
        BangladeshCity("rangpur", "রংপুর", "Rangpur", "رانغبور", 25.7439, 89.2752),
        BangladeshCity("mymensingh", "ময়মনসিংহ", "Mymensingh", "ميمينسينغ", 24.7471, 90.4203)
    )

    fun cityById(id: String?): BangladeshCity =
        bangladeshCities.firstOrNull { it.id == id } ?: bangladeshCities.first()

    val islamicMonths: List<IslamicMonthInfo> = listOf(
        IslamicMonthInfo(1, "মুহাররম", "Muharram", "محرم", "হিজরি নববর্ষ ও আশুরা (১০ই)", "Islamic New Year & Ashura (10th)"),
        IslamicMonthInfo(2, "সফর", "Safar", "صفر", "হিজরি সনের ২য় মাস", "2nd month of the Hijri calendar"),
        IslamicMonthInfo(3, "রবিউল আউয়াল", "Rabi' al-Awwal", "ربيع الأول", "১২ই রবিউল আউয়াল ঈদে মিলাদুন্নবী", "Birth & passing of the Prophet ﷺ (12th)"),
        IslamicMonthInfo(4, "রবিউস সানি", "Rabi' al-Thani", "ربيع الثاني", "হিজরি সনের ৪র্থ মাস", "4th month of the Hijri calendar"),
        IslamicMonthInfo(5, "জমাদিউল আউয়াল", "Jumada al-Awwal", "جمادى الأولى", "হিজরি সনের ৫ম মাস", "5th month of the Hijri calendar"),
        IslamicMonthInfo(6, "জমাদিউস সানি", "Jumada al-Thani", "جمادى الآخرة", "হিজরি সনের ৬ষ্ঠ মাস", "6th month of the Hijri calendar"),
        IslamicMonthInfo(7, "রজব", "Rajab", "رجب", "পবিত্র মাস ও শবে মেরাজ (২৭শে)", "Sacred month & Isra Mi'raj (27th)"),
        IslamicMonthInfo(8, "শাবান", "Sha'ban", "شعبان", "শবে বরাত (১৫ই) ও রমজানের প্রস্তুতি", "Shab-e-Barat (15th) & pre-Ramadan"),
        IslamicMonthInfo(9, "রমজান", "Ramadan", "رمضان", "সিয়াম সাধনা, তারাবিহ ও শবে কদর", "Month of Fasting, Quran & Laylatul Qadr"),
        IslamicMonthInfo(10, "শাওয়াল", "Shawwal", "شوال", "১লা শাওয়াল পবিত্র ঈদুল ফিতর", "Eid al-Fitr (1st) & 6 voluntary fasts"),
        IslamicMonthInfo(11, "জিলকদ", "Dhu al-Qi'dah", "ذو القعدة", "হজের প্রস্তুতি ও সম্মানিত মাস", "Sacred month preceding Hajj"),
        IslamicMonthInfo(12, "জিলহজ", "Dhu al-Hijjah", "ذو الحجة", "হজ, আরাফাত (৯ই) ও ঈদুল আজহা (১০ই)", "Hajj, Day of Arafah (9th) & Eid al-Adha (10th)")
    )

    private val banglaMonthsBn = listOf(
        "বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়", "শ্রাবণ", "ভাদ্র", "আশ্বিন",
        "কার্তিক", "অগ্রহায়ণ", "পৌষ", "মাঘ", "ফাল্গুন", "চৈত্র"
    )
    private val banglaMonthsEn = listOf(
        "Boishakh", "Joishtho", "Asharh", "Srabon", "Bhadro", "Ashwin",
        "Kartik", "Agrahayan", "Poush", "Magh", "Falgun", "Chaitra"
    )
    private val banglaMonthsAr = listOf(
        "بويشاخ", "جويشتو", "آشار", "سرابون", "بهادرو", "آشوين",
        "كارتيك", "أغراهايان", "بوش", "ماغ", "فالغون", "تشويترا"
    )

    private val banglaSeasonsBn = listOf("গ্রীষ্ম", "বর্ষা", "শরৎ", "হেমন্ত", "শীত", "বসন্ত")
    private val banglaSeasonsEn = listOf("Summer", "Monsoon", "Autumn", "Late Autumn", "Winter", "Spring")
    private val banglaSeasonsAr = listOf("الصيف", "الموسم المطير", "الخريف", "أواخر الخريف", "الشتاء", "الربيع")

    private val gregorianMonthsBn = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )
    private val gregorianMonthsEn = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    private val gregorianMonthsAr = listOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    private val weekdaysBn = listOf("রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার")
    private val weekdaysEn = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    private val weekdaysAr = listOf("الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت")

    val ramadanDuas: List<RamadanDuaItem> = listOf(
        RamadanDuaItem(
            id = "sehri_niyyah",
            titleBn = "রোজার নিয়ত (সেহরির দোয়া)",
            titleEn = "Fasting Intention (Sehri Niyyah)",
            titleAr = "نية الصيام",
            arabicText = "نَوَيْتُ أَنْ أَصُومَ غَدًا مِّنْ شَهْرِ رَمَضَانَ الْمُبَارَكِ فَرْضًا لَّكَ يَا اللّٰهُ فَتَقَبَّلْ مِنِّي إِنَّكَ أَنْتَ السَّمِيعُ الْعَلِيمُ",
            transliterationBn = "নাওয়াইতু আন আসুমা গাদাম মিন শাহরি রামাদানাল মুবারাকি ফারদাল্লাকা ইয়া আল্লাহু ফাতাকাব্বাল মিন্নি ইন্নাকা আনতাস সামিউল আলিম।",
            transliterationEn = "Nawaitu an asuma ghadam min shahri Ramadan al-mubaraki fardallaka ya Allahu fataqabbal minni innaka Antas-Sami'ul-'Alim.",
            meaningBn = "হে আল্লাহ! আমি আগামীকাল পবিত্র রমজানের ফরজ রোজা রাখার নিয়ত করলাম, আমার পক্ষ থেকে তা কবুল করুন। নিশ্চয়ই আপনি সর্বশ্রোতা ও সর্বজ্ঞ।",
            meaningEn = "O Allah, I intend to keep the obligatory fast tomorrow in the blessed month of Ramadan for Your sake. Accept it from me; You are the All-Hearing, All-Knowing.",
            meaningAr = "نويت صيام غد من شهر رمضان المبارك فريضة لك يا الله فتقبل مني إنك أنت السميع العليم."
        ),
        RamadanDuaItem(
            id = "iftar_dua",
            titleBn = "ইফতারের দোয়া",
            titleEn = "Dua for Breaking Fast (Iftar)",
            titleAr = "دعاء الإفطار",
            arabicText = "اَللّٰهُمَّ لَكَ صُمْتُ وَعَلٰى رِزْقِكَ أَفْطَرْتُ ۞ ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوقُ وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللّٰهُ",
            transliterationBn = "আল্লাহুম্মা লাকা সুমতু ওয়া আলা রিজকিকা আফতারতু। জাহাবাজ-জামাউ ওয়াবতাল্লাতিল উরুকু ওয়া সাবাতাল আজরু ইনশাআল্লাহ।",
            transliterationEn = "Allahumma laka sumtu wa 'ala rizqika aftartu. Dhahabaz-zama'u wabtallatil-'uruqu wa thabatal-ajru in sha Allah.",
            meaningBn = "হে আল্লাহ! আমি আপনার সন্তুষ্টির জন্য রোজা রেখেছি এবং আপনার দেওয়া রিজিক দিয়ে ইফতার করছি। পিপাসা দূর হয়েছে, শিরা-উপশিরা সিক্ত হয়েছে এবং ইনশাআল্লাহ সওয়াব নির্ধারিত হয়েছে।",
            meaningEn = "O Allah, for You I fasted and with Your provision I break my fast. Thirst is gone, veins are quenched, and the reward is confirmed, if Allah wills.",
            meaningAr = "اللهم لك صمت وعلى رزقك أفطرت، ذهب الظمأ وابتلت العروق وثبت الأجر إن شاء الله."
        ),
        RamadanDuaItem(
            id = "qadr_dua",
            titleBn = "শবে কদরের বিশেষ দোয়া",
            titleEn = "Dua for Laylatul Qadr",
            titleAr = "دعاء ليلة القدر",
            arabicText = "اَللّٰهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي",
            transliterationBn = "আল্লাহুম্মা ইন্নাকা আফুউউন তুহিব্বুল আফওয়া ফাফু আন্নি।",
            transliterationEn = "Allahumma innaka 'Afuwwun tuhibbul-'afwa fa'fu 'anni.",
            meaningBn = "হে আল্লাহ! নিশ্চয়ই আপনি ক্ষমাশীল, ক্ষমা করতে ভালোবাসেন; অতএব আমাকে ক্ষমা করে দিন।",
            meaningEn = "O Allah, You are Most Forgiving and You love to forgive, so forgive me.",
            meaningAr = "اللهم إنك عفو تحب العفو فاعف عني."
        ),
        RamadanDuaItem(
            id = "tarawih_tasbih",
            titleBn = "তারাবিহ ও রমজানের তাসবিহ",
            titleEn = "Tarawih Tasbih & Daily Deeds",
            titleAr = "تسبيح التراويح والأعمال",
            arabicText = "سُبْحَانَ ذِي الْمُلْكِ وَالْمَلَكُوتِ ۞ سُبْحَانَ ذِي الْعِزَّةِ وَالْعَظَمَةِ وَالْهَيْبَةِ وَالْقُدْرَةِ وَالْكِبْرِيَاءِ وَالْجَبَرُوتِ",
            transliterationBn = "সুবহানা জিল মুলকি ওয়াল মালাকুত, সুবহানা জিল ইজ্জাতি ওয়াল আজমাতি ওয়াল হায়বাতি ওয়াল কুদরাতি ওয়াল কিবরিয়ায়ি ওয়াল জাবারুত।",
            transliterationEn = "Subhana dhil-mulki wal-malakut, subhana dhil-'izzati wal-'azamati wal-haybati wal-qudrati wal-kibriya'i wal-jabarut.",
            meaningBn = "পবিত্রতা বর্ণনা করি রাজত্ব ও সার্বভৌমত্বের মালিকের; প্রতিদিন ফরজ সালাত, কুরআন তিলাওয়াত, দান-সদকা ও ইস্তিগফার বৃদ্ধি করুন।",
            meaningEn = "Glory to the Owner of Dominion and Sovereignty. Increase daily Quran recitation, charity, Tahajjud, and Istighfar during Ramadan.",
            meaningAr = "سبحان ذي الملك والملكوت، سبحان ذي العزة والعظمة والهيبة والقدرة والكبرياء والجبروت."
        )
    )

    fun nowBangladeshCalendar(nowMillis: Long = System.currentTimeMillis()): Calendar {
        return Calendar.getInstance(bangladeshTimeZone).apply {
            timeInMillis = nowMillis
        }
    }

    fun isGregorianLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    fun daysInGregorianMonth(year: Int, month1to12: Int): Int = when (month1to12) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isGregorianLeapYear(year)) 29 else 28
        else -> 30
    }

    fun gregorianToJdn(year: Int, month1to12: Int, day: Int): Int {
        val a = (14 - month1to12) / 12
        val y = year + 4800 - a
        val m = month1to12 + 12 * a - 3
        return day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
    }

    fun jdnToGregorian(jdn: Int): Triple<Int, Int, Int> {
        val f = jdn + 1401 + (((4 * jdn + 274277) / 146097) * 3) / 4 - 38
        val e = 4 * f + 3
        val g = (e % 1461) / 4
        val h = 5 * g + 2
        val d = (h % 153) / 5 + 1
        val m = (h / 153 + 2) % 12 + 1
        val y = e / 1461 - 4716 + (12 + 2 - m) / 12
        return Triple(y, m, d)
    }

    fun hijriToJdn(hijriYear: Int, hijriMonth: Int, hijriDay: Int): Int {
        return ((11 * hijriYear + 3) / 30) +
            354 * hijriYear +
            30 * hijriMonth -
            ((hijriMonth - 1) / 2) +
            hijriDay +
            1948440 - 385
    }

    fun jdnToHijriRaw(jdn: Int): Triple<Int, Int, Int> {
        var l = jdn - 1948440 + 10632
        val n = (l - 1) / 10631
        l = l - 10631 * n + 354
        val j = ((10985 - l) / 5316) * ((50 * l) / 17719) + (l / 5670) * ((43 * l) / 15238)
        l = l - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val m = (24 * l) / 709
        val d = l - (709 * m) / 24
        val y = 30 * n + j - 30
        return Triple(y, m, d)
    }

    fun toHijriDate(
        gregorianYear: Int,
        gregorianMonth1to12: Int,
        gregorianDay: Int,
        offsetDays: Int = 0
    ): HijriDate {
        val jdn = gregorianToJdn(gregorianYear, gregorianMonth1to12, gregorianDay) + offsetDays
        val (hy, hm, hd) = jdnToHijriRaw(jdn)
        val info = islamicMonths.getOrElse(hm - 1) { islamicMonths.first() }
        return HijriDate(
            day = hd,
            month = hm,
            year = hy,
            monthNameBn = info.nameBn,
            monthNameEn = info.nameEn,
            monthNameAr = info.nameAr
        )
    }

    fun hijriToGregorian(
        hijriYear: Int,
        hijriMonth: Int,
        hijriDay: Int,
        offsetDays: Int = 0
    ): Triple<Int, Int, Int> {
        val jdn = hijriToJdn(hijriYear, hijriMonth, hijriDay) - offsetDays
        return jdnToGregorian(jdn)
    }

    /**
     * Bangladesh Bangla Academy revised calendar (since 2019):
     * 1 Boishakh = 14 April. First 6 months = 31 days; Kartik-Magh = 30 days;
     * Falgun = 30 days in Gregorian leap year (checking Feb's year) else 29; Chaitra = 30 days.
     */
    fun toBanglaDate(year: Int, month1to12: Int, day: Int): BanglaDate {
        val afterPohelaBoishakh = month1to12 > 4 || (month1to12 == 4 && day >= 14)
        val banglaYear = if (afterPohelaBoishakh) year - 593 else year - 594
        val boishakhGregorianYear = if (afterPohelaBoishakh) year else year - 1
        val falgunGregorianYear = boishakhGregorianYear + 1
        val monthLengths = intArrayOf(
            31, 31, 31, 31, 31, 31,
            30, 30, 30, 30,
            if (isGregorianLeapYear(falgunGregorianYear)) 30 else 29,
            30
        )

        val currentJdn = gregorianToJdn(year, month1to12, day)
        val boishakhStartJdn = gregorianToJdn(boishakhGregorianYear, 4, 14)
        var remaining = (currentJdn - boishakhStartJdn).coerceAtLeast(0)

        var monthIdx = 0
        while (monthIdx < 11 && remaining >= monthLengths[monthIdx]) {
            remaining -= monthLengths[monthIdx]
            monthIdx++
        }
        val banglaDay = remaining + 1
        val seasonIdx = monthIdx / 2
        return BanglaDate(
            day = banglaDay,
            monthIndex = monthIdx,
            year = banglaYear,
            monthNameBn = banglaMonthsBn[monthIdx],
            monthNameEn = banglaMonthsEn[monthIdx],
            monthNameAr = banglaMonthsAr[monthIdx],
            seasonBn = banglaSeasonsBn[seasonIdx],
            seasonEn = banglaSeasonsEn[seasonIdx],
            seasonAr = banglaSeasonsAr[seasonIdx]
        )
    }

    /**
     * Offline Astronomical Prayer, Sehri & Iftar Calculator for Bangladesh (GMT+6, Hanafi / IFB standard).
     */
    fun calculatePrayerTimes(
        year: Int,
        month1to12: Int,
        day: Int,
        city: BangladeshCity
    ): PrayerTimes {
        val jdn = gregorianToJdn(year, month1to12, day).toDouble()
        val d = jdn - 2451545.0 // Days since J2000.0

        val g = degToRad((357.529 + 0.98560028 * d) % 360.0)
        val q = (280.459 + 0.98564736 * d) % 360.0
        val l = degToRad((q + 1.915 * sin(g) + 0.020 * sin(2.0 * g)) % 360.0)
        val e = degToRad(23.439 - 0.00000036 * d)

        val ra = radToDeg(atan2(cos(e) * sin(l), cos(l))) / 15.0
        val eqTimeHours = (q / 15.0) - fixHour(ra)
        val decl = asin(sin(e) * sin(l)) // radians

        val timezoneHours = 6.0 // Bangladesh Standard Time GMT+6
        val solarNoonHours = 12.0 + timezoneHours - (city.lon / 15.0) - eqTimeHours

        val latRad = degToRad(city.lat)

        fun sunAngleTimeOffsetHours(angleDeg: Double): Double {
            val angleRad = degToRad(angleDeg)
            val numerator = sin(angleRad) - sin(latRad) * sin(decl)
            val denominator = cos(latRad) * cos(decl)
            val cosHa = (numerator / denominator).coerceIn(-0.999, 0.999)
            return radToDeg(acos(cosHa)) / 15.0
        }

        fun asrOffsetHours(shadowFactor: Double): Double {
            val angleRad = -atan(1.0 / (shadowFactor + tan(abs(latRad - decl))))
            val numerator = sin(-angleRad) - sin(latRad) * sin(decl)
            val denominator = cos(latRad) * cos(decl)
            val cosHa = (numerator / denominator).coerceIn(-0.999, 0.999)
            return radToDeg(acos(cosHa)) / 15.0
        }

        val fajrHours = solarNoonHours - sunAngleTimeOffsetHours(-18.0)
        val sunriseHours = solarNoonHours - sunAngleTimeOffsetHours(-0.833)
        val dhuhrHours = solarNoonHours + (2.0 / 60.0) // 2 min precaution
        val asrHours = solarNoonHours + asrOffsetHours(2.0) // Hanafi standard in Bangladesh
        val maghribHours = solarNoonHours + sunAngleTimeOffsetHours(-0.833) + (2.0 / 60.0)
        val ishaHours = solarNoonHours + sunAngleTimeOffsetHours(-18.0)

        val fajrMin = hoursToMinutes(fajrHours)
        val sehriEndMin = (fajrMin - 3).coerceAtLeast(0) // 3 min safety margin before Fajr
        val maghribMin = hoursToMinutes(maghribHours)

        return PrayerTimes(
            fajrMin = fajrMin,
            sunriseMin = hoursToMinutes(sunriseHours),
            dhuhrMin = hoursToMinutes(dhuhrHours),
            asrMin = hoursToMinutes(asrHours),
            maghribMin = maghribMin,
            ishaMin = hoursToMinutes(ishaHours),
            sehriEndMin = sehriEndMin,
            iftarMin = maghribMin
        )
    }

    fun generateRamadanSchedule(
        hijriYear: Int,
        offsetDays: Int,
        city: BangladeshCity
    ): List<RamadanDaySchedule> {
        return (1..30).map { rDay ->
            val (gy, gm, gd) = hijriToGregorian(hijriYear, 9, rDay, offsetDays)
            val times = calculatePrayerTimes(gy, gm, gd, city)
            val cal = Calendar.getInstance(bangladeshTimeZone).apply {
                set(gy, gm - 1, gd, 12, 0, 0)
            }
            RamadanDaySchedule(
                ramadanDay = rDay,
                gregorianYear = gy,
                gregorianMonth = gm,
                gregorianDay = gd,
                weekdayIndex = cal.get(Calendar.DAY_OF_WEEK),
                sehriEndMin = times.sehriEndMin,
                fajrMin = times.fajrMin,
                iftarMin = times.iftarMin
            )
        }
    }

    fun getTargetRamadanHijriYear(
        todayYear: Int,
        todayMonth: Int,
        todayDay: Int,
        offsetDays: Int
    ): Int {
        val hijri = toHijriDate(todayYear, todayMonth, todayDay, offsetDays)
        return if (hijri.month > 9) hijri.year + 1 else hijri.year
    }

    fun getSpecialIslamicEvents(
        todayYear: Int,
        todayMonth: Int,
        todayDay: Int,
        offsetDays: Int
    ): List<IslamicSpecialEvent> {
        val todayJdn = gregorianToJdn(todayYear, todayMonth, todayDay)
        val currentHijri = toHijriDate(todayYear, todayMonth, todayDay, offsetDays)

        data class EventTemplate(
            val id: String,
            val hMonth: Int,
            val hDay: Int,
            val titleBn: String,
            val titleEn: String,
            val titleAr: String,
            val subBn: String,
            val subEn: String,
            val subAr: String
        )

        val templates = listOf(
            EventTemplate(
                "ramadan_start", 9, 1,
                "রমজান শুরু (১লা রমজান)", "Start of Ramadan (1st)", "بداية شهر رمضان",
                "পবিত্র সিয়াম সাধনার মাস শুরু", "Beginning of the month of fasting", "بداية شهر الصيام المبارك"
            ),
            EventTemplate(
                "shab_e_qadr", 9, 27,
                "শবে কদর (২৭শে রমজান রাত)", "Laylatul Qadr (27th Night)", "ليلة القدر المباركة",
                "হাজার মাসের চেয়ে উত্তম রাত", "Better than a thousand months", "خير من ألف شهر"
            ),
            EventTemplate(
                "ramadan_end", 9, 30,
                "রমজান শেষ (সম্ভাব্য ৩০শে)", "End of Ramadan (Est. 30th)", "نهاية شهر رمضان",
                "সদকাতুল ফিতর ও ঈদের প্রস্তুতি", "Fitrah charity & Eid preparation", "زكاة الفطر واستعداد العيد"
            ),
            EventTemplate(
                "eid_ul_fitr", 10, 1,
                "পবিত্র ঈদুল ফিতর (১লা শাওয়াল)", "Eid al-Fitr (1st Shawwal)", "عيد الفطر المبارك",
                "রোজা শেষে মুসলিম উম্মাহর আনন্দ উৎসব", "Festival of breaking the fast", "فرحة الصائمين في أول شوال"
            ),
            EventTemplate(
                "arafah", 12, 9,
                "আরাফাতের দিন (৯ই জিলহজ)", "Day of Arafah (9th Dhu al-Hijjah)", "يوم عرفة",
                "হজের প্রধান রুকন ও নফল রোজার দিন", "Pillar of Hajj & blessed fasting day", "الركن الأعظم للحج وصيامه مكفر للذنوب"
            ),
            EventTemplate(
                "eid_ul_adha", 12, 10,
                "পবিত্র ঈদুল আজহা (১০ই জিলহজ)", "Eid al-Adha (10th Dhu al-Hijjah)", "عيد الأضحى المبارك",
                "কোরবানি ও ত্যাগের মহিমাময় ঈদ", "Festival of sacrifice & devotion", "عيد الأضحى المبارك وأيام النحر"
            ),
            EventTemplate(
                "hijri_new_year", 1, 1,
                "হিজরি নববর্ষ (১লা মুহাররম)", "Islamic New Year (1st Muharram)", "رأس السنة الهجرية",
                "নতুন হিজরি বছরের সূচনা", "First day of the new Hijri year", "أول يوم من السنة الهجرية الجديدة"
            ),
            EventTemplate(
                "ashura", 1, 10,
                "পবিত্র আশুরা (১০ই মুহাররম)", "Day of Ashura (10th Muharram)", "يوم عاشوراء",
                "তাৎপর্যপূর্ণ নফল রোজা ও আমলের দিন", "Recommended fasting & remembrance day", "يوم صيام مستحب وذكرى عظيمة"
            ),
            EventTemplate(
                "miladunnabi", 3, 12,
                "ঈদে মিলাদুন্নবী ﷺ (১২ই রবিউল আউয়াল)", "Eid-e-Miladunnabi ﷺ (12th Rabi' I)", "ذكرى المولد النبوي الشريف",
                "নবী করিম ﷺ-এর সিরাত আলোচনার দিন", "Reflecting on the life of the Prophet ﷺ", "تأمل في سيرة النبي الكريم ﷺ"
            ),
            EventTemplate(
                "shab_e_meraj", 7, 27,
                "শবে মেরাজ (২৭শে রজব)", "Shab-e-Meraj (27th Rajab)", "ليلة الإسراء والمعراج",
                "ইসরা ও মেরাজ স্মরণ ও ইবাদতের রাত", "Night Journey & Ascension remembrance", "ذكرى الإسراء والمعراج"
            ),
            EventTemplate(
                "shab_e_barat", 8, 15,
                "শবে বরাত (১৫ই শাবান)", "Shab-e-Barat (15th Sha'ban)", "ليلة النصف من شعبان",
                "মাগফিরাত ও দোয়ার বিশেষ রজনী", "Night of forgiveness and supplication", "ليلة المغفرة والدعاء"
            )
        )

        return templates.map { tpl ->
            var targetHy = currentHijri.year
            var targetG = hijriToGregorian(targetHy, tpl.hMonth, tpl.hDay, offsetDays)
            var targetJdn = gregorianToJdn(targetG.first, targetG.second, targetG.third)
            if (targetJdn < todayJdn) {
                targetHy += 1
                targetG = hijriToGregorian(targetHy, tpl.hMonth, tpl.hDay, offsetDays)
                targetJdn = gregorianToJdn(targetG.first, targetG.second, targetG.third)
            }
            IslamicSpecialEvent(
                id = tpl.id,
                hijriMonth = tpl.hMonth,
                hijriDay = tpl.hDay,
                hijriYear = targetHy,
                gregorianYear = targetG.first,
                gregorianMonth = targetG.second,
                gregorianDay = targetG.third,
                daysRemaining = (targetJdn - todayJdn).coerceAtLeast(0),
                titleBn = tpl.titleBn,
                titleEn = tpl.titleEn,
                titleAr = tpl.titleAr,
                subtitleBn = tpl.subBn,
                subtitleEn = tpl.subEn,
                subtitleAr = tpl.subAr
            )
        }.sortedBy { it.daysRemaining }
    }

    fun calculateDateDuration(
        startYear: Int,
        startMonth1to12: Int,
        startDay: Int,
        endYear: Int,
        endMonth1to12: Int,
        endDay: Int
    ): DateDurationResult {
        val jdn1 = gregorianToJdn(startYear, startMonth1to12, startDay)
        val jdn2 = gregorianToJdn(endYear, endMonth1to12, endDay)
        val totalDays = abs(jdn2 - jdn1).toLong()

        val (startTriple, endTriple) = if (jdn1 <= jdn2) {
            Triple(startYear, startMonth1to12, startDay) to Triple(endYear, endMonth1to12, endDay)
        } else {
            Triple(endYear, endMonth1to12, endDay) to Triple(startYear, startMonth1to12, startDay)
        }
        val (sY, sM, sD) = startTriple
        val (eY, eM, eD) = endTriple

        var years = eY - sY
        var months = eM - sM
        var days = eD - sD

        if (days < 0) {
            months -= 1
            val prevMonth = if (eM == 1) 12 else eM - 1
            val prevMonthYear = if (eM == 1) eY - 1 else eY
            days += daysInGregorianMonth(prevMonthYear, prevMonth)
        }
        if (months < 0) {
            years -= 1
            months += 12
        }

        return DateDurationResult(
            years = years.coerceAtLeast(0),
            months = months.coerceAtLeast(0),
            days = days.coerceAtLeast(0),
            totalDays = totalDays,
            totalWeeks = totalDays / 7L,
            remainingDaysAfterWeeks = (totalDays % 7L).toInt(),
            totalHours = totalDays * 24L
        )
    }

    fun daysUntilNextAnnualDate(
        fromYear: Int,
        fromMonth1to12: Int,
        fromDay: Int,
        targetMonth1to12: Int,
        targetDay: Int
    ): Int {
        val fromJdn = gregorianToJdn(fromYear, fromMonth1to12, fromDay)
        var nextYear = fromYear
        val safeDayThisYear = targetDay.coerceAtMost(daysInGregorianMonth(nextYear, targetMonth1to12))
        var targetJdn = gregorianToJdn(nextYear, targetMonth1to12, safeDayThisYear)
        if (targetJdn < fromJdn) {
            nextYear += 1
            val safeDayNextYear = targetDay.coerceAtMost(daysInGregorianMonth(nextYear, targetMonth1to12))
            targetJdn = gregorianToJdn(nextYear, targetMonth1to12, safeDayNextYear)
        }
        return (targetJdn - fromJdn).coerceAtLeast(0)
    }

    fun formatGregorianDate(
        year: Int,
        month1to12: Int,
        day: Int,
        language: AppLanguage
    ): String {
        val mName = when (language) {
            AppLanguage.BENGALI -> gregorianMonthsBn.getOrElse(month1to12 - 1) { "" }
            AppLanguage.ARABIC -> gregorianMonthsAr.getOrElse(month1to12 - 1) { "" }
            else -> gregorianMonthsEn.getOrElse(month1to12 - 1) { "" }
        }
        val raw = "$day $mName $year"
        return localizedDigits(raw, language)
    }

    fun formatWeekday(calendarDayOfWeek: Int, language: AppLanguage): String {
        val idx = (calendarDayOfWeek - 1).coerceIn(0, 6)
        return when (language) {
            AppLanguage.BENGALI -> weekdaysBn[idx]
            AppLanguage.ARABIC -> weekdaysAr[idx]
            else -> weekdaysEn[idx]
        }
    }

    fun formatTime(
        minutesFromMidnight: Int,
        use24Hour: Boolean,
        language: AppLanguage
    ): String {
        val wrapped = ((minutesFromMidnight % 1440) + 1440) % 1440
        val hour24 = wrapped / 60
        val minute = wrapped % 60
        val raw = if (use24Hour) {
            "%02d:%02d".format(hour24, minute)
        } else {
            val h12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            val period = when (language) {
                AppLanguage.BENGALI -> if (hour24 < 12) "AM" else "PM"
                AppLanguage.ARABIC -> if (hour24 < 12) "ص" else "م"
                else -> if (hour24 < 12) "AM" else "PM"
            }
            "%02d:%02d %s".format(h12, minute, period)
        }
        return localizedDigits(raw, language)
    }

    fun formatDigitalClock(
        hour24: Int,
        minute: Int,
        second: Int,
        use24Hour: Boolean,
        language: AppLanguage
    ): Pair<String, String> {
        val period = when {
            use24Hour -> "24H"
            language == AppLanguage.ARABIC -> if (hour24 < 12) "ص" else "م"
            else -> if (hour24 < 12) "AM" else "PM"
        }
        val displayHour = if (use24Hour) hour24 else when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val timeRaw = "%02d:%02d:%02d".format(displayHour, minute, second)
        return localizedDigits(timeRaw, language) to period
    }

    fun formatCountdown(totalSeconds: Long, language: AppLanguage): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val h = safe / 3600L
        val m = (safe % 3600L) / 60L
        val s = safe % 60L
        return localizedDigits("%02d:%02d:%02d".format(h, m, s), language)
    }

    fun localizedDigits(text: String, language: AppLanguage): String {
        return when (language) {
            AppLanguage.BENGALI -> text.map { ch ->
                if (ch in '0'..'9') ('০' + (ch - '0')) else ch
            }.joinToString("")
            AppLanguage.ARABIC -> text.map { ch ->
                if (ch in '0'..'9') ('٠' + (ch - '0')) else ch
            }.joinToString("")
            else -> text
        }
    }

    private fun degToRad(deg: Double): Double = deg * PI / 180.0
    private fun radToDeg(rad: Double): Double = rad * 180.0 / PI

    private fun fixHour(a: Double): Double {
        var res = a - 24.0 * floor(a / 24.0)
        if (res < 0.0) res += 24.0
        return res
    }

    private fun hoursToMinutes(hours: Double): Int =
        ((fixHour(hours) * 60.0).roundToInt()) % 1440
}
