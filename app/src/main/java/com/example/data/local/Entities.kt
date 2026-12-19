package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val email: String,
    val passwordHash: String,
    val passwordSalt: String,
    val roleCategory: String, // "Boy", "Girl", "Bhabhi", "Friend"
    val bio: String = "Friendly person looking for warm conversations.",
    val languages: String = "Hindi, English",
    val coinBalance: Int = 60, // Welcome bonus coins so users can test a video call right away
    val isAdultConfirmed: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val age: Int,
    val category: String, // "GIRLS", "BHABHI", "BOYS"
    val city: String,
    val languages: String,
    val bio: String,
    val interests: String, // Comma-separated
    val ratePerMinute: Int, // Coins per minute for video call
    val isOnline: Boolean,
    val isVerified: Boolean,
    val rating: Float,
    val totalCalls: Int,
    val avatarResKey: String, // "woman_one", "woman_two", "man_one", or "monogram_0".."monogram_4"
    val moodStatus: String
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerUserId: String,
    val peerId: String,
    val senderIsSelf: Boolean,
    val text: String,
    val imageUri: String? = null,
    val reaction: String? = null,
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallet_transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerUserId: String,
    val title: String,
    val subtitle: String,
    val amountCoins: Int, // positive = credit, negative = debit
    val pricePaidInr: Int? = null,
    val type: String, // "PURCHASE", "VIDEO_CALL", "BONUS"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "call_logs")
data class CallLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerUserId: String,
    val peerId: String,
    val peerName: String,
    val durationSeconds: Int,
    val coinsCharged: Int,
    val status: String, // "COMPLETED", "ENDED_LOW_BALANCE", "CANCELLED"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "blocked_profiles", primaryKeys = ["ownerUserId", "peerId"])
data class BlockedProfileEntity(
    val ownerUserId: String,
    val peerId: String,
    val reason: String,
    val timestamp: Long = System.currentTimeMillis()
)
