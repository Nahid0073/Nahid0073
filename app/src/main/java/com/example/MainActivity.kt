package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.People
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.ThemeMode
import com.example.ui.components.UnreadCountBadge
import com.example.ui.screens.CallOverlayScreen
import com.example.ui.screens.CallsScreen
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.ChatsScreen
import com.example.ui.screens.ContactsScreen
import com.example.ui.screens.CreateStoryDialog
import com.example.ui.screens.ProfileSettingsSheet
import com.example.ui.screens.StoriesScreen
import com.example.ui.screens.StoryViewerDialog
import com.example.ui.theme.AirCallTheme
import com.example.ui.theme.AirCallTokens
import com.example.viewmodel.AirCallViewModel
import com.example.viewmodel.MainTab

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: AirCallViewModel = viewModel()
            val prefs by viewModel.profilePrefs.collectAsStateWithLifecycle()
            val darkTheme = when (prefs.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            AirCallTheme(darkTheme = darkTheme) {
                AirCallRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun AirCallRoot(viewModel: AirCallViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val conversations by viewModel.filteredConversations.collectAsStateWithLifecycle()
    val allContacts by viewModel.allContacts.collectAsStateWithLifecycle()
    val contacts by viewModel.filteredContacts.collectAsStateWithLifecycle()
    val unreadCount by viewModel.totalUnreadCount.collectAsStateWithLifecycle()
    val onlineCount by viewModel.onlineContactsCount.collectAsStateWithLifecycle()
    val chatsSearch by viewModel.chatsSearchQuery.collectAsStateWithLifecycle()
    val contactsSearch by viewModel.contactsSearchQuery.collectAsStateWithLifecycle()
    val showOnlineOnly by viewModel.showOnlineOnlyContacts.collectAsStateWithLifecycle()
    val callLogs by viewModel.callLogs.collectAsStateWithLifecycle()
    val stories by viewModel.stories.collectAsStateWithLifecycle()
    val activeChatContact by viewModel.activeChatContact.collectAsStateWithLifecycle()
    val activeChatMessages by viewModel.activeChatMessages.collectAsStateWithLifecycle()
    val typingContactId by viewModel.typingContactId.collectAsStateWithLifecycle()
    val activeCall by viewModel.activeCall.collectAsStateWithLifecycle()
    val activeStory by viewModel.activeStory.collectAsStateWithLifecycle()
    val showProfileSheet by viewModel.showProfileSheet.collectAsStateWithLifecycle()
    val prefs by viewModel.profilePrefs.collectAsStateWithLifecycle()

    var showQuickStoryDialog by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isExpanded = maxWidth >= 840.dp
        val extended = AirCallTokens.colors

        val tabContent: @Composable (Modifier) -> Unit = { contentMod ->
            when (selectedTab) {
                MainTab.CHATS -> ChatsScreen(
                    conversations = conversations,
                    allContacts = allContacts,
                    stories = stories,
                    searchQuery = chatsSearch,
                    typingContactId = typingContactId,
                    profilePrefs = prefs,
                    onSearchQueryChange = viewModel::updateChatsSearch,
                    onOpenChat = viewModel::openChat,
                    onOpenProfile = viewModel::openProfileSheet,
                    onUpdateNote = viewModel::updateStatusNote,
                    onOpenStory = viewModel::openStory,
                    onCreateStory = { showQuickStoryDialog = true },
                    onTogglePin = viewModel::togglePinned,
                    onToggleMute = viewModel::toggleMuted,
                    onToggleRead = viewModel::toggleReadStatus,
                    onDeleteConversation = viewModel::deleteContact,
                    modifier = contentMod
                )

                MainTab.CALLS -> CallsScreen(
                    callLogs = callLogs,
                    contacts = allContacts,
                    onStartCall = viewModel::startCall,
                    onDeleteCall = viewModel::deleteCallLog,
                    modifier = contentMod
                )

                MainTab.PEOPLE -> ContactsScreen(
                    contacts = contacts,
                    totalCount = allContacts.size,
                    onlineCount = onlineCount,
                    searchQuery = contactsSearch,
                    showOnlineOnly = showOnlineOnly,
                    onSearchQueryChange = viewModel::updateContactsSearch,
                    onOnlineOnlyChange = viewModel::setOnlineOnlyFilter,
                    onOpenChat = viewModel::openChat,
                    onStartCall = viewModel::startCall,
                    onAddContact = { name, handle, phone, bio, online ->
                        viewModel.addContact(name, handle, phone, bio, online)
                    },
                    modifier = contentMod
                )

                MainTab.STORIES -> StoriesScreen(
                    stories = stories,
                    myName = prefs.displayName,
                    onOpenStory = viewModel::openStory,
                    onCreateStory = viewModel::addMyStory,
                    modifier = contentMod
                )
            }
        }

        if (isExpanded) {
            // Adaptive Tablet / Foldable Layout: NavigationRail + List-Detail
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    MainTab.entries.forEach { tab ->
                        val selected = selectedTab == tab
                        val icon = tabIcon(tab, selected)
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                TabIconWithBadge(tab, icon, unreadCount)
                            },
                            label = { Text(tab.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
                VerticalDivider(color = extended.divider)
                Box(modifier = Modifier.width(380.dp).fillMaxHeight()) {
                    tabContent(Modifier.fillMaxSize())
                }
                VerticalDivider(color = extended.divider)
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    val chatContact = activeChatContact
                    if (chatContact != null) {
                        ChatDetailScreen(
                            contact = chatContact,
                            messages = activeChatMessages,
                            isTyping = typingContactId == chatContact.id,
                            showBackButton = false,
                            onBack = viewModel::closeChat,
                            onSendMessage = { viewModel.sendTextMessage(chatContact.id, it) },
                            onSendLike = { viewModel.sendLike(chatContact.id) },
                            onSendImage = { viewModel.sendImageMessage(chatContact.id, it) },
                            onSendVoice = { viewModel.sendVoiceMessage(chatContact.id, it) },
                            onToggleReaction = viewModel::toggleReaction,
                            onDeleteMessage = viewModel::deleteMessage,
                            onStartCall = { viewModel.startCall(chatContact, it) },
                            onChangeTheme = { viewModel.updateChatTheme(chatContact.id, it) },
                            onToggleMute = { viewModel.toggleMuted(chatContact) },
                            onTogglePin = { viewModel.togglePinned(chatContact) },
                            onClearChat = { viewModel.clearChat(chatContact.id) },
                            onDeleteContact = { viewModel.deleteContact(chatContact.id) }
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Select a chat to start messaging",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            // Compact Phone Layout: Scaffold with Messenger Bottom Navigation Bar
            val showChat = activeChatContact != null
            AnimatedContent(
                targetState = showChat,
                transitionSpec = {
                    if (targetState) {
                        (slideInHorizontally { it / 3 } + fadeIn()) togetherWith fadeOut()
                    } else {
                        fadeIn() togetherWith (slideOutHorizontally { it / 3 } + fadeOut())
                    }
                },
                label = "chat_nav"
            ) { inChat ->
                val chatContact = activeChatContact
                if (inChat && chatContact != null) {
                    ChatDetailScreen(
                        contact = chatContact,
                        messages = activeChatMessages,
                        isTyping = typingContactId == chatContact.id,
                        showBackButton = true,
                        onBack = viewModel::closeChat,
                        onSendMessage = { viewModel.sendTextMessage(chatContact.id, it) },
                        onSendLike = { viewModel.sendLike(chatContact.id) },
                        onSendImage = { viewModel.sendImageMessage(chatContact.id, it) },
                        onSendVoice = { viewModel.sendVoiceMessage(chatContact.id, it) },
                        onToggleReaction = viewModel::toggleReaction,
                        onDeleteMessage = viewModel::deleteMessage,
                        onStartCall = { viewModel.startCall(chatContact, it) },
                        onChangeTheme = { viewModel.updateChatTheme(chatContact.id, it) },
                        onToggleMute = { viewModel.toggleMuted(chatContact) },
                        onTogglePin = { viewModel.togglePinned(chatContact) },
                        onClearChat = { viewModel.clearChat(chatContact.id) },
                        onDeleteContact = { viewModel.deleteContact(chatContact.id) }
                    )
                } else {
                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        bottomBar = {
                            Box {
                                HorizontalDivider(color = extended.divider, thickness = 0.5.dp)
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 0.dp
                                ) {
                                    MainTab.entries.forEach { tab ->
                                        val selected = selectedTab == tab
                                        val icon = tabIcon(tab, selected)
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTab(tab) },
                                            icon = {
                                                TabIconWithBadge(tab, icon, unreadCount)
                                            },
                                            label = {
                                                Text(
                                                    text = tab.label,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                indicatorColor = Color.Transparent
                                            ),
                                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            Scaffold(
                                containerColor = MaterialTheme.colorScheme.background
                            ) { safeTop ->
                                tabContent(Modifier.padding(top = safeTop.calculateTopPadding()))
                            }
                        }
                    }
                }
            }
        }

        // Full-Screen Calling Overlay
        AnimatedVisibility(
            visible = activeCall != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            activeCall?.let { call ->
                CallOverlayScreen(
                    callState = call,
                    onToggleMute = viewModel::toggleCallMute,
                    onToggleSpeaker = viewModel::toggleCallSpeaker,
                    onToggleCamera = viewModel::toggleCallCamera,
                    onEndCall = viewModel::endCall
                )
            }
        }

        // Full-Screen Story Viewer
        activeStory?.let { story ->
            StoryViewerDialog(
                story = story,
                onDismiss = viewModel::closeStory,
                onReply = { reply -> viewModel.replyToStory(story, reply) }
            )
        }

        // Quick Story Creation from Chats Header Camera Icon
        if (showQuickStoryDialog) {
            CreateStoryDialog(
                onDismiss = { showQuickStoryDialog = false },
                onPost = { caption, emoji, gradient ->
                    viewModel.addMyStory(caption, emoji, gradient)
                    showQuickStoryDialog = false
                }
            )
        }

        // Profile & Appearance Settings Sheet
        if (showProfileSheet) {
            ProfileSettingsSheet(
                prefs = prefs,
                onDismiss = viewModel::closeProfileSheet,
                onSaveName = viewModel::updateDisplayName,
                onSaveNote = viewModel::updateStatusNote,
                onSelectThemeMode = viewModel::updateThemeMode
            )
        }
    }
}

private fun tabIcon(tab: MainTab, selected: Boolean): ImageVector {
    return when (tab) {
        MainTab.CHATS -> if (selected) Icons.Rounded.ChatBubble else Icons.Outlined.ChatBubbleOutline
        MainTab.CALLS -> if (selected) Icons.Rounded.Call else Icons.Outlined.Call
        MainTab.PEOPLE -> if (selected) Icons.Rounded.People else Icons.Outlined.PeopleOutline
        MainTab.STORIES -> if (selected) Icons.Rounded.AutoStories else Icons.Outlined.AutoStories
    }
}

@Composable
private fun TabIconWithBadge(
    tab: MainTab,
    icon: ImageVector,
    unreadCount: Int
) {
    if (tab == MainTab.CHATS && unreadCount > 0) {
        BadgedBox(badge = { UnreadCountBadge(unreadCount) }) {
            Icon(imageVector = icon, contentDescription = tab.label, modifier = Modifier.size(24.dp))
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.label, modifier = Modifier.size(24.dp))
    }
}
