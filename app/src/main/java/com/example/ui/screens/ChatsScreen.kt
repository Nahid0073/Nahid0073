package com.example.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MarkChatRead
import androidx.compose.material.icons.outlined.MarkChatUnread
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserProfilePrefs
import com.example.data.model.ContactEntity
import com.example.data.model.MessageStatus
import com.example.data.model.StoryEntity
import com.example.ui.components.CircularIconAction
import com.example.ui.components.MessengerAvatar
import com.example.ui.components.PillSearchBar
import com.example.ui.components.ReadReceiptIcon
import com.example.ui.components.TimeUtils
import com.example.ui.theme.AirCallTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatsScreen(
    conversations: List<ContactEntity>,
    allContacts: List<ContactEntity>,
    stories: List<StoryEntity>,
    searchQuery: String,
    typingContactId: Long?,
    profilePrefs: UserProfilePrefs,
    onSearchQueryChange: (String) -> Unit,
    onOpenChat: (Long) -> Unit,
    onOpenProfile: () -> Unit,
    onUpdateNote: (String) -> Unit,
    onOpenStory: (StoryEntity) -> Unit,
    onCreateStory: () -> Unit,
    onTogglePin: (ContactEntity) -> Unit,
    onToggleMute: (ContactEntity) -> Unit,
    onToggleRead: (ContactEntity) -> Unit,
    onDeleteConversation: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showNoteDialog by remember { mutableStateOf(false) }
    var showComposeSheet by remember { mutableStateOf(false) }

    val activeContacts = remember(allContacts) {
        allContacts.filter { it.isOnline || it.statusNote.isNotBlank() }
    }
    val storyByContactId = remember(stories) {
        stories.filter { it.contactId != null }.associateBy { it.contactId!! }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Authentic Messenger Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onOpenProfile)
                    .testTag("profile_avatar_button")
            ) {
                MessengerAvatar(
                    name = profilePrefs.displayName,
                    colorStart = 0xFF0099FF,
                    colorEnd = 0xFF6D3BFF,
                    size = 40.dp,
                    isOnline = true,
                    showStatusDot = true
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Chats",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            CircularIconAction(
                icon = Icons.Outlined.CameraAlt,
                contentDescription = "New story",
                onClick = onCreateStory,
                modifier = Modifier.testTag("new_story_button")
            )
            CircularIconAction(
                icon = Icons.Outlined.Edit,
                contentDescription = "New message",
                onClick = { showComposeSheet = true },
                modifier = Modifier.testTag("compose_chat_button")
            )
        }

        // Rounded Pill Search Bar
        PillSearchBar(
            query = searchQuery,
            onQueryChange = onSearchQueryChange,
            placeholder = "Search",
            testTag = "chats_search_input",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            // Horizontal Active Friends & Notes Tray (hidden when searching)
            if (searchQuery.isBlank()) {
                item(key = "notes_tray") {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 8.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item(key = "my_note") {
                            MyNoteItem(
                                displayName = profilePrefs.displayName,
                                note = profilePrefs.statusNote,
                                onClick = { showNoteDialog = true }
                            )
                        }
                        items(activeContacts, key = { "active_${it.id}" }) { contact ->
                            val story = storyByContactId[contact.id]
                            ActiveFriendNoteItem(
                                contact = contact,
                                hasStory = story != null,
                                isStoryViewed = story?.isViewed == true,
                                onClick = {
                                    if (story != null) onOpenStory(story)
                                    else onOpenChat(contact.id)
                                }
                            )
                        }
                    }
                }
            }

            if (conversations.isEmpty()) {
                item(key = "empty_chats") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 64.dp, start = 32.dp, end = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChatBubbleOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (searchQuery.isNotBlank()) "No matching chats" else "Start a conversation",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (searchQuery.isNotBlank())
                                "Try searching by another name or message."
                            else "Tap the compose icon at the top to send your first message.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(conversations, key = { "conv_${it.id}" }) { contact ->
                    val story = storyByContactId[contact.id]
                    ConversationRow(
                        contact = contact,
                        isTyping = typingContactId == contact.id,
                        hasStory = story != null,
                        isStoryViewed = story?.isViewed == true,
                        onClick = { onOpenChat(contact.id) },
                        onTogglePin = { onTogglePin(contact) },
                        onToggleMute = { onToggleMute(contact) },
                        onToggleRead = { onToggleRead(contact) },
                        onDelete = { onDeleteConversation(contact.id) }
                    )
                }
            }
        }
    }

    if (showNoteDialog) {
        var noteDraft by remember { mutableStateOf(profilePrefs.statusNote) }
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text("Share a note", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { if (it.length <= 60) noteDraft = it },
                    placeholder = { Text("What's on your mind?") },
                    supportingText = { Text("${noteDraft.length}/60") },
                    singleLine = false,
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateNote(noteDraft)
                        showNoteDialog = false
                    }
                ) { Text("Share") }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showComposeSheet) {
        var composeQuery by remember { mutableStateOf("") }
        val matches = remember(allContacts, composeQuery) {
            val q = composeQuery.trim().lowercase()
            if (q.isEmpty()) allContacts
            else allContacts.filter {
                it.name.lowercase().contains(q) || it.username.lowercase().contains(q)
            }
        }
        ModalBottomSheet(
            onDismissRequest = { showComposeSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "New message",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
                PillSearchBar(
                    query = composeQuery,
                    onQueryChange = { composeQuery = it },
                    placeholder = "To: Type a name",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
                HorizontalDivider(color = AirCallTokens.colors.divider)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                ) {
                    items(matches, key = { "compose_${it.id}" }) { contact ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showComposeSheet = false
                                    onOpenChat(contact.id)
                                }
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MessengerAvatar(
                                name = contact.name,
                                colorStart = contact.avatarColorStart,
                                colorEnd = contact.avatarColorEnd,
                                size = 44.dp,
                                isOnline = contact.isOnline
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = contact.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = TimeUtils.formatLastSeen(contact.isOnline, contact.lastSeenMinutesAgo),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (contact.isOnline) AirCallTokens.colors.onlineGreen
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MyNoteItem(
    displayName: String,
    note: String,
    onClick: () -> Unit
) {
    val extended = AirCallTokens.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(74.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
            .testTag("my_note_item")
    ) {
        Box(contentAlignment = Alignment.BottomCenter, modifier = Modifier.height(74.dp)) {
            Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                MessengerAvatar(
                    name = displayName,
                    colorStart = 0xFF0099FF,
                    colorEnd = 0xFF6D3BFF,
                    size = 56.dp,
                    isOnline = false,
                    showStatusDot = false
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.background)
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Update note",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            // Floating Note Speech Bubble
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = 0.dp)
                    .shadow(3.dp, RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .background(extended.noteBubbleBg)
                    .border(0.5.dp, extended.divider, RoundedCornerShape(12.dp))
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(
                    text = note.ifBlank { "Note..." },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = "Your note",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ActiveFriendNoteItem(
    contact: ContactEntity,
    hasStory: Boolean,
    isStoryViewed: Boolean,
    onClick: () -> Unit
) {
    val extended = AirCallTokens.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(74.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
    ) {
        Box(contentAlignment = Alignment.BottomCenter, modifier = Modifier.height(74.dp)) {
            MessengerAvatar(
                name = contact.name,
                colorStart = contact.avatarColorStart,
                colorEnd = contact.avatarColorEnd,
                size = 54.dp,
                isOnline = contact.isOnline,
                hasStoryRing = hasStory,
                isStoryViewed = isStoryViewed
            )
            if (contact.statusNote.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .shadow(3.dp, RoundedCornerShape(12.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .background(extended.noteBubbleBg)
                        .border(0.5.dp, extended.divider, RoundedCornerShape(12.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = contact.statusNote,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = contact.name.substringBefore(" "),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ConversationRow(
    contact: ContactEntity,
    isTyping: Boolean,
    hasStory: Boolean,
    isStoryViewed: Boolean,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleRead: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val isUnread = contact.unreadCount > 0
    val status = MessageStatus.entries.firstOrNull { it.name == contact.lastMessageStatus }
        ?: MessageStatus.SENT

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = { menuExpanded = true }
                )
                .padding(horizontal = 16.dp, vertical = 9.dp)
                .testTag("conversation_row_${contact.id}"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MessengerAvatar(
                name = contact.name,
                colorStart = contact.avatarColorStart,
                colorEnd = contact.avatarColorEnd,
                size = 54.dp,
                isOnline = contact.isOnline,
                hasStoryRing = hasStory,
                isStoryViewed = isStoryViewed
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = contact.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = if (isUnread) FontWeight.Bold else FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (contact.isPinned) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = "Pinned",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    if (contact.isMuted) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsOff,
                            contentDescription = "Muted",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isTyping) "Typing..." else contact.lastMessagePreview,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isUnread || isTyping) FontWeight.SemiBold else FontWeight.Normal,
                            fontStyle = if (isTyping) FontStyle.Italic else FontStyle.Normal
                        ),
                        color = when {
                            isTyping -> MaterialTheme.colorScheme.primary
                            isUnread -> MaterialTheme.colorScheme.onSurface
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Text(
                        text = " · ${TimeUtils.formatConversationTime(contact.lastMessageTime)}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = if (isUnread) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = if (isUnread) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (isUnread) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (contact.unreadCount > 9) "9+" else contact.unreadCount.toString(),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else if (contact.lastMessageFromMe) {
                ReadReceiptIcon(status = status, iconSize = 17.dp)
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(if (contact.isPinned) "Unpin chat" else "Pin chat") },
                leadingIcon = { Icon(Icons.Outlined.PushPin, contentDescription = null) },
                onClick = { menuExpanded = false; onTogglePin() }
            )
            DropdownMenuItem(
                text = { Text(if (contact.isMuted) "Unmute notifications" else "Mute notifications") },
                leadingIcon = {
                    Icon(
                        if (contact.isMuted) Icons.Outlined.NotificationsActive else Icons.Outlined.NotificationsOff,
                        contentDescription = null
                    )
                },
                onClick = { menuExpanded = false; onToggleMute() }
            )
            DropdownMenuItem(
                text = { Text(if (isUnread) "Mark as read" else "Mark as unread") },
                leadingIcon = {
                    Icon(
                        if (isUnread) Icons.Outlined.MarkChatRead else Icons.Outlined.MarkChatUnread,
                        contentDescription = null
                    )
                },
                onClick = { menuExpanded = false; onToggleRead() }
            )
            DropdownMenuItem(
                text = { Text("Delete chat", color = AirCallTokens.colors.missedRed) },
                leadingIcon = {
                    Icon(
                        Icons.Outlined.Delete,
                        contentDescription = null,
                        tint = AirCallTokens.colors.missedRed
                    )
                },
                onClick = { menuExpanded = false; onDelete() }
            )
        }
    }
}
