package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CallLogEntity
import com.example.data.model.ContactEntity
import com.example.data.model.MessageEntity
import com.example.data.model.StoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AirCallDao {

    @Query("SELECT * FROM contacts ORDER BY isPinned DESC, lastMessageTime DESC")
    fun observeConversations(): Flow<List<ContactEntity>>

    @Query("SELECT * FROM contacts ORDER BY isOnline DESC, name ASC")
    fun observeContactsAlphabetical(): Flow<List<ContactEntity>>

    @Query("SELECT * FROM contacts WHERE id = :contactId LIMIT 1")
    fun observeContactById(contactId: Long): Flow<ContactEntity?>

    @Query("SELECT * FROM contacts WHERE id = :contactId LIMIT 1")
    suspend fun getContactById(contactId: Long): ContactEntity?

    @Query("SELECT COUNT(*) FROM contacts")
    suspend fun countContacts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: ContactEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContacts(contacts: List<ContactEntity>): List<Long>

    @Update
    suspend fun updateContact(contact: ContactEntity)

    @Query("DELETE FROM contacts WHERE id = :contactId")
    suspend fun deleteContact(contactId: Long)

    @Query("UPDATE contacts SET unreadCount = 0 WHERE id = :contactId")
    suspend fun markConversationRead(contactId: Long)

    @Query("UPDATE contacts SET unreadCount = 1 WHERE id = :contactId")
    suspend fun markConversationUnread(contactId: Long)

    @Query("UPDATE contacts SET isPinned = :pinned WHERE id = :contactId")
    suspend fun setContactPinned(contactId: Long, pinned: Boolean)

    @Query("UPDATE contacts SET isMuted = :muted WHERE id = :contactId")
    suspend fun setContactMuted(contactId: Long, muted: Boolean)

    @Query("UPDATE contacts SET chatTheme = :theme WHERE id = :contactId")
    suspend fun updateChatTheme(contactId: Long, theme: String)

    @Query("SELECT * FROM messages WHERE contactId = :contactId ORDER BY timestamp ASC")
    fun observeMessages(contactId: Long): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<MessageEntity>)

    @Query("UPDATE messages SET status = :status WHERE id = :messageId")
    suspend fun updateMessageStatus(messageId: Long, status: String)

    @Query("UPDATE messages SET status = 'SEEN' WHERE contactId = :contactId AND isFromMe = 0")
    suspend fun markIncomingSeen(contactId: Long)

    @Query("UPDATE messages SET reaction = :reaction WHERE id = :messageId")
    suspend fun updateMessageReaction(messageId: Long, reaction: String?)

    @Query("DELETE FROM messages WHERE id = :messageId")
    suspend fun deleteMessage(messageId: Long)

    @Query("DELETE FROM messages WHERE contactId = :contactId")
    suspend fun clearChatMessages(contactId: Long)

    @Query("SELECT * FROM calls ORDER BY timestamp DESC")
    fun observeCallLogs(): Flow<List<CallLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallLog(callLog: CallLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallLogs(callLogs: List<CallLogEntity>)

    @Query("DELETE FROM calls WHERE id = :callId")
    suspend fun deleteCallLog(callId: Long)

    @Query("SELECT * FROM stories ORDER BY timestamp DESC")
    fun observeStories(): Flow<List<StoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStory(story: StoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStories(stories: List<StoryEntity>)

    @Query("UPDATE stories SET isViewed = 1 WHERE id = :storyId")
    suspend fun markStoryViewed(storyId: Long)
}
