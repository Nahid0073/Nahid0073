package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.CallDirection
import com.example.data.model.CallLogEntity
import com.example.data.model.CallType
import com.example.data.model.ChatTheme
import com.example.data.model.ContactEntity
import com.example.data.model.MessageEntity
import com.example.data.model.MessageStatus
import com.example.data.model.MessageType
import com.example.data.model.StoryEntity

@Database(
    entities = [
        ContactEntity::class,
        MessageEntity::class,
        CallLogEntity::class,
        StoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AirCallDatabase : RoomDatabase() {
    abstract fun airCallDao(): AirCallDao

    companion object {
        @Volatile
        private var INSTANCE: AirCallDatabase? = null

        fun getInstance(context: Context): AirCallDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AirCallDatabase::class.java,
                    "air_call_messenger.db"
                ).build().also { INSTANCE = it }
            }
        }

        suspend fun seedIfEmpty(dao: AirCallDao) {
            if (dao.countContacts() > 0) return

            val now = System.currentTimeMillis()
            val min = 60_000L
            val hr = 60 * min

            val contacts = listOf(
                ContactEntity(
                    name = "Farhana Akter",
                    username = "@farhana.a",
                    phone = "+880 1711-234567",
                    bio = "Product designer • Coffee & sunsets ☕",
                    isOnline = true,
                    lastSeenMinutesAgo = 0,
                    statusNote = "Chai time! ☕",
                    avatarColorStart = 0xFFFF5E7E,
                    avatarColorEnd = 0xFFA033FF,
                    unreadCount = 2,
                    isPinned = true,
                    chatTheme = ChatTheme.BERRY_PULSE.name,
                    lastMessagePreview = "Are we still meeting at 6 PM? 😊",
                    lastMessageTime = now - 2 * min,
                    lastMessageFromMe = false,
                    lastMessageStatus = MessageStatus.DELIVERED.name
                ),
                ContactEntity(
                    name = "Tanvir Hasan",
                    username = "@tanvir.dev",
                    phone = "+880 1812-908765",
                    bio = "Android builder & football fan ⚽",
                    isOnline = true,
                    lastSeenMinutesAgo = 0,
                    statusNote = "Building Air Call 🚀",
                    avatarColorStart = 0xFF00B2FF,
                    avatarColorEnd = 0xFF006AFF,
                    unreadCount = 0,
                    isPinned = true,
                    chatTheme = ChatTheme.CLASSIC_BLUE.name,
                    lastMessagePreview = "You: Sent the APK screenshot!",
                    lastMessageTime = now - 14 * min,
                    lastMessageFromMe = true,
                    lastMessageStatus = MessageStatus.SEEN.name
                ),
                ContactEntity(
                    name = "Nusrat Jahan",
                    username = "@nusrat.j",
                    phone = "+880 1914-556677",
                    bio = "Photographer & traveler 📸",
                    isOnline = true,
                    lastSeenMinutesAgo = 0,
                    statusNote = "Cox's Bazar trip 🌊",
                    avatarColorStart = 0xFF00C6B2,
                    avatarColorEnd = 0xFF007EA7,
                    unreadCount = 1,
                    chatTheme = ChatTheme.OCEAN_TEAL.name,
                    lastMessagePreview = "Check out the sunset photo later!",
                    lastMessageTime = now - 38 * min,
                    lastMessageFromMe = false,
                    lastMessageStatus = MessageStatus.DELIVERED.name
                ),
                ContactEntity(
                    name = "Rafiq Islam",
                    username = "@rafiq.music",
                    phone = "+880 1610-332211",
                    bio = "Acoustic guitar & late-night lo-fi 🎧",
                    isOnline = false,
                    lastSeenMinutesAgo = 26,
                    statusNote = "Listening to jazz 🎵",
                    avatarColorStart = 0xFFFF8A00,
                    avatarColorEnd = 0xFFFF3D68,
                    unreadCount = 0,
                    chatTheme = ChatTheme.SUNSET_CORAL.name,
                    lastMessagePreview = "You: Call me when you're free",
                    lastMessageTime = now - 2 * hr,
                    lastMessageFromMe = true,
                    lastMessageStatus = MessageStatus.DELIVERED.name
                ),
                ContactEntity(
                    name = "Sadia Rahman",
                    username = "@sadia.r",
                    phone = "+880 1722-448899",
                    bio = "Software engineer • Books & plants 🌿",
                    isOnline = true,
                    lastSeenMinutesAgo = 0,
                    statusNote = "Reading a great book",
                    avatarColorStart = 0xFF1ED760,
                    avatarColorEnd = 0xFF0A8F55,
                    unreadCount = 0,
                    chatTheme = ChatTheme.EMERALD.name,
                    lastMessagePreview = "Thanks a lot! That helped so much 🙌",
                    lastMessageTime = now - 5 * hr,
                    lastMessageFromMe = false,
                    lastMessageStatus = MessageStatus.SEEN.name
                ),
                ContactEntity(
                    name = "Mehedi Karim",
                    username = "@mehedi.k",
                    phone = "+880 1755-667788",
                    bio = "Videographer & drone pilot",
                    isOnline = false,
                    lastSeenMinutesAgo = 95,
                    statusNote = "",
                    avatarColorStart = 0xFF5B6BFF,
                    avatarColorEnd = 0xFF8A3FFC,
                    unreadCount = 0,
                    chatTheme = ChatTheme.CLASSIC_BLUE.name,
                    lastMessagePreview = "You: Let's plan the weekend shoot",
                    lastMessageTime = now - 9 * hr,
                    lastMessageFromMe = true,
                    lastMessageStatus = MessageStatus.SENT.name
                ),
                ContactEntity(
                    name = "Anika Chowdhury",
                    username = "@anika.c",
                    phone = "+880 1833-112233",
                    bio = "Medical student & baker 🧁",
                    isOnline = true,
                    lastSeenMinutesAgo = 0,
                    statusNote = "Fresh brownies ready!",
                    avatarColorStart = 0xFFFF6CAB,
                    avatarColorEnd = 0xFF7366FF,
                    unreadCount = 0,
                    chatTheme = ChatTheme.BERRY_PULSE.name,
                    lastMessagePreview = "Voice message (0:14)",
                    lastMessageTime = now - 16 * hr,
                    lastMessageFromMe = false,
                    lastMessageStatus = MessageStatus.SEEN.name
                ),
                ContactEntity(
                    name = "Arif Mahmud",
                    username = "@arif.m",
                    phone = "+880 1788-990011",
                    bio = "Freelance UI specialist",
                    isOnline = false,
                    lastSeenMinutesAgo = 240,
                    statusNote = "",
                    avatarColorStart = 0xFF1CB5E0,
                    avatarColorEnd = 0xFF000851,
                    unreadCount = 0,
                    chatTheme = ChatTheme.OCEAN_TEAL.name,
                    lastMessagePreview = "You: 👍",
                    lastMessageTime = now - 26 * hr,
                    lastMessageFromMe = true,
                    lastMessageStatus = MessageStatus.SEEN.name
                )
            )

            val ids = dao.insertContacts(contacts)
            val farhana = ids[0]
            val tanvir = ids[1]
            val nusrat = ids[2]
            val rafiq = ids[3]
            val sadia = ids[4]
            val mehedi = ids[5]
            val anika = ids[6]
            val arif = ids[7]

            val messages = listOf(
                // Farhana
                MessageEntity(contactId = farhana, text = "Hey! How is the new app coming along?", isFromMe = false, timestamp = now - 45 * min, status = MessageStatus.SEEN.name),
                MessageEntity(contactId = farhana, text = "Going super smoothly! Just wrapped the new chat bubbles and read receipts.", isFromMe = true, timestamp = now - 41 * min, status = MessageStatus.SEEN.name, reaction = "❤️"),
                MessageEntity(contactId = farhana, text = "It looks just like Messenger on phone!", isFromMe = true, timestamp = now - 40 * min, status = MessageStatus.SEEN.name),
                MessageEntity(contactId = farhana, text = "Nice! I can't wait to try the video call button later.", isFromMe = false, timestamp = now - 5 * min, status = MessageStatus.SEEN.name),
                MessageEntity(contactId = farhana, text = "Are we still meeting at 6 PM? 😊", isFromMe = false, timestamp = now - 2 * min, status = MessageStatus.DELIVERED.name),

                // Tanvir
                MessageEntity(contactId = tanvir, text = "Bro did you check the Air Call icons?", isFromMe = false, timestamp = now - 35 * min, status = MessageStatus.SEEN.name),
                MessageEntity(contactId = tanvir, text = "Yep! Sharp blue theme, crisp rounded search bar and active dots.", isFromMe = true, timestamp = now - 28 * min, status = MessageStatus.SEEN.name),
                MessageEntity(contactId = tanvir, text = "Sent the APK screenshot!", isFromMe = true, timestamp = now - 14 * min, status = MessageStatus.SEEN.name, reaction = "👍"),

                // Nusrat
                MessageEntity(contactId = nusrat, text = "Salam! Reaching Cox's Bazar in 20 minutes!", isFromMe = false, timestamp = now - 52 * min, status = MessageStatus.SEEN.name),
                MessageEntity(contactId = nusrat, text = "Awesome, have a great trip! Drive safe.", isFromMe = true, timestamp = now - 49 * min, status = MessageStatus.SEEN.name),
                MessageEntity(contactId = nusrat, text = "Check out the sunset photo later!", isFromMe = false, timestamp = now - 38 * min, status = MessageStatus.DELIVERED.name),

                // Rafiq
                MessageEntity(contactId = rafiq, text = "Recording a new acoustic cover tonight 🎸", isFromMe = false, timestamp = now - 3 * hr, status = MessageStatus.SEEN.name, reaction = "😮"),
                MessageEntity(contactId = rafiq, text = "Call me when you're free", isFromMe = true, timestamp = now - 2 * hr, status = MessageStatus.DELIVERED.name),

                // Sadia
                MessageEntity(contactId = sadia, text = "Hey, could you send over the layout notes?", isFromMe = false, timestamp = now - 6 * hr, status = MessageStatus.SEEN.name),
                MessageEntity(contactId = sadia, text = "Just sent them across. Let me know if you need anything else!", isFromMe = true, timestamp = now - 5 * hr - 30 * min, status = MessageStatus.SEEN.name),
                MessageEntity(contactId = sadia, text = "Thanks a lot! That helped so much 🙌", isFromMe = false, timestamp = now - 5 * hr, status = MessageStatus.SEEN.name),

                // Mehedi
                MessageEntity(contactId = mehedi, text = "Let's plan the weekend shoot", isFromMe = true, timestamp = now - 9 * hr, status = MessageStatus.SENT.name),

                // Anika
                MessageEntity(contactId = anika, text = "Baked fresh chocolate brownies today!", isFromMe = false, timestamp = now - 17 * hr, status = MessageStatus.SEEN.name),
                MessageEntity(
                    contactId = anika,
                    text = "Voice message",
                    isFromMe = false,
                    timestamp = now - 16 * hr,
                    status = MessageStatus.SEEN.name,
                    messageType = MessageType.VOICE.name,
                    voiceDurationSec = 14
                ),

                // Arif
                MessageEntity(contactId = arif, text = "Loved the gradient on the primary action button.", isFromMe = false, timestamp = now - 27 * hr, status = MessageStatus.SEEN.name),
                MessageEntity(contactId = arif, text = "👍", isFromMe = true, timestamp = now - 26 * hr, status = MessageStatus.SEEN.name, messageType = MessageType.LIKE.name)
            )
            dao.insertMessages(messages)

            val calls = listOf(
                CallLogEntity(contactId = farhana, callType = CallType.VIDEO.name, direction = CallDirection.INCOMING.name, timestamp = now - 30 * min, durationSeconds = 342),
                CallLogEntity(contactId = tanvir, callType = CallType.VOICE.name, direction = CallDirection.OUTGOING.name, timestamp = now - 3 * hr, durationSeconds = 185),
                CallLogEntity(contactId = rafiq, callType = CallType.VOICE.name, direction = CallDirection.MISSED.name, timestamp = now - 6 * hr, durationSeconds = 0),
                CallLogEntity(contactId = nusrat, callType = CallType.VIDEO.name, direction = CallDirection.OUTGOING.name, timestamp = now - 18 * hr, durationSeconds = 510),
                CallLogEntity(contactId = sadia, callType = CallType.VOICE.name, direction = CallDirection.MISSED.name, timestamp = now - 30 * hr, durationSeconds = 0)
            )
            dao.insertCallLogs(calls)

            val stories = listOf(
                StoryEntity(contactId = farhana, authorName = "Farhana Akter", caption = "Golden hour iced latte ✨", gradientStart = 0xFFFF5E7E, gradientEnd = 0xFFA033FF, emoji = "☕", timestamp = now - 20 * min),
                StoryEntity(contactId = tanvir, authorName = "Tanvir Hasan", caption = "Air Call UI looks clean!", gradientStart = 0xFF00B2FF, gradientEnd = 0xFF0051FF, emoji = "🚀", timestamp = now - 55 * min),
                StoryEntity(contactId = nusrat, authorName = "Nusrat Jahan", caption = "Ocean breeze & clear skies", gradientStart = 0xFF00C6B2, gradientEnd = 0xFF007EA7, emoji = "🌊", timestamp = now - 2 * hr),
                StoryEntity(contactId = sadia, authorName = "Sadia Rahman", caption = "Weekend reading corner", gradientStart = 0xFF1ED760, gradientEnd = 0xFF0A8F55, emoji = "🌿", timestamp = now - 4 * hr),
                StoryEntity(contactId = anika, authorName = "Anika Chowdhury", caption = "Warm brownies out of the oven!", gradientStart = 0xFFFF6CAB, gradientEnd = 0xFF7366FF, emoji = "🧁", timestamp = now - 7 * hr)
            )
            dao.insertStories(stories)
        }
    }
}
