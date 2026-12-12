package com.example.core.model

enum class MarketCategory(val id: String, val titleBn: String, val titleEn: String) {
    ALL("all", "সব পণ্য", "All Items"),
    ELECTRONICS("electronics", "ইলেকট্রনিকস", "Electronics"),
    FASHION("fashion", "পোশাক", "Fashion"),
    SHOES("shoes", "জুতা", "Shoes"),
    BEAUTY("beauty", "বিউটি", "Beauty"),
    GROCERY("grocery", "গ্রোসারি", "Grocery"),
    FURNITURE("furniture", "ফার্নিচার", "Furniture"),
    HOME("home", "গৃহস্থালি", "Home Goods")
}

data class MarketProduct(
    val id: String,
    val category: MarketCategory,
    val titleBn: String,
    val titleEn: String,
    val sellerName: String,
    val priceBdt: Long,
    val originalPriceBdt: Long,
    val rating: Double,
    val stockCount: Int
)

data class PaymentGatewayOption(
    val id: String,
    val name: String,
    val subtitleBn: String,
    val subtitleEn: String,
    val region: String
)

data class EarningStreamMeta(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val rateLabelBn: String,
    val rateLabelEn: String
)

data class WeatherCitySnapshot(
    val cityBn: String,
    val cityEn: String,
    val tempC: Int,
    val conditionBn: String,
    val conditionEn: String,
    val humidity: Int,
    val latNorm: Float,
    val lonNorm: Float
)

data class CouponOffer(
    val code: String,
    val titleBn: String,
    val titleEn: String,
    val discountBn: String,
    val discountEn: String
)

data class NewsBrief(
    val id: String,
    val tagBn: String,
    val tagEn: String,
    val titleBn: String,
    val titleEn: String,
    val summaryBn: String,
    val summaryEn: String
)

object ExtendedCatalog {
    val marketProducts = listOf(
        MarketProduct("prd_watch", MarketCategory.ELECTRONICS, "অ্যামোলেড স্মার্টওয়াচ প্রো", "AMOLED Smart Watch Pro", "TechZone BD", 3490L, 4200L, 4.8, 24),
        MarketProduct("prd_buds", MarketCategory.ELECTRONICS, "ওয়্যারলেস ANC ইয়ারবাডস", "Wireless ANC Earbuds", "AudioHub Global", 2150L, 2800L, 4.7, 40),
        MarketProduct("prd_panjabi", MarketCategory.FASHION, "প্রিমিয়াম কটন পাঞ্জাবি ও জ্যাকেট", "Premium Cotton Panjabi & Jacket", "Dhaka Loom", 1850L, 2300L, 4.9, 18),
        MarketProduct("prd_saree", MarketCategory.FASHION, "ঐতিহ্যবাহী জামদানি ডিজাইন শাড়ি", "Heritage Jamdani Edition", "Sonargaon Craft", 4900L, 5800L, 4.9, 10),
        MarketProduct("prd_shoes", MarketCategory.SHOES, "আল্ট্রা-লাইট রানিং স্নিকার্স", "Ultra-Light Running Sneakers", "StepUp Athletics", 2650L, 3200L, 4.6, 32),
        MarketProduct("prd_beauty", MarketCategory.BEAUTY, "ন্যাচারাল ভিটামিন-সি স্কিন কেয়ার সেট", "Natural Vitamin-C Glow Kit", "PureAura Care", 1290L, 1600L, 4.8, 45),
        MarketProduct("prd_grocery", MarketCategory.GROCERY, "খাঁটি সুন্দরবনের মধু ও খেজুর বক্স", "Pure Sundarban Honey & Dates Box", "Bangla Harvest", 950L, 1150L, 4.9, 60),
        MarketProduct("prd_chair", MarketCategory.FURNITURE, "আর্গোনমিক অফিস ও স্টাডি চেয়ার", "Ergonomic Work & Study Chair", "WoodCraft Studio", 7800L, 9200L, 4.7, 9),
        MarketProduct("prd_blender", MarketCategory.HOME, "মাল্টি-ফাংশনাল কিচেন ব্লেন্ডার", "Multi-Speed Kitchen Blender", "HomeEase BD", 3100L, 3800L, 4.6, 15)
    )

    val paymentGateways = listOf(
        PaymentGatewayOption("bkash", "bKash", "মোবাইল ওয়ালেট (Sandbox)", "Mobile Wallet (Sandbox)", "Bangladesh"),
        PaymentGatewayOption("nagad", "Nagad", "তাৎক্ষণিক পেমেন্ট (Sandbox)", "Instant Wallet (Sandbox)", "Bangladesh"),
        PaymentGatewayOption("rocket", "Rocket", "DBBL মোবাইল ব্যাংকিং (Sandbox)", "DBBL Mobile Banking (Sandbox)", "Bangladesh"),
        PaymentGatewayOption("bank", "Bank Transfer", "BEFTN / NPSB ব্যাংক ট্রান্সফার", "Local & Wire Bank Transfer", "Global"),
        PaymentGatewayOption("visa", "Visa", "আন্তর্জাতিক ডেবিট/ক্রেডিট কার্ড", "Global Debit / Credit Card", "Global"),
        PaymentGatewayOption("mastercard", "Mastercard", "৩ডি সিকিউর কার্ড গেটওয়ে", "3DS Card Gateway (Sandbox)", "Global")
    )

