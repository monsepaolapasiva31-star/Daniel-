package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FaceRetouchingNatural
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.Forum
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AvatarConfig
import com.example.data.PrismaRepository
import com.example.data.UiState
import com.example.data.signOutUser
import com.example.ui.PrismaViewModel
import com.example.ui.components.CommunityGuidelinesDialog
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.AvatarStudioScreen
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.ChatsInboxScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.WallScreen
import com.example.ui.theme.PrismaTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class PrismaTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    DISCOVER("Descubrir", Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_discover"),
    WALL("Muro", Icons.Rounded.Forum, Icons.Outlined.Forum, "nav_wall"),
    CHATS("Chats", Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_chats"),
    AVATAR("Avatar", Icons.Rounded.FaceRetouchingNatural, Icons.Outlined.FaceRetouchingNatural, "nav_avatar"),
}

private data class ActiveChat(
    val chatId: String,
    val memberUids: List<String>,
    val partnerUid: String,
    val partnerName: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            PrismaTheme(darkTheme = true) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PrismaAppRoot()
                }
            }
        }
    }
}

@Composable
private fun PrismaAppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            PrismaAuthenticatedShell(
                currentUserId = user.uid,
                onSignedOut = { currentUser = null }
            )
        }
    }
}

@Composable
private fun PrismaAuthenticatedShell(
    currentUserId: String,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val vm: PrismaViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                PrismaViewModel(PrismaRepository(db), currentUserId)
            }
        }
    )

    val myProfileState by vm.myProfileState.collectAsStateWithLifecycle()
    val settings by vm.settingsState.collectAsStateWithLifecycle()
    val discoverState by vm.discoverState.collectAsStateWithLifecycle()
    val connections by vm.connectionsState.collectAsStateWithLifecycle()
    val postsState by vm.postsState.collectAsStateWithLifecycle()
    val heartedIds by vm.heartedPostIds.collectAsStateWithLifecycle()
    val chatsState by vm.chatsState.collectAsStateWithLifecycle()
    val activeMessages by vm.activeChatMessages.collectAsStateWithLifecycle()
    val feedback by vm.feedbackMessage.collectAsStateWithLifecycle()
    val isSaving by vm.isSaving.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(PrismaTab.DISCOVER) }
    var activeChat by remember { mutableStateOf<ActiveChat?>(null) }
    var showGuidelinesPrompt by remember { mutableStateOf(false) }

    val blockedUids = remember(settings) { settings?.blockedUids?.toSet().orEmpty() }
    val connectedUids = remember(connections) { connections.map { it.targetUserId }.toSet() }
    val myProfile = (myProfileState as? UiState.Success)?.data
    val knownProfiles = remember(discoverState) {
        (discoverState as? UiState.Success)?.data?.associateBy { it.userId }.orEmpty()
    }

    LaunchedEffect(feedback) {
        feedback?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearFeedback()
        }
    }

    LaunchedEffect(settings, myProfile) {
        if (myProfile != null && settings != null && !settings!!.guidelinesAccepted) {
            showGuidelinesPrompt = true
        }
    }

    LaunchedEffect(activeChat?.chatId) {
        val chat = activeChat
        if (chat != null) {
            vm.observeChatMessages(chat.chatId)
        } else {
            vm.stopObservingMessages()
        }
    }

    // Loading gate before deciding Onboarding vs Main Shell
    if (myProfileState is UiState.Loading) {
        Box(
            modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    // First-time user onboarding into Avatar Studio
    if (myProfileState is UiState.Success && myProfile == null) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                AvatarStudioScreen(
                    existingProfile = null,
                    settings = settings,
                    isOnboarding = true,
                    isSaving = isSaving,
                    onSave = { name, pronouns, tags, bio, city, lookingFor, discoverable, avatar ->
                        vm.saveProfile(name, pronouns, tags, bio, city, lookingFor, discoverable, avatar) {
                            vm.acceptGuidelines()
                            currentTab = PrismaTab.DISCOVER
                        }
                    },
                    onUnblockUser = { vm.unblockUser(it) },
                    onSignOut = { signOutUser(credentialManager, scope, onSignedOut) }
                )
            }
        }
        return
    }

    val openChat = activeChat
    if (openChat != null) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { padding ->
            ChatDetailScreen(
                currentUserId = currentUserId,
                partnerUid = openChat.partnerUid,
                partnerName = openChat.partnerName,
                partnerAvatar = knownProfiles[openChat.partnerUid]?.avatar ?: AvatarConfig(),
                messagesState = activeMessages,
                onBack = { activeChat = null },
                onSendMessage = { text, onSent ->
                    vm.sendMessage(openChat.chatId, openChat.memberUids, text, onSent)
                },
                onBlockPartner = { vm.blockUser(openChat.partnerUid, openChat.partnerName) },
                onReportPartner = { reason, details ->
                    vm.submitReport(openChat.partnerUid, "PROFILE", reason, details)
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            )
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        tonalElevation = 4.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        PrismaTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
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
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        PrismaTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (currentTab) {
                        PrismaTab.DISCOVER -> DiscoverScreen(
                            currentUserId = currentUserId,
                            profilesState = discoverState,
                            blockedUids = blockedUids,
                            connectedUids = connectedUids,
                            onToggleConnection = { target, saved ->
                                vm.toggleConnection(target, saved)
                            },
                            onStartChat = { target ->
                                vm.openOrCreateChat(
                                    myName = myProfile?.displayName ?: "Prisma",
                                    otherUserId = target.userId,
                                    otherName = target.displayName
                                ) { chatId ->
                                    activeChat = ActiveChat(
                                        chatId = chatId,
                                        memberUids = listOf(currentUserId, target.userId).sorted(),
                                        partnerUid = target.userId,
                                        partnerName = target.displayName
                                    )
                                }
                            },
                            onBlockUser = { target -> vm.blockUser(target.userId, target.displayName) },
                            onReportUser = { target, reason, details ->
                                vm.submitReport(target.userId, "PROFILE", reason, details)
                            },
                            onNavigateToAvatar = { currentTab = PrismaTab.AVATAR }
                        )

                        PrismaTab.WALL -> WallScreen(
                            currentUserId = currentUserId,
                            postsState = postsState,
                            heartedIds = heartedIds,
                            blockedUids = blockedUids,
                            isSaving = isSaving,
                            onCreatePost = { body, topic, onDone ->
                                vm.createPost(myProfile, body, topic, onDone)
                            },
                            onDeletePost = { vm.deletePost(it) },
                            onToggleHeart = { vm.togglePostHeart(it) },
                            onBlockUser = { uid, name -> vm.blockUser(uid, name) },
                            onReportPost = { post, reason, details ->
                                vm.submitReport(post.id, "POST", reason, details)
                            }
                        )

                        PrismaTab.CHATS -> ChatsInboxScreen(
                            currentUserId = currentUserId,
                            chatsState = chatsState,
                            knownProfiles = knownProfiles,
                            blockedUids = blockedUids,
                            onOpenThread = { thread ->
                                val otherUid = thread.memberUids.firstOrNull { it != currentUserId }.orEmpty()
                                val name = knownProfiles[otherUid]?.displayName
                                    ?: thread.memberNames[otherUid]
                                    ?: "Persona Prisma"
                                activeChat = ActiveChat(
                                    chatId = thread.id,
                                    memberUids = thread.memberUids,
                                    partnerUid = otherUid,
                                    partnerName = name
                                )
                            },
                            onGoDiscover = { currentTab = PrismaTab.DISCOVER }
                        )

                        PrismaTab.AVATAR -> AvatarStudioScreen(
                            existingProfile = myProfile,
                            settings = settings,
                            isOnboarding = false,
                            isSaving = isSaving,
                            onSave = { name, pronouns, tags, bio, city, lookingFor, discoverable, avatar ->
                                vm.saveProfile(name, pronouns, tags, bio, city, lookingFor, discoverable, avatar)
                            },
                            onUnblockUser = { vm.unblockUser(it) },
                            onSignOut = {
                                activeChat = null
                                vm.stopObservingMessages()
                                signOutUser(credentialManager, scope, onSignedOut)
                            }
                        )
                    }
                }
            }
        }
    }

    if (showGuidelinesPrompt) {
        CommunityGuidelinesDialog(
            onDismiss = {
                showGuidelinesPrompt = false
                vm.acceptGuidelines()
            },
            onAccept = {
                showGuidelinesPrompt = false
                vm.acceptGuidelines()
            }
        )
    }
}
