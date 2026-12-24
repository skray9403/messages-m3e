package com.messages.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.messages.designsystem.LocalMessagesSurfaceTokens
import com.messages.model.*

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMessagesSurfaceTokens.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.outerCanvas)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
            }
            Text("Messages settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Medium)
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Home Layout Variant", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    HomeLayoutMode.entries.forEachIndexed { idx, mode ->
                        SegmentedButton(
                            selected = settings.homeLayoutMode == mode,
                            onClick = { onUpdateSettings { it.copy(homeLayoutMode = mode) } },
                            shape = SegmentedButtonDefaults.itemShape(idx, HomeLayoutMode.entries.size),
                            label = { Text(if (mode == HomeLayoutMode.NOV_2026_BETA) "Nov 2026 Beta" else "Stable M3E") }
                        )
                    }
                }
            }
            item {
                Text("Protection & Safety", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ProtectionTier.entries.forEachIndexed { idx, tier ->
                        SegmentedButton(
                            selected = settings.protectionTier == tier,
                            onClick = { onUpdateSettings { it.copy(protectionTier = tier) } },
                            shape = SegmentedButtonDefaults.itemShape(idx, ProtectionTier.entries.size),
                            label = { Text(tier.label) }
                        )
                    }
                }
            }
            item {
                SettingsSwitchCard(
                    title = "Sensitive Content Warnings",
                    subtitle = "On-device SafetyCore blur for explicit media",
                    checked = settings.sensitiveContentWarnings,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(sensitiveContentWarnings = v) } }
                )
            }
            item {
                SettingsSwitchCard(
                    title = "Show expressive animations",
                    subtitle = "Screen Effects, Reaction Effects & Animated Emoji",
                    checked = settings.expressiveAnimations,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(expressiveAnimations = v) } }
                )
            }
            item {
                SettingsSwitchCard(
                    title = "Show transcripts of voice messages",
                    subtitle = "Automatic on-device audio transcription",
                    checked = settings.voiceTranscripts,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(voiceTranscripts = v) } }
                )
            }
        }
    }
}

@Composable
private fun SettingsSwitchCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val tokens = LocalMessagesSurfaceTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(tokens.curvedSheet)
            .clickable { onCheckedChange(!checked) }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun MessageDetailsScreen(
    conversation: Conversation,
    message: MessageItem,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalMessagesSurfaceTokens.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.outerCanvas)
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back") }
            Text("Message details", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Medium)
        }
        DetailRow("Type", conversation.protocol.label)
        DetailRow("Encryption Protocol", "${conversation.protocol.code} (${conversation.protocol.label})")
        DetailRow("Timestamp", message.timestampLabel)
        DetailRow("Edit History", if (message.editHistory.isEmpty()) "No edits" else message.editHistory.joinToString(" → ") + " → " + message.text)
    }
}

@Composable
private fun DetailRow(title: String, value: String) {
    val tokens = LocalMessagesSurfaceTokens.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(tokens.curvedSheet)
            .padding(16.dp)
    ) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
