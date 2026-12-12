package com.example

import com.example.core.calendar.IslamicCalendarEngine
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.StringsProvider
import com.example.core.model.BookingCatalog
import com.example.core.model.BookingStatus
import com.example.core.model.ExtendedCatalog
import com.example.core.model.MarketCategory
import com.example.core.model.ModuleId
import com.example.core.model.ModuleStatus
import com.example.core.model.SuperAppCatalog
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.BookingDao
import com.example.data.local.BookingEntity
import com.example.data.local.BusinessListingEntity
import com.example.data.local.CallLogEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatThreadEntity
import com.example.data.local.CommerceDao
import com.example.data.local.EarningLedgerEntity
import com.example.data.local.MarketOrderEntity
import com.example.data.local.MessengerDao
import com.example.data.local.PasswordHasher
import com.example.data.local.ReminderEntity
import com.example.data.local.SocialCommentEntity
import com.example.data.local.SocialDao
import com.example.data.local.SocialPostEntity
import com.example.data.local.SupportTicketEntity
import com.example.data.local.ToolsDao
import com.example.data.repository.BookingError
import com.example.data.repository.BookingRepository
import com.example.data.repository.SuperAppEcosystemRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeBookingDao : BookingDao {
    private val items = MutableStateFlow<List<BookingEntity>>(emptyList())

    override fun observeBookingsForUser(userId: String): Flow<List<BookingEntity>> =
        items.map { list -> list.filter { it.userId == userId } }

    override suspend fun getBookingById(bookingId: String, userId: String): BookingEntity? =
        items.value.firstOrNull { it.id == bookingId && it.userId == userId }

    override suspend fun insertBooking(booking: BookingEntity) {
        items.value = listOf(booking) + items.value.filterNot { it.id == booking.id }
    }

    override suspend fun updateStatus(bookingId: String, userId: String, status: String) {
        items.value = items.value.map {
            if (it.id == bookingId && it.userId == userId) it.copy(status = status) else it
        }
    }
}

private class FakeMessengerDao : MessengerDao {
    val threads = MutableStateFlow<List<ChatThreadEntity>>(emptyList())
    val messages = MutableStateFlow<List<ChatMessageEntity>>(emptyList())
    val calls = MutableStateFlow<List<CallLogEntity>>(emptyList())

    override fun observeThreads(userId: String) = threads.map { l -> l.filter { it.ownerUserId == userId } }
    override suspend fun countThreads(userId: String) = threads.value.count { it.ownerUserId == userId }
    override suspend fun insertThreads(threads: List<ChatThreadEntity>) {
        this.threads.value = this.threads.value + threads
    }
    override suspend fun updateThreadPreview(threadId: String, lastMessage: String, updatedAt: Long) {
        threads.value = threads.value.map { if (it.id == threadId) it.copy(lastMessage = lastMessage, updatedAt = updatedAt) else it }
    }
    override suspend fun setBlocked(threadId: String, blocked: Boolean) {
        threads.value = threads.value.map { if (it.id == threadId) it.copy(isBlocked = blocked) else it }
    }
    override suspend fun markReported(threadId: String) {
        threads.value = threads.value.map { if (it.id == threadId) it.copy(isReported = true) else it }
    }
    override fun observeMessages(threadId: String) = messages.map { l -> l.filter { it.threadId == threadId } }
    override suspend fun insertMessage(msg: ChatMessageEntity) {
        messages.value = messages.value + msg
    }
    override suspend fun insertMessages(msgs: List<ChatMessageEntity>) {
        messages.value = messages.value + msgs
    }
    override suspend fun editMessage(messageId: String, newText: String) {
        messages.value = messages.value.map { if (it.id == messageId) it.copy(text = newText, isEdited = true) else it }
    }
    override suspend fun deleteMessage(messageId: String) {
        messages.value = messages.value.filterNot { it.id == messageId }
    }
    override fun observeCalls(userId: String) = calls.map { l -> l.filter { it.ownerUserId == userId } }
    override suspend fun insertCall(call: CallLogEntity) {
        calls.value = listOf(call) + calls.value
    }
}

