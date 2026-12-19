package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.ProfileEntity
import com.example.data.local.SathiDatabase
import com.example.data.local.SessionDataStore
import com.example.data.repository.SathiRepository
import com.example.ui.components.ProfileDetailSheet
import com.example.ui.components.ReportBlockDialog
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.ChatsScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.VideoCallScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.state.SathiViewModel
import com.example.ui.theme.SathiTheme

private enum class SathiTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    DISCOVER("Discover", Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_discover"),
    CHATS("Chats", Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_chats"),
    WALLET("Wallet", Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_wallet"),
    PROFILE("Profile", Icons.Rounded.Person, Icons.Outlined.PersonOutline, "nav_profile")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = SathiDatabase.getInstance(applicationContext)
        val sessionStore = SessionDataStore(applicationContext)
        val repository = SathiRepository(db, sessionStore)

        setContent {
            val viewModel: SathiViewModel = viewModel(factory = SathiViewModel.Factory(repository))
            val darkTheme by viewModel.darkThemeEnabled.collectAsStateWithLifecycle()

            SathiTheme(darkTheme = darkTheme) {
                SathiApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun SathiApp(viewModel: SathiViewModel) {
    val sessionReady by viewModel.sessionReady.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    if (!sessionReady) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            authState = authState,
            onSignIn = { email, password -> viewModel.signIn(email, password) },
            onRegister = { name, email, password, role, adult ->
                viewModel.register(name, email, password, role, adult)
            },
            onDemoGuest = { viewModel.startDemoGuest() },
            onClearError = { viewModel.clearAuthError() }
        )
        return
    }

    val filteredProfiles by viewModel.filteredProfiles.collectAsStateWithLifecycle()
    val allProfiles by viewModel.allProfiles.collectAsStateWithLifecycle()
    val rawAllProfiles by viewModel.rawAllProfiles.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val discoverSearch by viewModel.discoverSearch.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val activeChatPeer by viewModel.activeChatPeer.collectAsStateWithLifecycle()
    val activeChatMessages by viewModel.activeChatMessages.collectAsStateWithLifecycle()
    val typingPeerId by viewModel.typingPeerId.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val callLogs by viewModel.callLogs.collectAsStateWithLifecycle()
    val blockedProfiles by viewModel.blockedProfiles.collectAsStateWithLifecycle()
    val darkTheme by viewModel.darkThemeEnabled.collectAsStateWithLifecycle()
    val callAlerts by viewModel.callAlertsEnabled.collectAsStateWithLifecycle()
    val videoCallState by viewModel.videoCallState.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(SathiTab.DISCOVER) }
    var inChatPeerId by remember { mutableStateOf<String?>(null) }
    var inspectingProfile by remember { mutableStateOf<ProfileEntity?>(null) }
    var reportingProfile by remember { mutableStateOf<ProfileEntity?>(null) }

    val unreadTotal = remember(conversations) { conversations.sumOf { it.unreadCount } }
    val onlineFeatured = remember(allProfiles) { allProfiles.filter { it.isOnline } }

    fun launchCall(profile: ProfileEntity) {
        val started = viewModel.startVideoCall(profile)
        if (!started) {
            currentTab = SathiTab.WALLET
            inChatPeerId = null
        }
    }

    // Full-screen Video Call overlay takes priority
    if (videoCallState.peer != null) {
        VideoCallScreen(
            callState = videoCallState,
            coinBalance = user.coinBalance,
            onToggleMute = viewModel::toggleMute,
            onToggleCamera = viewModel::toggleCamera,
            onFlipCamera = viewModel::flipCamera,
            onToggleSpeaker = viewModel::toggleSpeaker,
            onEndCall = { viewModel.endVideoCall(userInitiated = true) },
            onDismissSummary = viewModel::dismissEndedCall,
            onPurchasePack = viewModel::purchasePack
        )
        return
    }

    // Active 1-on-1 Chat Detail Screen
    val chatPeer = activeChatPeer
    if (inChatPeerId != null && chatPeer != null && chatPeer.id == inChatPeerId) {
        ChatDetailScreen(
            peer = chatPeer,
            messages = activeChatMessages,
            isPeerTyping = typingPeerId == chatPeer.id,
            onBack = { inChatPeerId = null },
            onSendMessage = { text, uri -> viewModel.sendChatMessage(text, uri) },
            onReactMessage = { msgId, emoji -> viewModel.reactToMessage(msgId, emoji) },
            onVideoCallClick = { launchCall(chatPeer) },
            onReportAndBlock = { reason ->
                viewModel.blockAndReport(chatPeer.id, chatPeer.name, reason)
                inChatPeerId = null
            }
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        SathiTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    if (tab == SathiTab.CHATS && unreadTotal > 0) {
                                        BadgedBox(badge = { Badge { Text("$unreadTotal") } }) {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    }
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        SathiTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    if (tab == SathiTab.CHATS && unreadTotal > 0) {
                                        BadgedBox(badge = { Badge { Text("$unreadTotal") } }) {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    }
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (currentTab) {
                        SathiTab.DISCOVER -> DiscoverScreen(
                            userName = user.displayName,
                            coinBalance = user.coinBalance,
                            profiles = filteredProfiles,
                            onlineFeatured = onlineFeatured,
                            selectedCategory = selectedCategory,
                            searchQuery = discoverSearch,
                            onCategorySelected = viewModel::selectCategory,
                            onSearchChange = viewModel::updateDiscoverSearch,
                            onWalletClick = { currentTab = SathiTab.WALLET },
                            onProfileClick = { inspectingProfile = it },
                            onChatClick = {
                                viewModel.openChat(it.id)
                                inChatPeerId = it.id
                            },
                            onVideoCallClick = { launchCall(it) }
                        )

                        SathiTab.CHATS -> ChatsScreen(
                            conversations = conversations,
                            onConversationClick = {
                                viewModel.openChat(it.id)
                                inChatPeerId = it.id
                            },
                            onCallClick = { launchCall(it) },
                            onDiscoverClick = { currentTab = SathiTab.DISCOVER }
                        )

                        SathiTab.WALLET -> WalletScreen(
                            coinBalance = user.coinBalance,
                            transactions = transactions,
                            onPurchasePack = viewModel::purchasePack
                        )

                        SathiTab.PROFILE -> ProfileScreen(
                            user = user,
                            callLogs = callLogs,
                            blockedProfiles = blockedProfiles,
                            allProfiles = rawAllProfiles,
                            darkThemeEnabled = darkTheme,
                            callAlertsEnabled = callAlerts,
                            onToggleDarkTheme = viewModel::setDarkTheme,
                            onToggleCallAlerts = viewModel::setCallAlerts,
                            onUpdateProfile = viewModel::updateUserProfile,
                            onUnblock = viewModel::unblock,
                            onSignOut = viewModel::signOut
                        )
                    }
                }
            }
        }
    }

    if (inspectingProfile != null) {
        val profile = inspectingProfile!!
        ProfileDetailSheet(
            profile = profile,
            onDismiss = { inspectingProfile = null },
            onStartChat = {
                inspectingProfile = null
                viewModel.openChat(profile.id)
                inChatPeerId = profile.id
            },
            onStartVideoCall = {
                inspectingProfile = null
                launchCall(profile)
            },
            onReportClick = {
                inspectingProfile = null
                reportingProfile = profile
            }
        )
    }

    if (reportingProfile != null) {
        val profile = reportingProfile!!
        ReportBlockDialog(
            peerName = profile.name,
            onDismiss = { reportingProfile = null },
            onConfirm = { reason ->
                reportingProfile = null
                viewModel.blockAndReport(profile.id, profile.name, reason)
            }
        )
    }
}
