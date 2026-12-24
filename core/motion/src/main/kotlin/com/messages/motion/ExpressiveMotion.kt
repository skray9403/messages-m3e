package com.messages.motion

import android.graphics.Matrix
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.circle
import androidx.graphics.shapes.rectangle
import androidx.graphics.shapes.toPath

@Composable
fun rememberReducedMotionEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun <T> rememberFastSpatialSpec(): FiniteAnimationSpec<T> {
    val reduced = rememberReducedMotionEnabled()
    val scheme = MaterialTheme.motionScheme
    return if (reduced) scheme.fastEffectsSpec() else scheme.fastSpatialSpec()
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun <T> rememberDefaultSpatialSpec(): FiniteAnimationSpec<T> {
    val reduced = rememberReducedMotionEnabled()
    val scheme = MaterialTheme.motionScheme
    return if (reduced) scheme.defaultEffectsSpec() else scheme.defaultSpatialSpec()
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun <T> rememberEffectsSpec(): FiniteAnimationSpec<T> =
    MaterialTheme.motionScheme.defaultEffectsSpec()

/**
 * Nov 2026 Google Messages Pinned Avatar Morph:
 * Morphs a circular pinned avatar smoothly into a rounded-square card when unread.
 */
class PinnedAvatarMorphShape(
    private val morph: Morph,
    private val progress: Float
) : Shape {
    private val matrix = Matrix()

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val androidPath = morph.toPath(progress = progress.coerceIn(0f, 1f))
        matrix.reset()
        matrix.setScale(size.width / 2f, size.height / 2f)
        matrix.postTranslate(size.width / 2f, size.height / 2f)
        androidPath.transform(matrix)
        return Outline.Generic(androidPath.asComposePath())
    }
}

@Composable
fun rememberPinnedAvatarMorph(): Morph = remember {
    val circle = RoundedPolygon.circle(numVertices = 12)
    val roundedSquare = RoundedPolygon.rectangle(
        width = 2f,
        height = 2f,
        rounding = CornerRounding(radius = 0.56f, smoothing = 0.6f)
    )
    Morph(start = circle, end = roundedSquare)
}

/**
 * Aug/Nov 2026 Blurred Floating Context Menu backdrop blur (API 31+ RenderEffect).
 */
fun Modifier.expressiveBackdropBlur(active: Boolean, maxRadiusPx: Float = 26f): Modifier = composed {
    val blurRadius by animateFloatAsState(
        targetValue = if (active) maxRadiusPx else 0f,
        animationSpec = rememberEffectsSpec(),
        label = "contextBackdropBlur"
    )
    this.graphicsLayer {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadius > 0.5f) {
            renderEffect = RenderEffect.createBlurEffect(
                blurRadius,
                blurRadius,
                Shader.TileMode.CLAMP
            ).asComposeRenderEffect()
        }
        alpha = if (active) 0.78f else 1f
    }
}

/**
 * Tracks whether the inbox list has scrolled down to morph the Nov 2026 Search / Start Chat FABs.
 */
@Composable
fun rememberInboxScrolledDown(listState: LazyListState): State<Boolean> {
    var previousIndex by remember(listState) { mutableIntStateOf(listState.firstVisibleItemIndex) }
    var previousOffset by remember(listState) { mutableIntStateOf(listState.firstVisibleItemScrollOffset) }
    return remember(listState) {
        derivedStateOf {
            val isScrolledPastTop = listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 40
            val scrollingDown = if (previousIndex != listState.firstVisibleItemIndex) {
                previousIndex < listState.firstVisibleItemIndex
            } else {
                previousOffset <= listState.firstVisibleItemScrollOffset
            }.also {
                previousIndex = listState.firstVisibleItemIndex
                previousOffset = listState.firstVisibleItemScrollOffset
            }
            isScrolledPastTop && scrollingDown
        }
    }
}
