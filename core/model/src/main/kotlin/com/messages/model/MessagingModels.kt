package com.messages.model

import kotlinx.serialization.Serializable

@Serializable
enum class EncryptionProtocol(val code: Int, val label: String) {
    LEGACY_E2EE(0, "Legacy E2EE"),
    MLS_RFC9420(1, "MLS (RFC 9420)"),
    SMS(0, "SMS/MMS")
}

@Serializable
enum class ReadReceiptState {
    SENDING,
    SENT,
    DELIVERED,
    READ
}

@Serializable
enum class FolderType {
    INBOX,
    ARCHIVED,
    TRASH
}

@Serializable
enum class ChatThemeId(val displayName: String) {
    DYNAMIC_DEFAULT("Dynamic Default"),
    SPACE("Space"),
    LANDSCAPES("Landscapes"),
    ARCHITECTURE("Architecture"),
    BLACK_AND_WHITE("Black & White")
}

@Serializable
enum class ProtectionTier(val label: String) {
    NONE("No"),
    STANDARD("Standard"),
    ENHANCED("Enhanced")
}

@Serializable
enum class HomeLayoutMode {
    STABLE_M3E,
    NOV_2026_BETA
}

@Serializable
enum class SearchFilter(val label: String) {
    UNREAD("Unread"),
    KNOWN("Known"),
    UNKNOWN("Unknown"),
    STARRED("Starred"),
    IMAGES("Images"),
    VIDEOS("Videos"),
    PLACES("Places"),
    LINKS("Links")
}

@Serializable
enum class VoiceMood(val label: String) {
    CLEAN("Clean"),
    CELEBRATE("Celebrate"),
    CHILL("Chill"),
    LOVE("Love"),
    EXCITED("Excited"),
    THOUGHTFUL("Thoughtful"),
    SILLY("Silly"),
    SAD("Sad"),
    ANGRY("Angry")
}

@Serializable
enum class MessageContentType {
    TEXT,
    GROUPED_PHOTOS,
    LINK_PREVIEW,
    VOICE_NOTE
}

@Serializable
data class MessageItem(
    val id: String,
    val isOutgoing: Boolean,
    val text: String,
    val timestampLabel: String,
    val sentEpochMs: Long,
    val status: ReadReceiptState = ReadReceiptState.READ,
    val contentType: MessageContentType = MessageContentType.TEXT,
    val reactions: List<String> = emptyList(),
    val replyQuote: String? = null,
    val isEdited: Boolean = false,
    val editHistory: List<String> = emptyList(),
    val isDeletedForEveryone: Boolean = false,
    val isScheduled: Boolean = false,
    val linkTitle: String? = null,
    val linkHost: String? = null,
    val voiceDuration: String? = null,
    val voiceMood: VoiceMood? = null,
    val voiceTranscript: String? = null,
    val photoUrls: List<String> = emptyList()
) {
    fun canEdit(nowEpochMs: Long): Boolean =
        isOutgoing && !isDeletedForEveryone && contentType == MessageContentType.TEXT &&
            (nowEpochMs - sentEpochMs) <= EDIT_WINDOW_MS

    companion object {
        const val EDIT_WINDOW_MS: Long = 15L * 60L * 1000L
        const val TRASH_RETENTION_DAYS: Int = 30
        const val BETA_PIN_LIMIT: Int = 6
        const val STABLE_PIN_LIMIT: Int = 20
    }
}

@Serializable
data class Conversation(
    val id: String,
    val displayName: String,
    val initials: String,
    val avatarColorArgb: Long,
    val protocol: EncryptionProtocol,
    val peerPlatform: String,
    val simSlot: String = "SIM 1",
    val isPinned: Boolean = false,
    val unreadCount: Int = 0,
    val isKnownContact: Boolean = true,
    val isStarred: Boolean = false,
    val isLikelyScam: Boolean = false,
    val isVerifiedBusiness: Boolean = false,
    val isUnsubscribed: Boolean = false,
    val folder: FolderType = FolderType.INBOX,
    val trashedAtEpochMs: Long? = null,
    val theme: ChatThemeId = ChatThemeId.DYNAMIC_DEFAULT,
    val lastTimeLabel: String,
    val messages: List<MessageItem>
) {
    val lastPreviewText: String
        get() = messages.lastOrNull()?.let {
            if (it.isDeletedForEveryone) "Message deleted" else it.text
        }.orEmpty()
}

@Serializable
data class AppSettings(
    val protectionTier: ProtectionTier = ProtectionTier.ENHANCED,
    val sensitiveContentWarnings: Boolean = true,
    val expressiveAnimations: Boolean = true,
    val voiceTranscripts: Boolean = true,
    val pinchToZoom: Boolean = true,
    val messageSounds: Boolean = false,
    val homeLayoutMode: HomeLayoutMode = HomeLayoutMode.NOV_2026_BETA
)
