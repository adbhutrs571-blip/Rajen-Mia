package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_threads")
data class ChatThreadEntity(
    @PrimaryKey val id: String,
    val ownerUserId: String,
    val title: String,
    val isGroup: Boolean,
    val isOnline: Boolean,
    val isBlocked: Boolean = false,
    val isReported: Boolean = false,
    val lastMessage: String,
    val unreadCount: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val threadId: String,
    val ownerUserId: String,
    val senderName: String,
    val isFromMe: Boolean,
    val text: String,
    val attachmentType: String = "TEXT", // TEXT, IMAGE, PDF, VOICE, STICKER
    val replyToText: String? = null,
    val isEdited: Boolean = false,
    val deliveryStatus: String = "SEEN", // SENT, DELIVERED, SEEN
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "call_logs")
data class CallLogEntity(
    @PrimaryKey val id: String,
    val ownerUserId: String,
    val peerName: String,
    val callType: String, // AUDIO, VIDEO, GROUP_VIDEO
    val status: String, // SANDBOX_ENDED, MISSED, REJECTED
    val durationSec: Int,
    val networkQuality: String = "HD • Good",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "social_posts")
data class SocialPostEntity(
    @PrimaryKey val id: String,
    val authorName: String,
    val authorHandle: String,
    val content: String,
    val hashtag: String,
    val communityName: String,
    val postType: String = "POST", // POST, SHORT, LIVE
    val likesCount: Int = 0,
    val isLikedByMe: Boolean = false,
    val isFollowingAuthor: Boolean = false,
    val viewerCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "social_comments")
data class SocialCommentEntity(
    @PrimaryKey val id: String,
    val postId: String,
    val authorName: String,
    val text: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "market_orders")
data class MarketOrderEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val orderRef: String,
    val itemsSummary: String,
    val itemCount: Int,
    val totalAmountBdt: Long,
    val paymentGateway: String,
    val deliveryAddress: String,
    val status: String, // PENDING_VERIFICATION, SANDBOX_CONFIRMED, SHIPPED_SANDBOX, RETURN_REQUESTED
    val verificationCode: String = "1234",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "business_listings")
data class BusinessListingEntity(
    @PrimaryKey val id: String,
    val ownerUserId: String,
    val businessName: String,
    val country: String,
    val itemTitle: String,
    val category: String,
    val priceBdt: Long,
    val isVerified: Boolean = false,
    val ordersHandled: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "earning_ledger")
data class EarningLedgerEntity(
    @PrimaryKey val id: String,
    val ownerUserId: String,
    val streamId: String, // booking_commission, marketplace_commission, business_subscription, ads_revenue, premium_listing, affiliate, premium_ai, creator_promo
    val title: String,
    val grossAmountBdt: Long,
    val netCommissionBdt: Long,
    val expenseOrRefundBdt: Long = 0L,
    val status: String, // PENDING_VERIFICATION, VERIFIED_SANDBOX, REFUNDED
    val gatewayName: String,
    val periodBucket: String = "TODAY", // TODAY, WEEK, MONTH, YEAR
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_reminders")
data class ReminderEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val dateLabel: String,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "support_tickets")
data class SupportTicketEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val subject: String,
    val message: String,
    val status: String = "OPEN_REVIEW",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "calendar_events")
data class CalendarEventEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val category: String, // ALARM, BIRTHDAY, ISLAMIC, IMPORTANT, REMINDER
    val year: Int,
    val month: Int, // 1..12
    val day: Int,   // 1..31
    val hour24: Int = 8,
    val minute: Int = 0,
    val notifyEnabled: Boolean = true,
    val isRecurringYearly: Boolean = false,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "fasting_logs")
data class FastingLogEntity(
    @PrimaryKey val id: String, // "${userId}_${hijriYear}_${ramadanDay}"
    val userId: String,
    val hijriYear: Int,
    val ramadanDay: Int,
    val isFasted: Boolean,
    val updatedAt: Long = System.currentTimeMillis()
)

