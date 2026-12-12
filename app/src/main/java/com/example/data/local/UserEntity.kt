package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["identifier"], unique = true)]
)
data class UserEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val identifier: String,
    val country: String,
    val languageCode: String,
    val passwordHash: String,
    val passwordSalt: String,
    val avatarUri: String? = null,
    val memberCode: String,
    val createdAt: Long = System.currentTimeMillis()
)
