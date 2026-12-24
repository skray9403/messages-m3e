package com.messages.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.messages.data.MessagesRepository
import com.messages.designsystem.MessagesExpressiveTheme
import com.messages.inbox.InboxScreen
import com.messages.media.MediaViewerScreen
import com.messages.settings.MessageDetailsScreen
import com.messages.settings.SettingsScreen
import com.messages.thread.ThreadScreen
import kotlinx.serialization.Serializable

@Serializable
sealed interface MessagesNavKey : NavKey {
    @Serializable data object Inbox : MessagesNavKey
    @Serializable data class Thread(val chatId: String) : MessagesNavKey
    @Serializable data object Settings : MessagesNavKey
    @Serializable data class MessageDetails(val chatId: String, val messageId: String) : MessagesNavKey
    @Serializable data class MediaViewer(val chatId: String, val startIndex: Int) : MessagesNavKey
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MessagesExpressiveTheme {
                MessagesAppShell()
            }
        }
    }
}

@Composable
fun MessagesAppShell() {
    val repository = remember { MessagesRepository() }
    val conversations by repository.conversations.collectAsState()
    val settings by repository.settings.collectAsState()
    val backStack = rememberNavBackStack(MessagesNavKey.Inbox)

    NavDisplay(
        backStack = backStack,
        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
        entryProvider = { key ->
            when (key) {
                is MessagesNavKey.Inbox -> NavEntry(key) {
                    InboxScreen(
                        conversations = conversations,
                        settings = settings,
                        onOpenThread = { chatId ->
                            repository.markRead(chatId)
                            backStack.add(MessagesNavKey.Thread(chatId))
                        },
                        onOpenSearch = { backStack.add(MessagesNavKey.Settings) },
                        onOpenAccount = { backStack.add(MessagesNavKey.Settings) },
                        onStartChat = { backStack.add(MessagesNavKey.Thread("maya")) }
                    )
                }
                is MessagesNavKey.Thread -> NavEntry(key) {
                    val chat = conversations.firstOrNull { it.id == key.chatId } ?: conversations.first()
                    ThreadScreen(
                        conversation = chat,
                        settings = settings,
                        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                        onOpenDetails = { backStack.add(MessagesNavKey.Settings) },
                        onOpenMessageDetails = { msgId -> backStack.add(MessagesNavKey.MessageDetails(chat.id, msgId)) },
                        onOpenMedia = { idx -> backStack.add(MessagesNavKey.MediaViewer(chat.id, idx)) },
                        onSendMessage = { text -> repository.sendMessage(chat.id, text) },
                        onToggleReaction = { msgId, emoji -> repository.toggleReaction(chat.id, msgId, emoji) },
                        onDeleteForEveryone = { msgId -> repository.deleteForEveryone(chat.id, msgId) },
                        onUnsubscribeBusiness = { repository.unsubscribeBusiness(chat.id) }
                    )
                }
                is MessagesNavKey.Settings -> NavEntry(key) {
                    SettingsScreen(
                        settings = settings,
                        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                        onUpdateSettings = repository::updateSettings
                    )
                }
                is MessagesNavKey.MessageDetails -> NavEntry(key) {
                    val chat = conversations.firstOrNull { it.id == key.chatId } ?: conversations.first()
                    val msg = chat.messages.firstOrNull { it.id == key.messageId } ?: chat.messages.first()
                    MessageDetailsScreen(
                        conversation = chat,
                        message = msg,
                        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() }
                    )
                }
                is MessagesNavKey.MediaViewer -> NavEntry(key) {
                    val chat = conversations.firstOrNull { it.id == key.chatId } ?: conversations.first()
                    val photos = chat.messages.flatMap { it.photoUrls }
                    MediaViewerScreen(
                        photos = photos,
                        initialIndex = key.startIndex,
                        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() }
                    )
                }
                else -> NavEntry(key) {}
            }
        }
    )
}
