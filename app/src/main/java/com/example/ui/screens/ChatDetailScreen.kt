package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CallType
import com.example.data.model.ChatTheme
import com.example.data.model.ContactEntity
import com.example.data.model.MessageEntity
import com.example.data.model.MessageStatus
import com.example.data.model.MessageType
import com.example.ui.components.MessengerAvatar
import com.example.ui.components.ReadReceiptIcon
import com.example.ui.components.TimeUtils
import com.example.ui.components.TypingIndicatorBubble
import com.example.ui.components.VoiceWaveformBubble
import com.example.ui.theme.AirCallTokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private val quickReactions = listOf("❤️", "😂", "😮", "😢", "😠", "👍")
private val quickEmojis = listOf("😊", "😂", "❤️", "😍", "🔥", "👍", "🙏", "🎉", "😎", "🥺", "✨", "🚀", "☕", "🙌")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    contact: ContactEntity,
    messages: List<MessageEntity>,
    isTyping: Boolean,
    showBackButton: Boolean = true,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onSendLike: () -> Unit,
    onSendImage: (String) -> Unit,
    onSendVoice: (Int) -> Unit,
    onToggleReaction: (MessageEntity, String) -> Unit,
    onDeleteMessage: (Long) -> Unit,
    onStartCall: (CallType) -> Unit,
    onChangeTheme: (ChatTheme) -> Unit,
    onToggleMute: () -> Unit,
    onTogglePin: () -> Unit,
    onClearChat: () -> Unit,
    onDeleteContact: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (showBackButton) {
        BackHandler(onBack = onBack)
    }

    val extended = AirCallTokens.colors
    val theme = remember(contact.chatTheme) {
        ChatTheme.entries.firstOrNull { it.name == contact.chatTheme } ?: ChatTheme.CLASSIC_BLUE
    }
    val accentColor = Color(theme.solidHex)
    val bubbleGradient = Brush.linearGradient(listOf(Color(theme.startHex), Color(theme.endHex)))

    var draft by remember { mutableStateOf("") }
    var showEmojiTray by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var reactionTarget by remember { mutableStateOf<MessageEntity?>(null) }

    val listState = rememberLazyListState()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onSendImage(uri.toString())
        }
    }

    LaunchedEffect(messages.size, isTyping) {
        val total = messages.size + if (isTyping) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingSeconds = 1
            while (isRecording) {
                delay(1000)
                recordingSeconds++
            }
        } else {
            recordingSeconds = 0
        }
    }

    val lastOutgoingId = remember(messages) { messages.lastOrNull { it.isFromMe }?.id }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Authentic Messenger Chat Top Bar
        Surface(
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 1.dp,
            shadowElevation = 0.5.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showBackButton) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("chat_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = accentColor
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showInfoSheet = true }
                        .padding(vertical = 4.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MessengerAvatar(
                        name = contact.name,
                        colorStart = contact.avatarColorStart,
                        colorEnd = contact.avatarColorEnd,
                        size = 40.dp,
                        isOnline = contact.isOnline,
                        showStatusDot = true
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = contact.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isTyping) "Typing..."
                            else TimeUtils.formatLastSeen(contact.isOnline, contact.lastSeenMinutesAgo),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontStyle = if (isTyping) FontStyle.Italic else FontStyle.Normal
                            ),
                            color = when {
                                isTyping -> accentColor
                                contact.isOnline -> extended.onlineGreen
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
                IconButton(
                    onClick = { onStartCall(CallType.VOICE) },
                    modifier = Modifier.testTag("chat_voice_call_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = "Voice call",
                        tint = accentColor,
                        modifier = Modifier.size(23.dp)
                    )
                }
                IconButton(
                    onClick = { onStartCall(CallType.VIDEO) },
                    modifier = Modifier.testTag("chat_video_call_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Videocam,
                        contentDescription = "Video call",
                        tint = accentColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
                IconButton(
                    onClick = { showInfoSheet = true },
                    modifier = Modifier.testTag("chat_info_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = "Chat info",
                        tint = accentColor,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }
        }
        HorizontalDivider(color = extended.divider, thickness = 0.5.dp)

        // Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (messages.isEmpty()) {
                item(key = "chat_intro") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        MessengerAvatar(
                            name = contact.name,
                            colorStart = contact.avatarColorStart,
                            colorEnd = contact.avatarColorEnd,
                            size = 80.dp,
                            isOnline = contact.isOnline
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = contact.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = contact.username,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = contact.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            itemsIndexed(messages, key = { _, msg -> msg.id }) { index, msg ->
                val prev = messages.getOrNull(index - 1)
                val next = messages.getOrNull(index + 1)
                val showDayHeader = prev == null || !TimeUtils.isSameDay(prev.timestamp, msg.timestamp)
                val sameSenderPrev = prev != null && prev.isFromMe == msg.isFromMe && !showDayHeader
                val sameSenderNext = next != null && next.isFromMe == msg.isFromMe &&
                    TimeUtils.isSameDay(msg.timestamp, next.timestamp)

                Column(modifier = Modifier.fillMaxWidth()) {
                    if (showDayHeader) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = TimeUtils.formatDayHeader(msg.timestamp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(extended.searchPillBg)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    ChatBubbleRow(
                        message = msg,
                        contact = contact,
                        bubbleGradient = bubbleGradient,
                        accentColor = accentColor,
                        isGroupedTop = sameSenderPrev,
                        isGroupedBottom = sameSenderNext,
                        isLastOutgoing = msg.id == lastOutgoingId,
                        onLongPress = { reactionTarget = msg }
                    )

                    if (!sameSenderNext) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            if (isTyping) {
                item(key = "typing_indicator") {
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        MessengerAvatar(
                            name = contact.name,
                            colorStart = contact.avatarColorStart,
                            colorEnd = contact.avatarColorEnd,
                            size = 28.dp,
                            showStatusDot = false
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TypingIndicatorBubble()
                    }
                }
            }
        }

        // Quick Emoji Tray
        AnimatedVisibility(visible = showEmojiTray) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .border(0.5.dp, extended.divider)
                    .padding(vertical = 8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(quickEmojis) { emoji ->
                    Text(
                        text = emoji,
                        fontSize = 24.sp,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { draft += emoji }
                            .padding(8.dp)
                    )
                }
            }
        }

        // Authentic Messenger Bottom Composer
        HorizontalDivider(color = extended.divider, thickness = 0.5.dp)
        if (isRecording) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { isRecording = false }) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Cancel recording",
                        tint = extended.missedRed
                    )
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(accentColor.copy(alpha = 0.14f))
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(extended.missedRed)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Recording voice note...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = accentColor,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = TimeUtils.formatTimer(recordingSeconds),
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor
                    )
                }
                IconButton(
                    onClick = {
                        val secs = recordingSeconds.coerceAtLeast(1)
                        isRecording = false
                        onSendVoice(secs)
                    },
                    modifier = Modifier.testTag("send_voice_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send voice message",
                        tint = accentColor
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.testTag("pick_photo_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Image,
                        contentDescription = "Send photo",
                        tint = accentColor,
                        modifier = Modifier.size(23.dp)
                    )
                }
                IconButton(
                    onClick = { isRecording = true },
                    modifier = Modifier.testTag("record_voice_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = "Record voice message",
                        tint = accentColor,
                        modifier = Modifier.size(23.dp)
                    )
                }

                // Rounded Pill Text Input with Emoji Toggle
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 42.dp, max = 110.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(extended.searchPillBg)
                        .padding(start = 14.dp, end = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (draft.isEmpty()) {
                            Text(
                                text = "Message",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        BasicTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(accentColor),
                            maxLines = 4,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("chat_message_input")
                        )
                    }
                    IconButton(
                        onClick = { showEmojiTray = !showEmojiTray },
                        modifier = Modifier.testTag("emoji_toggle_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mood,
                            contentDescription = "Toggle emojis",
                            tint = accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                if (draft.isBlank()) {
                    IconButton(
                        onClick = onSendLike,
                        modifier = Modifier.testTag("send_like_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ThumbUp,
                            contentDescription = "Send like",
                            tint = accentColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                } else {
                    IconButton(
                        onClick = {
                            onSendMessage(draft)
                            draft = ""
                        },
                        modifier = Modifier.testTag("send_message_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send message",
                            tint = accentColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }

    // Long-press Emoji Reaction & Delete Dialog
    val selectedMsg = reactionTarget
    if (selectedMsg != null) {
        AlertDialog(
            onDismissRequest = { reactionTarget = null },
            title = null,
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(28.dp))
                            .background(extended.searchPillBg)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        quickReactions.forEach { emoji ->
                            val isSelected = selectedMsg.reaction == emoji
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) accentColor.copy(alpha = 0.22f)
                                        else Color.Transparent
                                    )
                                    .clickable {
                                        onToggleReaction(selectedMsg, emoji)
                                        reactionTarget = null
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = emoji, fontSize = 22.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    TextButton(
                        onClick = {
                            onDeleteMessage(selectedMsg.id)
                            reactionTarget = null
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            tint = extended.missedRed
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Delete message", color = extended.missedRed)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { reactionTarget = null }) { Text("Close") }
            }
        )
    }

    // Chat Info & Theme Customization Bottom Sheet
    if (showInfoSheet) {
        ModalBottomSheet(
            onDismissRequest = { showInfoSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MessengerAvatar(
                    name = contact.name,
                    colorStart = contact.avatarColorStart,
                    colorEnd = contact.avatarColorEnd,
                    size = 76.dp,
                    isOnline = contact.isOnline
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = contact.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${contact.username} • ${TimeUtils.formatLastSeen(contact.isOnline, contact.lastSeenMinutesAgo)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (contact.isOnline) extended.onlineGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (contact.bio.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = contact.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    InfoQuickAction(Icons.Rounded.Call, "Audio", accentColor) {
                        showInfoSheet = false
                        onStartCall(CallType.VOICE)
                    }
                    InfoQuickAction(Icons.Rounded.Videocam, "Video", accentColor) {
                        showInfoSheet = false
                        onStartCall(CallType.VIDEO)
                    }
                    InfoQuickAction(
                        if (contact.isMuted) Icons.Outlined.NotificationsActive else Icons.Outlined.NotificationsOff,
                        if (contact.isMuted) "Unmute" else "Mute",
                        accentColor
                    ) { onToggleMute() }
                    InfoQuickAction(
                        Icons.Rounded.PushPin,
                        if (contact.isPinned) "Unpin" else "Pin",
                        accentColor
                    ) { onTogglePin() }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Chat theme",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ChatTheme.entries.forEach { option ->
                        val selected = option == theme
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onChangeTheme(option) }
                                .padding(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(Color(option.startHex), Color(option.endHex))))
                                    .then(
                                        if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                        else Modifier
                                    )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = option.displayName.substringBefore(" "),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = extended.divider)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = { showInfoSheet = false; onClearChat() }) {
                        Text("Clear messages", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { showInfoSheet = false; onDeleteContact() }) {
                        Text("Delete contact", color = extended.missedRed)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatBubbleRow(
    message: MessageEntity,
    contact: ContactEntity,
    bubbleGradient: Brush,
    accentColor: Color,
    isGroupedTop: Boolean,
    isGroupedBottom: Boolean,
    isLastOutgoing: Boolean,
    onLongPress: () -> Unit
) {
    val extended = AirCallTokens.colors
    val status = MessageStatus.entries.firstOrNull { it.name == message.status } ?: MessageStatus.SENT
    val type = MessageType.entries.firstOrNull { it.name == message.messageType } ?: MessageType.TEXT

    val bubbleShape = if (message.isFromMe) {
        RoundedCornerShape(
            topStart = 20.dp,
            bottomStart = 20.dp,
            topEnd = if (isGroupedTop) 6.dp else 20.dp,
            bottomEnd = if (isGroupedBottom) 6.dp else 20.dp
        )
    } else {
        RoundedCornerShape(
            topStart = if (isGroupedTop) 6.dp else 20.dp,
            bottomStart = if (isGroupedBottom) 6.dp else 20.dp,
            topEnd = 20.dp,
            bottomEnd = 20.dp
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isFromMe) Alignment.End else Alignment.Start
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = if (message.isFromMe) Arrangement.End else Arrangement.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (!message.isFromMe) {
                if (!isGroupedBottom) {
                    MessengerAvatar(
                        name = contact.name,
                        colorStart = contact.avatarColorStart,
                        colorEnd = contact.avatarColorEnd,
                        size = 28.dp,
                        showStatusDot = false
                    )
                } else {
                    Spacer(modifier = Modifier.width(28.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            Box(
                modifier = Modifier
                    .padding(bottom = if (message.reaction != null) 10.dp else 0.dp)
            ) {
                when (type) {
                    MessageType.LIKE -> {
                        Icon(
                            imageVector = Icons.Rounded.ThumbUp,
                            contentDescription = "Like",
                            tint = accentColor,
                            modifier = Modifier
                                .size(44.dp)
                                .combinedClickable(onClick = {}, onLongClick = onLongPress)
                                .padding(4.dp)
                        )
                    }
                    MessageType.IMAGE -> {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 230.dp)
                                .heightIn(min = 120.dp, max = 240.dp)
                                .clip(bubbleShape)
                                .background(extended.searchPillBg)
                                .combinedClickable(onClick = {}, onLongClick = onLongPress)
                        ) {
                            LocalPhotoContent(uriString = message.mediaUri)
                        }
                    }
                    MessageType.VOICE -> {
                        Box(
                            modifier = Modifier
                                .clip(bubbleShape)
                                .then(
                                    if (message.isFromMe) Modifier.background(bubbleGradient)
                                    else Modifier.background(extended.incomingBubble)
                                )
                                .combinedClickable(onClick = {}, onLongClick = onLongPress)
                        ) {
                            VoiceWaveformBubble(
                                durationSec = message.voiceDurationSec,
                                isFromMe = message.isFromMe,
                                contentColor = if (message.isFromMe) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    MessageType.TEXT -> {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 268.dp)
                                .clip(bubbleShape)
                                .then(
                                    if (message.isFromMe) Modifier.background(bubbleGradient)
                                    else Modifier.background(extended.incomingBubble)
                                )
                                .combinedClickable(onClick = {}, onLongClick = onLongPress)
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                                .testTag(if (message.isFromMe) "sent_bubble" else "received_bubble")
                        ) {
                            Text(
                                text = message.text,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (message.isFromMe) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Floating Emoji Reaction Pill
                if (message.reaction != null) {
                    Box(
                        modifier = Modifier
                            .align(if (message.isFromMe) Alignment.BottomStart else Alignment.BottomEnd)
                            .offset(x = if (message.isFromMe) 8.dp else (-8).dp, y = 11.dp)
                            .shadow(2.dp, CircleShape)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.background, CircleShape)
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(text = message.reaction, fontSize = 12.sp)
                    }
                }
            }
        }

        // Timestamp & Read Receipt Checkmarks
        if (!isGroupedBottom || isLastOutgoing) {
            Row(
                modifier = Modifier
                    .padding(
                        start = if (message.isFromMe) 0.dp else 38.dp,
                        end = 4.dp,
                        top = 2.dp
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = TimeUtils.formatBubbleTime(message.timestamp),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (message.isFromMe) {
                    ReadReceiptIcon(
                        status = status,
                        seenTint = accentColor,
                        iconSize = 14.dp
                    )
                    if (isLastOutgoing && status == MessageStatus.SEEN) {
                        Text(
                            text = "Seen",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                            color = accentColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LocalPhotoContent(uriString: String?) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(initialValue = null, uriString) {
        if (uriString.isNullOrBlank()) return@produceState
        value = withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openInputStream(Uri.parse(uriString))?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }.getOrNull()
        }
    }

    val loaded = bitmap
    if (loaded != null) {
        Image(
            bitmap = loaded.asImageBitmap(),
            contentDescription = "Shared photo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(190.dp)
        )
    } else {
        Box(
            modifier = Modifier.width(180.dp).height(120.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Photo attachment",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun InfoQuickAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    val extended = AirCallTokens.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(extended.iconButtonBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
