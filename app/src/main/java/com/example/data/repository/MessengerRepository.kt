package com.example.data.repository

import com.example.data.local.AirCallDao
import com.example.data.local.AirCallDatabase
import com.example.data.model.CallDirection
import com.example.data.model.CallLogEntity
import com.example.data.model.CallType
import com.example.data.model.ChatTheme
import com.example.data.model.ContactEntity
import com.example.data.model.MessageEntity
import com.example.data.model.MessageStatus
import com.example.data.model.MessageType
import com.example.data.model.StoryEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow

class MessengerRepository(private val dao: AirCallDao) {

    fun observeConversations(): Flow<List<ContactEntity>> = dao.observeConversations()
    fun observeContactsAlphabetical(): Flow<List<ContactEntity>> = dao.observeContactsAlphabetical()
    fun observeContactById(contactId: Long): Flow<ContactEntity?> = dao.observeContactById(contactId)
    fun observeMessages(contactId: Long): Flow<List<MessageEntity>> = dao.observeMessages(contactId)
    fun observeCallLogs(): Flow<List<CallLogEntity>> = dao.observeCallLogs()
    fun observeStories(): Flow<List<StoryEntity>> = dao.observeStories()

    suspend fun seedDatabaseIfNeeded() {
        AirCallDatabase.seedIfEmpty(dao)
    }

    suspend fun markConversationRead(contactId: Long) {
        dao.markConversationRead(contactId)
        dao.markIncomingSeen(contactId)
    }

    suspend fun toggleReadStatus(contact: ContactEntity) {
        if (contact.unreadCount > 0) dao.markConversationRead(contact.id)
        else dao.markConversationUnread(contact.id)
    }

    suspend fun togglePinned(contact: ContactEntity) {
        dao.setContactPinned(contact.id, !contact.isPinned)
    }

    suspend fun toggleMuted(contact: ContactEntity) {
        dao.setContactMuted(contact.id, !contact.isMuted)
    }

    suspend fun updateChatTheme(contactId: Long, theme: ChatTheme) {
        dao.updateChatTheme(contactId, theme.name)
    }

