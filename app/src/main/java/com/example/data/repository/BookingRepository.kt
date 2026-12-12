package com.example.data.repository

import com.example.core.model.BookingListing
import com.example.core.model.BookingStatus
import com.example.data.local.BookingDao
import com.example.data.local.BookingEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import java.util.UUID

sealed class BookingError(message: String) : Exception(message) {
    data object InvalidInput : BookingError("invalid_input")
    data object NotFound : BookingError("not_found")
    data object InvalidVerificationCode : BookingError("invalid_code")
    data object AlreadyCancelled : BookingError("already_cancelled")
}

class BookingRepository(
    private val bookingDao: BookingDao
) {
    fun observeUserBookings(userId: String): Flow<List<BookingEntity>> =
        bookingDao.observeBookingsForUser(userId)

    /**
     * Always creates the booking in PENDING_VERIFICATION status so real/sandbox
     * booking never fakes immediate success without explicit verification.
     */
    suspend fun createBookingRequest(
        userId: String,
        listing: BookingListing,
        isBn: Boolean,
        scheduledDate: String,
        scheduledSlot: String,
        quantity: Int,
        customerName: String,
        customerContact: String,
        notes: String,
        paymentMode: String
    ): Result<BookingEntity> {
        val cleanName = customerName.trim()
        val cleanContact = customerContact.trim()
        val cleanDate = scheduledDate.trim()
        if (userId.isBlank() || cleanName.isEmpty() || cleanContact.isEmpty() || cleanDate.isEmpty() || quantity <= 0) {
            return Result.failure(BookingError.InvalidInput)
        }

        return try {
            val id = UUID.randomUUID().toString()
            val refCode = "BK-${id.take(6).uppercase()}"
            val verificationOtp = "1234" // Deterministic Sandbox OTP shown to user for verification practice
            val entity = BookingEntity(
                id = id,
                userId = userId,
                referenceCode = refCode,
                listingId = listing.id,
                serviceId = listing.serviceId,
                serviceTitle = if (isBn) listing.titleBn else listing.titleEn,
                providerName = listing.providerName,
                location = if (isBn) listing.locationBn else listing.locationEn,
                scheduledDate = cleanDate,
                scheduledSlot = scheduledSlot,
                quantity = quantity,
                totalAmountBdt = listing.unitPriceBdt * quantity,
                customerName = cleanName,
                customerContact = cleanContact,
                notes = notes.trim(),
                paymentMode = paymentMode,
                status = BookingStatus.PENDING_VERIFICATION.code,
                verificationCode = verificationOtp
            )
            bookingDao.insertBooking(entity)
            Result.success(entity)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun verifySandboxBooking(
        userId: String,
        bookingId: String,
        enteredCode: String
    ): Result<Unit> {
        return try {
            val booking = bookingDao.getBookingById(bookingId, userId)
                ?: return Result.failure(BookingError.NotFound)
            if (booking.status == BookingStatus.CANCELLED.code) {
                return Result.failure(BookingError.AlreadyCancelled)
            }
            if (enteredCode.trim() != booking.verificationCode) {
                return Result.failure(BookingError.InvalidVerificationCode)
            }
            bookingDao.updateStatus(bookingId, userId, BookingStatus.SANDBOX_CONFIRMED.code)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cancelBooking(userId: String, bookingId: String): Result<Unit> {
        return try {
            val booking = bookingDao.getBookingById(bookingId, userId)
                ?: return Result.failure(BookingError.NotFound)
            if (booking.status == BookingStatus.CANCELLED.code) {
                return Result.failure(BookingError.AlreadyCancelled)
            }
            bookingDao.updateStatus(bookingId, userId, BookingStatus.CANCELLED.code)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
