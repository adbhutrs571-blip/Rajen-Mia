package com.example.data.repository

import com.example.data.local.BookingEntity
import com.example.data.local.BusinessListingEntity
import com.example.data.local.CallLogEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatThreadEntity
import com.example.data.local.CommerceDao
import com.example.data.local.EarningLedgerEntity
import com.example.data.local.MarketOrderEntity
import com.example.data.local.MessengerDao
import com.example.data.local.ReminderEntity
import com.example.data.local.SocialCommentEntity
import com.example.data.local.SocialDao
import com.example.data.local.SocialPostEntity
import com.example.data.local.SupportTicketEntity
import com.example.data.local.ToolsDao
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class SuperAppEcosystemRepository(
    private val messengerDao: MessengerDao,
    private val socialDao: SocialDao,
    private val commerceDao: CommerceDao,
    private val toolsDao: ToolsDao
) {
    fun observeThreads(userId: String): Flow<List<ChatThreadEntity>> = messengerDao.observeThreads(userId)
    fun observeMessages(threadId: String): Flow<List<ChatMessageEntity>> = messengerDao.observeMessages(threadId)
    fun observeCalls(userId: String): Flow<List<CallLogEntity>> = messengerDao.observeCalls(userId)

    fun observePosts(): Flow<List<SocialPostEntity>> = socialDao.observeAllPosts()
    fun observeComments(): Flow<List<SocialCommentEntity>> = socialDao.observeAllComments()

    fun observeOrders(userId: String): Flow<List<MarketOrderEntity>> = commerceDao.observeOrders(userId)
    fun observeBusinesses(): Flow<List<BusinessListingEntity>> = commerceDao.observeBusinessListings()
    fun observeLedger(userId: String): Flow<List<EarningLedgerEntity>> = commerceDao.observeLedger(userId)

    fun observeReminders(userId: String): Flow<List<ReminderEntity>> = toolsDao.observeReminders(userId)
    fun observeTickets(userId: String): Flow<List<SupportTicketEntity>> = toolsDao.observeTickets(userId)

    suspend fun ensureSeededForUser(userId: String, userName: String) {
        if (userId.isBlank()) return
        if (messengerDao.countThreads(userId) == 0) {
            val t1 = "thr_${userId}_1"
            val t2 = "thr_${userId}_2"
            val t3 = "thr_${userId}_3"
            messengerDao.insertThreads(
                listOf(
                    ChatThreadEntity(
                        id = t1,
                        ownerUserId = userId,
                        title = "RAJ Support & Concierge",
                        isGroup = false,
                        isOnline = true,
                        lastMessage = "স্বাগতম! আপনার বুকিং বা পেমেন্ট সহায়তায় আমি আছি।"
                    ),
                    ChatThreadEntity(
                        id = t2,
                        ownerUserId = userId,
                        title = "Dhaka Business Network (Group)",
                        isGroup = true,
                        isOnline = true,
                        lastMessage = "নতুন প্রোমো কোড RAJULTRA10 এখন লাইভ প্রিভিউতে!"
                    ),
                    ChatThreadEntity(
                        id = t3,
                        ownerUserId = userId,
                        title = "Dr. Tanvir Desk",
                        isGroup = false,
                        isOnline = false,
                        lastMessage = "আপনার স্যান্ডবক্স অ্যাপয়েন্টমেন্ট রিমাইন্ডার সেট আছে।"
                    )
                )
            )
            messengerDao.insertMessages(
                listOf(
                    ChatMessageEntity(
                        id = UUID.randomUUID().toString(),
                        threadId = t1,
                        ownerUserId = userId,
                        senderName = "RAJ Support",
                        isFromMe = false,
                        text = "স্বাগতম $userName! এখানে আপনি রিপ্লাই, ফরোয়ার্ড, এডিট, ডিলিট ও ফাইল সিমুলেশন টেস্ট করতে পারবেন।"
                    ),
                    ChatMessageEntity(
                        id = UUID.randomUUID().toString(),
                        threadId = t2,
                        ownerUserId = userId,
                        senderName = "Amina Rahman",
                        isFromMe = false,
                        text = "নতুন প্রোমো কোড RAJULTRA10 এখন স্যান্ডবক্স মার্কেটপ্লেসে ব্যবহার করা যাচ্ছে!"
                    )
                )
            )
        }

        if (socialDao.countPosts() == 0) {
            socialDao.insertPosts(
                listOf(
                    SocialPostEntity(
                        id = "post_1",
                        authorName = "RAJ Travel Club",
                        authorHandle = "@rajtravel",
                        content = "কক্সবাজার ও সিলেট উইকএন্ড ট্যুর স্যান্ডবক্স বুকিং এখন Global Booking-এ!",
                        hashtag = "#CoxsBazar",
                        communityName = "Global Travelers",
                        postType = "POST",
                        likesCount = 48
                    ),
                    SocialPostEntity(
                        id = "short_1",
                        authorName = "Tech Creator BD",
                        authorHandle = "@techbd",
                        content = "৩০ সেকেন্ডে RAJ BOOKING ULTRA-তে কীভাবে স্মার্ট আয় ট্র্যাক করবেন!",
                        hashtag = "#RajShorts",
                        communityName = "Creator Hub",
                        postType = "SHORT",
                        likesCount = 124,
                        viewerCount = 1420
                    ),
                    SocialPostEntity(
                        id = "live_1",
                        authorName = "Dhaka Food & Mart Live",
                        authorHandle = "@foodlive",
                        content = "লাইভ স্যান্ডবক্স শপিং প্রিভিউ — খাঁটি মধু ও গ্যাজেট অফার!",
                        hashtag = "#RajLive",
                        communityName = "Marketplace Live",
                        postType = "LIVE",
                        likesCount = 86,
                        viewerCount = 312
                    )
                )
            )
        }

        if (commerceDao.countBusinessListings() == 0) {
            commerceDao.insertBusinessListings(
                listOf(
                    BusinessListingEntity(
                        id = "biz_1",
                        ownerUserId = userId,
                        businessName = "Royal Stays & Tours",
                        country = "Bangladesh",
                        itemTitle = "Cox's Bazar Resort Deluxe Package",
                        category = "Global Booking",
                        priceBdt = 6500L,
                        isVerified = true,
                        ordersHandled = 14
                    ),
                    BusinessListingEntity(
                        id = "biz_2",
                        ownerUserId = userId,
                        businessName = "TechZone Express",
                        country = "Bangladesh",
                        itemTitle = "AMOLED Smart Watch Pro",
                        category = "Marketplace",
                        priceBdt = 3490L,
                        isVerified = false,
                        ordersHandled = 5
                    )
                )
            )
        }

        if (commerceDao.countLedger(userId) == 0) {
            // Transparent Sandbox Seed Ledger: shows how the 8 income streams track pending vs verified earnings
            commerceDao.insertLedgerEntries(
                listOf(
                    EarningLedgerEntity(
                        id = "earn_seed_1",
                        ownerUserId = userId,
                        streamId = "booking_commission",
                        title = "Sandbox Booking Commission (8%)",
                        grossAmountBdt = 6500L,
                        netCommissionBdt = 520L,
                        status = "PENDING_VERIFICATION",
                        gatewayName = "bKash Sandbox",
                        periodBucket = "TODAY"
                    ),
                    EarningLedgerEntity(
                        id = "earn_seed_2",
                        ownerUserId = userId,
                        streamId = "business_subscription",
                        title = "Merchant Pro Subscription (Demo)",
                        grossAmountBdt = 1500L,
                        netCommissionBdt = 1500L,
                        status = "VERIFIED_SANDBOX",
                        gatewayName = "Visa Sandbox",
                        periodBucket = "MONTH"
                    ),
                    EarningLedgerEntity(
                        id = "earn_seed_3",
                        ownerUserId = userId,
                        streamId = "affiliate",
                        title = "Affiliate Partner Referral (5%)",
                        grossAmountBdt = 4000L,
                        netCommissionBdt = 200L,
                        status = "VERIFIED_SANDBOX",
                        gatewayName = "Nagad Sandbox",
                        periodBucket = "WEEK"
                    )
                )
            )
        }
    }

    suspend fun sendMessage(
        threadId: String,
        userId: String,
        senderName: String,
        text: String,
        attachmentType: String = "TEXT",
        replyToText: String? = null
    ) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val now = System.currentTimeMillis()
        messengerDao.insertMessage(
            ChatMessageEntity(
                id = UUID.randomUUID().toString(),
                threadId = threadId,
                ownerUserId = userId,
                senderName = senderName,
                isFromMe = true,
                text = clean,
                attachmentType = attachmentType,
                replyToText = replyToText,
                deliveryStatus = "DELIVERED",
                createdAt = now
            )
        )
        messengerDao.updateThreadPreview(threadId, clean, now)
    }

    suspend fun editMessage(messageId: String, newText: String) {
        val clean = newText.trim()
        if (clean.isNotEmpty()) {
            messengerDao.editMessage(messageId, clean)
        }
    }

    suspend fun deleteMessage(messageId: String) {
        messengerDao.deleteMessage(messageId)
    }

    suspend fun toggleBlockThread(threadId: String, blocked: Boolean) {
        messengerDao.setBlocked(threadId, blocked)
    }

    suspend fun reportThread(threadId: String) {
        messengerDao.markReported(threadId)
    }

    suspend fun logCall(
        userId: String,
        peerName: String,
        callType: String,
        status: String,
        durationSec: Int
    ) {
        messengerDao.insertCall(
            CallLogEntity(
                id = UUID.randomUUID().toString(),
                ownerUserId = userId,
                peerName = peerName,
                callType = callType,
                status = status,
                durationSec = durationSec
            )
        )
    }

    suspend fun createPost(
        authorName: String,
        content: String,
        hashtag: String,
        communityName: String,
        postType: String
    ) {
        val clean = content.trim()
        if (clean.isEmpty()) return
        val handle = "@" + authorName.lowercase().replace(" ", "").take(12).ifEmpty { "rajmember" }
        socialDao.insertPost(
            SocialPostEntity(
                id = UUID.randomUUID().toString(),
                authorName = authorName,
                authorHandle = handle,
                content = clean,
                hashtag = hashtag.ifBlank { "#RajUltra" },
                communityName = communityName.ifBlank { "Global Feed" },
                postType = postType,
                likesCount = 1,
                isLikedByMe = true,
                viewerCount = if (postType == "LIVE") 1 else 0
            )
        )
    }

    suspend fun toggleLike(post: SocialPostEntity) {
        val nextLiked = !post.isLikedByMe
        val nextCount = if (nextLiked) post.likesCount + 1 else (post.likesCount - 1).coerceAtLeast(0)
        socialDao.updateLike(post.id, nextCount, nextLiked)
    }

    suspend fun toggleFollow(post: SocialPostEntity) {
        socialDao.updateFollow(post.authorHandle, !post.isFollowingAuthor)
    }

    suspend fun addComment(postId: String, authorName: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        socialDao.insertComment(
            SocialCommentEntity(
                id = UUID.randomUUID().toString(),
                postId = postId,
                authorName = authorName,
                text = clean
            )
        )
    }

    suspend fun placeMarketplaceOrder(
        userId: String,
        itemsSummary: String,
        itemCount: Int,
        totalAmountBdt: Long,
        paymentGateway: String,
        deliveryAddress: String
    ): Result<MarketOrderEntity> {
        if (userId.isBlank() || itemCount <= 0 || deliveryAddress.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid order details"))
        }
        return try {
            val id = UUID.randomUUID().toString()
            val ref = "ORD-${id.take(6).uppercase()}"
            val order = MarketOrderEntity(
                id = id,
                userId = userId,
                orderRef = ref,
                itemsSummary = itemsSummary,
                itemCount = itemCount,
                totalAmountBdt = totalAmountBdt,
                paymentGateway = paymentGateway,
                deliveryAddress = deliveryAddress.trim(),
                status = "PENDING_VERIFICATION"
            )
            commerceDao.insertOrder(order)
            // Also record pending commission in Owner Earning Ledger
            val commission = (totalAmountBdt * 6L) / 100L
            commerceDao.insertLedgerEntry(
                EarningLedgerEntity(
                    id = "earn_$id",
                    ownerUserId = userId,
                    streamId = "marketplace_commission",
                    title = "Marketplace Order $ref (6%)",
                    grossAmountBdt = totalAmountBdt,
                    netCommissionBdt = commission,
                    status = "PENDING_VERIFICATION",
                    gatewayName = paymentGateway,
                    periodBucket = "TODAY"
                )
            )
            Result.success(order)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun verifyMarketplaceOrder(userId: String, orderId: String, code: String): Result<Unit> {
        val order = commerceDao.getOrderById(orderId, userId)
            ?: return Result.failure(IllegalStateException("Order not found"))
        if (order.status == "RETURN_REQUESTED") {
            return Result.failure(IllegalStateException("Order has been returned/refunded"))
        }
        if (order.status == "SANDBOX_CONFIRMED") {
            return Result.success(Unit)
        }
        if (code.trim() != order.verificationCode) {
            return Result.failure(IllegalArgumentException("Invalid OTP (Sandbox: 1234)"))
        }
        commerceDao.updateOrderStatus(orderId, userId, "SANDBOX_CONFIRMED")
        commerceDao.updateLedgerStatus("earn_$orderId", userId, "VERIFIED_SANDBOX")
        return Result.success(Unit)
    }

    suspend fun requestOrderRefund(userId: String, orderId: String) {
        commerceDao.updateOrderStatus(orderId, userId, "RETURN_REQUESTED")
        commerceDao.updateLedgerStatus("earn_$orderId", userId, "REFUNDED")
    }

    suspend fun registerBusinessListing(
        ownerUserId: String,
        businessName: String,
        country: String,
        itemTitle: String,
        category: String,
        priceBdt: Long
    ) {
        if (businessName.isBlank() || itemTitle.isBlank()) return
        commerceDao.insertBusinessListing(
            BusinessListingEntity(
                id = UUID.randomUUID().toString(),
                ownerUserId = ownerUserId,
                businessName = businessName.trim(),
                country = country.trim().ifEmpty { "Bangladesh" },
                itemTitle = itemTitle.trim(),
                category = category,
                priceBdt = priceBdt.coerceAtLeast(100L),
                isVerified = false
            )
        )
    }

    suspend fun setBusinessVerified(listingId: String, verified: Boolean) {
        commerceDao.setBusinessVerified(listingId, verified)
    }

    suspend fun recordSandboxEarningEvent(
        ownerUserId: String,
        streamId: String,
        title: String,
        grossAmountBdt: Long,
        commissionRatePercent: Int,
        gatewayName: String,
        verifyNow: Boolean
    ) {
        val net = (grossAmountBdt * commissionRatePercent) / 100L
        commerceDao.insertLedgerEntry(
            EarningLedgerEntity(
                id = UUID.randomUUID().toString(),
                ownerUserId = ownerUserId,
                streamId = streamId,
                title = title,
                grossAmountBdt = grossAmountBdt,
                netCommissionBdt = net,
                status = if (verifyNow) "VERIFIED_SANDBOX" else "PENDING_VERIFICATION",
                gatewayName = gatewayName,
                periodBucket = "TODAY"
            )
        )
    }

    suspend fun recordPendingBookingCommission(ownerUserId: String, booking: BookingEntity) {
        val commission = (booking.totalAmountBdt * 8L) / 100L
        commerceDao.insertLedgerEntry(
            EarningLedgerEntity(
                id = "earn_bk_${booking.id}",
                ownerUserId = ownerUserId,
                streamId = "booking_commission",
                title = "Booking ${booking.referenceCode} (8%)",
                grossAmountBdt = booking.totalAmountBdt,
                netCommissionBdt = commission,
                status = "PENDING_VERIFICATION",
                gatewayName = booking.paymentMode,
                periodBucket = "TODAY"
            )
        )
    }

    suspend fun verifyBookingCommission(ownerUserId: String, booking: BookingEntity) {
        val ledgerId = "earn_bk_${booking.id}"
        val commission = (booking.totalAmountBdt * 8L) / 100L
        commerceDao.insertLedgerEntry(
            EarningLedgerEntity(
                id = ledgerId,
                ownerUserId = ownerUserId,
                streamId = "booking_commission",
                title = "Booking ${booking.referenceCode} (8%)",
                grossAmountBdt = booking.totalAmountBdt,
                netCommissionBdt = commission,
                status = "VERIFIED_SANDBOX",
                gatewayName = booking.paymentMode,
                periodBucket = "TODAY"
            )
        )
    }

    suspend fun cancelBookingCommission(ownerUserId: String, bookingId: String) {
        commerceDao.updateLedgerStatus("earn_bk_$bookingId", ownerUserId, "REFUNDED")
    }

    suspend fun verifyLedgerEntry(userId: String, entryId: String) {
        commerceDao.updateLedgerStatus(entryId, userId, "VERIFIED_SANDBOX")
    }

    suspend fun refundLedgerEntry(userId: String, entryId: String) {
        commerceDao.updateLedgerStatus(entryId, userId, "REFUNDED")
    }

    suspend fun addReminder(userId: String, title: String, dateLabel: String) {
        if (title.isBlank()) return
        toolsDao.insertReminder(
            ReminderEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                title = title.trim(),
                dateLabel = dateLabel.ifBlank { "Today" }
            )
        )
    }

    suspend fun toggleReminder(id: String, completed: Boolean) {
        toolsDao.toggleReminder(id, completed)
    }

    suspend fun submitSupportTicket(userId: String, subject: String, message: String) {
        if (subject.isBlank() || message.isBlank()) return
        toolsDao.insertTicket(
            SupportTicketEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                subject = subject.trim(),
                message = message.trim()
            )
        )
    }
}