private class FakeSocialDao : SocialDao {
    val posts = MutableStateFlow<List<SocialPostEntity>>(emptyList())
    val comments = MutableStateFlow<List<SocialCommentEntity>>(emptyList())

    override fun observeAllPosts() = posts
    override suspend fun countPosts() = posts.value.size
    override suspend fun insertPosts(posts: List<SocialPostEntity>) {
        this.posts.value = this.posts.value + posts
    }
    override suspend fun insertPost(post: SocialPostEntity) {
        posts.value = listOf(post) + posts.value
    }
    override suspend fun updateLike(postId: String, likes: Int, liked: Boolean) {
        posts.value = posts.value.map { if (it.id == postId) it.copy(likesCount = likes, isLikedByMe = liked) else it }
    }
    override suspend fun updateFollow(handle: String, following: Boolean) {
        posts.value = posts.value.map { if (it.authorHandle == handle) it.copy(isFollowingAuthor = following) else it }
    }
    override fun observeAllComments() = comments
    override suspend fun insertComment(comment: SocialCommentEntity) {
        comments.value = comments.value + comment
    }
}

private class FakeCommerceDao : CommerceDao {
    val orders = MutableStateFlow<List<MarketOrderEntity>>(emptyList())
    val businesses = MutableStateFlow<List<BusinessListingEntity>>(emptyList())
    val ledger = MutableStateFlow<List<EarningLedgerEntity>>(emptyList())

    override fun observeOrders(userId: String) = orders.map { l -> l.filter { it.userId == userId } }
    override suspend fun getOrderById(orderId: String, userId: String) =
        orders.value.firstOrNull { it.id == orderId && it.userId == userId }
    override suspend fun insertOrder(order: MarketOrderEntity) {
        orders.value = listOf(order) + orders.value
    }
    override suspend fun updateOrderStatus(orderId: String, userId: String, status: String) {
        orders.value = orders.value.map { if (it.id == orderId && it.userId == userId) it.copy(status = status) else it }
    }
    override fun observeBusinessListings() = businesses
    override suspend fun countBusinessListings() = businesses.value.size
    override suspend fun insertBusinessListing(listing: BusinessListingEntity) {
        businesses.value = listOf(listing) + businesses.value
    }
    override suspend fun insertBusinessListings(listings: List<BusinessListingEntity>) {
        businesses.value = this.businesses.value + listings
    }
    override suspend fun setBusinessVerified(listingId: String, verified: Boolean) {
        businesses.value = businesses.value.map { if (it.id == listingId) it.copy(isVerified = verified) else it }
    }
    override fun observeLedger(userId: String) = ledger.map { l -> l.filter { it.ownerUserId == userId } }
    override suspend fun countLedger(userId: String) = ledger.value.count { it.ownerUserId == userId }
    override suspend fun insertLedgerEntry(entry: EarningLedgerEntity) {
        ledger.value = listOf(entry) + ledger.value.filterNot { it.id == entry.id }
    }
    override suspend fun insertLedgerEntries(entries: List<EarningLedgerEntity>) {
        ledger.value = ledger.value + entries
    }
    override suspend fun updateLedgerStatus(entryId: String, userId: String, status: String) {
        ledger.value = ledger.value.map { if (it.id == entryId && it.ownerUserId == userId) it.copy(status = status) else it }
    }
}

private class FakeToolsDao : ToolsDao {
    val reminders = MutableStateFlow<List<ReminderEntity>>(emptyList())
    val tickets = MutableStateFlow<List<SupportTicketEntity>>(emptyList())

