package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "giveaway_entries")
data class GiveawayEntry(
    @PrimaryKey val id: String = java.util.UUID.randomUUID().toString(),
    val robloxUsername: String,
    val requestedAmount: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val notes: String = "",
    val isWinner: Boolean = false
)
