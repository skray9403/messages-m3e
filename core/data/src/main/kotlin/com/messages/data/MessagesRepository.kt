package com.messages.data

import com.messages.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

sealed interface PinResult {
    data object Updated : PinResult
    data class LimitReached(val maxPins: Int) : PinResult
}

class MessagesRepository(
    initialConversations: List<Conversation> = SeedData.conversations(),
    initialSettings: AppSettings = AppSettings()
) {
    private val _conversations = MutableStateFlow(initialConversations)
    val conversations: StateFlow<List<Conversation>> = _conversations.asStateFlow()

    private val _settings = MutableStateFlow(initialSettings)
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        _settings.update(transform)
    }

    fun togglePin(chatId: String): PinResult {
        val current = _conversations.value
        val target = current.firstOrNull { it.id == chatId } ?: return PinResult.Updated
        val maxPins = if (_settings.value.homeLayoutMode == HomeLayoutMode.NOV_2026_BETA) {
            MessageItem.BETA_PIN_LIMIT
        } else {
            MessageItem.STABLE_PIN_LIMIT
        }
        if (!target.isPinned) {
            val pinnedCount = current.count { it.folder == FolderType.INBOX && it.isPinned }
            if (pinnedCount >= maxPins) return PinResult.LimitReached(maxPins)
        }
        _conversations.update { list ->
            list.map { if (it.id == chatId) it.copy(isPinned = !it.isPinned) else it }
        }
        return PinResult.Updated
    }

    fun markRead(chatId: String) {
        _conversations.update { list ->
            list.map { if (it.id == chatId) it.copy(unreadCount = 0) else it }
        }
    }

    fun markAllRead() {
        _conversations.update { list -> list.map { it.copy(unreadCount = 0) } }
    }

    fun moveToTrash(chatId: String, nowEpochMs: Long = System.currentTimeMillis()) {
        _conversations.update { list ->
            list.map {
                if (it.id == chatId) {
                    it.copy(folder = FolderType.TRASH, isPinned = false, trashedAtEpochMs = nowEpochMs)
                } else it
            }
        }
    }

    fun restoreToInbox(chatId: String) {
        _conversations.update { list ->
            list.map {
                if (it.id == chatId) it.copy(folder = FolderType.INBOX, trashedAtEpochMs = null) else it
            }
        }
    }

    fun sendMessage(
        chatId: String,
        text: String,
        replyQuote: String? = null,
        isScheduled: Boolean = false,
        nowEpochMs: Long = System.currentTimeMillis()
    ) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val newMsg = MessageItem(
            id = "msg_$nowEpochMs",
            isOutgoing = true,
            text = clean,
            timestampLabel = "Just now",
            sentEpochMs = nowEpochMs,
            status = ReadReceiptState.READ,
            replyQuote = replyQuote,
            isScheduled = isScheduled
        )
        _conversations.update { list ->
            list.map { chat ->
                if (chat.id == chatId) {
                    chat.copy(
                        folder = FolderType.INBOX,
                        trashedAtEpochMs = null,
                        lastTimeLabel = "Just now",
                        messages = chat.messages + newMsg
                    )
                } else chat
            }
        }
    }

    fun editMessage(chatId: String, messageId: String, newText: String, nowEpochMs: Long = System.currentTimeMillis()): Boolean {
        val clean = newText.trim()
        if (clean.isEmpty()) return false
        var edited = false
        _conversations.update { list ->
            list.map { chat ->
                if (chat.id != chatId) return@map chat
                chat.copy(
                    messages = chat.messages.map { msg ->
                        if (msg.id == messageId && msg.canEdit(nowEpochMs)) {
                            edited = true
                            msg.copy(
                                text = clean,
                                isEdited = true,
                                editHistory = msg.editHistory + msg.text
                            )
                        } else msg
                    }
                )
            }
        }
        return edited
    }

    fun deleteForEveryone(chatId: String, messageId: String) {
        _conversations.update { list ->
            list.map { chat ->
                if (chat.id != chatId) return@map chat
                chat.copy(
                    messages = chat.messages.map { msg ->
                        if (msg.id == messageId) {
                            msg.copy(isDeletedForEveryone = true, reactions = emptyList())
                        } else msg
                    }
                )
            }
        }
    }

    fun toggleReaction(chatId: String, messageId: String, emoji: String) {
        _conversations.update { list ->
            list.map { chat ->
                if (chat.id != chatId) return@map chat
                chat.copy(
                    messages = chat.messages.map { msg ->
                        if (msg.id != messageId || msg.isDeletedForEveryone) return@map msg
                        val next = if (emoji in msg.reactions) msg.reactions - emoji else msg.reactions + emoji
                        msg.copy(reactions = next)
                    }
                )
            }
        }
    }

    fun setChatTheme(chatId: String, theme: ChatThemeId) {
        _conversations.update { list ->
            list.map { if (it.id == chatId) it.copy(theme = theme) else it }
        }
    }

    fun unsubscribeBusiness(chatId: String) {
        _conversations.update { list ->
            list.map { if (it.id == chatId) it.copy(isUnsubscribed = true) else it }
        }
        sendMessage(chatId, "STOP")
    }
}