    override fun observeReminders(userId: String) = reminders.map { l -> l.filter { it.userId == userId } }
    override suspend fun insertReminder(reminder: ReminderEntity) {
        reminders.value = listOf(reminder) + reminders.value
    }
    override suspend fun toggleReminder(id: String, completed: Boolean) {
        reminders.value = reminders.value.map { if (it.id == id) it.copy(isCompleted = completed) else it }
    }
    override fun observeTickets(userId: String) = tickets.map { l -> l.filter { it.userId == userId } }
    override suspend fun insertTicket(ticket: SupportTicketEntity) {
        tickets.value = listOf(ticket) + tickets.value
    }
}

class ExampleUnitTest {

    @Test
    fun `password hasher generates unique salts and verifies accurately`() {
        val salt1 = PasswordHasher.generateSalt()
        val salt2 = PasswordHasher.generateSalt()
        assertNotEquals(salt1, salt2)

        val hash = PasswordHasher.hashPassword("RajUltra#2026", salt1)
        assertTrue(PasswordHasher.verify("RajUltra#2026", salt1, hash))
        assertFalse(PasswordHasher.verify("WrongPass", salt1, hash))
    }

    @Test
    fun `super app catalog includes all 14 active modules and complete extended catalog`() {
        assertEquals(14, SuperAppCatalog.modules.size)
        assertTrue(SuperAppCatalog.modules.any { it.id == ModuleId.DATE_ISLAMIC_CALENDAR })
        assertTrue(SuperAppCatalog.modules.all { it.status == ModuleStatus.ACTIVE })
        assertEquals(6, SuperAppCatalog.quickBookingCategories.size)
        assertEquals(6, SuperAppCatalog.aiQuickPrompts.size)

        assertEquals(8, ExtendedCatalog.earningStreams.size)
        assertEquals(6, ExtendedCatalog.paymentGateways.size)
        val productCategories = ExtendedCatalog.marketProducts.map { it.category }.toSet()
        listOf(
            MarketCategory.ELECTRONICS,
            MarketCategory.FASHION,
            MarketCategory.SHOES,
            MarketCategory.BEAUTY,
            MarketCategory.GROCERY,
            MarketCategory.FURNITURE,
            MarketCategory.HOME
        ).forEach { cat ->
            assertTrue("Missing market category $cat", cat in productCategories)
        }
    }

    @Test
    fun `booking catalog covers all 32 global booking services and listings`() {
        assertEquals(32, BookingCatalog.serviceTypes.size)
        assertTrue(BookingCatalog.listings.size >= 15)
        val requiredIds = listOf(
            "hotel", "resort", "home", "apartment", "flight", "bus", "train", "launch",
            "taxi", "car_rental", "restaurant", "food_delivery", "doctor", "hospital",
            "diagnostic", "salon", "gym", "cinema", "concert", "sports", "event", "tour",
            "education", "tutor", "home_repair", "electrician", "plumber", "cleaning",
            "property_rent", "wedding", "pet_care", "other"
        )
        val availableIds = BookingCatalog.serviceTypes.map { it.id }.toSet()
        requiredIds.forEach { id ->
            assertTrue("Missing booking service $id", id in availableIds)
        }
    }

    @Test
    fun `booking starts pending and requires valid sandbox otp to confirm`() = runTest {
        val dao = FakeBookingDao()
        val repo = BookingRepository(dao)
        val listing = BookingCatalog.listings.first()

        val createResult = repo.createBookingRequest(
            userId = "user_1",
            listing = listing,
            isBn = true,
            scheduledDate = "2026-12-15",
            scheduledSlot = "10:00 AM",
            quantity = 2,
            customerName = "Rajen Mia",
            customerContact = "01700000000",
            notes = "Sea view room",
            paymentMode = "Sandbox Demo"
        )
        assertTrue(createResult.isSuccess)
        val created = createResult.getOrThrow()
        assertEquals(BookingStatus.PENDING_VERIFICATION.code, created.status)
        assertEquals(listing.unitPriceBdt * 2, created.totalAmountBdt)

        val badOtp = repo.verifySandboxBooking("user_1", created.id, "9999")
        assertTrue(badOtp.isFailure)
        assertTrue(badOtp.exceptionOrNull() is BookingError.InvalidVerificationCode)
        assertEquals(
            BookingStatus.PENDING_VERIFICATION.code,
            dao.observeBookingsForUser("user_1").first().first().status
        )

        val goodOtp = repo.verifySandboxBooking("user_1", created.id, "1234")
        assertTrue(goodOtp.isSuccess)
        assertEquals(
            BookingStatus.SANDBOX_CONFIRMED.code,
            dao.observeBookingsForUser("user_1").first().first().status
        )
    }

