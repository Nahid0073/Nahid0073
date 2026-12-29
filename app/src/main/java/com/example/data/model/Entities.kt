package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class MessageStatus {
    SENDING,
    SENT,
    DELIVERED,
    SEEN
}

enum class MessageType {
    TEXT,
    IMAGE,
    VOICE,
    LIKE
}

enum class CallType {
    VOICE,
    VIDEO
}

enum class CallDirection {
    INCOMING,
    OUTGOING,
    MISSED
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class ChatTheme(
    val displayName: String,
    val startHex: Long,
    val endHex: Long,
    val solidHex: Long
) {
    CLASSIC_BLUE("Messenger Blue", 0xFF0099FF, 0xFF006AFF, 0xFF0084FF),
    BERRY_PULSE("Berry Pulse", 0xFFA033FF, 0xFFFF5280, 0xFFB832E8),
    OCEAN_TEAL("Ocean Teal", 0xFF00C6B2, 0xFF007EA7, 0xFF0096A8),
    SUNSET_CORAL("Sunset Coral", 0xFFFF7A59, 0xFFFF3366, 0xFFFF5757),
    EMERALD("Emerald Glow", 0xFF1ED760, 0xFF0A8F55, 0xFF16B25B)
}

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val username: String,
    val phone: String = "",
    val bio: String = "",
    val isOnline: Boolean = false,
    val lastSeenMinutesAgo: Int = 15,
    val statusNote: String = "",
    val avatarColorStart: Long = 0xFF0099FF,
    val avatarColorEnd: Long = 0xFF006AFF,
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
    val isMuted: Boolean = false,
    val chatTheme: String = ChatTheme.CLASSIC_BLUE.name,
    val lastMessagePreview: String = "",
    val lastMessageTime: Long = System.currentTimeMillis(),
    val lastMessageFromMe: Boolean = false,
    val lastMessageStatus: String = MessageStatus.SEEN.name
)

@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = ContactEntity::class,
            parentColumns = ["id"],
            childColumns = ["contactId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("contactId")]
)
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactId: Long,
    val text: String,
    val isFromMe: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = MessageStatus.SENT.name,
    val messageType: String = MessageType.TEXT.name,
    val mediaUri: String? = null,
    val voiceDurationSec: Int = 0,
    val reaction: String? = null
)

@Entity(
    tableName = "calls",
    foreignKeys = [
        ForeignKey(
            entity = ContactEntity::class,
            parentColumns = ["id"],
            childColumns = ["contactId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("contactId")]
)
data class CallLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactId: Long,
    val callType: String = CallType.VOICE.name,
    val direction: String = CallDirection.OUTGOING.name,
    val timestamp: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 0
)

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactId: Long?, // null means "My Story"
    val authorName: String,
    val caption: String,
    val gradientStart: Long,
    val gradientEnd: Long,
    val emoji: String = "✨",
    val timestamp: Long = System.currentTimeMillis(),
    val isViewed: Boolean = false
)
