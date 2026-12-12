package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MessengerDao {
    @Query("SELECT * FROM chat_threads WHERE ownerUserId = :userId ORDER BY updatedAt DESC")
    fun observeThreads(userId: String): Flow<List<ChatThreadEntity>>

    @Query("SELECT COUNT(*) FROM chat_threads WHERE ownerUserId = :userId")
    suspend fun countThreads(userId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThreads(threads: List<ChatThreadEntity>)

    @Query("UPDATE chat_threads SET lastMessage = :lastMessage, updatedAt = :updatedAt WHERE id = :threadId")
    suspend fun updateThreadPreview(threadId: String, lastMessage: String, updatedAt: Long)

    @Query("UPDATE chat_threads SET isBlocked = :blocked WHERE id = :threadId")
    suspend fun setBlocked(threadId: String, blocked: Boolean)

    @Query("UPDATE chat_threads SET isReported = 1 WHERE id = :threadId")
    suspend fun markReported(threadId: String)

    @Query("SELECT * FROM chat_messages WHERE threadId = :threadId ORDER BY createdAt ASC")
    fun observeMessages(threadId: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(msg: ChatMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(msgs: List<ChatMessageEntity>)

    @Query("UPDATE chat_messages SET text = :newText, isEdited = 1 WHERE id = :messageId")
    suspend fun editMessage(messageId: String, newText: String)

    @Query("DELETE FROM chat_messages WHERE id = :messageId")
    suspend fun deleteMessage(messageId: String)

    @Query("SELECT * FROM call_logs WHERE ownerUserId = :userId ORDER BY createdAt DESC")
    fun observeCalls(userId: String): Flow<List<CallLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCall(call: CallLogEntity)
}

@Dao
interface SocialDao {
    @Query("SELECT * FROM social_posts ORDER BY createdAt DESC")
    fun observeAllPosts(): Flow<List<SocialPostEntity>>

    @Query("SELECT COUNT(*) FROM social_posts")
    suspend fun countPosts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<SocialPostEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: SocialPostEntity)

    @Query("UPDATE social_posts SET likesCount = :likes, isLikedByMe = :liked WHERE id = :postId")
    suspend fun updateLike(postId: String, likes: Int, liked: Boolean)

    @Query("UPDATE social_posts SET isFollowingAuthor = :following WHERE authorHandle = :handle")
    suspend fun updateFollow(handle: String, following: Boolean)

    @Query("SELECT * FROM social_comments ORDER BY createdAt ASC")
    fun observeAllComments(): Flow<List<SocialCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: SocialCommentEntity)
}

@Dao
interface CommerceDao {
    @Query("SELECT * FROM market_orders WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeOrders(userId: String): Flow<List<MarketOrderEntity>>

    @Query("SELECT * FROM market_orders WHERE id = :orderId AND userId = :userId LIMIT 1")
    suspend fun getOrderById(orderId: String, userId: String): MarketOrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: MarketOrderEntity)

    @Query("UPDATE market_orders SET status = :status WHERE id = :orderId AND userId = :userId")
    suspend fun updateOrderStatus(orderId: String, userId: String, status: String)

    @Query("SELECT * FROM business_listings ORDER BY createdAt DESC")
    fun observeBusinessListings(): Flow<List<BusinessListingEntity>>

    @Query("SELECT COUNT(*) FROM business_listings")
    suspend fun countBusinessListings(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBusinessListing(listing: BusinessListingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBusinessListings(listings: List<BusinessListingEntity>)

    @Query("UPDATE business_listings SET isVerified = :verified WHERE id = :listingId")
    suspend fun setBusinessVerified(listingId: String, verified: Boolean)

    @Query("SELECT * FROM earning_ledger WHERE ownerUserId = :userId ORDER BY createdAt DESC")
    fun observeLedger(userId: String): Flow<List<EarningLedgerEntity>>

    @Query("SELECT COUNT(*) FROM earning_ledger WHERE ownerUserId = :userId")
    suspend fun countLedger(userId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLedgerEntry(entry: EarningLedgerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLedgerEntries(entries: List<EarningLedgerEntity>)

    @Query("UPDATE earning_ledger SET status = :status WHERE id = :entryId AND ownerUserId = :userId")
    suspend fun updateLedgerStatus(entryId: String, userId: String, status: String)
}

@Dao
interface ToolsDao {
    @Query("SELECT * FROM user_reminders WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeReminders(userId: String): Flow<List<ReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity)

    @Query("UPDATE user_reminders SET isCompleted = :completed WHERE id = :id")
    suspend fun toggleReminder(id: String, completed: Boolean)

    @Query("SELECT * FROM support_tickets WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeTickets(userId: String): Flow<List<SupportTicketEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicket(ticket: SupportTicketEntity)
}

@Dao
interface CalendarDao {
    @Query("SELECT * FROM calendar_events WHERE userId = :userId ORDER BY year ASC, month ASC, day ASC, hour24 ASC, minute ASC")
    fun observeCalendarEvents(userId: String): Flow<List<CalendarEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalendarEvent(event: CalendarEventEntity)

    @Query("UPDATE calendar_events SET notifyEnabled = :enabled WHERE id = :id")
    suspend fun setEventNotify(id: String, enabled: Boolean)

    @Query("UPDATE calendar_events SET isCompleted = :completed WHERE id = :id")
    suspend fun setEventCompleted(id: String, completed: Boolean)

    @Query("DELETE FROM calendar_events WHERE id = :id")
    suspend fun deleteCalendarEvent(id: String)

    @Query("SELECT * FROM fasting_logs WHERE userId = :userId AND hijriYear = :hijriYear ORDER BY ramadanDay ASC")
    fun observeFastingLogs(userId: String, hijriYear: Int): Flow<List<FastingLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFastingLog(log: FastingLogEntity)
}