    @Test
    fun `cancelled booking cannot be verified afterwards`() = runTest {
        val dao = FakeBookingDao()
        val repo = BookingRepository(dao)
        val listing = BookingCatalog.listings.first()

        val created = repo.createBookingRequest(
            userId = "user_2",
            listing = listing,
            isBn = false,
            scheduledDate = "2026-12-16",
            scheduledSlot = "02:00 PM",
            quantity = 1,
            customerName = "Tester",
            customerContact = "test@example.com",
            notes = "",
            paymentMode = "Sandbox Demo"
        ).getOrThrow()

        assertTrue(repo.cancelBooking("user_2", created.id).isSuccess)
        val verifyAfterCancel = repo.verifySandboxBooking("user_2", created.id, "1234")
        assertTrue(verifyAfterCancel.isFailure)
        assertTrue(verifyAfterCancel.exceptionOrNull() is BookingError.AlreadyCancelled)
    }

    @Test
    fun `marketplace order verification and refund synchronize with owner earning ledger`() = runTest {
        val messengerDao = FakeMessengerDao()
        val socialDao = FakeSocialDao()
        val commerceDao = FakeCommerceDao()
        val toolsDao = FakeToolsDao()
        val repo = SuperAppEcosystemRepository(messengerDao, socialDao, commerceDao, toolsDao)

        repo.ensureSeededForUser("u_owner", "Owner")
        val order = repo.placeMarketplaceOrder(
            userId = "u_owner",
            itemsSummary = "AMOLED Smart Watch Pro x1",
            itemCount = 1,
            totalAmountBdt = 3000L,
            paymentGateway = "bKash",
            deliveryAddress = "Dhaka"
        ).getOrThrow()

        assertEquals("PENDING_VERIFICATION", order.status)
        val pendingLedger = commerceDao.observeLedger("u_owner").first().first { it.id == "earn_${order.id}" }
        assertEquals("PENDING_VERIFICATION", pendingLedger.status)
        assertEquals(180L, pendingLedger.netCommissionBdt) // 6% of 3000

        // Wrong OTP rejected
        assertTrue(repo.verifyMarketplaceOrder("u_owner", order.id, "0000").isFailure)

        // Valid OTP confirms both order and ledger commission
        assertTrue(repo.verifyMarketplaceOrder("u_owner", order.id, "1234").isSuccess)
        val verifiedOrder = commerceDao.getOrderById(order.id, "u_owner")!!
        assertEquals("SANDBOX_CONFIRMED", verifiedOrder.status)
        val verifiedLedger = commerceDao.observeLedger("u_owner").first().first { it.id == "earn_${order.id}" }
        assertEquals("VERIFIED_SANDBOX", verifiedLedger.status)

        // Refund syncs both order and ledger
        repo.requestOrderRefund("u_owner", order.id)
        assertEquals("RETURN_REQUESTED", commerceDao.getOrderById(order.id, "u_owner")!!.status)
        assertEquals("REFUNDED", commerceDao.observeLedger("u_owner").first().first { it.id == "earn_${order.id}" }.status)
    }

