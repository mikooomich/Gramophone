package org.akanework.gramophone.ui.components.player

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object PlayerUtilities {
    const val TWO_PI = (Math.PI * 2f).toFloat()

    const val SQUIGGLY_TRACK_ALPHA = 0.30f
    const val LYRIC_COVER_FADE_MS = 125

    // Speed dialog
    const val SPEED_MIN = 0.25f
    const val SPEED_MAX = 4.0f
    const val SPEED_STEPS = 374

    // Player sheet UI
    val INSETS_U = WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
    val INSETS_N = WindowInsetsSides.Horizontal + WindowInsetsSides.Top
    val INSETS_3 = WindowInsetsSides.Vertical + WindowInsetsSides.End
    val INSETS_C = WindowInsetsSides.Vertical + WindowInsetsSides.Start

    val MiniPlayerHeight = 64.dp
    val MINI_BUTTON_SIZE = 40.dp
    val MINI_ICON_SIZE = 20.dp
    const val ARTWORK_SEED_SIZE = 24
    /** With the colour accuracy setting on: more of the cover goes into the seed. */
    const val ARTWORK_SEED_SIZE_ACCURATE = 128
    const val ARTWORK_QUANTIZE_MAX = 128

    // Floating mini bar
    val MINI_ARTWORK = 44.dp
    val MINI_CORNER = 24.dp
    val MINI_ARTWORK_CORNER = 6.dp

    // The full player's layout: FullPlayer lays it out, SheetGeometry sums it up to size the cover
    /** The top buttons, in a row above the cover (portrait) or a column beside it (landscape). */
    val TOP_BUTTON_SIZE = 52.dp
    /** Between the top button row and the cover. */
    val ART_TOP_GAP = 16.dp
    val TITLE_LINE_HEIGHT = 32.sp
    val ARTIST_LINE_HEIGHT = 25.sp
    /** The position and duration line under the progress bar. */
    val TIME_LINE_HEIGHT = 24.sp
    val TITLE_ARTIST_GAP = 3.dp
    val ARTIST_PROGRESS_GAP = 12.dp
    val PROGRESS_BAR_HEIGHT = 48.dp
    /** The previous, play and next buttons, which shrink as squares if they have to. */
    val TRANSPORT_BUTTON_SIZE = 90.dp
    /** The bottom row's buttons: lyrics, repeat, shuffle and favourite. */
    val ACTION_BUTTON_SIZE = 48.dp
    /** Above and below the bottom row's buttons, on the top of the queue. */
    val ACTION_BAR_VERTICAL_PADDING = 16.dp

    // Expanded artwork
    /** The queue's drag handle, above the bottom row. */
    val QueueHeight = 80.dp
    val QUEUE_HANDLE_WIDTH = 32.dp
    val QUEUE_HANDLE_THICKNESS = 4.dp
    val QUEUE_HEADER_HEIGHT = 142.dp

    const val POSITION_POLL_MS = 500L
    const val FULL_POLL_MS = 100L

    val SQUIGGLY_WAVELENGTH = 36.dp
    val SQUIGGLY_AMPLITUDE = 3.6.dp
    val SQUIGGLY_PHASE_SPEED = 8.dp
    val SQUIGGLY_STROKE_WIDTH = 4.dp
    const val SQUIGGLY_AMP_IN_MS = 800
    const val SQUIGGLY_AMP_OUT_MS = 550
    const val SQUIGGLY_TRANSITION_PERIODS = 1.5f
    val SQUIGGLY_THUMB_WIDTH = 6.dp
    val SQUIGGLY_THUMB_HEIGHT = 24.dp

    val TIMER_MINUTES = listOf(0, 1, 3, 5, 10, 15, 20, 30, 45, 60, 90)
    const val FLING_VELOCITY = 1000f
    const val SPATIAL_DAMPING = 1f
    const val SPATIAL_STIFFNESS = 500f
    const val PROGRESS_THRESHOLD = 0.0001f
    const val ENDPOINT_THRESHOLD = 0.001f

    fun Modifier.noRippleClickable(onClick: () -> Unit): Modifier = composed {
        clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick,
        )
    }
}