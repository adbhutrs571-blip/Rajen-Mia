package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.i18n.AppLanguage
import com.example.core.model.ExtendedCatalog
import com.example.data.local.BookingEntity
import com.example.data.local.BusinessListingEntity
import com.example.data.local.CallLogEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatThreadEntity
import com.example.data.local.EarningLedgerEntity
import com.example.data.local.MarketOrderEntity
import com.example.data.local.RajDatabase
import com.example.data.local.ReminderEntity
import com.example.data.local.SocialCommentEntity
import com.example.data.local.SocialPostEntity
import com.example.data.local.SupportTicketEntity
import com.example.data.repository.SuperAppEcosystemRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ActiveSandboxCall(
    val peerName: String,
    val callType: String, // AUDIO, VIDEO, GROUP_VIDEO
    val isIncomingPending: Boolean = false,
    val isConnected: Boolean = false,
    val isMuted: Boolean = false,
    val isSpeakerOn: Boolean = false,
    val isFrontCamera: Boolean = true,
    val connectedAtMillis: Long = System.currentTimeMillis()
)

@OptIn(ExperimentalCoroutinesApi::class)
class EcosystemViewModel(
    private val repository: SuperAppEcosystemRepository,
    private val userId: String,
    initialUserName: String
) : ViewModel() {

    private var currentUserName: String = initialUserName
    private var currentLanguage: AppLanguage = AppLanguage.BENGALI

    private val isBn: Boolean
        get() = currentLanguage == AppLanguage.BENGALI

    private fun localized(bn: String, en: String): String = if (isBn) bn else en

    val threads: StateFlow<List<ChatThreadEntity>> = repository.observeThreads(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    private val _selectedThreadId = MutableStateFlow<String?>(null)
    val selectedThreadId: StateFlow<String?> = _selectedThreadId.asStateFlow()

    val messages: StateFlow<List<ChatMessageEntity>> = _selectedThreadId
        .flatMapLatest { threadId ->
            if (threadId.isNullOrBlank()) flowOf(emptyList()) else repository.observeMessages(threadId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val callLogs: StateFlow<List<CallLogEntity>> = repository.observeCalls(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    private val _activeCall = MutableStateFlow<ActiveSandboxCall?>(null)
    val activeCall: StateFlow<ActiveSandboxCall?> = _activeCall.asStateFlow()

    val posts: StateFlow<List<SocialPostEntity>> = repository.observePosts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val comments: StateFlow<List<SocialCommentEntity>> = repository.observeComments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    private val _cart = MutableStateFlow<Map<String, Int>>(emptyMap())
    val cart: StateFlow<Map<String, Int>> = _cart.asStateFlow()

    val orders: StateFlow<List<MarketOrderEntity>> = repository.observeOrders(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val businesses: StateFlow<List<BusinessListingEntity>> = repository.observeBusinesses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val ledgerEntries: StateFlow<List<EarningLedgerEntity>> = repository.observeLedger(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val reminders: StateFlow<List<ReminderEntity>> = repository.observeReminders(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val supportTickets: StateFlow<List<SupportTicketEntity>> = repository.observeTickets(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeededForUser(userId, initialUserName)
        }
    }

    fun syncUserContext(userName: String, language: AppLanguage) {
        if (userName.isNotBlank()) {
            currentUserName = userName
        }
        currentLanguage = language
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun postFeedback(message: String) {
        _feedbackMessage.value = message
    }

    // --- Messenger ---
    fun selectThread(threadId: String?) {
        _selectedThreadId.value = threadId
    }

    fun sendMessage(
        threadId: String,
        text: String,
        attachmentType: String = "TEXT",
        replyToText: String? = null
    ) {
        viewModelScope.launch {
            repository.sendMessage(
                threadId = threadId,
                userId = userId,
                senderName = currentUserName,
                text = text,
                attachmentType = attachmentType,
                replyToText = replyToText
            )
        }
    }

    fun forwardMessage(targetThreadId: String, originalText: String) {
        viewModelScope.launch {
            repository.sendMessage(
                threadId = targetThreadId,
                userId = userId,
                senderName = currentUserName,
                text = "↪ $originalText",
                attachmentType = "TEXT"
            )
            _feedbackMessage.value = localized("মেসেজ ফরোয়ার্ড করা হয়েছে।", "Message forwarded.")
        }
    }

    fun editMessage(messageId: String, newText: String) {
        viewModelScope.launch {
            repository.editMessage(messageId, newText)
        }
    }

    fun deleteMessage(messageId: String) {
        viewModelScope.launch {
            repository.deleteMessage(messageId)
        }
    }

    fun toggleBlockThread(threadId: String, blocked: Boolean) {
        viewModelScope.launch {
            repository.toggleBlockThread(threadId, blocked)
            _feedbackMessage.value = if (blocked) {
                localized("কথোপকথন ব্লক করা হয়েছে।", "Conversation blocked.")
            } else {
                localized("কথোপকথন আনব্লক করা হয়েছে।", "Conversation unblocked.")
            }
        }
    }

    fun reportThread(threadId: String) {
        viewModelScope.launch {
            repository.reportThread(threadId)
            _feedbackMessage.value = localized(
                "রিপোর্ট পর্যালোচনার জন্য জমা হয়েছে।",
                "Report submitted for review."
            )
        }
    }

    // --- Audio & Video Calls ---
    fun startSandboxCall(peerName: String, callType: String) {
        _activeCall.value = ActiveSandboxCall(
            peerName = peerName,
            callType = callType,
            isIncomingPending = false,
            isConnected = true,
            isSpeakerOn = callType != "AUDIO",
            connectedAtMillis = System.currentTimeMillis()
        )
    }

    fun simulateIncomingCall(peerName: String = "Dr. Tanvir Desk", callType: String = "VIDEO") {
        _activeCall.value = ActiveSandboxCall(
            peerName = peerName,
            callType = callType,
            isIncomingPending = true,
            isConnected = false,
            isSpeakerOn = true
        )
    }

    fun acceptIncomingCall() {
        val current = _activeCall.value ?: return
        _activeCall.value = current.copy(
            isIncomingPending = false,
            isConnected = true,
            connectedAtMillis = System.currentTimeMillis()
        )
    }

    fun rejectIncomingCall() {
        val current = _activeCall.value ?: return
        _activeCall.value = null
        viewModelScope.launch {
            repository.logCall(userId, current.peerName, current.callType, "REJECTED", 0)
        }
    }

    fun toggleCallMute() {
        val current = _activeCall.value ?: return
        _activeCall.value = current.copy(isMuted = !current.isMuted)
    }

    fun toggleCallSpeaker() {
        val current = _activeCall.value ?: return
        _activeCall.value = current.copy(isSpeakerOn = !current.isSpeakerOn)
    }

    fun flipCallCamera() {
        val current = _activeCall.value ?: return
        _activeCall.value = current.copy(isFrontCamera = !current.isFrontCamera)
    }

    fun endActiveCall() {
        val current = _activeCall.value ?: return
        _activeCall.value = null
        val elapsedSec = if (current.isConnected) {
            ((System.currentTimeMillis() - current.connectedAtMillis) / 1000L).toInt().coerceAtLeast(1)
        } else 0
        val status = if (current.isIncomingPending) "MISSED" else "SANDBOX_ENDED"
        viewModelScope.launch {
            repository.logCall(userId, current.peerName, current.callType, status, elapsedSec)
        }
    }

    fun logMissedSandboxCall(peerName: String, callType: String) {
        viewModelScope.launch {
            repository.logCall(userId, peerName, callType, "MISSED", 0)
        }
    }

    // --- Social, Shorts & Live ---
    fun createPost(content: String, hashtag: String, communityName: String, postType: String) {
        viewModelScope.launch {
            repository.createPost(currentUserName, content, hashtag, communityName, postType)
            _feedbackMessage.value = localized(
                "পোস্ট সফলভাবে প্রকাশিত হয়েছে (লোকাল)।",
                "Post published locally."
            )
        }
    }

    fun toggleLike(post: SocialPostEntity) {
        viewModelScope.launch { repository.toggleLike(post) }
    }

    fun toggleFollow(post: SocialPostEntity) {
        viewModelScope.launch { repository.toggleFollow(post) }
    }

    fun addComment(postId: String, text: String) {
        viewModelScope.launch { repository.addComment(postId, currentUserName, text) }
    }

    // --- Marketplace & Cart ---
    fun addToCart(productId: String) {
        val current = _cart.value.toMutableMap()
        current[productId] = (current[productId] ?: 0) + 1
        _cart.value = current
    }

    fun updateCartQuantity(productId: String, delta: Int) {
        val current = _cart.value.toMutableMap()
        val next = (current[productId] ?: 0) + delta
        if (next <= 0) current.remove(productId) else current[productId] = next
        _cart.value = current
    }

    fun placeOrder(paymentGateway: String, deliveryAddress: String, onPlaced: () -> Unit = {}) {
        val currentCart = _cart.value
        if (currentCart.isEmpty()) return
        val itemsList = currentCart.entries.mapNotNull { (pid, qty) ->
            ExtendedCatalog.marketProducts.firstOrNull { it.id == pid }?.let { it to qty }
        }
        if (itemsList.isEmpty()) return

        val summary = itemsList.joinToString(", ") { (p, q) ->
            val title = if (isBn) p.titleBn else p.titleEn
            "$title x$q"
        }
        val totalQty = itemsList.sumOf { it.second }
        val totalAmount = itemsList.sumOf { (p, q) -> p.priceBdt * q }

        viewModelScope.launch {
            val result = repository.placeMarketplaceOrder(
                userId = userId,
                itemsSummary = summary,
                itemCount = totalQty,
                totalAmountBdt = totalAmount,
                paymentGateway = paymentGateway,
                deliveryAddress = deliveryAddress
            )
            result.fold(
                onSuccess = {
                    _cart.value = emptyMap()
                    _feedbackMessage.value = localized(
                        "অর্ডার জমা হয়েছে! এবার OTP 1234 দিয়ে যাচাই করুন।",
                        "Order placed! Verify with Sandbox OTP 1234."
                    )
                    onPlaced()
                },
                onFailure = {
                    _feedbackMessage.value = localized(
                        "অনুগ্রহ করে ডেলিভারি ঠিকানা ও পণ্যের তথ্য দিন।",
                        "Please complete order and delivery details."
                    )
                }
            )
        }
    }

    fun verifyMarketplaceOrder(orderId: String, code: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.verifyMarketplaceOrder(userId, orderId, code)
            result.fold(
                onSuccess = {
                    _feedbackMessage.value = localized(
                        "অর্ডার যাচাইকৃত হয়েছে এবং ৬% কমিশন যোগ হয়েছে।",
                        "Order verified and 6% commission credited."
                    )
                    onSuccess()
                },
                onFailure = {
                    _feedbackMessage.value = localized(
                        "ভুল কোড! স্যান্ডবক্স ডেমো কোড 1234 ব্যবহার করুন।",
                        "Invalid OTP (Use Sandbox code 1234)."
                    )
                }
            )
        }
    }

    fun requestOrderRefund(orderId: String) {
        viewModelScope.launch {
            repository.requestOrderRefund(userId, orderId)
            _feedbackMessage.value = localized(
                "রিটার্ন ও রিফান্ড অনুরোধ রেকর্ড হয়েছে।",
                "Return & refund request logged."
            )
        }
    }

    // --- Business & Admin ---
    fun registerBusiness(
        businessName: String,
        country: String,
        itemTitle: String,
        category: String,
        priceBdt: Long
    ) {
        viewModelScope.launch {
            repository.registerBusinessListing(userId, businessName, country, itemTitle, category, priceBdt)
            _feedbackMessage.value = localized(
                "ব্যবসা তালিকাভুক্ত হয়েছে (অ্যাডমিন যাচাই কিউতে)।",
                "Business listed in verification queue."
            )
        }
    }

    fun setBusinessVerified(listingId: String, verified: Boolean) {
        viewModelScope.launch {
            repository.setBusinessVerified(listingId, verified)
            _feedbackMessage.value = if (verified) {
                localized("ব্যবসা ভেরিফায়েড করা হয়েছে।", "Business verified.")
            } else {
                localized("ব্যবসার ভেরিফিকেশন স্থগিত করা হয়েছে।", "Business verification revoked.")
            }
        }
    }

    // --- Owner Earning Center ---
    fun recordSandboxEarningEvent(
        streamId: String,
        title: String,
        grossAmountBdt: Long,
        commissionRatePercent: Int,
        gatewayName: String,
        verifyNow: Boolean
    ) {
        viewModelScope.launch {
            repository.recordSandboxEarningEvent(
                ownerUserId = userId,
                streamId = streamId,
                title = title,
                grossAmountBdt = grossAmountBdt,
                commissionRatePercent = commissionRatePercent,
                gatewayName = gatewayName,
                verifyNow = verifyNow
            )
            _feedbackMessage.value = if (verifyNow) {
                localized("যাচাইকৃত স্যান্ডবক্স আয় যোগ হয়েছে।", "Verified sandbox earning logged.")
            } else {
                localized("অপেক্ষমাণ এন্ট্রি যোগ হয়েছে।", "Pending verification entry logged.")
            }
        }
    }

    fun recordPendingBookingCommission(booking: BookingEntity) {
        viewModelScope.launch {
            repository.recordPendingBookingCommission(userId, booking)
        }
    }

    fun recordVerifiedBookingCommission(booking: BookingEntity) {
        viewModelScope.launch {
            repository.verifyBookingCommission(userId, booking)
        }
    }

    fun cancelBookingCommission(bookingId: String) {
        viewModelScope.launch {
            repository.cancelBookingCommission(userId, bookingId)
        }
    }

    fun verifyLedgerEntry(entryId: String) {
        viewModelScope.launch {
            repository.verifyLedgerEntry(userId, entryId)
            _feedbackMessage.value = localized("আয়ের এন্ট্রি যাচাইকৃত হয়েছে।", "Ledger entry verified.")
        }
    }

    fun refundLedgerEntry(entryId: String) {
        viewModelScope.launch {
            repository.refundLedgerEntry(userId, entryId)
            _feedbackMessage.value = localized("রিফান্ড হিসেবে চিহ্নিত হয়েছে।", "Marked as refunded.")
        }
    }

    // --- Extra Tools ---
    fun addReminder(title: String, dateLabel: String) {
        viewModelScope.launch {
            repository.addReminder(userId, title, dateLabel)
            _feedbackMessage.value = localized("রিমাইন্ডার সংরক্ষিত হয়েছে।", "Reminder saved.")
        }
    }

    fun toggleReminder(id: String, completed: Boolean) {
        viewModelScope.launch { repository.toggleReminder(id, completed) }
    }

    fun submitSupportTicket(subject: String, message: String) {
        viewModelScope.launch {
            repository.submitSupportTicket(userId, subject, message)
            _feedbackMessage.value = localized("সাপোর্ট টিকেট জমা হয়েছে।", "Support ticket submitted.")
        }
    }

    companion object {
        fun factory(
            context: Context,
            userId: String,
            userName: String
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val db = RajDatabase.getInstance(context.applicationContext)
                EcosystemViewModel(
                    repository = SuperAppEcosystemRepository(
                        messengerDao = db.messengerDao(),
                        socialDao = db.socialDao(),
                        commerceDao = db.commerceDao(),
                        toolsDao = db.toolsDao()
                    ),
                    userId = userId,
                    initialUserName = userName
                )
            }
        }
    }
}