    @Test
    fun `messenger, calls, business verification, and tools persist accurately`() = runTest {
        val messengerDao = FakeMessengerDao()
        val socialDao = FakeSocialDao()
        val commerceDao = FakeCommerceDao()
        val toolsDao = FakeToolsDao()
        val repo = SuperAppEcosystemRepository(messengerDao, socialDao, commerceDao, toolsDao)

        repo.ensureSeededForUser("u_1", "Tariq")
        val thread = repo.observeThreads("u_1").first().first()
        repo.sendMessage(thread.id, "u_1", "Tariq", "Hello Raj!", "TEXT", null)
        val msgs = repo.observeMessages(thread.id).first()
        val lastMsg = msgs.last()
        assertEquals("Hello Raj!", lastMsg.text)

        repo.editMessage(lastMsg.id, "Hello Raj Updated!")
        assertTrue(repo.observeMessages(thread.id).first().last().isEdited)

        repo.logCall("u_1", "Dr. Tanvir", "VIDEO", "SANDBOX_ENDED", 42)
        assertEquals(1, repo.observeCalls("u_1").first().size)

        repo.registerBusinessListing("u_1", "Bengal Mart", "Bangladesh", "Organic Tea", "Grocery", 550L)
        val biz = repo.observeBusinesses().first().first { it.businessName == "Bengal Mart" }
        assertFalse(biz.isVerified)
        repo.setBusinessVerified(biz.id, true)
        assertTrue(repo.observeBusinesses().first().first { it.id == biz.id }.isVerified)

        repo.addReminder("u_1", "Pay merchant payout", "Tomorrow")
        val rem = repo.observeReminders("u_1").first().first()
        assertFalse(rem.isCompleted)
        repo.toggleReminder(rem.id, true)
        assertTrue(repo.observeReminders("u_1").first().first().isCompleted)
    }

    @Test
    fun `placeholder ai repository returns labeled sample preview with health disclaimer`() = runTest {
        val repo = PlaceholderAiRepository()
        val result = repo.generateReply("স্বাস্থ্য ও পুষ্টি সম্পর্কে বলো", AppLanguage.BENGALI)
        assertTrue(result.isSuccess)
        val reply = result.getOrThrow()
        assertTrue(reply.isSamplePreview)
        assertTrue(reply.text.contains("Firebase"))
        assertTrue(reply.text.contains("ডাক্তার নয়"))
    }

    @Test
    fun `placeholder ai repository returns public bgb info only`() = runTest {
        val repo = PlaceholderAiRepository()
        val result = repo.generateReply("Share public overview about BGB", AppLanguage.ENGLISH)
        assertTrue(result.isSuccess)
        val reply = result.getOrThrow()
        assertTrue(reply.isSamplePreview)
        assertTrue(reply.text.contains("Border Guard Bangladesh"))
        assertTrue(reply.text.contains("publicly available information"))
    }

    @Test
    fun `returned marketplace order cannot be verified afterwards`() = runTest {
        val messengerDao = FakeMessengerDao()
        val socialDao = FakeSocialDao()
        val commerceDao = FakeCommerceDao()
        val toolsDao = FakeToolsDao()
        val repo = SuperAppEcosystemRepository(messengerDao, socialDao, commerceDao, toolsDao)

        val order = repo.placeMarketplaceOrder(
            userId = "u_buyer",
            itemsSummary = "Studio Wireless Earbuds x1",
            itemCount = 1,
            totalAmountBdt = 2000L,
            paymentGateway = "Nagad",
            deliveryAddress = "Sylhet"
        ).getOrThrow()

        repo.requestOrderRefund("u_buyer", order.id)
        val verifyAfterReturn = repo.verifyMarketplaceOrder("u_buyer", order.id, "1234")
        assertTrue(verifyAfterReturn.isFailure)
        assertEquals("RETURN_REQUESTED", commerceDao.getOrderById(order.id, "u_buyer")!!.status)
        assertEquals("REFUNDED", commerceDao.observeLedger("u_buyer").first().first { it.id == "earn_${order.id}" }.status)
    }

