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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallMissed
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.rounded.AddIcCall
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CallDirection
import com.example.data.model.CallLogEntity
import com.example.data.model.CallType
import com.example.data.model.ContactEntity
import com.example.ui.components.CircularIconAction
import com.example.ui.components.MessengerAvatar
import com.example.ui.components.TimeUtils
import com.example.ui.theme.AirCallTokens

private enum class CallFilter(val label: String) {
    ALL("All"),
    MISSED("Missed"),
    VIDEO("Video")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CallsScreen(
    callLogs: List<CallLogEntity>,
    contacts: List<ContactEntity>,
    onStartCall: (ContactEntity, CallType) -> Unit,
    onDeleteCall: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = AirCallTokens.colors
    var filter by remember { mutableStateOf(CallFilter.ALL) }
    var showNewCallSheet by remember { mutableStateOf(false) }

    val contactMap = remember(contacts) { contacts.associateBy { it.id } }
    val filteredLogs = remember(callLogs, filter) {
        when (filter) {
            CallFilter.ALL -> callLogs
            CallFilter.MISSED -> callLogs.filter { it.direction == CallDirection.MISSED.name }
            CallFilter.VIDEO -> callLogs.filter { it.callType == CallType.VIDEO.name }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Calls",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            CircularIconAction(
                icon = Icons.Rounded.AddIcCall,
                contentDescription = "New call",
                onClick = { showNewCallSheet = true },
                modifier = Modifier.testTag("new_call_button")
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CallFilter.entries.forEach { tab ->
                FilterChip(
                    selected = filter == tab,
                    onClick = { filter = tab },
                    label = { Text(tab.label) }
                )
            }
        }

        if (filteredLogs.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 72.dp, start = 32.dp, end = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.Call,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "No calls yet",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tap the phone icon to start an Air Call voice or video call.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                item(key = "calls_header") {
                    Text(
                        text = "RECENT",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
                items(filteredLogs, key = { "call_${it.id}" }) { log ->
                    val contact = contactMap[log.contactId] ?: return@items
                    val isMissed = log.direction == CallDirection.MISSED.name
                    val isVideo = log.callType == CallType.VIDEO.name
                    val dirIcon = when (log.direction) {
                        CallDirection.INCOMING.name -> Icons.AutoMirrored.Rounded.CallReceived
                        CallDirection.MISSED.name -> Icons.AutoMirrored.Rounded.CallMissed
                        else -> Icons.AutoMirrored.Rounded.CallMade
                    }
                    val dirLabel = when (log.direction) {
                        CallDirection.INCOMING.name -> "Incoming"
                        CallDirection.MISSED.name -> "Missed"
                        else -> "Outgoing"
                    }
                    val durationStr = TimeUtils.formatCallDuration(log.durationSeconds)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onStartCall(contact, if (isVideo) CallType.VIDEO else CallType.VOICE)
                            }
                            .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MessengerAvatar(
                            name = contact.name,
                            colorStart = contact.avatarColorStart,
                            colorEnd = contact.avatarColorEnd,
                            size = 48.dp,
                            isOnline = contact.isOnline
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = contact.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isMissed) extended.missedRed else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = dirIcon,
                                    contentDescription = dirLabel,
                                    tint = if (isMissed) extended.missedRed else extended.onlineGreen,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = buildString {
                                        append(if (isVideo) "$dirLabel video" else dirLabel)
                                        append(" · ")
                                        append(TimeUtils.formatConversationTime(log.timestamp))
                                        if (durationStr.isNotEmpty()) append(" · $durationStr")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = { onDeleteCall(log.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Remove call log",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                onStartCall(contact, if (isVideo) CallType.VIDEO else CallType.VOICE)
                            }
                        ) {
                            Icon(
                                imageVector = if (isVideo) Icons.Rounded.Videocam else Icons.Rounded.Call,
                                contentDescription = "Call back ${contact.name}",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showNewCallSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNewCallSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                Text(
                    text = "Start a call",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
                HorizontalDivider(color = extended.divider)
                LazyColumn(modifier = Modifier.height(320.dp)) {
                    items(contacts, key = { "newcall_${it.id}" }) { contact ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MessengerAvatar(
                                name = contact.name,
                                colorStart = contact.avatarColorStart,
                                colorEnd = contact.avatarColorEnd,
                                size = 42.dp,
                                isOnline = contact.isOnline
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = contact.name,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    showNewCallSheet = false
                                    onStartCall(contact, CallType.VOICE)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Call,
                                    contentDescription = "Voice call ${contact.name}",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = {
                                    showNewCallSheet = false
                                    onStartCall(contact, CallType.VIDEO)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Videocam,
                                    contentDescription = "Video call ${contact.name}",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
