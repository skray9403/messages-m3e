package com.messages.designsystem

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Immutable
data class MessagesSurfaceTokens(
    val outerCanvas: Color,
    val curvedSheet: Color,
    val surfaceElevated: Color,
    val outgoingRcsBubble: Color,
    val onOutgoingRcsBubble: Color,
    val incomingRcsBubble: Color,
    val onIncomingRcsBubble: Color,
    val receiptFill: Color,
    val receiptCheck: Color,
    val scamContainer: Color,
    val onScamContainer: Color
)

val DarkMessagesSurfaceTokens = MessagesSurfaceTokens(
    outerCanvas = Color(0xFF111318),
    curvedSheet = Color(0xFF1B1F27),
    surfaceElevated = Color(0xFF282E3A),
    outgoingRcsBubble = Color(0xFF0B57D0),
    onOutgoingRcsBubble = Color.White,
    incomingRcsBubble = Color(0xFF282C34),
    onIncomingRcsBubble = Color(0xFFE3E3E3),
    receiptFill = Color.White,
    receiptCheck = Color(0xFF0B57D0),
    scamContainer = Color(0xFF4A1C1B),
    onScamContainer = Color(0xFFFFB4AB)
)

val LightMessagesSurfaceTokens = MessagesSurfaceTokens(
    outerCanvas = Color(0xFFE9EEF6),
    curvedSheet = Color(0xFFF8FAFD),
    surfaceElevated = Color(0xFFE3EAF5),
    outgoingRcsBubble = Color(0xFF0B57D0),
    onOutgoingRcsBubble = Color.White,
    incomingRcsBubble = Color(0xFFE7EEF8),
    onIncomingRcsBubble = Color(0xFF141C27),
    receiptFill = Color(0xFF0B57D0),
    receiptCheck = Color.White,
    scamContainer = Color(0xFFF9DEDC),
    onScamContainer = Color(0xFFB3261E)
)

val LocalMessagesSurfaceTokens = staticCompositionLocalOf { DarkMessagesSurfaceTokens }

val MessagesExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

val CurvedTopSheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

private val FallbackDarkScheme = darkColorScheme(
    primary = Color(0xFFA8C7FA),
    onPrimary = Color(0xFF062E6F),
    primaryContainer = Color(0xFF004A77),
    onPrimaryContainer = Color(0xFFC2E7FF),
    secondaryContainer = Color(0xFF263547),
    onSecondaryContainer = Color(0xFFD1E4FF),
    background = Color(0xFF111318),
    surface = Color(0xFF1B1F27),
    surfaceVariant = Color(0xFF282E3A),
    onSurface = Color(0xFFE3E3E3),
    onSurfaceVariant = Color(0xFFC4C7C5)
)

private val FallbackLightScheme = lightColorScheme(
    primary = Color(0xFF0B57D0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD3E3FD),
    onPrimaryContainer = Color(0xFF041E49),
    secondaryContainer = Color(0xFFDCE8FA),
    onSecondaryContainer = Color(0xFF0F294A),
    background = Color(0xFFE9EEF6),
    surface = Color(0xFFF8FAFD),
    surfaceVariant = Color(0xFFE3EAF5),
    onSurface = Color(0xFF141C27),
    onSurfaceVariant = Color(0xFF4A586B)
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MessagesExpressiveTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> FallbackDarkScheme
        else -> FallbackLightScheme
    }
    val surfaceTokens = if (darkTheme) DarkMessagesSurfaceTokens else LightMessagesSurfaceTokens

    CompositionLocalProvider(LocalMessagesSurfaceTokens provides surfaceTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = MessagesExpressiveShapes,
            motionScheme = MotionScheme.expressive(),
            content = content
        )
    }
}

@Composable
fun CurvedExpressiveSheet(
    modifier: Modifier = Modifier,
    containerColor: Color = LocalMessagesSurfaceTokens.current.curvedSheet,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        shape = CurvedTopSheetShape,
        color = containerColor,
        content = content
    )
}