    @Test
    fun `booking commission ledger tracks pending verified and cancelled lifecycle without duplicates`() = runTest {
        val messengerDao = FakeMessengerDao()
        val socialDao = FakeSocialDao()
        val commerceDao = FakeCommerceDao()
        val toolsDao = FakeToolsDao()
        val repo = SuperAppEcosystemRepository(messengerDao, socialDao, commerceDao, toolsDao)
        val bookingDao = FakeBookingDao()
        val bookingRepo = BookingRepository(bookingDao)

        val booking = bookingRepo.createBookingRequest(
            userId = "u_host",
            listing = BookingCatalog.listings.first(),
            isBn = false,
            scheduledDate = "2026-12-20",
            scheduledSlot = "10:00 AM",
            quantity = 1,
            customerName = "Rafi",
            customerContact = "01711111111",
            notes = "",
            paymentMode = "Sandbox Demo"
        ).getOrThrow()

        repo.recordPendingBookingCommission("u_host", booking)
        val expectedLedgerId = "earn_bk_${booking.id}"
        val pendingList = commerceDao.observeLedger("u_host").first().filter { it.id == expectedLedgerId }
        assertEquals(1, pendingList.size)
        assertEquals("PENDING_VERIFICATION", pendingList.first().status)
        assertEquals((booking.totalAmountBdt * 8L) / 100L, pendingList.first().netCommissionBdt)

        repo.verifyBookingCommission("u_host", booking)
        val verifiedList = commerceDao.observeLedger("u_host").first().filter { it.id == expectedLedgerId }
        assertEquals(1, verifiedList.size)
        assertEquals("VERIFIED_SANDBOX", verifiedList.first().status)

        repo.cancelBookingCommission("u_host", booking.id)
        val refundedList = commerceDao.observeLedger("u_host").first().filter { it.id == expectedLedgerId }
        assertEquals(1, refundedList.size)
        assertEquals("REFUNDED", refundedList.first().status)
    }

    @Test
    fun `all 6 languages provide complete localized strings`() {
        val localizedByLang = AppLanguage.entries.associateWith { StringsProvider.get(it) }
        val english = localizedByLang.getValue(AppLanguage.ENGLISH)

        localizedByLang.forEach { (lang, strings) ->
            assertTrue("Empty navHome for $lang", strings.navHome.isNotBlank())
            assertTrue("Empty bookingTitle for $lang", strings.bookingTitle.isNotBlank())
            assertTrue("Empty profileLogout for $lang", strings.profileLogout.isNotBlank())
            assertTrue("Empty aiNoticeBody for $lang", strings.aiNoticeBody.isNotBlank())
            assertTrue("Empty bookingVerifySubmit for $lang", strings.bookingVerifySubmit.isNotBlank())
            if (lang != AppLanguage.ENGLISH) {
                assertNotEquals("navHome not localized for $lang", english.navHome, strings.navHome)
                assertNotEquals("bookingTabMyBookings not localized for $lang", english.bookingTabMyBookings, strings.bookingTabMyBookings)
                assertNotEquals("profileLogout not localized for $lang", english.profileLogout, strings.profileLogout)
            }
        }
    }

    @Test
    fun `bangla calendar calculates revised Bangladesh dates accurately`() {
        val pohelaBoishakh = IslamicCalendarEngine.toBanglaDate(2026, 4, 14)
        assertEquals(1, pohelaBoishakh.day)
        assertEquals(0, pohelaBoishakh.monthIndex)
        assertEquals(1433, pohelaBoishakh.year)

        val victoryDay = IslamicCalendarEngine.toBanglaDate(2026, 12, 16)
        assertEquals(1, victoryDay.day)
        assertEquals(8, victoryDay.monthIndex) // Poush
        assertEquals(1433, victoryDay.year)

        val languageDay = IslamicCalendarEngine.toBanglaDate(2026, 2, 21)
        assertEquals(8, languageDay.day)
        assertEquals(10, languageDay.monthIndex) // Falgun
        assertEquals(1432, languageDay.year)
    }

