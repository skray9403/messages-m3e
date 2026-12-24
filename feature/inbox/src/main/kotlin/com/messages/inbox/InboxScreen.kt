package com.messages.inbox

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.messages.designsystem.CurvedExpressiveSheet
import com.messages.designsystem.LocalMessagesSurfaceTokens
import com.messages.model.*
import com.messages.motion.PinnedAvatarMorphShape
import com.messages.motion.rememberDefaultSpatialSpec
import com.messages.motion.rememberFastSpatialSpec
import com.messages.motion.rememberInboxScrolledDown
import com.messages.motion.rememberPinnedAvatarMorph

@Composable
fun InboxScreen(
    conversations: List<Conversation>,
    settings: AppSettings,
    onOpenThread: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenAccount: () -> Unit,
    onStartChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMessagesSurfaceTokens.current
    val listState = rememberLazyListState()
    val scrolledDown by rememberInboxScrolledDown(listState)
    val inboxChats = remember(conversations) { conversations.filter { it.folder == FolderType.INBOX } }
    val pinnedChats = remember(inboxChats) { inboxChats.filter { it.isPinned }.take(MessageItem.BETA_PIN_LIMIT) }
    val listChats = remember(inboxChats, settings.homeLayoutMode) {
        if (settings.homeLayoutMode == HomeLayoutMode.NOV_2026_BETA) {
            inboxChats.filterNot { it.isPinned }
        } else {
            inboxChats
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.outerCanvas)
            .statusBarsPadding()
    ) {
        // Authentic Google Messages Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubble,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (settings.homeLayoutMode == HomeLayoutMode.NOV_2026_BETA) "Messages" else "Google Messages",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (settings.homeLayoutMode == HomeLayoutMode.NOV_2026_BETA) {
                    IconButton(onClick = onStartChat) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = "Gemini", tint = MaterialTheme.colorScheme.primary)
                    }
                } else {
                    IconButton(onClick = onOpenSearch) {
                        Icon(Icons.Outlined.Search, contentDescription = "Search")
                    }
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .clickable(onClick = onOpenAccount),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "A",
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // Nov 2026 Beta: 6-Pin Circular Header Strip in Darker Outer Canvas
        if (settings.homeLayoutMode == HomeLayoutMode.NOV_2026_BETA && pinnedChats.isNotEmpty()) {
            PinnedHeaderStrip(pinnedChats = pinnedChats, onOpenThread = onOpenThread)
        }

        // Curved-Top M3E Sheet
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            CurvedExpressiveSheet {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 10.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(listChats, key = { it.id }) { chat ->
                        ConversationRow(
                            chat = chat,
                            showPinBadge = settings.homeLayoutMode == HomeLayoutMode.STABLE_M3E && chat.isPinned,
                            showScamBadge = chat.isLikelyScam && settings.protectionTier != ProtectionTier.NONE,
                            onClick = { onOpenThread(chat.id) }
                        )
                    }
                }
            }

            // FABs: Centered Morphing Cluster (Nov 2026 Beta) vs Stacked Right (Stable M3E)
            if (settings.homeLayoutMode == HomeLayoutMode.NOV_2026_BETA) {
                MorphingFabCluster(
                    scrolledDown = scrolledDown,
                    onSearchClick = onOpenSearch,
                    onStartChatClick = onStartChat,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 16.dp)
                )
            } else {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SmallFloatingActionButton(
                        onClick = onStartChat,
                        containerColor = tokens.surfaceElevated,
                        contentColor = MaterialTheme.colorScheme.primary
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = "Gemini")
                    }
                    ExtendedFloatingActionButton(
                        onClick = onStartChat,
                        icon = { Icon(Icons.AutoMirrored.Outlined.Chat, contentDescription = null) },
                        text = { Text("Start chat") },
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun PinnedHeaderStrip(
    pinnedChats: List<Conversation>,
    onOpenThread: (String) -> Unit
) {
    val morph = rememberPinnedAvatarMorph()
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(pinnedChats, key = { it.id }) { chat ->
            val progress by animateFloatAsState(
                targetValue = if (chat.unreadCount > 0) 1f else 0f,
                animationSpec = rememberDefaultSpatialSpec(),
                label = "pinnedAvatarMorph"
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(58.dp)
                    .clickable { onOpenThread(chat.id) }
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(PinnedAvatarMorphShape(morph, progress))
                            .background(Color(chat.avatarColorArgb)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(chat.initials, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                    }
                    if (chat.unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = chat.unreadCount.toString(),
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = chat.displayName.substringBefore(" "),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = if (chat.unreadCount > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MorphingFabCluster(
    scrolledDown: Boolean,
    onSearchClick: () -> Unit,
    onStartChatClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spatialSpec = rememberFastSpatialSpec<androidx.compose.ui.unit.IntSize>()
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onSearchClick,
            shape = CircleShape,
            color = if (scrolledDown) MaterialTheme.colorScheme.secondaryContainer else LocalMessagesSurfaceTokens.current.surfaceElevated,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier.height(54.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Search, contentDescription = "Search")
                AnimatedVisibility(
                    visible = scrolledDown,
                    enter = expandHorizontally(spatialSpec) + fadeIn(),
                    exit = shrinkHorizontally(spatialSpec) + fadeOut()
                ) {
                    Text(
                        text = "Search",
                        modifier = Modifier.padding(start = 8.dp),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        Surface(
            onClick = onStartChatClick,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier.height(54.dp).padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.AutoMirrored.Outlined.Chat, contentDescription = "Start chat")
                AnimatedVisibility(
                    visible = !scrolledDown,
                    enter = expandHorizontally(spatialSpec) + fadeIn(),
                    exit = shrinkHorizontally(spatialSpec) + fadeOut()
                ) {
                    Text(
                        text = "Start chat",
                        modifier = Modifier.padding(start = 8.dp),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun ConversationRow(
    chat: Conversation,
    showPinBadge: Boolean,
    showScamBadge: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalMessagesSurfaceTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color(chat.avatarColorArgb)),
            contentAlignment = Alignment.Center
        ) {
            Text(chat.initials, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 18.sp)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = chat.displayName,
                        fontWeight = if (chat.unreadCount > 0) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (showScamBadge) {
                        Text(
                            text = "Likely scam",
                            color = tokens.onScamContainer,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(tokens.scamContainer)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = chat.lastTimeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (chat.unreadCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = chat.lastPreviewText,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (chat.unreadCount > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (chat.unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(chat.unreadCount.toString(), color = MaterialTheme.colorScheme.onPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                } else if (showPinBadge) {
                    Icon(Icons.Outlined.PushPin, contentDescription = "Pinned", modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