    val earningStreams = listOf(
        EarningStreamMeta("booking_commission", "বুকিং কমিশন", "Booking Commission", "৮% প্রতি যাচাইকৃত বুকিং", "8% per verified booking"),
        EarningStreamMeta("marketplace_commission", "মার্কেটপ্লেস কমিশন", "Marketplace Commission", "৬% প্রতি যাচাইকৃত অর্ডার", "6% per verified order"),
        EarningStreamMeta("business_subscription", "ব্যবসায়িক সাবস্ক্রিপশন", "Business Subscriptions", "৳১,৫০০ / মাস প্রো প্ল্যান", "৳1,500 / mo Pro plan"),
        EarningStreamMeta("ads_revenue", "বিজ্ঞাপন আয়", "Sponsored Ads", "ব্যানার ও সার্চ বুস্ট", "Banner & search boosts"),
        EarningStreamMeta("premium_listing", "প্রিমিয়াম লিস্টিং", "Premium Listings", "টপ ফিচার্ড ব্যাজ ফি", "Top featured placement"),
        EarningStreamMeta("affiliate", "অ্যাফিলিয়েট মার্কেটিং", "Affiliate Marketing", "৫% পার্টনার রেফারেল", "5% partner referral"),
        EarningStreamMeta("premium_ai", "প্রিমিয়াম AI", "Premium AI Tier", "RAJ AI Ultra Pro (প্রিভিউ)", "RAJ AI Ultra Pro (Preview)"),
        EarningStreamMeta("creator_promo", "Creator Promotion", "Creator Promotion", "Shorts ও Live প্রোমোশন", "Shorts & Live boosts")
    )

    val cities = listOf(
        WeatherCitySnapshot("ঢাকা", "Dhaka", 26, "পরিষ্কার আকাশ", "Clear Sky", 58, 0.54f, 0.45f),
        WeatherCitySnapshot("চট্টগ্রাম", "Chattogram", 27, "হালকা বাতাস", "Coastal Breeze", 64, 0.72f, 0.68f),
        WeatherCitySnapshot("কক্সবাজার", "Cox's Bazar", 28, "রৌদ্রোজ্জ্বল", "Sunny Beach", 66, 0.85f, 0.78f),
        WeatherCitySnapshot("সিলেট", "Sylhet", 24, "মেঘলা ও স্নিগ্ধ", "Cool & Misty", 72, 0.34f, 0.76f),
        WeatherCitySnapshot("দুবাই", "Dubai", 25, "রৌদ্রোজ্জ্বল", "Sunny", 42, 0.22f, 0.20f)
    )

    val coupons = listOf(
        CouponOffer("RAJULTRA10", "প্রথম বুকিং ও অর্ডারে ছাড়", "First Booking & Order Offer", "১০% পর্যন্ত স্যান্ডবক্স ছাড়", "Up to 10% Sandbox Off"),
        CouponOffer("BENGAL2026", "উৎসব ও ভ্রমণ কুপন", "Travel & Event Coupon", "৳৩০০ বোনাস পয়েন্ট", "৳300 Reward Points"),
        CouponOffer("CREATORPRO", "ক্রিয়েটর ও বিজনেস বুস্ট", "Creator & Merchant Boost", "১৪ দিন ফ্রি ফিচার্ড লিস্টিং", "14-Day Free Featured Slot")
    )

    val newsBriefs = listOf(
        NewsBrief(
            "n1", "প্রযুক্তি", "Tech",
            "একই অ্যাপে ৩২টি বুকিং সেবা ও স্মার্ট কমার্স ইকোসিস্টেম",
            "32+ Booking Services & Smart Commerce in One Super App",
            "ফ্রি টিয়ার আর্কিটেকচারে ধাপে ধাপে নির্মিত হচ্ছে RAJ BOOKING ULTRA।",
            "RAJ BOOKING ULTRA expands modularly on a Free Tier foundation."
        ),
        NewsBrief(
            "n2", "অর্থনীতি ও আয়", "Economy",
            "ক্ষুদ্র ব্যবসায়ীদের ডিজিটাল স্টোর ও স্বচ্ছ কমিশন হিসাব",
            "Empowering Local Merchants with Transparent Commission Ledgers",
            "যাচাইকৃত বুকিং, সাবস্ক্রিপশন ও অ্যাফিলিয়েট আয়ের মাধ্যমে স্বচ্ছ রাজস্ব কাঠামো।",
            "Verified bookings, subscriptions, and affiliate channels drive transparent revenue."
        ),
        NewsBrief(
            "n3", "ভ্রমণ", "Travel",
            "শীতকালীন ভ্রমণ মৌসুমে কক্সবাজার, সিলেট ও সুন্দরবন প্যাকেজ প্রিভিউ",
            "Winter Travel Previews for Cox's Bazar, Sylhet & Sundarbans",
            "হোটেল, ট্রেন ও লঞ্চ রুট এখন গ্লোবাল বুকিং ট্যাবে অনুসন্ধান করা যাচ্ছে।",
            "Explore hotel, rail, and launch routes inside the Global Booking tab."
        )
    )
}