    @Test
    fun `hijri conversion supports bijective round trip and moon sighting offset`() {
        val sampleDates = listOf(
            Triple(2026, 12, 12),
            Triple(2026, 2, 18),
            Triple(2026, 6, 17),
            Triple(2027, 3, 9)
        )
        sampleDates.forEach { (y, m, d) ->
            val hijri = IslamicCalendarEngine.toHijriDate(y, m, d, offsetDays = 0)
            val back = IslamicCalendarEngine.hijriToGregorian(hijri.year, hijri.month, hijri.day, offsetDays = 0)
            assertEquals(Triple(y, m, d), back)

            val hijriShifted = IslamicCalendarEngine.toHijriDate(y, m, d, offsetDays = -1)
            val backShifted = IslamicCalendarEngine.hijriToGregorian(hijriShifted.year, hijriShifted.month, hijriShifted.day, offsetDays = -1)
            assertEquals(Triple(y, m, d), backShifted)
        }
    }

    @Test
    fun `bangladesh prayer times and 30 day ramadan timetable compute accurately`() {
        val dhaka = IslamicCalendarEngine.cityById("dhaka")
        val sylhet = IslamicCalendarEngine.cityById("sylhet")
        val rajshahi = IslamicCalendarEngine.cityById("rajshahi")

        val dhakaPrayers = IslamicCalendarEngine.calculatePrayerTimes(2026, 12, 12, dhaka)
        assertTrue(dhakaPrayers.sehriEndMin < dhakaPrayers.fajrMin)
        assertTrue(dhakaPrayers.fajrMin < dhakaPrayers.sunriseMin)
        assertTrue(dhakaPrayers.sunriseMin < dhakaPrayers.dhuhrMin)
        assertTrue(dhakaPrayers.dhuhrMin < dhakaPrayers.asrMin)
        assertTrue(dhakaPrayers.asrMin < dhakaPrayers.maghribMin)
        assertTrue(dhakaPrayers.maghribMin < dhakaPrayers.ishaMin)

        // Sylhet is east of Rajshahi, so Maghrib/Iftar occurs earlier in Sylhet
        val sylhetPrayers = IslamicCalendarEngine.calculatePrayerTimes(2026, 12, 12, sylhet)
        val rajshahiPrayers = IslamicCalendarEngine.calculatePrayerTimes(2026, 12, 12, rajshahi)
        assertTrue(sylhetPrayers.iftarMin < rajshahiPrayers.iftarMin)

        val ramadan30 = IslamicCalendarEngine.generateRamadanSchedule(1448, 0, dhaka)
        assertEquals(30, ramadan30.size)
        assertEquals(1, ramadan30.first().ramadanDay)
        assertEquals(30, ramadan30.last().ramadanDay)
        assertTrue(ramadan30.all { it.sehriEndMin < it.fajrMin && it.fajrMin < it.iftarMin })
    }

    @Test
    fun `date duration and annual birthday countdown calculate accurately`() {
        val dur = IslamicCalendarEngine.calculateDateDuration(2026, 1, 1, 2026, 1, 15)
        assertEquals(0, dur.years)
        assertEquals(0, dur.months)
        assertEquals(14, dur.days)
        assertEquals(14L, dur.totalDays)
        assertEquals(2L, dur.totalWeeks)
        assertEquals(0, dur.remainingDaysAfterWeeks)
        assertEquals(336L, dur.totalHours)

        val daysLeft = IslamicCalendarEngine.daysUntilNextAnnualDate(2026, 12, 12, 12, 20)
        assertEquals(8, daysLeft)
    }
}
