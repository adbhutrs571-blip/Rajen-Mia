package com.example.core.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HomeRepairService
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.CoralRose
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SkyAzure
import com.example.ui.theme.TealAccent
import com.example.ui.theme.WarmOrange

enum class ModuleStatus {
    ACTIVE,
    COMING_SOON
}

enum class ModuleCategory(val titleBn: String, val titleEn: String) {
    EVERYDAY("দৈনন্দিন ও AI", "Everyday & AI"),
    SOCIAL_MEDIA("চ্যাট ও সোশ্যাল", "Chat & Social"),
    BUSINESS_TOOLS("ব্যবসা, পেমেন্ট ও টুলস", "Business & Tools")
}

enum class ModuleId {
    GLOBAL_BOOKING,
    RAJ_AI_ULTRA,
    RAJ_MESSENGER,
    AUDIO_VIDEO_CALL,
    RAJ_SOCIAL,
    RAJ_SHORTS_LIVE,
    MARKETPLACE,
    CUSTOMER_ACCOUNT,
    BUSINESS_CENTER,
    PAYMENT_SYSTEM,
    OWNER_EARNING_CENTER,
    ADMIN_CONTROL_CENTER,
    EXTRA_FEATURES,
    DATE_ISLAMIC_CALENDAR
}

data class SuperAppModule(
    val id: ModuleId,
    val titleBn: String,
    val titleEn: String,
    val summaryBn: String,
    val summaryEn: String,
    val highlightsBn: List<String>,
    val highlightsEn: List<String>,
    val phaseLabelBn: String,
    val phaseLabelEn: String,
    val status: ModuleStatus,
    val category: ModuleCategory,
    val accentColor: Color,
    val icon: ImageVector
)

data class BookingCategory(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val subtitleBn: String,
    val subtitleEn: String,
    val accentColor: Color,
    val icon: ImageVector
)

data class AiQuickPrompt(
    val id: String,
    val labelBn: String,
    val labelEn: String,
    val promptBn: String,
    val promptEn: String
)

object SuperAppCatalog {
    val quickBookingCategories = listOf(
        BookingCategory("hotel", "হোটেল ও রিসোর্ট", "Hotels & Resorts", "বাসা, ফ্ল্যাট ও রুম", "Homes & Stays", SkyAzure, Icons.Rounded.Hotel),
        BookingCategory("flight", "ফ্লাইট ও ট্রাভেল", "Flights & Travel", "বাস, ট্রেন ও লঞ্চ", "Bus, Train & Launch", RoyalViolet, Icons.Rounded.FlightTakeoff),
        BookingCategory("doctor", "ডাক্তার ও স্বাস্থ্য", "Doctor & Health", "হাসপাতাল ও ডায়াগনস্টিক", "Hospitals & Labs", EmeraldSuccess, Icons.Rounded.MedicalServices),
        BookingCategory("ride", "ট্যাক্সি ও রেন্টাল", "Taxi & Car Rental", "দৈনিক যাতায়াত", "Daily Rides", WarmOrange, Icons.Rounded.DirectionsCar),
        BookingCategory("food", "রেস্টুরেন্ট ও খাবার", "Food & Dining", "টেবিল বুকিং ও ডেলিভারি", "Dining & Delivery", CoralRose, Icons.Rounded.Restaurant),
        BookingCategory("repair", "হোম সার্ভিস", "Home Services", "ইলেকট্রিশিয়ান ও প্লাম্বার", "Repairs & Cleaning", TealAccent, Icons.Rounded.HomeRepairService)
    )

