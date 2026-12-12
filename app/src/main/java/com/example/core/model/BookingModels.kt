package com.example.core.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ElectricalServices
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.Luggage
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Plumbing
import androidx.compose.material.icons.rounded.RealEstateAgent
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.TakeoutDining
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.Villa
import androidx.compose.ui.graphics.vector.ImageVector

enum class BookingGroup(
    val id: String,
    val titleBn: String,
    val titleEn: String
) {
    ALL("all", "সবগুলো", "All"),
    STAYS("stays", "আবাসন ও সম্পত্তি", "Stays & Property"),
    TRAVEL("travel", "যাতায়াত ও ট্যুর", "Travel & Tours"),
    HEALTH("health", "স্বাস্থ্য ও চিকিৎসা", "Health & Medical"),
    FOOD_LIFESTYLE("lifestyle", "খাবার ও লাইফস্টাইল", "Food & Lifestyle"),
    EVENTS("events", "বিনোদন ও অনুষ্ঠান", "Events & Cinema"),
    EDUCATION_HOME("home_edu", "শিক্ষা ও হোম সার্ভিস", "Education & Repairs")
}

data class BookingServiceType(
    val id: String,
    val group: BookingGroup,
    val titleBn: String,
    val titleEn: String,
    val icon: ImageVector
)

data class BookingListing(
    val id: String,
    val serviceId: String,
    val group: BookingGroup,
    val titleBn: String,
    val titleEn: String,
    val providerName: String,
    val locationBn: String,
    val locationEn: String,
    val priceDisplayBn: String,
    val priceDisplayEn: String,
    val unitPriceBdt: Long,
    val rating: Double,
    val badgeBn: String,
    val badgeEn: String
)

enum class BookingStatus(val code: String) {
    PENDING_VERIFICATION("PENDING_VERIFICATION"),
    SANDBOX_CONFIRMED("SANDBOX_CONFIRMED"),
    CANCELLED("CANCELLED");

    companion object {
        fun fromCode(code: String?): BookingStatus =
            entries.firstOrNull { it.code == code } ?: PENDING_VERIFICATION
    }
}

