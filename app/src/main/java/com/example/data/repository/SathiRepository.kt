package com.example.data.repository

import com.example.data.local.BlockedProfileEntity
import com.example.data.local.CallLogEntity
import com.example.data.local.MessageEntity
import com.example.data.local.ProfileEntity
import com.example.data.local.SathiDatabase
import com.example.data.local.SessionDataStore
import com.example.data.local.TransactionEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.CoinPack
import com.example.data.model.PasswordHasher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID

data class ConversationSummary(
    val profile: ProfileEntity,
    val lastMessage: MessageEntity,
    val unreadCount: Int
)

sealed interface AuthResult {
    data class Success(val account: UserAccountEntity) : AuthResult
    data class Error(val message: String) : AuthResult
}

class SathiRepository(
    private val db: SathiDatabase,
    private val sessionStore: SessionDataStore
) {
    private val accountDao = db.accountDao()
    private val profileDao = db.profileDao()
    private val messageDao = db.messageDao()
    private val walletDao = db.walletDao()
    private val callLogDao = db.callLogDao()
    private val safetyDao = db.safetyDao()

    val activeUserId: Flow<String?> = sessionStore.activeUserIdFlow
    val darkThemeEnabled: Flow<Boolean> = sessionStore.darkThemeFlow
    val callAlertsEnabled: Flow<Boolean> = sessionStore.callAlertsFlow

    suspend fun ensureSeeded() {
        if (profileDao.countProfiles() == 0) {
            profileDao.insertAll(SathiDatabase.initialProfiles)
        }
    }

    suspend fun registerAccount(
        displayName: String,
        email: String,
        password: String,
        roleCategory: String,
        adultConfirmed: Boolean
    ): AuthResult {
        val cleanName = displayName.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.length < 2) return AuthResult.Error("Please enter your name (at least 2 characters).")
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return AuthResult.Error("Please enter a valid email address.")
        }
        if (password.length < 6) return AuthResult.Error("Password must be at least 6 characters.")
        if (!adultConfirmed) return AuthResult.Error("Please confirm you are 18+ to join Sathi.")

        val existing = accountDao.getAccountByEmail(cleanEmail)
        if (existing != null) return AuthResult.Error("An account with this email already exists. Please sign in.")

        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hashPassword(password, salt)
        val userId = "usr_${UUID.randomUUID().toString().take(10)}"

        val account = UserAccountEntity(
            id = userId,
            displayName = cleanName,
            email = cleanEmail,
            passwordHash = hash,
            passwordSalt = salt,
            roleCategory = roleCategory,
            coinBalance = 60,
            isAdultConfirmed = true
        )
        accountDao.insertAccount(account)
        walletDao.insertTransaction(
            TransactionEntity(
                ownerUserId = userId,
                title = "Welcome Bonus",
                subtitle = "Free starter coins for your first call",
                amountCoins = 60,
                type = "BONUS"
            )
        )
        seedWelcomeMessages(userId)
        sessionStore.setActiveUserId(userId)
        return AuthResult.Success(account)
    }

    suspend fun signIn(email: String, password: String): AuthResult {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || password.isBlank()) {
            return AuthResult.Error("Please enter both email and password.")
        }
        val account = accountDao.getAccountByEmail(cleanEmail)
            ?: return AuthResult.Error("No account found for that email.")
        val valid = PasswordHasher.verifyPassword(password, account.passwordSalt, account.passwordHash)
        if (!valid) return AuthResult.Error("Incorrect password. Please try again.")
        sessionStore.setActiveUserId(account.id)
        return AuthResult.Success(account)
    }

    suspend fun startDemoSession(): AuthResult {
        val demoEmail = "guest@sathi.local"
        val existing = accountDao.getAccountByEmail(demoEmail)
        if (existing != null) {
            sessionStore.setActiveUserId(existing.id)
            return AuthResult.Success(existing)
        }
        return registerAccount(
            displayName = "Aarav (Guest)",
            email = demoEmail,
            password = UUID.randomUUID().toString(),
            roleCategory = "Boy",
            adultConfirmed = true
        )
    }

    suspend fun signOut() {
        sessionStore.setActiveUserId(null)
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        sessionStore.setDarkTheme(enabled)
    }

    suspend fun setCallAlerts(enabled: Boolean) {
        sessionStore.setCallAlerts(enabled)
    }

    fun observeAccount(userId: String): Flow<UserAccountEntity?> = accountDao.observeAccount(userId)

    suspend fun updateProfile(
        userId: String,
        displayName: String,
        bio: String,
        roleCategory: String,
        languages: String
    ) {
        accountDao.updateProfileDetails(
            id = userId,
            displayName = displayName.trim().ifEmpty { "Sathi Member" },
            bio = bio.trim().take(200),
            roleCategory = roleCategory,
            languages = languages.trim().ifEmpty { "Hindi, English" }
        )
    }

    fun observeVisibleProfiles(userId: String): Flow<List<ProfileEntity>> =
        combine(
            profileDao.observeAllProfiles(),
            safetyDao.observeBlockedIds(userId)
        ) { profiles, blocked ->
            val blockedSet = blocked.toSet()
            profiles.filterNot { it.id in blockedSet }
        }

    fun observeAllProfiles(): Flow<List<ProfileEntity>> = profileDao.observeAllProfiles()

    fun observeProfile(peerId: String): Flow<ProfileEntity?> = profileDao.observeProfile(peerId)

    suspend fun getProfileById(peerId: String): ProfileEntity? = profileDao.getProfileById(peerId)

    fun observeConversation(userId: String, peerId: String): Flow<List<MessageEntity>> =
        messageDao.observeConversation(userId, peerId)

    fun observeConversations(userId: String): Flow<List<ConversationSummary>> =
        combine(
            messageDao.observeAllMessagesForUser(userId),
            observeVisibleProfiles(userId)
        ) { messages, profiles ->
            val profileMap = profiles.associateBy { it.id }
            messages.groupBy { it.peerId }
                .mapNotNull { (peerId, thread) ->
                    val profile = profileMap[peerId] ?: return@mapNotNull null
                    val latest = thread.maxByOrNull { it.timestamp } ?: return@mapNotNull null
                    val unread = thread.count { !it.senderIsSelf && !it.isRead }
                    ConversationSummary(profile = profile, lastMessage = latest, unreadCount = unread)
                }
                .sortedByDescending { it.lastMessage.timestamp }
        }

    suspend fun sendMessage(
        userId: String,
        peerId: String,
        text: String,
        imageUri: String? = null
    ) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() && imageUri == null) return
        messageDao.insertMessage(
            MessageEntity(
                ownerUserId = userId,
                peerId = peerId,
                senderIsSelf = true,
                text = trimmed,
                imageUri = imageUri,
                isRead = true,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun simulateLocalPreviewReply(
        userId: String,
        peer: ProfileEntity,
        userText: String
    ) {
        delay(950)
        val reply = buildPreviewReply(peer, userText)
        messageDao.insertMessage(
            MessageEntity(
                ownerUserId = userId,
                peerId = peer.id,
                senderIsSelf = false,
                text = reply,
                isRead = false,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun markConversationRead(userId: String, peerId: String) {
        messageDao.markConversationRead(userId, peerId)
    }

    suspend fun setReaction(userId: String, messageId: Long, reaction: String?) {
        messageDao.setReaction(userId, messageId, reaction)
    }

    fun observeTransactions(userId: String): Flow<List<TransactionEntity>> =
        walletDao.observeTransactions(userId)

    fun observeCallLogs(userId: String): Flow<List<CallLogEntity>> =
        callLogDao.observeCallLogs(userId)

    suspend fun purchaseCoinPackSandbox(userId: String, pack: CoinPack): Boolean {
        val updated = accountDao.adjustCoins(userId, pack.totalCoins)
        if (updated > 0) {
            walletDao.insertTransaction(
                TransactionEntity(
                    ownerUserId = userId,
                    title = "${pack.title} (Sandbox)",
                    subtitle = if (pack.bonusCoins > 0) {
                        "${pack.coins} + ${pack.bonusCoins} bonus coins • ${pack.priceLabel}"
                    } else {
                        "${pack.coins} coins • ${pack.priceLabel}"
                    },
                    amountCoins = pack.totalCoins,
                    pricePaidInr = pack.priceInr,
                    type = "PURCHASE",
                    timestamp = System.currentTimeMillis()
                )
            )
            return true
        }
        return false
    }

    suspend fun chargeCoinsForVideoMinute(userId: String, peer: ProfileEntity): Boolean {
        val updated = accountDao.adjustCoins(userId, -peer.ratePerMinute)
        return updated > 0
    }

    suspend fun recordVideoCallEnd(
        userId: String,
        peer: ProfileEntity,
        durationSeconds: Int,
        coinsCharged: Int,
        status: String
    ) {
        callLogDao.insertCallLog(
            CallLogEntity(
                ownerUserId = userId,
                peerId = peer.id,
                peerName = peer.name,
                durationSeconds = durationSeconds,
                coinsCharged = coinsCharged,
                status = status,
                timestamp = System.currentTimeMillis()
            )
        )
        if (coinsCharged > 0) {
            walletDao.insertTransaction(
                TransactionEntity(
                    ownerUserId = userId,
                    title = "Video Call • ${peer.name}",
                    subtitle = formatCallDurationSubtitle(durationSeconds, peer.ratePerMinute),
                    amountCoins = -coinsCharged,
                    type = "VIDEO_CALL",
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun observeBlockedProfiles(userId: String): Flow<List<BlockedProfileEntity>> =
        safetyDao.observeBlockedProfiles(userId)

    fun observeBlockedCount(userId: String): Flow<Int> =
        safetyDao.observeBlockedIds(userId).map { it.size }

    suspend fun blockAndReportProfile(userId: String, peerId: String, reason: String) {
        safetyDao.blockProfile(
            BlockedProfileEntity(
                ownerUserId = userId,
                peerId = peerId,
                reason = reason
            )
        )
    }

    suspend fun unblockProfile(userId: String, peerId: String) {
        safetyDao.unblockProfile(userId, peerId)
    }

    private suspend fun seedWelcomeMessages(userId: String) {
        if (messageDao.countMessagesForUser(userId) > 0) return
        val now = System.currentTimeMillis()
        messageDao.insertMessage(
            MessageEntity(
                ownerUserId = userId,
                peerId = "priya_sharma",
                senderIsSelf = false,
                text = "Namaste! Welcome to Sathi. Chai ready hai? Feel free to say hi or start a video call anytime.",
                isRead = false,
                timestamp = now - 1000L * 60 * 14
            )
        )
        messageDao.insertMessage(
            MessageEntity(
                ownerUserId = userId,
                peerId = "kavita_ji",
                senderIsSelf = false,
                text = "Hello ji! Kaise hain aap? Today's weather is so pleasant — up for a friendly chat?",
                isRead = false,
                timestamp = now - 1000L * 60 * 42
            )
        )
    }

    private fun buildPreviewReply(peer: ProfileEntity, userText: String): String {
        val lower = userText.lowercase()
        return when {
            lower.contains("call") || lower.contains("video") ->
                "Sure! Tap the video call button above anytime. My rate is ${peer.ratePerMinute} coins/min."
            lower.contains("kaise") || lower.contains("how are") ->
                "Main bilkul theek hoon! Aap batao, aaj ka din kaisa raha?"
            lower.contains("hi") || lower.contains("hello") || lower.contains("namaste") ->
                "Hey! So nice to hear from you. ${peer.city} se baat kar rahi hoon — what's on your mind?"
            else ->
                "That sounds lovely! (Local preview reply from ${peer.name}. Enable Firebase for live peer messaging.)"
        }
    }

    private fun formatCallDurationSubtitle(seconds: Int, rate: Int): String {
        val m = seconds / 60
        val s = seconds % 60
        return String.format("%d:%02d duration • %d coins/min", m, s, rate)
    }
}