    val modules = listOf(
        SuperAppModule(
            id = ModuleId.GLOBAL_BOOKING,
            titleBn = "গ্লোবাল বুকিং (৩২+)",
            titleEn = "Global Booking (32+)",
            summaryBn = "হোটেল, ফ্লাইট, বাস, ট্রেন, ডাক্তার, জিম ও হোম সার্ভিস বুক করুন",
            summaryEn = "Book hotels, flights, buses, trains, doctors, gyms & home services",
            highlightsBn = listOf(
                "৩২টি সেবা ক্যাটাগরিতে বুকিং ও সার্চ",
                "OTP 1234 দিয়ে যাচাই ও ডিজিটাল স্লিপ"
            ),
            highlightsEn = listOf(
                "Sandbox booking & search across 32 services",
                "OTP verification gate & digital request slips"
            ),
            phaseLabelBn = "চালু • বুকিং",
            phaseLabelEn = "Live • Booking",
            status = ModuleStatus.ACTIVE,
            category = ModuleCategory.EVERYDAY,
            accentColor = SkyAzure,
            icon = Icons.Rounded.TravelExplore
        ),
        SuperAppModule(
            id = ModuleId.RAJ_AI_ULTRA,
            titleBn = "RAJ AI স্মার্ট সহায়ক",
            titleEn = "RAJ AI Ultra",
            summaryBn = "বাংলা ও ইংরেজিতে প্রশ্নোত্তর, অনুবাদ, শিক্ষা ও পরিকল্পনা",
            summaryEn = "Multilingual smart chat, learning, translation & planning",
            highlightsBn = listOf(
                "বাংলা ও ইংরেজিতে চ্যাট ইন্টারফেস সক্রিয়",
                "স্বাস্থ্য সতর্কতা ও নিরাপদ তথ্য নীতি"
            ),
            highlightsEn = listOf(
                "Bangla & English chat interface active",
                "Health disclaimer & public-only policy"
            ),
            phaseLabelBn = "চালু • AI চ্যাট",
            phaseLabelEn = "Live • AI Chat",
            status = ModuleStatus.ACTIVE,
            category = ModuleCategory.EVERYDAY,
            accentColor = RoyalViolet,
            icon = Icons.Rounded.AutoAwesome
        ),
        SuperAppModule(
            id = ModuleId.MARKETPLACE,
            titleBn = "শপিং ও মার্কেটপ্লেস",
            titleEn = "Shopping & Marketplace",
            summaryBn = "ইলেকট্রনিকস, পোশাক, গ্রোসারি, ফার্নিচার, কার্ট ও ডেলিভারি",
            summaryEn = "Electronics, fashion, grocery, furniture, cart & delivery",
            highlightsBn = listOf(
                "কার্ট, অর্ডার যাচাই ও ডেলিভারি ট্র্যাকিং",
                "সহজ রিটার্ন ও রিফান্ড অনুরোধ"
            ),
            highlightsEn = listOf(
                "Cart, order verification & delivery tracking",
                "Easy return & refund request flow"
            ),
            phaseLabelBn = "চালু • শপিং",
            phaseLabelEn = "Live • Shopping",
            status = ModuleStatus.ACTIVE,
            category = ModuleCategory.EVERYDAY,
            accentColor = WarmOrange,
            icon = Icons.Rounded.ShoppingBag
        ),
        SuperAppModule(
            id = ModuleId.EXTRA_FEATURES,
            titleBn = "ম্যাপ, আবহাওয়া ও টুলস",
            titleEn = "Maps, Weather & Tools",
            summaryBn = "শহরভিত্তিক আবহাওয়া রাডার, নিউজ, রিমাইন্ডার, কুপন ও সাপোর্ট",
            summaryEn = "City weather radar, news, reminders, coupons & help center",
            highlightsBn = listOf(
                "কুপন, রিওয়ার্ড পয়েন্ট ও রেফারেল কোড",
                "রিমাইন্ডার লিস্ট ও সাপোর্ট টিকেট"
            ),
            highlightsEn = listOf(
                "Coupons, reward points & referral codes",
                "Reminders checklist & support tickets"
            ),
            phaseLabelBn = "চালু • ফ্রি টুলস",
            phaseLabelEn = "Live • Free Tools",
            status = ModuleStatus.ACTIVE,
            category = ModuleCategory.EVERYDAY,
            accentColor = TealAccent,
            icon = Icons.Rounded.Explore
        ),
        SuperAppModule(
            id = ModuleId.DATE_ISLAMIC_CALENDAR,
            titleBn = "সময়, বাংলা ও হিজরি ক্যালেন্ডার",
            titleEn = "Date, Time & Islamic Calendar",
            summaryBn = "লাইভ GMT+6 ঘড়ি, বাংলা-হিজরি, রমজান, সেহরি-ইফতার, নামাজ, যাকাত ও অ্যালার্ম",
            summaryEn = "Live GMT+6 clock, Bangla-Hijri, Ramadan, Sehri-Iftar, Prayers, Zakat & Alarms",
            highlightsBn = listOf(
                "বাংলা, ইংরেজি ও হিজরি ক্যালেন্ডার + ১২/২৪ ঘণ্টা লাইভ ঘড়ি",
                "৩০ দিনের রমজান, সেহরি-ইফতার কাউন্টডাউন, নামাজ, যাকাত ও জন্মদিন অ্যালার্ট"
            ),
            highlightsEn = listOf(
                "Bangla, English & Hijri calendar + 12h/24h GMT+6 live clock",
                "30-day Ramadan timetable, Sehri-Iftar countdown, Prayer times, Zakat & Alarms"
            ),
            phaseLabelBn = "নতুন • ইসলামিক ও সময়",
            phaseLabelEn = "Live • Islamic & Time",
            status = ModuleStatus.ACTIVE,
            category = ModuleCategory.EVERYDAY,
            accentColor = EmeraldSuccess,
            icon = Icons.Rounded.CalendarMonth
        ),
        SuperAppModule(
            id = ModuleId.RAJ_MESSENGER,
            titleBn = "RAJ মেসেঞ্জার",
            titleEn = "RAJ Messenger",
            summaryBn = "১-১ ও গ্রুপ চ্যাট, স্টিকার, ছবি, ভয়েস নোট, রিপ্লাই ও এডিট",
            summaryEn = "1:1 & group chat, stickers, files, voice notes, reply & edit",
            highlightsBn = listOf(
                "রিপ্লাই, ফরোয়ার্ড, এডিট, ডিলিট ও ভয়েস নোট",
                "অনলাইন স্ট্যাটাস, ব্লক ও রিপোর্ট"
            ),
            highlightsEn = listOf(
                "Reply, forward, edit, delete & voice notes",
                "Online presence, block & report tools"
            ),
            phaseLabelBn = "চালু • চ্যাট",
            phaseLabelEn = "Live • Chat",
            status = ModuleStatus.ACTIVE,
            category = ModuleCategory.SOCIAL_MEDIA,
            accentColor = ElectricCyan,
            icon = Icons.AutoMirrored.Rounded.Chat
        ),
        SuperAppModule(
            id = ModuleId.AUDIO_VIDEO_CALL,
            titleBn = "অডিও ও ভিডিও কল",
            titleEn = "Audio & Video Call",
            summaryBn = "১-১ ও গ্রুপ কল, রিসিভ/রিজেক্ট, মাইক, স্পিকার ও কল হিস্ট্রি",
            summaryEn = "1:1 & group calls, accept/reject, mic, speaker & call logs",
            highlightsBn = listOf(
                "মাইক, স্পিকার, ক্যামেরা সুইচ ও নেটওয়ার্ক স্ট্যাটাস",
                "কল হিস্ট্রি ও ইনকামিং কল সিমুলেশন"
            ),
            highlightsEn = listOf(
                "Mic, speaker, camera flip & network status",
                "Call history & incoming call simulation"
            ),
            phaseLabelBn = "চালু • কলিং",
            phaseLabelEn = "Live • Calling",
            status = ModuleStatus.ACTIVE,
            category = ModuleCategory.SOCIAL_MEDIA,
            accentColor = EmeraldSuccess,
            icon = Icons.Rounded.Call
        ),
        SuperAppModule(
            id = ModuleId.RAJ_SOCIAL,
            titleBn = "RAJ সোশ্যাল ফিড",
            titleEn = "RAJ Social Feed",
            summaryBn = "স্টোরি, পোস্ট, লাইক, কমেন্ট, শেয়ার, হ্যাশট্যাগ ও ফলো",
            summaryEn = "Stories, posts, likes, comments, hashtags & follow",
            highlightsBn = listOf(
                "স্টোরি ভিউয়ার, নতুন পোস্ট ও কমেন্ট",
                "হ্যাশট্যাগ ফিল্টার ও ক্রিয়েটর ফলো"
            ),
            highlightsEn = listOf(
                "Story viewer, post composer & comments",
                "Hashtag filtering & creator follow"
            ),
            phaseLabelBn = "চালু • সোশ্যাল",
            phaseLabelEn = "Live • Social",
            status = ModuleStatus.ACTIVE,
            category = ModuleCategory.SOCIAL_MEDIA,
            accentColor = SkyAzure,
            icon = Icons.Rounded.Groups
        ),
        SuperAppModule(
            id = ModuleId.RAJ_SHORTS_LIVE,
            titleBn = "শর্টস ও লাইভ স্ট্রিম",
            titleEn = "Shorts & Live",
            summaryBn = "শর্ট ভিডিও, লাইভ রুম, রিয়েল-টাইম লাইক ও ক্রিয়েটর হাব",
            summaryEn = "Short videos, live rooms, reactions & Creator Center",
            highlightsBn = listOf(
                "শর্ট ভিডিও পোস্ট, লাইভ সেশন ও কমেন্ট",
                "ক্রিয়েটর বুস্ট ও দর্শক সংখ্যা"
            ),
            highlightsEn = listOf(
                "Short video upload, live rooms & comments",
                "Creator boost & live viewer counter"
            ),
            phaseLabelBn = "চালু • ভিডিও",
            phaseLabelEn = "Live • Video",
            status = ModuleStatus.ACTIVE,
            category = ModuleCategory.SOCIAL_MEDIA,
            accentColor = CoralRose,
            icon = Icons.Rounded.PlayCircle
        ),
        SuperAppModule(
            id = ModuleId.OWNER_EARNING_CENTER,
            titleBn = "আয় ও কমিশন সেন্টার",
            titleEn = "Owner Earning Center",
            summaryBn = "৮টি আয়ের উৎস, লাইভ চার্ট, আয় ক্যালকুলেটর ও কমিশন লেজার",
            summaryEn = "8 revenue streams, breakdown chart, growth simulator & ledger",
            highlightsBn = listOf(
                "যাচাইকৃত বনাম অপেক্ষমাণ আয় স্পষ্টভাবে দেখা যায়",
                "ইন্টারঅ্যাক্টিভ মাসিক ও বার্ষিক আয় ক্যালকুলেটর"
            ),
            highlightsEn = listOf(
                "Verified vs pending income separation",
                "Interactive monthly & annual growth simulator"
            ),
            phaseLabelBn = "চালু • আয় ও চার্ট",
            phaseLabelEn = "Live • Earnings",
            status = ModuleStatus.ACTIVE,
            category = ModuleCategory.BUSINESS_TOOLS,
            accentColor = RoyalGold,
            icon = Icons.Rounded.TrendingUp
        ),
        SuperAppModule(
            id = ModuleId.BUSINESS_CENTER,
            titleBn = "বিজনেস ও মার্চেন্ট হাব",
            titleEn = "Business Center",
            summaryBn = "ব্যবসা নিবন্ধন, সেবা যোগ, কর্মচারী রোস্টার ও বুকিং ক্যালেন্ডার",
            summaryEn = "Merchant registration, listings, staff roster & schedule",
            highlightsBn = listOf(
                "নতুন ব্যবসা ও পণ্য তালিকাভুক্ত করুন",
                "কর্মচারী ও অর্ডার পরিচালনা"
            ),
            highlightsEn = listOf(
                "Register businesses & service listings",
                "Staff roster & order management"
            ),
            phaseLabelBn = "চালু • ব্যবসা",
            phaseLabelEn = "Live • Business",
            status = ModuleStatus.ACTIVE,
            category = ModuleCategory.BUSINESS_TOOLS,
            accentColor = TealAccent,
            icon = Icons.Rounded.Storefront
        ),
        SuperAppModule(
            id = ModuleId.PAYMENT_SYSTEM,
            titleBn = "পেমেন্ট ও ওয়ালেট",
            titleEn = "Payment System",
            summaryBn = "bKash, Nagad, Rocket, ব্যাংক ও কার্ড স্যান্ডবক্স পেমেন্ট",
            summaryEn = "bKash, Nagad, Rocket, Bank & Card Sandbox payments",
            highlightsBn = listOf(
                "স্যান্ডবক্স টেস্ট পে ও OTP যাচাই",
                "পেমেন্ট ও পেআউট ইতিহাস"
            ),
            highlightsEn = listOf(
                "Sandbox test payments & OTP verification",
                "Payment & payout history log"
            ),
            phaseLabelBn = "চালু • স্যান্ডবক্স",
            phaseLabelEn = "Live • Sandbox",
            status = ModuleStatus.ACTIVE,
            category = ModuleCategory.BUSINESS_TOOLS,
            accentColor = EmeraldSuccess,
            icon = Icons.Rounded.AccountBalanceWallet
        ),
        SuperAppModule(
            id = ModuleId.ADMIN_CONTROL_CENTER,
            titleBn = "অ্যাডমিন ও ভেরিফিকেশন",
            titleEn = "Admin Control Center",
            summaryBn = "ব্যবসা অনুমোদন, রিফান্ড মডারেশন, কমিশন নিয়ম ও অভিযোগ",
            summaryEn = "Merchant approval, refund moderation, commissions & tickets",
            highlightsBn = listOf(
                "ব্যবসা ভেরিফাই/স্থগিত ও লেজার রিভিউ",
                "নিরাপদ ব্যাকএন্ড নীতি অনুসরণ"
            ),
            highlightsEn = listOf(
                "Merchant verification & ledger review",
                "Secure backend role policy"
            ),
            phaseLabelBn = "চালু • কন্ট্রোল",
            phaseLabelEn = "Live • Control",
            status = ModuleStatus.ACTIVE,
            category = ModuleCategory.BUSINESS_TOOLS,
            accentColor = RoyalViolet,
            icon = Icons.Rounded.AdminPanelSettings
        ),
        SuperAppModule(
            id = ModuleId.CUSTOMER_ACCOUNT,
            titleBn = "অ্যাকাউন্ট ও প্রোফাইল",
            titleEn = "Customer Account",
            summaryBn = "প্রোফাইল ছবি, ৬টি ভাষা, ডার্ক মোড ও ডেটা সেভিং সেটিংস",
            summaryEn = "Profile photo, 6 languages, dark mode & data saver",
            highlightsBn = listOf(
                "৬টি ভাষায় তাৎক্ষণিক পরিবর্তন",
                "লাইট, ডার্ক ও ডেটা সেভিং মোড"
            ),
            highlightsEn = listOf(
                "Instant switching across 6 languages",
                "Light, Dark & Data Saver controls"
            ),
            phaseLabelBn = "চালু • প্রোফাইল",
            phaseLabelEn = "Live • Profile",
            status = ModuleStatus.ACTIVE,
            category = ModuleCategory.BUSINESS_TOOLS,
            accentColor = SkyAzure,
            icon = Icons.Rounded.Person
        )
    )

