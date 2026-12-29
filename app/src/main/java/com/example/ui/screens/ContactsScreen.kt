package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.PersonAddAlt1
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CallType
import com.example.data.model.ContactEntity
import com.example.ui.components.CircularIconAction
import com.example.ui.components.MessengerAvatar
import com.example.ui.components.OnlineStatusDot
import com.example.ui.components.PillSearchBar
import com.example.ui.components.TimeUtils
import com.example.ui.theme.AirCallTokens

@Composable
fun ContactsScreen(
    contacts: List<ContactEntity>,
    totalCount: Int,
    onlineCount: Int,
    searchQuery: String,
    showOnlineOnly: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onOnlineOnlyChange: (Boolean) -> Unit,
    onOpenChat: (Long) -> Unit,
    onStartCall: (ContactEntity, CallType) -> Unit,
    onAddContact: (name: String, username: String, phone: String, bio: String, isOnline: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    val extended = AirCallTokens.colors

    val onlineList = remember(contacts) { contacts.filter { it.isOnline } }
    val offlineList = remember(contacts) { contacts.filter { !it.isOnline } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Contacts",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OnlineStatusDot(isOnline = true, size = 8.dp)
                    Text(
                        text = "$onlineCount online now",
                        style = MaterialTheme.typography.bodySmall,
                        color = extended.onlineGreen
                    )
                }
            }
            CircularIconAction(
                icon = Icons.Rounded.PersonAddAlt1,
                contentDescription = "Add contact",
                onClick = { showAddDialog = true },
                modifier = Modifier.testTag("add_contact_button")
            )
        }

        // Top Search Bar
        PillSearchBar(
            query = searchQuery,
            onQueryChange = onSearchQueryChange,
            placeholder = "Search contacts by name or handle",
            testTag = "contacts_search_input",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )

        // All / Online Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !showOnlineOnly,
                onClick = { onOnlineOnlyChange(false) },
                label = { Text("All ($totalCount)") },
                modifier = Modifier.testTag("contacts_filter_all"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.primary
                )
            )
            FilterChip(
                selected = showOnlineOnly,
                onClick = { onOnlineOnlyChange(true) },
                label = { Text("Online ($onlineCount)") },
                leadingIcon = { OnlineStatusDot(isOnline = true, size = 8.dp) },
                modifier = Modifier.testTag("contacts_filter_online"),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = extended.onlineGreen.copy(alpha = 0.14f),
                    selectedLabelColor = extended.onlineGreen
                )
            )
        }

        if (contacts.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 64.dp, start = 32.dp, end = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.PersonSearch,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "No contacts found",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Try a different search or add a new contact.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                if (onlineList.isNotEmpty()) {
                    item(key = "section_online") {
                        Text(
                            text = "ACTIVE NOW (${onlineList.size})",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                    items(onlineList, key = { "contact_on_${it.id}" }) { contact ->
                        ContactListRow(
                            contact = contact,
                            onChatClick = { onOpenChat(contact.id) },
                            onVoiceCall = { onStartCall(contact, CallType.VOICE) },
                            onVideoCall = { onStartCall(contact, CallType.VIDEO) }
                        )
                    }
                }

                if (offlineList.isNotEmpty() && !showOnlineOnly) {
                    item(key = "section_offline") {
                        Text(
                            text = "OFFLINE (${offlineList.size})",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp)
                        )
                    }
                    items(offlineList, key = { "contact_off_${it.id}" }) { contact ->
                        ContactListRow(
                            contact = contact,
                            onChatClick = { onOpenChat(contact.id) },
                            onVoiceCall = { onStartCall(contact, CallType.VOICE) },
                            onVideoCall = { onStartCall(contact, CallType.VIDEO) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddContactDialog(
            onDismiss = { showAddDialog = false },
            onSave = { name, username, phone, bio, online ->
                onAddContact(name, username, phone, bio, online)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun ContactListRow(
    contact: ContactEntity,
    onChatClick: () -> Unit,
    onVoiceCall: () -> Unit,
    onVideoCall: () -> Unit
) {
    val extended = AirCallTokens.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onChatClick)
            .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
            .testTag("contact_item_${contact.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MessengerAvatar(
            name = contact.name,
            colorStart = contact.avatarColorStart,
            colorEnd = contact.avatarColorEnd,
            size = 48.dp,
            isOnline = contact.isOnline,
            showStatusDot = true
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            // Contact name + explicit online/offline status indicator right next to the name
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = contact.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (contact.isOnline) extended.onlineGreen.copy(alpha = 0.14f)
                            else extended.offlineGray.copy(alpha = 0.16f)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    OnlineStatusDot(isOnline = contact.isOnline, size = 7.dp)
                    Text(
                        text = if (contact.isOnline) "Online" else "Offline",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (contact.isOnline) extended.onlineGreen
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (contact.isOnline) contact.bio.ifBlank { "Active now" }
                else TimeUtils.formatLastSeen(false, contact.lastSeenMinutesAgo),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Authentic Messenger Quick Actions (48.dp touch targets!)
        IconButton(
            onClick = onChatClick,
            modifier = Modifier.testTag("contact_chat_${contact.id}")
        ) {
            Icon(
                imageVector = Icons.Rounded.ChatBubble,
                contentDescription = "Message ${contact.name}",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        IconButton(
            onClick = onVoiceCall,
            modifier = Modifier.testTag("contact_call_${contact.id}")
        ) {
            Icon(
                imageVector = Icons.Rounded.Call,
                contentDescription = "Call ${contact.name}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
        IconButton(
            onClick = onVideoCall,
            modifier = Modifier.testTag("contact_video_${contact.id}")
        ) {
            Icon(
                imageVector = Icons.Rounded.Videocam,
                contentDescription = "Video call ${contact.name}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun AddContactDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, username: String, phone: String, bio: String, isOnline: Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var isOnline by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add contact", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_contact_name_input")
                )
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username (e.g. @alex)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Bio / Status") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Show as Online",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Switch(checked = isOnline, onCheckedChange = { isOnline = it })
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(name, username, phone, bio, isOnline) },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("save_contact_button")
            ) {
                Text("Add", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
