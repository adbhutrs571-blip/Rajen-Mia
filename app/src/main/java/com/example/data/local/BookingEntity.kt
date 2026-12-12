package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val referenceCode: String,
    val listingId: String,
    val serviceId: String,
    val serviceTitle: String,
    val providerName: String,
    val location: String,
    val scheduledDate: String,
    val scheduledSlot: String,
    val quantity: Int,
    val totalAmountBdt: Long,
    val customerName: String,
    val customerContact: String,
    val notes: String,
    val paymentMode: String,
    val status: String, // PENDING_VERIFICATION, SANDBOX_CONFIRMED, CANCELLED
    val verificationCode: String,
    val createdAt: Long = System.currentTimeMillis()
)