    suspend fun addContact(
        name: String,
        username: String,
        phone: String,
        bio: String,
        isOnline: Boolean
    ): Long {
        val palettes = listOf(
            0xFF00B2FF to 0xFF006AFF,
            0xFFFF5E7E to 0xFFA033FF,
            0xFF00C6B2 to 0xFF007EA7,
            0xFFFF8A00 to 0xFFFF3D68,
            0xFF1ED760 to 0xFF0A8F55,
            0xFF5B6BFF to 0xFF8A3FFC
        )
        val palette = palettes.random()
        val cleanHandle = username.trim().let {
            if (it.isEmpty()) "@" + name.lowercase().replace(" ", ".")
            else if (it.startsWith("@")) it else "@$it"
        }
        return dao.insertContact(
            ContactEntity(
                name = name.trim(),
                username = cleanHandle,
                phone = phone.trim(),
                bio = bio.trim().ifEmpty { "Hey there! I'm using Air Call." },
                isOnline = isOnline,
                lastSeenMinutesAgo = if (isOnline) 0 else 12,
                avatarColorStart = palette.first,
                avatarColorEnd = palette.second,
                lastMessagePreview = "Say hi to ${name.trim().substringBefore(" ")} 👋",
                lastMessageTime = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteContact(contactId: Long) {
        dao.deleteContact(contactId)
    }

    suspend fun clearChat(contactId: Long) {
        dao.clearChatMessages(contactId)
        val contact = dao.getContactById(contactId) ?: return
        dao.updateContact(
            contact.copy(
                lastMessagePreview = "No messages yet",
                unreadCount = 0
            )
        )
    }

    suspend fun sendMessage(
        contactId: Long,
        text: String,
        messageType: MessageType = MessageType.TEXT,
        mediaUri: String? = null,
        voiceDurationSec: Int = 0
    ): Long {
        val now = System.currentTimeMillis()
        val previewText = when (messageType) {
            MessageType.IMAGE -> "You: Sent a photo"
            MessageType.VOICE -> "You: Voice message (${formatDuration(voiceDurationSec)})"
            MessageType.LIKE -> "You: 👍"
            MessageType.TEXT -> "You: $text"
        }
        val msgId = dao.insertMessage(
            MessageEntity(
                contactId = contactId,
                text = text,
                isFromMe = true,
                timestamp = now,
                status = MessageStatus.SENDING.name,
                messageType = messageType.name,
                mediaUri = mediaUri,
                voiceDurationSec = voiceDurationSec
            )
        )
        val contact = dao.getContactById(contactId)
        if (contact != null) {
            dao.updateContact(
                contact.copy(
                    lastMessagePreview = previewText,
                    lastMessageTime = now,
                    lastMessageFromMe = true,
                    lastMessageStatus = MessageStatus.SENDING.name,
                    unreadCount = 0
                )
            )
        }
        return msgId
    }

    /**
     * Simulates real-time delivery & read-receipt progression (SENDING -> SENT -> DELIVERED -> SEEN)
     * and optionally generates an incoming reply from an online contact.
     */
    suspend fun progressOutgoingAndReply(
        contactId: Long,
        messageId: Long,
        originalText: String,
        messageType: MessageType,
        isChatOpen: () -> Boolean,
        onTypingChanged: (Long?) -> Unit
    ) {
        delay(280)
        updateStatus(contactId, messageId, MessageStatus.SENT)

        val contact = dao.getContactById(contactId) ?: return
        delay(450)
        updateStatus(contactId, messageId, MessageStatus.DELIVERED)

        if (!contact.isOnline) return

        delay(650)
        updateStatus(contactId, messageId, MessageStatus.SEEN)

        // Show realistic typing indicator before replying
        delay(350)
        onTypingChanged(contactId)
        delay(1300)
        onTypingChanged(null)

        val replyText = buildSmartReply(contact.name.substringBefore(" "), originalText, messageType)
        val replyTime = System.currentTimeMillis()
        val openNow = isChatOpen()
        dao.insertMessage(
            MessageEntity(
                contactId = contactId,
                text = replyText,
                isFromMe = false,
                timestamp = replyTime,
                status = if (openNow) MessageStatus.SEEN.name else MessageStatus.DELIVERED.name,
                messageType = MessageType.TEXT.name
            )
        )
        val latestContact = dao.getContactById(contactId) ?: return
        dao.updateContact(
            latestContact.copy(
                lastMessagePreview = replyText,
                lastMessageTime = replyTime,
                lastMessageFromMe = false,
                lastMessageStatus = if (openNow) MessageStatus.SEEN.name else MessageStatus.DELIVERED.name,
                unreadCount = if (openNow) 0 else latestContact.unreadCount + 1
            )
        )
    }

    private suspend fun updateStatus(contactId: Long, messageId: Long, status: MessageStatus) {
        dao.updateMessageStatus(messageId, status.name)
        val contact = dao.getContactById(contactId) ?: return
        if (contact.lastMessageFromMe) {
            dao.updateContact(contact.copy(lastMessageStatus = status.name))
        }
    }

    suspend fun toggleReaction(message: MessageEntity, emoji: String) {
        val next = if (message.reaction == emoji) null else emoji
        dao.updateMessageReaction(message.id, next)
    }

    suspend fun deleteMessage(messageId: Long) {
        dao.deleteMessage(messageId)
    }

    suspend fun logCall(contactId: Long, callType: CallType, durationSeconds: Int) {
        dao.insertCallLog(
            CallLogEntity(
                contactId = contactId,
                callType = callType.name,
                direction = if (durationSeconds > 0) CallDirection.OUTGOING.name else CallDirection.MISSED.name,
                timestamp = System.currentTimeMillis(),
                durationSeconds = durationSeconds
            )
        )
    }

    suspend fun deleteCallLog(callId: Long) {
        dao.deleteCallLog(callId)
    }

    suspend fun addMyStory(authorName: String, caption: String, emoji: String, gradient: Pair<Long, Long>) {
        dao.insertStory(
            StoryEntity(
                contactId = null,
                authorName = authorName,
                caption = caption.trim(),
                gradientStart = gradient.first,
                gradientEnd = gradient.second,
                emoji = emoji,
                timestamp = System.currentTimeMillis(),
                isViewed = false
            )
        )
    }

    suspend fun markStoryViewed(storyId: Long) {
        dao.markStoryViewed(storyId)
    }

    private fun buildSmartReply(firstName: String, text: String, type: MessageType): String {
        val lower = text.lowercase()
        return when {
            type == MessageType.LIKE -> "👍😄 Right back at you!"
            type == MessageType.IMAGE -> "Awesome photo! Love the colors 😍"
            type == MessageType.VOICE -> "Just listened to your voice note — sounds great!"
            lower.contains("hi") || lower.contains("hello") || lower.contains("salam") ->
                "Hey! Good to hear from you 😊 What's up?"
            lower.contains("call") ->
                "Sure! Tap the call button anytime, I'm free right now 📞"
            lower.contains("meet") || lower.contains("6") || lower.contains("today") ->
                "Sounds like a plan! I'll see you soon 🙌"
            lower.contains("how are") || lower.contains("kemon") ->
                "Doing great, thanks for asking! How about you?"
            lower.contains("thanks") || lower.contains("thank") || lower.contains("dhonnobad") ->
                "You're always welcome! ✨"
            else -> listOf(
                "Got it! That sounds super good 😊",
                "Haha love that! Tell me more.",
                "Nice one! I'll catch up with you shortly 🚀",
                "Sounds awesome, $firstName here and ready!"
            ).random()
        }
    }

    companion object {
        fun formatDuration(seconds: Int): String {
            val mins = seconds / 60
            val secs = seconds % 60
            return "%d:%02d".format(mins, secs)
        }
    }
}