object BookingCatalog {
    val serviceTypes: List<BookingServiceType> = listOf(
        // Stays & Property
        BookingServiceType("hotel", BookingGroup.STAYS, "হোটেল", "Hotel", Icons.Rounded.Hotel),
        BookingServiceType("resort", BookingGroup.STAYS, "রিসোর্ট", "Resort", Icons.Rounded.Villa),
        BookingServiceType("home", BookingGroup.STAYS, "বাসা", "House", Icons.Rounded.Home),
        BookingServiceType("apartment", BookingGroup.STAYS, "অ্যাপার্টমেন্ট", "Apartment", Icons.Rounded.Apartment),
        BookingServiceType("property_rent", BookingGroup.STAYS, "সম্পত্তি ভাড়া", "Property Rental", Icons.Rounded.RealEstateAgent),

        // Travel & Transport
        BookingServiceType("flight", BookingGroup.TRAVEL, "ফ্লাইট", "Flight", Icons.Rounded.FlightTakeoff),
        BookingServiceType("bus", BookingGroup.TRAVEL, "বাস", "Bus", Icons.Rounded.DirectionsBus),
        BookingServiceType("train", BookingGroup.TRAVEL, "ট্রেন", "Train", Icons.Rounded.Train),
        BookingServiceType("launch", BookingGroup.TRAVEL, "লঞ্চ", "Launch", Icons.Rounded.DirectionsBoat),
        BookingServiceType("taxi", BookingGroup.TRAVEL, "ট্যাক্সি", "Taxi", Icons.Rounded.LocalTaxi),
        BookingServiceType("car_rental", BookingGroup.TRAVEL, "গাড়ি ভাড়া", "Car Rental", Icons.Rounded.DirectionsCar),
        BookingServiceType("tour", BookingGroup.TRAVEL, "ট্যুর", "Tour", Icons.Rounded.Luggage),

        // Health & Medical
        BookingServiceType("doctor", BookingGroup.HEALTH, "ডাক্তার", "Doctor", Icons.Rounded.MedicalServices),
        BookingServiceType("hospital", BookingGroup.HEALTH, "হাসপাতাল", "Hospital", Icons.Rounded.LocalHospital),
        BookingServiceType("diagnostic", BookingGroup.HEALTH, "ডায়াগনস্টিক", "Diagnostic", Icons.Rounded.Biotech),

        // Food & Lifestyle
        BookingServiceType("restaurant", BookingGroup.FOOD_LIFESTYLE, "রেস্টুরেন্ট", "Restaurant", Icons.Rounded.Restaurant),
        BookingServiceType("food_delivery", BookingGroup.FOOD_LIFESTYLE, "খাবার ডেলিভারি", "Food Delivery", Icons.Rounded.TakeoutDining),
        BookingServiceType("salon", BookingGroup.FOOD_LIFESTYLE, "সেলুন", "Salon", Icons.Rounded.ContentCut),
        BookingServiceType("gym", BookingGroup.FOOD_LIFESTYLE, "জিম", "Gym", Icons.Rounded.FitnessCenter),
        BookingServiceType("pet_care", BookingGroup.FOOD_LIFESTYLE, "পোষা প্রাণীর সেবা", "Pet Care", Icons.Rounded.Pets),

        // Events & Entertainment
        BookingServiceType("cinema", BookingGroup.EVENTS, "সিনেমা", "Cinema", Icons.Rounded.Movie),
        BookingServiceType("concert", BookingGroup.EVENTS, "কনসার্ট", "Concert", Icons.Rounded.MusicNote),
        BookingServiceType("sports", BookingGroup.EVENTS, "খেলাধুলা", "Sports", Icons.Rounded.SportsSoccer),
        BookingServiceType("event", BookingGroup.EVENTS, "ইভেন্ট", "Event", Icons.Rounded.ConfirmationNumber),
        BookingServiceType("wedding", BookingGroup.EVENTS, "বিয়ে ও অনুষ্ঠান", "Wedding & Events", Icons.Rounded.Celebration),

        // Education & Home Services
        BookingServiceType("education", BookingGroup.EDUCATION_HOME, "শিক্ষা", "Education", Icons.Rounded.School),
        BookingServiceType("tutor", BookingGroup.EDUCATION_HOME, "টিউটর", "Tutor", Icons.Rounded.MenuBook),
        BookingServiceType("home_repair", BookingGroup.EDUCATION_HOME, "বাড়ির মেরামত", "Home Repair", Icons.Rounded.Build),
        BookingServiceType("electrician", BookingGroup.EDUCATION_HOME, "ইলেকট্রিশিয়ান", "Electrician", Icons.Rounded.ElectricalServices),
        BookingServiceType("plumber", BookingGroup.EDUCATION_HOME, "প্লাম্বার", "Plumber", Icons.Rounded.Plumbing),
        BookingServiceType("cleaning", BookingGroup.EDUCATION_HOME, "পরিষ্কার-পরিচ্ছন্নতা", "Cleaning", Icons.Rounded.CleaningServices),
        BookingServiceType("other", BookingGroup.EDUCATION_HOME, "অন্যান্য সেবা", "Other Services", Icons.Rounded.AutoAwesome)
    )