object SeedData {
    fun conversations(now: Long = System.currentTimeMillis()): List<Conversation> = listOf(
        Conversation(
            id = "maya",
            displayName = "Maya Lin",
            initials = "M",
            avatarColorArgb = 0xFF2B5EA8,
            protocol = EncryptionProtocol.MLS_RFC9420,
            peerPlatform = "iOS 26.5+",
            isPinned = true,
            unreadCount = 2,
            isStarred = true,
            lastTimeLabel = "9:12 PM",
            messages = listOf(
                MessageItem("m1", false, "Did iOS 26.5 MLS encryption kick in on your end? I see the lock icon now.", "9:08 PM", now - 240_000, reactions = listOf("👍")),
                MessageItem("m2", true, "Yep! View details shows Encryption Protocol 1 (MLS).", "9:09 PM", now - 180_000, status = ReadReceiptState.READ),
                MessageItem("m3", true, "Sending the Kyoto shots in HD+ too.", "9:09 PM", now - 170_000, status = ReadReceiptState.READ, contentType = MessageContentType.GROUPED_PHOTOS, photoUrls = listOf("tokyo", "kyoto", "shinkansen")),
                MessageItem("m4", false, "Material 3 Expressive Motion & Spring Physics", "9:10 PM", now - 120_000, contentType = MessageContentType.LINK_PREVIEW, linkTitle = "Material 3 Expressive Motion & Spring Physics", linkHost = "m3.material.io"),
                MessageItem("m5", false, "Voice message (0:12)", "9:12 PM", now - 30_000, contentType = MessageContentType.VOICE_NOTE, voiceDuration = "0:12", voiceMood = VoiceMood.EXCITED, voiceTranscript = "Long-press any bubble to test the blurred floating context menu.")
            )
        ),
        Conversation("dev", "Dev Patel", "D", 0xFF1F6E4A, EncryptionProtocol.MLS_RFC9420, "Pixel 10 Pro", isPinned = true, lastTimeLabel = "8:40 PM",
            messages = listOf(MessageItem("d1", false, "Sounds good, see you at 6:15.", "8:40 PM", now - 900_000))),
        Conversation("design", "Design Systems", "DS", 0xFF6346AB, EncryptionProtocol.MLS_RFC9420, "4 members", isPinned = true, unreadCount = 1, lastTimeLabel = "7:05 PM",
            messages = listOf(MessageItem("g1", false, "@Aarav Testing the 6-pin circular header vs 20-pin list.", "7:05 PM", now - 3_600_000))),
        Conversation("mom", "Mom", "M", 0xFF9C4A2E, EncryptionProtocol.LEGACY_E2EE, "Galaxy S26", simSlot = "SIM 2", isPinned = true, lastTimeLabel = "5:18 PM",
            messages = listOf(MessageItem("mo1", false, "Picked up groceries—let me know when you head home.", "5:18 PM", now - 7_200_000))),
        Conversation("sara", "Sara Chen", "S", 0xFF2C6C7A, EncryptionProtocol.MLS_RFC9420, "iOS 27", isPinned = true, lastTimeLabel = "2:12 PM",
            messages = listOf(MessageItem("s1", false, "Inline quote replies from iOS 27 finally render cleanly.", "2:12 PM", now - 14_400_000))),
        Conversation("kiran", "Kiran Rao", "K", 0xFF7A5A1E, EncryptionProtocol.MLS_RFC9420, "Pixel 9", isPinned = true, lastTimeLabel = "11:30 AM",
            messages = listOf(MessageItem("k1", false, "Dropped the Keep checklist into the thread.", "11:30 AM", now - 28_800_000))),
        Conversation("scam", "+1 (844) 555-0192", "!", 0xFF8C2D27, EncryptionProtocol.SMS, "SMS", unreadCount = 1, isKnownContact = false, isLikelyScam = true, lastTimeLabel = "10:08 AM",
            messages = listOf(MessageItem("sc1", false, "URGENT: Your parcel is held at customs. Verify immediately.", "10:08 AM", now - 32_000_000))),
        Conversation("rbm", "BlueWave Air", "B", 0xFF18548C, EncryptionProtocol.SMS, "Verified Business", isVerifiedBusiness = true, lastTimeLabel = "Yesterday",
            messages = listOf(MessageItem("r1", false, "Flash Fare Alert: 25% off winter routes. OTPs stay active if you unsubscribe.", "Yesterday", now - 86_400_000)))
    )
}
