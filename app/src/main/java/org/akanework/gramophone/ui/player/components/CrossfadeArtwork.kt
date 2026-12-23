package org.akanework.gramophone.ui.player.components

import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.size.Precision
import kotlinx.coroutines.launch
import org.akanework.gramophone.R
import org.akanework.gramophone.ui.components.home.rememberDefaultCoverPainter
import org.akanework.gramophone.ui.components.player.CookieMorphShape
import org.akanework.gramophone.ui.components.player.CrossfadeStack
import org.akanework.gramophone.ui.components.player.PlayerSheetPlayerState
import kotlin.math.roundToInt

/** How long a new cover takes to fade in over the previous one. */
private const val ART_CROSSFADE_MS = 300

@Composable
fun PlayerArtwork(
    playerState: PlayerSheetPlayerState,
    requestWidth: Float,
    cookieCover: Boolean,
    roundedCornerSize: Dp = 0.dp,
    onClick: () -> Unit,
) {
    val artwork = playerState.artworkUri

    val context = LocalPlatformContext.current
    val coverDescription = stringResource(R.string.dialog_album)
    val requestSizePx = requestWidth.roundToInt().coerceAtLeast(1)
    val request = remember(artwork, requestSizePx) {
        ImageRequest.Builder(context)
            .data(artwork)
            .size(requestSizePx)
            .precision(Precision.INEXACT)
            .build()
    }

    CrossfadeArtwork(
        request = request,
        modifier = Modifier
            .graphicsLayer {
                shape = if (cookieCover) {
                    CookieMorphShape(roundedCornerSize.value)
                } else {
                    RoundedCornerShape(roundedCornerSize)
                }
                clip = true
            }
            .aspectRatio(1f)
            .semantics {
                contentDescription = coverDescription
            }
            .then(Modifier.clickable(onClick = onClick)),
    )
}

/**
 * The cover, which keeps showing the previous song's cover until the new one has loaded (like the
 * View player's loadNoPlaceholder) and then fades the new one in over it.
 */
@Composable
private fun CrossfadeArtwork(request: ImageRequest, modifier: Modifier) {
    val scope = rememberCoroutineScope()
    // Drawn with its glyph at DEFAULT_COVER_GLYPH_SHARE, like every other default cover.
    val defaultCover = rememberDefaultCoverPainter(R.drawable.ic_default_cover)
    // The very first cover shows as soon as it loads, later ones fade in over the last. A new one
    // is stacked after the composition that sees it, not by writing the stack while reading it.
    val covers = remember { CrossfadeStack(request) }
    SideEffect {
        if (covers.top != request) covers.push(request)
    }
    Box(modifier) {
        for (layer in covers.layers) {
            key(layer) {
                val onLoaded = {
                    scope.launch { covers.fadeIn(layer, tween(ART_CROSSFADE_MS)) }
                    Unit
                }
                AsyncImage(
                    model = layer.value,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    error = defaultCover,
                    fallback = defaultCover,
                    onSuccess = { onLoaded() },
                    onError = { onLoaded() },
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer { alpha = layer.fraction.value },
                )
            }
        }
    }
}