    val listings: List<BookingListing> = listOf(
        BookingListing(
            id = "lst_hotel_cox",
            serviceId = "hotel",
            group = BookingGroup.STAYS,
            titleBn = "সি পার্ল রয়েল বিচ রিসোর্ট",
            titleEn = "Sea Pearl Royal Beach Resort",
            providerName = "RAJ Hospitality Partner",
            locationBn = "কক্সবাজার, বাংলাদেশ",
            locationEn = "Cox's Bazar, Bangladesh",
            priceDisplayBn = "৳৬,৫০০ / রাত",
            priceDisplayEn = "৳6,500 / night",
            unitPriceBdt = 6500L,
            rating = 4.8,
            badgeBn = "স্যান্ডবক্স তালিকা",
            badgeEn = "Sandbox Listing"
        ),
        BookingListing(
            id = "lst_apt_gulshan",
            serviceId = "apartment",
            group = BookingGroup.STAYS,
            titleBn = "গুলশান স্কাইলাইন সার্ভিসড অ্যাপার্টমেন্ট",
            titleEn = "Gulshan Skyline Serviced Apartment",
            providerName = "Dhaka Urban Stays",
            locationBn = "গুলশান-২, ঢাকা",
            locationEn = "Gulshan-2, Dhaka",
            priceDisplayBn = "৳৪,৮০০ / রাত",
            priceDisplayEn = "৳4,800 / night",
            unitPriceBdt = 4800L,
            rating = 4.7,
            badgeBn = "যাচাইকৃত ঠিকানা",
            badgeEn = "Verified Host"
        ),
        BookingListing(
            id = "lst_flight_dxb",
            serviceId = "flight",
            group = BookingGroup.TRAVEL,
            titleBn = "ঢাকা → দুবাই ইকোনমি ফ্লাইট",
            titleEn = "Dhaka → Dubai Economy Flight",
            providerName = "Global Sky Partner",
            locationBn = "হযরত শাহজালাল বিমানবন্দর (DAC)",
            locationEn = "Dhaka Airport (DAC)",
            priceDisplayBn = "৳৪২,০০০ / আসন",
            priceDisplayEn = "৳42,000 / seat",
            unitPriceBdt = 42000L,
            rating = 4.6,
            badgeBn = "সিডিউল প্রিভিউ",
            badgeEn = "Schedule Preview"
        ),
        BookingListing(
            id = "lst_train_suborno",
            serviceId = "train",
            group = BookingGroup.TRAVEL,
            titleBn = "সুবর্ণ এক্সপ্রেস (ঢাকা → চট্টগ্রাম)",
            titleEn = "Suborno Express (Dhaka → Chattogram)",
            providerName = "Rail Connect Desk",
            locationBn = "কমলাপুর রেলওয়ে স্টেশন",
            locationEn = "Kamalapur Station",
            priceDisplayBn = "৳৬৫০ / টিকেট",
            priceDisplayEn = "৳650 / ticket",
            unitPriceBdt = 650L,
            rating = 4.7,
            badgeBn = "স্নিক-পিক",
            badgeEn = "Sandbox Route"
        ),
        BookingListing(
            id = "lst_launch_barisal",
            serviceId = "launch",
            group = BookingGroup.TRAVEL,
            titleBn = "গ্রিন লাইন ও আধুনিক লঞ্চ কেবিন",
            titleEn = "River Express Cabin (Dhaka → Barishal)",
            providerName = "RiverWay Fleet",
            locationBn = "সদরঘাট টার্মিনাল, ঢাকা",
            locationEn = "Sadarghat Terminal, Dhaka",
            priceDisplayBn = "৳১,৪০০ / কেবিন",
            priceDisplayEn = "৳1,400 / cabin",
            unitPriceBdt = 1400L,
            rating = 4.5,
            badgeBn = "নৌপথ সেবা",
            badgeEn = "River Route"
        ),
        BookingListing(
            id = "lst_taxi_city",
            serviceId = "taxi",
            group = BookingGroup.TRAVEL,
            titleBn = "এসি সেডান ও এয়ারপোর্ট ট্যাক্সি",
            titleEn = "AC Sedan & Airport Transfer",
            providerName = "RAJ Mobility Fleet",
            locationBn = "ঢাকা, চট্টগ্রাম ও সিলেট",
            locationEn = "Dhaka, Chattogram & Sylhet",
            priceDisplayBn = "৳৯০০ / ট্রিপ",
            priceDisplayEn = "৳900 / trip",
            unitPriceBdt = 900L,
            rating = 4.8,
            badgeBn = "তাৎক্ষণিক রিকোয়েস্ট",
            badgeEn = "Request Ride"
        ),
        BookingListing(
            id = "lst_doctor_med",
            serviceId = "doctor",
            group = BookingGroup.HEALTH,
            titleBn = "ডা. তানভীর আহমেদ (মেডিসিন বিশেষজ্ঞ)",
            titleEn = "Dr. Tanvir Ahmed (Internal Medicine)",
            providerName = "RAJ Health Network",
            locationBn = "ধানমন্ডি, ঢাকা (চেম্বার ও অনলাইন)",
            locationEn = "Dhanmondi, Dhaka & Tele-Visit",
            priceDisplayBn = "৳১,০০০ / পরামর্শ",
            priceDisplayEn = "৳1,000 / visit",
            unitPriceBdt = 1000L,
            rating = 4.9,
            badgeBn = "অ্যাপয়েন্টমেন্ট",
            badgeEn = "Appointment"
        ),
        BookingListing(
            id = "lst_diag_lab",
            serviceId = "diagnostic",
            group = BookingGroup.HEALTH,
            titleBn = "সম্পূর্ণ হেলথ চেকআপ ও হোম স্যাম্পল",
            titleEn = "Full Health Panel & Home Sample",
            providerName = "Metro Care Diagnostics",
            locationBn = "বনানী, ঢাকা",
            locationEn = "Banani, Dhaka",
            priceDisplayBn = "৳২,২০০ / প্যাকেজ",
            priceDisplayEn = "৳2,200 / package",
            unitPriceBdt = 2200L,
            rating = 4.7,
            badgeBn = "ল্যাব টেস্ট",
            badgeEn = "Lab Test"
        ),
        BookingListing(
            id = "lst_rest_kacchi",
            serviceId = "restaurant",
            group = BookingGroup.FOOD_LIFESTYLE,
            titleBn = "সুলতান ডাইন ও ফ্যামিলি টেবিল রিজার্ভ",
            titleEn = "Heritage Kitchen Family Table",
            providerName = "RAJ Dining Partner",
            locationBn = "মিরপুর-১১ ও উত্তরা",
            locationEn = "Mirpur & Uttara, Dhaka",
            priceDisplayBn = "৳৫৫০ / জন",
            priceDisplayEn = "৳550 / guest",
            unitPriceBdt = 550L,
            rating = 4.6,
            badgeBn = "টেবিল বুকিং",
            badgeEn = "Table Reserve"
        ),
        BookingListing(
            id = "lst_salon_gym",
            serviceId = "salon",
            group = BookingGroup.FOOD_LIFESTYLE,
            titleBn = "প্রিমিয়াম গ্রুমিং ও স্টাইল সেলুন",
            titleEn = "Signature Grooming & Style Studio",
            providerName = "Aura Studio",
            locationBn = "উত্তরা সেক্টর-৭, ঢাকা",
            locationEn = "Uttara Sector-7, Dhaka",
            priceDisplayBn = "৳৬০০ / সেশন",
            priceDisplayEn = "৳600 / session",
            unitPriceBdt = 600L,
            rating = 4.7,
            badgeBn = "স্লট বুকিং",
            badgeEn = "Slot Booking"
        ),
        BookingListing(
            id = "lst_pet_care",
            serviceId = "pet_care",
            group = BookingGroup.FOOD_LIFESTYLE,
            titleBn = "পেট ভেট চেকআপ ও গ্রুমিং সেবা",
            titleEn = "Pet Vet Checkup & Grooming",
            providerName = "Paws & Care Clinic",
            locationBn = "মোহাম্মদপুর, ঢাকা",
            locationEn = "Mohammadpur, Dhaka",
            priceDisplayBn = "৳৮০০ / ভিজিট",
            priceDisplayEn = "৳800 / visit",
            unitPriceBdt = 800L,
            rating = 4.8,
            badgeBn = "পোষা প্রাণী",
            badgeEn = "Pet Service"
        ),
        BookingListing(
            id = "lst_cinema_imax",
            serviceId = "cinema",
            group = BookingGroup.EVENTS,
            titleBn = "সিনেপ্লেক্স প্রিমিয়াম ২ডি/৩ডি শো",
            titleEn = "Cineplex Premium 2D/3D Screening",
            providerName = "Star Screen Partners",
            locationBn = "বসুন্ধরা সিটি, ঢাকা",
            locationEn = "Bashundhara City, Dhaka",
            priceDisplayBn = "৳৪৫০ / টিকেট",
            priceDisplayEn = "৳450 / ticket",
            unitPriceBdt = 450L,
            rating = 4.8,
            badgeBn = "বিনোদন",
            badgeEn = "Cinema"
        ),
        BookingListing(
            id = "lst_wedding_event",
            serviceId = "wedding",
            group = BookingGroup.EVENTS,
            titleBn = "বিয়ে ও কর্পোরেট ইভেন্ট প্ল্যানার",
            titleEn = "Wedding & Corporate Event Planner",
            providerName = "Royal Moments BD",
            locationBn = "সারা বাংলাদেশ",
            locationEn = "Nationwide Service",
            priceDisplayBn = "৳১৫,০০০ / বুকিং",
            priceDisplayEn = "৳15,000 / package",
            unitPriceBdt = 15000L,
            rating = 4.9,
            badgeBn = "অনুষ্ঠান",
            badgeEn = "Events"
        ),
        BookingListing(
            id = "lst_tutor_edu",
            serviceId = "tutor",
            group = BookingGroup.EDUCATION_HOME,
            titleBn = "গণিত, ইংরেজি ও কোডিং প্রাইভেট টিউটর",
            titleEn = "Math, English & Coding Verified Tutor",
            providerName = "RAJ Edu Mentors",
            locationBn = "অনলাইন ও হোম ভিজিট",
            locationEn = "Online & Home Visit",
            priceDisplayBn = "৳৭০০ / ক্লাস",
            priceDisplayEn = "৳700 / session",
            unitPriceBdt = 700L,
            rating = 4.9,
            badgeBn = "শিক্ষা ও টিউটর",
            badgeEn = "Education"
        ),
        BookingListing(
            id = "lst_elec_home",
            serviceId = "electrician",
            group = BookingGroup.EDUCATION_HOME,
            titleBn = "জরুরি ইলেকট্রিশিয়ান ও এসি/ওয়্যারিং সেবা",
            titleEn = "Certified Electrician & Wiring Service",
            providerName = "SafeFix Technicians",
            locationBn = "ঢাকা ও চট্টগ্রাম মেট্রো",
            locationEn = "Dhaka & Chattogram Metro",
            priceDisplayBn = "৳৫০০ / ভিজিট",
            priceDisplayEn = "৳500 / visit",
            unitPriceBdt = 500L,
            rating = 4.7,
            badgeBn = "হোম রিপেয়ার",
            badgeEn = "Home Repair"
        ),
        BookingListing(
            id = "lst_plumber_clean",
            serviceId = "plumber",
            group = BookingGroup.EDUCATION_HOME,
            titleBn = "প্লাম্বার ও ডিপ হোম ক্লিনিং",
            titleEn = "Plumbing & Deep Home Cleaning",
            providerName = "SparkClean Pro",
            locationBn = "ঢাকা সিটি",
            locationEn = "Dhaka City",
            priceDisplayBn = "৳৬৫০ / সার্ভিস",
            priceDisplayEn = "৳650 / service",
            unitPriceBdt = 650L,
            rating = 4.6,
            badgeBn = "পরিচ্ছন্নতা",
            badgeEn = "Home Care"
        )
    )
}
