package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query("SELECT * FROM user_accounts WHERE email = :email LIMIT 1")
    suspend fun getAccountByEmail(email: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE id = :id LIMIT 1")
    fun observeAccount(id: String): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_accounts WHERE id = :id LIMIT 1")
    suspend fun getAccountById(id: String): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccount(account: UserAccountEntity)

    @Update
    suspend fun updateAccount(account: UserAccountEntity)

    @Query("UPDATE user_accounts SET coinBalance = coinBalance + :delta WHERE id = :id AND coinBalance + :delta >= 0")
    suspend fun adjustCoins(id: String, delta: Int): Int

    @Query("UPDATE user_accounts SET displayName = :displayName, bio = :bio, roleCategory = :roleCategory, languages = :languages WHERE id = :id")
    suspend fun updateProfileDetails(
        id: String,
        displayName: String,
        bio: String,
        roleCategory: String,
        languages: String
    )
}

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profiles ORDER BY isOnline DESC, isVerified DESC, rating DESC")
    fun observeAllProfiles(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profiles WHERE id = :id LIMIT 1")
    fun observeProfile(id: String): Flow<ProfileEntity?>

    @Query("SELECT * FROM profiles WHERE id = :id LIMIT 1")
    suspend fun getProfileById(id: String): ProfileEntity?

    @Query("SELECT COUNT(*) FROM profiles")
    suspend fun countProfiles(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(profiles: List<ProfileEntity>)
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE ownerUserId = :userId AND peerId = :peerId ORDER BY timestamp ASC")
    fun observeConversation(userId: String, peerId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE ownerUserId = :userId ORDER BY timestamp DESC")
    fun observeAllMessagesForUser(userId: String): Flow<List<MessageEntity>>

    @Insert
    suspend fun insertMessage(message: MessageEntity): Long

    @Query("UPDATE messages SET isRead = 1 WHERE ownerUserId = :userId AND peerId = :peerId AND senderIsSelf = 0")
    suspend fun markConversationRead(userId: String, peerId: String)

    @Query("UPDATE messages SET reaction = :reaction WHERE id = :messageId AND ownerUserId = :userId")
    suspend fun setReaction(userId: String, messageId: Long, reaction: String?)

    @Query("SELECT COUNT(*) FROM messages WHERE ownerUserId = :userId")
    suspend fun countMessagesForUser(userId: String): Int
}

@Dao
interface WalletDao {
    @Query("SELECT * FROM wallet_transactions WHERE ownerUserId = :userId ORDER BY timestamp DESC")
    fun observeTransactions(userId: String): Flow<List<TransactionEntity>>

    @Insert
    suspend fun insertTransaction(transaction: TransactionEntity)
}

@Dao
interface CallLogDao {
    @Query("SELECT * FROM call_logs WHERE ownerUserId = :userId ORDER BY timestamp DESC")
    fun observeCallLogs(userId: String): Flow<List<CallLogEntity>>

    @Insert
    suspend fun insertCallLog(callLog: CallLogEntity)
}

@Dao
interface SafetyDao {
    @Query("SELECT peerId FROM blocked_profiles WHERE ownerUserId = :userId")
    fun observeBlockedIds(userId: String): Flow<List<String>>

    @Query("SELECT * FROM blocked_profiles WHERE ownerUserId = :userId ORDER BY timestamp DESC")
    fun observeBlockedProfiles(userId: String): Flow<List<BlockedProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun blockProfile(blocked: BlockedProfileEntity)

    @Query("DELETE FROM blocked_profiles WHERE ownerUserId = :userId AND peerId = :peerId")
    suspend fun unblockProfile(userId: String, peerId: String)
}
