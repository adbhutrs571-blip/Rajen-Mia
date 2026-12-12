package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ai_messages")
data class AiMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val role: String, // "user" or "assistant"
    val text: String,
    val isSamplePreview: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
