package com.messages.media

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun MediaViewerScreen(
    photos: List<String>,
    initialIndex: Int = 0,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safePhotos = photos.ifEmpty { listOf("Tokyo Shibuya", "Kyoto Bamboo", "Sunset Shinkansen") }
    val pagerState = rememberPagerState(initialPage = initialIndex.coerceIn(0, safePhotos.lastIndex)) { safePhotos.size }
    val gradients = listOf(
        listOf(Color(0xFF0F2027), Color(0xFF2C5364)),
        listOf(Color(0xFF134E5E), Color(0xFF71B280)),
        listOf(Color(0xFF42275A), Color(0xFFE07D5C))
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xE6080A0E))
            .statusBarsPadding()
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = "Photo ${pagerState.currentPage + 1} of ${safePhotos.size} · HD+",
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.width(48.dp))
        }

        // Sliver-peek M3E HorizontalPager
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 36.dp),
            pageSpacing = 14.dp,
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) { page ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 24.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(gradients[page % gradients.size]))
                    .padding(24.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Text(safePhotos[page], color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
        ) {
            FilledTonalButton(onClick = {}) { Text("❤️ React") }
            FilledTonalButton(onClick = {}) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Remix")
            }
        }
    }
}
