package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AirCallDatabase
import com.example.data.local.UserPreferences
import com.example.data.local.UserProfilePrefs
import com.example.data.model.CallLogEntity
import com.example.data.model.CallType
import com.example.data.model.ChatTheme
import com.example.data.model.ContactEntity
import com.example.data.model.MessageEntity
import com.example.data.model.MessageType
import com.example.data.model.StoryEntity
import com.example.data.model.ThemeMode
import com.example.data.repository.MessengerRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab(val label: String) {
    CHATS("Chats"),
    CALLS("Calls"),
    PEOPLE("Contacts"),
    STORIES("Stories")
}

enum class CallConnectionState(val label: String) {
    CALLING("Calling..."),
    RINGING("Ringing..."),
    CONNECTED("Connected")
}

data class ActiveCallUiState(
    val contact: ContactEntity,
    val callType: CallType,
    val state: CallConnectionState = CallConnectionState.CALLING,
    val durationSeconds: Int = 0,
    val isMuted: Boolean = false,
    val isSpeakerOn: Boolean = false,
    val isCameraOn: Boolean = true
)

class AirCallViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AirCallDatabase.getInstance(application)
    private val repository = MessengerRepository(database.airCallDao())
    private val userPrefs = UserPreferences(application)

    private val _selectedTab = MutableStateFlow(MainTab.CHATS)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _activeChatContactId = MutableStateFlow<Long?>(null)
    val activeChatContactId: StateFlow<Long?> = _activeChatContactId.asStateFlow()

    private val _chatsSearchQuery = MutableStateFlow("")
    val chatsSearchQuery: StateFlow<String> = _chatsSearchQuery.asStateFlow()

    private val _contactsSearchQuery = MutableStateFlow("")
    val contactsSearchQuery: StateFlow<String> = _contactsSearchQuery.asStateFlow()

    private val _showOnlineOnlyContacts = MutableStateFlow(false)
    val showOnlineOnlyContacts: StateFlow<Boolean> = _showOnlineOnlyContacts.asStateFlow()

    private val _typingContactId = MutableStateFlow<Long?>(null)
    val typingContactId: StateFlow<Long?> = _typingContactId.asStateFlow()

    private val _activeCall = MutableStateFlow<ActiveCallUiState?>(null)
    val activeCall: StateFlow<ActiveCallUiState?> = _activeCall.asStateFlow()

    private val _showProfileSheet = MutableStateFlow(false)
    val showProfileSheet: StateFlow<Boolean> = _showProfileSheet.asStateFlow()

    private val _activeStory = MutableStateFlow<StoryEntity?>(null)
    val activeStory: StateFlow<StoryEntity?> = _activeStory.asStateFlow()

    private var callTimerJob: Job? = null

    val profilePrefs: StateFlow<UserProfilePrefs> = userPrefs.prefsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfilePrefs())

    val allConversations: StateFlow<List<ContactEntity>> = repository.observeConversations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredConversations: StateFlow<List<ContactEntity>> = combine(
        allConversations,
        _chatsSearchQuery
    ) { list, query ->
        val q = query.trim().lowercase()
        if (q.isEmpty()) list
        else list.filter {
            it.name.lowercase().contains(q) ||
                it.lastMessagePreview.lowercase().contains(q) ||
                it.username.lowercase().contains(q)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allContacts: StateFlow<List<ContactEntity>> = repository.observeContactsAlphabetical()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredContacts: StateFlow<List<ContactEntity>> = combine(
        allContacts,
        _contactsSearchQuery,
        _showOnlineOnlyContacts
    ) { list, query, onlineOnly ->
        val q = query.trim().lowercase()
        list.filter { contact ->
            val matchesOnline = !onlineOnly || contact.isOnline
            val matchesQuery = q.isEmpty() ||
                contact.name.lowercase().contains(q) ||
                contact.username.lowercase().contains(q) ||
                contact.bio.lowercase().contains(q)
            matchesOnline && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalUnreadCount: StateFlow<Int> = allConversations
        .map { list -> list.sumOf { it.unreadCount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val onlineContactsCount: StateFlow<Int> = allContacts
        .map { list -> list.count { it.isOnline } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val callLogs: StateFlow<List<CallLogEntity>> = repository.observeCallLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stories: StateFlow<List<StoryEntity>> = repository.observeStories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeChatContact: StateFlow<ContactEntity?> = _activeChatContactId
        .flatMapLatest { id -> if (id == null) flowOf(null) else repository.observeContactById(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeChatMessages: StateFlow<List<MessageEntity>> = _activeChatContactId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeMessages(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.seedDatabaseIfNeeded()
        }
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun updateChatsSearch(query: String) {
        _chatsSearchQuery.value = query
    }

    fun updateContactsSearch(query: String) {
        _contactsSearchQuery.value = query
    }

    fun setOnlineOnlyFilter(onlineOnly: Boolean) {
        _showOnlineOnlyContacts.value = onlineOnly
    }

    fun openChat(contactId: Long) {
        _activeChatContactId.value = contactId
        viewModelScope.launch {
            repository.markConversationRead(contactId)
        }
    }

    fun closeChat() {
        _activeChatContactId.value = null
    }

    fun sendTextMessage(contactId: Long, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        dispatchMessage(contactId, trimmed, MessageType.TEXT)
    }

    fun sendLike(contactId: Long) {
        dispatchMessage(contactId, "👍", MessageType.LIKE)
    }

    fun sendImageMessage(contactId: Long, uri: String) {
        dispatchMessage(contactId, "Photo", MessageType.IMAGE, mediaUri = uri)
    }

    fun sendVoiceMessage(contactId: Long, durationSec: Int) {
        dispatchMessage(
            contactId,
            "Voice message",
            MessageType.VOICE,
            voiceDurationSec = durationSec.coerceIn(1, 180)
        )
    }

    private fun dispatchMessage(
        contactId: Long,
        text: String,
        type: MessageType,
        mediaUri: String? = null,
        voiceDurationSec: Int = 0
    ) {
        viewModelScope.launch {
            val msgId = repository.sendMessage(contactId, text, type, mediaUri, voiceDurationSec)
            repository.progressOutgoingAndReply(
                contactId = contactId,
                messageId = msgId,
                originalText = text,
                messageType = type,
                isChatOpen = { _activeChatContactId.value == contactId },
                onTypingChanged = { typingId -> _typingContactId.value = typingId }
            )
        }
    }

    fun toggleReaction(message: MessageEntity, emoji: String) {
        viewModelScope.launch { repository.toggleReaction(message, emoji) }
    }

    fun deleteMessage(messageId: Long) {
        viewModelScope.launch { repository.deleteMessage(messageId) }
    }

    fun togglePinned(contact: ContactEntity) {
        viewModelScope.launch { repository.togglePinned(contact) }
    }

    fun toggleMuted(contact: ContactEntity) {
        viewModelScope.launch { repository.toggleMuted(contact) }
    }

    fun toggleReadStatus(contact: ContactEntity) {
        viewModelScope.launch { repository.toggleReadStatus(contact) }
    }

    fun updateChatTheme(contactId: Long, theme: ChatTheme) {
        viewModelScope.launch { repository.updateChatTheme(contactId, theme) }
    }

    fun clearChat(contactId: Long) {
        viewModelScope.launch { repository.clearChat(contactId) }
    }

    fun deleteContact(contactId: Long) {
        viewModelScope.launch {
            if (_activeChatContactId.value == contactId) _activeChatContactId.value = null
            repository.deleteContact(contactId)
        }
    }

    fun addContact(
        name: String,
        username: String,
        phone: String,
        bio: String,
        isOnline: Boolean,
        openImmediately: Boolean = false
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val id = repository.addContact(name, username, phone, bio, isOnline)
            if (openImmediately) openChat(id)
        }
    }

    fun startCall(contact: ContactEntity, callType: CallType) {
        callTimerJob?.cancel()
        _activeCall.value = ActiveCallUiState(
            contact = contact,
            callType = callType,
            state = CallConnectionState.CALLING,
            isCameraOn = callType == CallType.VIDEO,
            isSpeakerOn = callType == CallType.VIDEO
        )
        callTimerJob = viewModelScope.launch {
            delay(900)
            _activeCall.value = _activeCall.value?.copy(state = CallConnectionState.RINGING)
            delay(1400)
            _activeCall.value = _activeCall.value?.copy(state = CallConnectionState.CONNECTED)
            while (_activeCall.value != null) {
                delay(1000)
                _activeCall.value = _activeCall.value?.let {
                    it.copy(durationSeconds = it.durationSeconds + 1)
                }
            }
        }
    }

    fun toggleCallMute() {
        _activeCall.value = _activeCall.value?.let { it.copy(isMuted = !it.isMuted) }
    }

    fun toggleCallSpeaker() {
        _activeCall.value = _activeCall.value?.let { it.copy(isSpeakerOn = !it.isSpeakerOn) }
    }

    fun toggleCallCamera() {
        _activeCall.value = _activeCall.value?.let { it.copy(isCameraOn = !it.isCameraOn) }
    }

    fun endCall() {
        val current = _activeCall.value
        callTimerJob?.cancel()
        callTimerJob = null
        _activeCall.value = null
        if (current != null) {
            val duration = if (current.state == CallConnectionState.CONNECTED) current.durationSeconds else 0
            viewModelScope.launch {
                repository.logCall(current.contact.id, current.callType, duration)
            }
        }
    }

    fun deleteCallLog(callId: Long) {
        viewModelScope.launch { repository.deleteCallLog(callId) }
    }

    fun openStory(story: StoryEntity) {
        _activeStory.value = story
        viewModelScope.launch { repository.markStoryViewed(story.id) }
    }

    fun closeStory() {
        _activeStory.value = null
    }

    fun replyToStory(story: StoryEntity, replyText: String) {
        val contactId = story.contactId ?: return
        val trimmed = replyText.trim()
        if (trimmed.isEmpty()) return
        closeStory()
        openChat(contactId)
        sendTextMessage(contactId, "Replied to your story: \"$trimmed\"")
    }

    fun addMyStory(caption: String, emoji: String, gradient: Pair<Long, Long>) {
        if (caption.isBlank()) return
        viewModelScope.launch {
            repository.addMyStory(
                authorName = profilePrefs.value.displayName,
                caption = caption,
                emoji = emoji,
                gradient = gradient
            )
        }
    }

    fun openProfileSheet() {
        _showProfileSheet.value = true
    }

    fun closeProfileSheet() {
        _showProfileSheet.value = false
    }

    fun updateDisplayName(name: String) {
        viewModelScope.launch { userPrefs.updateDisplayName(name) }
    }

    fun updateStatusNote(note: String) {
        viewModelScope.launch { userPrefs.updateStatusNote(note) }
    }

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch { userPrefs.updateThemeMode(mode) }
    }

    fun updateDefaultChatTheme(theme: ChatTheme) {
        viewModelScope.launch { userPrefs.updateDefaultChatTheme(theme) }
    }
}