    val aiQuickPrompts = listOf(
        AiQuickPrompt(
            id = "general",
            labelBn = "অ্যাপ পরিচিতি",
            labelEn = "App Overview",
            promptBn = "RAJ BOOKING ULTRA কী কী সেবা দেবে?",
            promptEn = "What services will RAJ BOOKING ULTRA provide?"
        ),
        AiQuickPrompt(
            id = "translate",
            labelBn = "বাংলা-ইংরেজি অনুবাদ",
            labelEn = "Translate",
            promptBn = "বাংলা থেকে ইংরেজিতে অনুবাদ করো: একটি নিরাপদ ডিজিটাল যাত্রা শুরু হোক।",
            promptEn = "Translate to Bengali: Welcome to your global digital super app."
        ),
        AiQuickPrompt(
            id = "education",
            labelBn = "শিক্ষা ও প্রযুক্তি",
            labelEn = "Study & Tech",
            promptBn = "সহজ ভাষায় AI ও মোবাইল অ্যাপ আর্কিটেকচার সম্পর্কে বলো।",
            promptEn = "Explain modern AI and mobile super app architecture simply."
        ),
        AiQuickPrompt(
            id = "health",
            labelBn = "স্বাস্থ্য ও পুষ্টি",
            labelEn = "Health Tips",
            promptBn = "দৈনন্দিন সুস্থ থাকার জন্য সাধারণ পুষ্টি ও পানির নিয়ম কী?",
            promptEn = "What are general daily hydration and nutrition tips?"
        ),
        AiQuickPrompt(
            id = "bgb",
            labelBn = "বাংলাদেশ ও BGB তথ্য",
            labelEn = "BD & BGB Info",
            promptBn = "বর্ডার গার্ড বাংলাদেশ (BGB) সম্পর্কে প্রকাশ্য সাধারণ তথ্য দাও।",
            promptEn = "Share public overview information about Border Guard Bangladesh (BGB)."
        ),
        AiQuickPrompt(
            id = "business",
            labelBn = "ব্যবসা পরিকল্পনা",
            labelEn = "Business Plan",
            promptBn = "একটি ছোট অনলাইন ব্যবসা শুরু করার ৩টি ধাপ কী?",
            promptEn = "What are 3 key steps to start a small online business?"
        )
    )
}
