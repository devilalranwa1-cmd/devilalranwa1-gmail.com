package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BlockedProfileEntity
import com.example.data.local.CallLogEntity
import com.example.data.local.MessageEntity
import com.example.data.local.ProfileEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.CoinPack
import com.example.data.model.ProfileCategory
import com.example.data.repository.AuthResult
import com.example.data.repository.ConversationSummary
import com.example.data.repository.SathiRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class VideoCallUiState(
    val peer: ProfileEntity? = null,
    val isConnecting: Boolean = false,
    val isActive: Boolean = false,
    val isEnded: Boolean = false,
    val elapsedSeconds: Int = 0,
    val coinsCharged: Int = 0,
    val isMuted: Boolean = false,
    val isCameraOff: Boolean = false,
    val isFrontCamera: Boolean = true,
    val isSpeakerOn: Boolean = true,
    val statusNote: String? = null,
    val lowBalanceWarning: Boolean = false,
    val endReason: String? = null
)

class SathiViewModel(
    private val repository: SathiRepository
) : ViewModel() {

    val activeUserId: StateFlow<String?> = repository.activeUserId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val darkThemeEnabled: StateFlow<Boolean> = repository.darkThemeEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val callAlertsEnabled: StateFlow<Boolean> = repository.callAlertsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    private val _sessionReady = MutableStateFlow(false)
    val sessionReady: StateFlow<Boolean> = _sessionReady.asStateFlow()

    private val _authState = MutableStateFlow(AuthUiState())
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    private val _selectedCategory = MutableStateFlow(ProfileCategory.ALL)
    val selectedCategory: StateFlow<ProfileCategory> = _selectedCategory.asStateFlow()

    private val _discoverSearch = MutableStateFlow("")
    val discoverSearch: StateFlow<String> = _discoverSearch.asStateFlow()

    private val _typingPeerId = MutableStateFlow<String?>(null)
    val typingPeerId: StateFlow<String?> = _typingPeerId.asStateFlow()

    private val _activeChatPeerId = MutableStateFlow<String?>(null)

    private val _videoCallState = MutableStateFlow(VideoCallUiState())
    val videoCallState: StateFlow<VideoCallUiState> = _videoCallState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private var callTimerJob: Job? = null
    private var currentCallMinutesBilled = 0

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val currentUser: StateFlow<UserAccountEntity?> = activeUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(null) else repository.observeAccount(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val allProfiles: StateFlow<List<ProfileEntity>> = activeUserId
        .flatMapLatest { uid ->
            if (uid == null) repository.observeAllProfiles() else repository.observeVisibleProfiles(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredProfiles: StateFlow<List<ProfileEntity>> = combine(
        allProfiles,
        selectedCategory,
        discoverSearch
    ) { profiles, category, query ->
        val trimmed = query.trim().lowercase()
        profiles.filter { profile ->
            val categoryMatch = when (category) {
                ProfileCategory.ALL -> true
                ProfileCategory.GIRLS -> profile.category == "GIRLS"
                ProfileCategory.BHABHI -> profile.category == "BHABHI"
                ProfileCategory.BOYS -> profile.category == "BOYS"
                ProfileCategory.ONLINE -> profile.isOnline
                ProfileCategory.VERIFIED -> profile.isVerified
            }
            val queryMatch = trimmed.isEmpty() ||
                profile.name.lowercase().contains(trimmed) ||
                profile.city.lowercase().contains(trimmed) ||
                profile.languages.lowercase().contains(trimmed) ||
                profile.interests.lowercase().contains(trimmed)
            categoryMatch && queryMatch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val conversations: StateFlow<List<ConversationSummary>> = activeUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList()) else repository.observeConversations(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeChatMessages: StateFlow<List<MessageEntity>> = combine(
        activeUserId,
        _activeChatPeerId
    ) { uid, peerId -> uid to peerId }
        .flatMapLatest { (uid, peerId) ->
            if (uid == null || peerId == null) flowOf(emptyList())
            else repository.observeConversation(uid, peerId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeChatPeer: StateFlow<ProfileEntity?> = _activeChatPeerId
        .flatMapLatest { peerId ->
            if (peerId == null) flowOf(null) else repository.observeProfile(peerId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val transactions: StateFlow<List<TransactionEntity>> = activeUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList()) else repository.observeTransactions(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val callLogs: StateFlow<List<CallLogEntity>> = activeUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList()) else repository.observeCallLogs(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val blockedProfiles: StateFlow<List<BlockedProfileEntity>> = activeUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList()) else repository.observeBlockedProfiles(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rawAllProfiles: StateFlow<List<ProfileEntity>> = repository.observeAllProfiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _sessionReady.value = true
        }
    }

    fun clearAuthError() {
        _authState.value = _authState.value.copy(errorMessage = null)
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthUiState(isLoading = true)
            when (val res = repository.signIn(email, password)) {
                is AuthResult.Success -> _authState.value = AuthUiState(isLoading = false)
                is AuthResult.Error -> _authState.value = AuthUiState(isLoading = false, errorMessage = res.message)
            }
        }
    }

    fun register(
        displayName: String,
        email: String,
        password: String,
        roleCategory: String,
        adultConfirmed: Boolean
    ) {
        viewModelScope.launch {
            _authState.value = AuthUiState(isLoading = true)
            when (val res = repository.registerAccount(displayName, email, password, roleCategory, adultConfirmed)) {
                is AuthResult.Success -> {
                    _authState.value = AuthUiState(isLoading = false)
                    _snackbarMessage.value = "Welcome! You received 60 starter coins."
                }
                is AuthResult.Error -> _authState.value = AuthUiState(isLoading = false, errorMessage = res.message)
            }
        }
    }

    fun startDemoGuest() {
        viewModelScope.launch {
            _authState.value = AuthUiState(isLoading = true)
            when (val res = repository.startDemoSession()) {
                is AuthResult.Success -> _authState.value = AuthUiState(isLoading = false)
                is AuthResult.Error -> _authState.value = AuthUiState(isLoading = false, errorMessage = res.message)
            }
        }
    }

    fun signOut() {
        endVideoCall(userInitiated = true)
        viewModelScope.launch {
            repository.signOut()
            _activeChatPeerId.value = null
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkTheme(enabled) }
    }

    fun setCallAlerts(enabled: Boolean) {
        viewModelScope.launch { repository.setCallAlerts(enabled) }
    }

    fun selectCategory(category: ProfileCategory) {
        _selectedCategory.value = category
    }

    fun updateDiscoverSearch(query: String) {
        _discoverSearch.value = query
    }

    fun openChat(peerId: String) {
        _activeChatPeerId.value = peerId
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.markConversationRead(uid, peerId)
        }
    }

    fun sendChatMessage(text: String, imageUri: String? = null) {
        val uid = activeUserId.value ?: return
        val peer = activeChatPeer.value ?: return
        if (text.isBlank() && imageUri == null) return
        viewModelScope.launch {
            repository.sendMessage(uid, peer.id, text, imageUri)
            _typingPeerId.value = peer.id
            repository.simulateLocalPreviewReply(uid, peer, text.ifBlank { "Shared a photo" })
            _typingPeerId.value = null
            repository.markConversationRead(uid, peer.id)
        }
    }

    fun reactToMessage(messageId: Long, reaction: String?) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.setReaction(uid, messageId, reaction)
        }
    }

    fun updateUserProfile(displayName: String, bio: String, roleCategory: String, languages: String) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.updateProfile(uid, displayName, bio, roleCategory, languages)
            _snackbarMessage.value = "Profile updated"
        }
    }

    fun purchasePack(pack: CoinPack) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            val ok = repository.purchaseCoinPackSandbox(uid, pack)
            if (ok) {
                _snackbarMessage.value = "Added ${pack.totalCoins} coins to your wallet (Sandbox)."
                // Clear low balance warning if user is mid-call
                val state = _videoCallState.value
                val peer = state.peer
                if (state.isActive && peer != null) {
                    val balance = currentUser.value?.coinBalance ?: 0
                    _videoCallState.value = state.copy(lowBalanceWarning = balance < peer.ratePerMinute)
                }
            }
        }
    }

    fun blockAndReport(peerId: String, peerName: String, reason: String) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.blockAndReportProfile(uid, peerId, reason)
            _snackbarMessage.value = "$peerName reported & blocked"
            if (_activeChatPeerId.value == peerId) {
                _activeChatPeerId.value = null
            }
        }
    }

    fun unblock(peerId: String) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.unblockProfile(uid, peerId)
            _snackbarMessage.value = "Profile unblocked"
        }
    }

    fun startVideoCall(peer: ProfileEntity): Boolean {
        val uid = activeUserId.value ?: return false
        val balance = currentUser.value?.coinBalance ?: 0
        if (balance < peer.ratePerMinute) {
            _snackbarMessage.value = "Need at least ${peer.ratePerMinute} coins to start a video call."
            return false
        }
        callTimerJob?.cancel()
        currentCallMinutesBilled = 0
        _videoCallState.value = VideoCallUiState(
            peer = peer,
            isConnecting = true,
            isActive = false,
            isEnded = false,
            elapsedSeconds = 0,
            coinsCharged = 0,
            statusNote = "Connecting preview call with ${peer.name}..."
        )
        callTimerJob = viewModelScope.launch {
            delay(1800)
            // Charge first minute upfront upon connect
            val charged = repository.chargeCoinsForVideoMinute(uid, peer)
            if (!charged) {
                _videoCallState.value = _videoCallState.value.copy(
                    isConnecting = false,
                    isActive = false,
                    isEnded = true,
                    endReason = "Insufficient coins to connect"
                )
                return@launch
            }
            currentCallMinutesBilled = 1
            val remainingAfterFirst = (currentUser.value?.coinBalance ?: 0) - peer.ratePerMinute
            _videoCallState.value = _videoCallState.value.copy(
                isConnecting = false,
                isActive = true,
                coinsCharged = peer.ratePerMinute,
                lowBalanceWarning = remainingAfterFirst < peer.ratePerMinute,
                statusNote = "Preview mode • ${peer.ratePerMinute} coins/min"
            )

            while (_videoCallState.value.isActive) {
                delay(1000)
                val nextSeconds = _videoCallState.value.elapsedSeconds + 1
                var nextCharged = _videoCallState.value.coinsCharged
                val neededMinutes = (nextSeconds / 60) + 1
                if (neededMinutes > currentCallMinutesBilled) {
                    val ok = repository.chargeCoinsForVideoMinute(uid, peer)
                    if (!ok) {
                        val finalState = _videoCallState.value.copy(
                            elapsedSeconds = nextSeconds,
                            isActive = false,
                            isEnded = true,
                            endReason = "Call ended • Balance exhausted"
                        )
                        _videoCallState.value = finalState
                        repository.recordVideoCallEnd(
                            userId = uid,
                            peer = peer,
                            durationSeconds = nextSeconds,
                            coinsCharged = nextCharged,
                            status = "ENDED_LOW_BALANCE"
                        )
                        return@launch
                    }
                    currentCallMinutesBilled = neededMinutes
                    nextCharged += peer.ratePerMinute
                }
                val currentBalance = currentUser.value?.coinBalance ?: 0
                _videoCallState.value = _videoCallState.value.copy(
                    elapsedSeconds = nextSeconds,
                    coinsCharged = nextCharged,
                    lowBalanceWarning = currentBalance < peer.ratePerMinute
                )
            }
        }
        return true
    }

    fun toggleMute() {
        _videoCallState.value = _videoCallState.value.copy(isMuted = !_videoCallState.value.isMuted)
    }

    fun toggleCamera() {
        _videoCallState.value = _videoCallState.value.copy(isCameraOff = !_videoCallState.value.isCameraOff)
    }

    fun flipCamera() {
        _videoCallState.value = _videoCallState.value.copy(isFrontCamera = !_videoCallState.value.isFrontCamera)
    }

    fun toggleSpeaker() {
        _videoCallState.value = _videoCallState.value.copy(isSpeakerOn = !_videoCallState.value.isSpeakerOn)
    }

    fun endVideoCall(userInitiated: Boolean = true) {
        val state = _videoCallState.value
        val peer = state.peer
        val uid = activeUserId.value
        callTimerJob?.cancel()
        callTimerJob = null

        if (peer != null && uid != null && !state.isEnded && (state.isActive || state.isConnecting)) {
            val status = if (state.elapsedSeconds > 0 || state.coinsCharged > 0) "COMPLETED" else "CANCELLED"
            viewModelScope.launch {
                repository.recordVideoCallEnd(
                    userId = uid,
                    peer = peer,
                    durationSeconds = state.elapsedSeconds,
                    coinsCharged = state.coinsCharged,
                    status = status
                )
            }
            if (userInitiated) {
                _videoCallState.value = state.copy(
                    isConnecting = false,
                    isActive = false,
                    isEnded = true,
                    endReason = if (state.elapsedSeconds == 0 && state.coinsCharged == 0) "Call cancelled" else "Call ended"
                )
            }
        } else if (userInitiated) {
            _videoCallState.value = VideoCallUiState()
        }
    }

    fun dismissEndedCall() {
        _videoCallState.value = VideoCallUiState()
    }

    class Factory(private val repository: SathiRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SathiViewModel(repository) as T
        }
    }
}
