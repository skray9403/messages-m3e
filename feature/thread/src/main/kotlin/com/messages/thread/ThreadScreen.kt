package com.messages.thread

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.messages.designsystem.CurvedExpressiveSheet
import com.messages.designsystem.LocalMessagesSurfaceTokens
import com.messages.model.*
import com.messages.motion.expressiveBackdropBlur

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ThreadScreen(
    conversation: Conversation,
    settings: AppSettings,
    onBack: () -> Unit,
    onOpenDetails: () -> Unit,
    onOpenMessageDetails: (String) -> Unit,
    onOpenMedia: (Int) -> Unit,
    onSendMessage: (String) -> Unit,
    onToggleReaction: (String, String) -> Unit,
    onDeleteForEveryone: (String) -> Unit,
    onUnsubscribeBusiness: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMessagesSurfaceTokens.current
    val textFieldState = rememberTextFieldState()
    var contextMessage by remember { mutableStateOf<MessageItem?>(null) }
    var showMagicCompose by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.outerCanvas)
            .statusBarsPadding()
    ) {
        // Authentic Google Messages Thread Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenDetails)
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(conversation.avatarColorArgb)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(conversation.initials, color = Color.White, fontWeight = FontWeight.SemiBold)
                }
                Column {
                    Text(conversation.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                    Text(
                        text = "${conversation.protocol.label} · ${conversation.simSlot}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onOpenDetails) {
                Icon(Icons.Outlined.Videocam, contentDescription = "Video call")
            }
            IconButton(onClick = onOpenDetails) {
                Icon(Icons.Outlined.Call, contentDescription = "Call")
            }
        }

        // Curved-Top M3E Thread Sheet + Blurred Context Menu Overlay
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            CurvedExpressiveSheet(
                modifier = Modifier.expressiveBackdropBlur(active = contextMessage != null)
            ) {
                Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
                    if (conversation.isVerifiedBusiness && !conversation.isUnsubscribed) {
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            shape = RoundedCornerShape(20.dp),
                            color = tokens.surfaceElevated
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Stop promotional messages (keeps OTPs)", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                FilledTonalButton(onClick = onUnsubscribeBusiness) { Text("Unsubscribe") }
                            }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        itemsIndexed(conversation.messages, key = { _, m -> m.id }) { idx, msg ->
                            val prev = conversation.messages.getOrNull(idx - 1)
                            val next = conversation.messages.getOrNull(idx + 1)
                            val samePrev = prev?.isOutgoing == msg.isOutgoing
                            val sameNext = next?.isOutgoing == msg.isOutgoing
                            val shape = bubbleShape(msg.isOutgoing, samePrev, sameNext)

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = if (msg.isOutgoing) Alignment.End else Alignment.Start
                            ) {
                                Surface(
                                    shape = shape,
                                    color = if (msg.isDeletedForEveryone) Color.Transparent
                                    else if (msg.isOutgoing) tokens.outgoingRcsBubble
                                    else tokens.incomingRcsBubble,
                                    modifier = Modifier
                                        .widthIn(max = 290.dp)
                                        .clip(shape)
                                        .combinedClickable(
                                            onClick = {
                                                if (msg.contentType == MessageContentType.GROUPED_PHOTOS) onOpenMedia(0)
                                                else contextMessage = msg
                                            },
                                            onDoubleClick = { onToggleReaction(msg.id, "👍") },
                                            onLongClick = { contextMessage = msg }
                                        )
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                        Text(
                                            text = if (msg.isDeletedForEveryone) "You deleted this message" else msg.text,
                                            color = if (msg.isOutgoing) tokens.onOutgoingRcsBubble else tokens.onIncomingRcsBubble,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        val transcript = msg.voiceTranscript
                                        if (msg.contentType == MessageContentType.VOICE_NOTE && settings.voiceTranscripts && transcript != null) {
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = transcript,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                if (msg.reactions.isNotEmpty()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(horizontal = 8.dp)) {
                                        msg.reactions.forEach { emoji ->
                                            Text(
                                                text = emoji,
                                                fontSize = 13.sp,
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(tokens.surfaceElevated)
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Magic Compose 7-Tone Strip
                    AnimatedVisibility(visible = showMagicCompose) {
                        val tones = listOf("Remix", "Excited", "Chill", "Formal", "Short", "Lyrical", "Shakespeare")
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(tones.size) { i ->
                                AssistChip(
                                    onClick = {
                                        textFieldState.setTextAndPlaceCursorAtEnd("${tones[i]} draft: On my way in 10 minutes!")
                                        showMagicCompose = false
                                    },
                                    label = { Text(tones[i]) }
                                )
                            }
                        }
                    }

                    // Authentic Google Messages Composer: [+] [😊 RCS message 🖼️] [🎙️ / ➤]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalIconButton(onClick = { showMagicCompose = !showMagicCompose }) {
                            Icon(Icons.Outlined.Add, contentDescription = "Attachments & Magic Compose")
                        }
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 46.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(tokens.surfaceElevated)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { showMagicCompose = !showMagicCompose }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Outlined.Mood, contentDescription = "Emoji")
                            }
                            Box(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                                if (textFieldState.text.isEmpty()) {
                                    Text("RCS message", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                                }
                                BasicTextField(
                                    state = textFieldState,
                                    textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary)
                                )
                            }
                            IconButton(onClick = { onOpenMedia(0) }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Outlined.Image, contentDescription = "Gallery HD+")
                            }
                        }
                        val hasText = textFieldState.text.isNotBlank()
                        FilledIconButton(
                            onClick = {
                                if (hasText) {
                                    onSendMessage(textFieldState.text.toString())
                                    textFieldState.setTextAndPlaceCursorAtEnd("")
                                }
                            },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = if (hasText) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                                contentColor = if (hasText) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        ) {
                            Icon(
                                imageVector = if (hasText) Icons.AutoMirrored.Outlined.Send else Icons.Outlined.Mic,
                                contentDescription = if (hasText) "Send RCS" else "Voice message"
                            )
                        }
                    }
                }
            }

            // Blurred Floating Context Menu (Aug/Nov 2026)
            contextMessage?.let { focused ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.36f))
                        .clickable { contextMessage = null },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier.widthIn(max = 310.dp).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(shape = CircleShape, color = tokens.surfaceElevated) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                listOf("👍", "❤️", "😂", "😮", "🎉", "🔥").forEach { emoji ->
                                    Text(
                                        text = emoji,
                                        fontSize = 22.sp,
                                        modifier = Modifier.clickable {
                                            onToggleReaction(focused.id, emoji)
                                            contextMessage = null
                                        }
                                    )
                                }
                            }
                        }
                        Surface(shape = RoundedCornerShape(24.dp), color = tokens.surfaceElevated) {
                            Column(modifier = Modifier.padding(6.dp)) {
                                DropdownMenuItem(
                                    text = { Text("View details (Protocol ${conversation.protocol.code})") },
                                    onClick = {
                                        val id = focused.id
                                        contextMessage = null
                                        onOpenMessageDetails(id)
                                    }
                                )
                                if (focused.isOutgoing) {
                                    DropdownMenuItem(
                                        text = { Text("Delete for everyone", color = tokens.onScamContainer) },
                                        onClick = {
                                            onDeleteForEveryone(focused.id)
                                            contextMessage = null
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun bubbleShape(outgoing: Boolean, samePrev: Boolean, sameNext: Boolean): RoundedCornerShape {
    val big = 20.dp
    val small = 4.dp
    return if (outgoing) {
        RoundedCornerShape(
            topStart = big,
            bottomStart = big,
            topEnd = if (samePrev) small else big,
            bottomEnd = if (sameNext) small else big
        )
    } else {
        RoundedCornerShape(
            topEnd = big,
            bottomEnd = big,
            topStart = if (samePrev) small else big,
            bottomStart = if (sameNext) small else big
        )
    }
}
