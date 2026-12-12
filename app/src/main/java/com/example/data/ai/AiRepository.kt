package com.example.data.ai

import com.example.core.i18n.AppLanguage
import kotlinx.coroutines.delay

data class AiReplyResult(
    val text: String,
    val isSamplePreview: Boolean
)

interface AiRepository {
    suspend fun generateReply(
        prompt: String,
        language: AppLanguage
    ): Result<AiReplyResult>
}

/**
 * Sample Preview implementation used when Firebase AI Logic is not enabled.
 * Clearly labels every output as a sample preview and enforces health/public-info guardrails.
 */
class PlaceholderAiRepository : AiRepository {
    override suspend fun generateReply(
        prompt: String,
        language: AppLanguage
    ): Result<AiReplyResult> {
        delay(450L)
        val trimmed = prompt.trim()
        val lower = trimmed.lowercase()
        val isBn = language == AppLanguage.BENGALI || containsBengali(trimmed)

        val responseBody = when {
            lower.contains("bgb") || lower.contains("বর্ডার গার্ড") || lower.contains("বাংলাদেশ") -> {
                if (isBn) {
                    """
                    [নমুনা প্রিভিউ উত্তর — লাইভ Gemini AI চালু করতে Firebase প্রয়োজন]

                    বর্ডার গার্ড বাংলাদেশ (BGB) বাংলাদেশের সীমান্ত রক্ষাকারী একটি ঐতিহ্যবাহী আধা-সামরিক বাহিনী (প্রতিষ্ঠা: ১৭৯৫ সালে রামগড় লোকাল ব্যাটালিয়ন হিসেবে, পরবর্তীকালে BDR ও ২০১০ সালে BGB নামে পুনর্গঠিত)।
                    • সদর দপ্তর: পিলখানা, ঢাকা।
                    • প্রধান দায়িত্ব: সীমান্ত সুরক্ষা, চোরাচালান প্রতিরোধ ও দুর্যোগকালীন বেসামরিক প্রশাসনকে সহায়তা করা।
                    • নীতি: RAJ AI শুধুমাত্র প্রকাশ্য তথ্য প্রদান করে, কোনো গোপন নিরাপত্তাসংক্রান্ত তথ্য নয়।
                    """.trimIndent()
                } else {
                    """
                    [Sample Preview Response — Live Gemini AI requires Firebase]

                    Border Guard Bangladesh (BGB) is Bangladesh's primary border security force, tracing its origins to 1795 and reorganized as BGB in 2010.
                    • Headquarters: Pilkhana, Dhaka.
                    • Core Mandate: Border protection, anti-smuggling operations, and disaster-response support.
                    • Safety Policy: RAJ AI only provides publicly available information and never shares confidential security data.
                    """.trimIndent()
                }
            }

            lower.contains("স্বাস্থ্য") || lower.contains("পুষ্টি") || lower.contains("ডাক্তার") ||
                lower.contains("health") || lower.contains("nutrition") || lower.contains("doctor") || lower.contains("hydration") -> {
                if (isBn) {
                    """
                    [নমুনা প্রিভিউ উত্তর — লাইভ Gemini AI চালু করতে Firebase প্রয়োজন]

                    সাধারণ সুস্থতা ও পুষ্টির কিছু প্রাথমিক পরামর্শ:
                    • প্রতিদিন পর্যাপ্ত নিরাপদ পানি পান করুন (সাধারণত প্রাপ্তবয়স্কদের জন্য প্রায় ২–৩ লিটার, আবহাওয়া ও শারীরিক অবস্থাভেদে ভিন্ন হতে পারে)।
                    • সুষম খাদ্যতালিকায় শাকসবজি, মৌসুমি ফল, প্রোটিন এবং পূর্ণ শস্য রাখুন।
                    • নিয়মিত ৭–৮ ঘণ্টা ঘুম ও হালকা ব্যায়াম শরীর সুস্থ রাখতে সাহায্য করে।

                    ⚠️ সতর্কতা: RAJ AI কোনো ডাক্তার নয় এবং এটি কোনো নিশ্চিত রোগ নির্ণয় বা প্রেসক্রিপশন দেয় না। যেকোনো শারীরিক সমস্যায় নিবন্ধিত চিকিৎসকের পরামর্শ নিন।
                    """.trimIndent()
                } else {
                    """
                    [Sample Preview Response — Live Gemini AI requires Firebase]

                    General daily wellness & nutrition tips:
                    • Stay hydrated throughout the day with clean water (needs vary by climate and activity).
                    • Balance meals with vegetables, seasonal fruits, lean proteins, and whole grains.
                    • Aim for 7–8 hours of regular sleep and light daily movement.

                    ⚠️ Disclaimer: RAJ AI is not a doctor and does not diagnose conditions or prescribe medication. Always consult a licensed physician for medical advice.
                    """.trimIndent()
                }
            }

            lower.contains("অনুবাদ") || lower.contains("translate") -> {
                if (isBn) {
                    """
                    [নমুনা প্রিভিউ উত্তর — লাইভ Gemini AI চালু করতে Firebase প্রয়োজন]

                    উদাহরণ অনুবাদ:
                    • বাংলা: "একটি নিরাপদ ডিজিটাল যাত্রা শুরু হোক।"
                    • English: "Let a safe digital journey begin."

                    পূর্ণাঙ্গ ও স্বয়ংক্রিয় বহুভাষিক অনুবাদের জন্য Firebase AI Logic (Gemini) সংযোগ সক্রিয় করা প্রয়োজন।
                    """.trimIndent()
                } else {
                    """
                    [Sample Preview Response — Live Gemini AI requires Firebase]

                    Sample Translation:
                    • English: "Welcome to your global digital super app."
                    • বাংলা: "আপনার গ্লোবাল ডিজিটাল সুপার অ্যাপে স্বাগতম।"

                    Enable Firebase AI Logic to unlock full live multilingual Gemini translations.
                    """.trimIndent()
                }
            }

            lower.contains("ব্যবসা") || lower.contains("business") || lower.contains("অ্যাপ") || lower.contains("ai") -> {
                if (isBn) {
                    """
                    [নমুনা প্রিভিউ উত্তর — লাইভ Gemini AI চালু করতে Firebase প্রয়োজন]

                    আপনার প্রশ্নের জন্য প্রাথমিক দিকনির্দেশনা ("$trimmed"):
                    ১. লক্ষ্য ও সমস্যা নির্ধারণ: ব্যবহারকারীর আসল প্রয়োজন সহজ ও দ্রুত সমাধান করুন।
                    ২. ফ্রি টিয়ার ও নিরাপদ আর্কিটেকচার: ধাপে ধাপে মডিউল তৈরি করুন এবং প্রতিটি ফিচার পরীক্ষা করুন।
                    ৩. স্বচ্ছতা: পেইড বা লাইভ সার্ভিস চালু করার আগে ব্যবহারকারীর অনুমতি নিন।

                    লাইভ Gemini উত্তরের জন্য Firebase AI Logic সক্রিয় করুন।
                    """.trimIndent()
                } else {
                    """
                    [Sample Preview Response — Live Gemini AI requires Firebase]

                    Starter guidance for your topic ("$trimmed"):
                    1. Focus on real user needs with fast, accessible workflows.
                    2. Build modularly on the Free Tier and verify each module with automated tests.
                    3. Keep credentials protected and never ship fake confirmations.

                    Enable Firebase AI Logic to connect live Gemini models.
                    """.trimIndent()
                }
            }

            else -> {
                if (isBn) {
                    """
                    [নমুনা প্রিভিউ উত্তর — লাইভ Gemini AI চালু করতে Firebase প্রয়োজন]

                    আপনি জিজ্ঞাসা করেছেন: "$trimmed"

                    RAJ BOOKING ULTRA-এর প্রাথমিক চ্যাট ইন্টারফেসটি সক্রিয়ভাবে কাজ করছে এবং আপনার কথোপকথন স্থানীয় ডেটাবেজে সংরক্ষিত হচ্ছে। লাইভ Gemini AI-এর মাধ্যমে তাৎক্ষণিক উত্তর, ছবি/ডকুমেন্ট বিশ্লেষণ এবং ভয়েস কথোপকথন পেতে Firebase সংযোগ চালু করুন।
                    """.trimIndent()
                } else {
                    """
                    [Sample Preview Response — Live Gemini AI requires Firebase]

                    You asked: "$trimmed"

                    The RAJ BOOKING ULTRA chat interface and local chat history persistence are active. Enable Firebase to connect this interface directly to live Gemini models via Firebase AI Logic.
                    """.trimIndent()
                }
            }
        }

        return Result.success(
            AiReplyResult(
                text = responseBody,
                isSamplePreview = true
            )
        )
    }

    private fun containsBengali(text: String): Boolean =
        text.any { ch -> ch in '\u0980'..'\u09FF' }
}
