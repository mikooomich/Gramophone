/*
 *     Copyright (C) 2026 The Gramophone authors
 *
 *     Gramophone is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     Gramophone is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package org.akanework.gramophone.ui.components.player

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.RepeatOne
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import androidx.media3.common.Player.REPEAT_MODE_OFF
import org.akanework.gramophone.R
import org.akanework.gramophone.ui.components.compose.TileButton
import org.akanework.gramophone.ui.components.compose.TintedIcon
import org.akanework.gramophone.ui.player.components.MqState

/*
 * The queue, its handle over its songs, under the full player's bottom row and below the screen.
 * Dragged up by the row, the two come up together over the player, the row fading out as the
 * queue fades in, and the player fading out under them as the song playing fades in at its top,
 * above the handle.
 */

/** The preview's play and next buttons: tall tiles side by side, rounded off at the end. */
private val PREVIEW_BUTTON_HEIGHT = 48.dp
private val PREVIEW_BUTTON_CORNER = 6.dp
private val PREVIEW_BUTTON_END_CORNER = 20.dp
private val PREVIEW_ICON_SIZE = 28.dp

/** How far up the queue is when the bottom row has faded out, and the queue starts to fade in. */
private const val ROW_FADE_END = 0.3f

/** The bottom row's opacity with the queue [progress] of the way up. */
fun rowAlpha(progress: Float) = (1f - progress / ROW_FADE_END).coerceIn(0f, 1f)

/** The queue's, its handle's and songs', opacity with it [progress] of the way up. */
fun queueAlpha(progress: Float) =
    ((progress - ROW_FADE_END) / (1f - ROW_FADE_END)).coerceIn(0f, 1f)

/** The drag handle's colour's opacity, as Material's. */
const val HANDLE_ALPHA = 0.4f

@Composable
fun ActionBar(
    mqState: MqState,
    scheme: AnimatedColorScheme,
    actions: FullPlayerActions,
    player: PlayerSheetPlayerState,
    modifier: Modifier = Modifier,
) {
    val repeatMode by mqState.repeatMode.collectAsState()
    val shuffleModeEnabled by mqState.shuffleModeEnabled.collectAsState()

    val isDetached = mqState.isDetached()

    BackHandler(mqState.isEditAllowed) {
        mqState.isEditAllowed = false
    }

    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
    ) {
        // left (repeat)
        TileButton(
            enabled = !isDetached,
            onClick = actions.cycleRepeat,
            modifier = Modifier.size(36.dp, PREVIEW_BUTTON_HEIGHT),
            shape = MiddleShape,
            container = scheme.colorProducer { if (isDetached) this.surfaceContainerLow else secondaryContainer },
        ) {
            TintedIcon(
                if (repeatMode == Player.REPEAT_MODE_ONE) {
                    Icons.Outlined.RepeatOne
                } else {
                    Icons.Outlined.Repeat
                },
                scheme.colorProducer { onSecondaryContainer.copy(if (repeatMode == REPEAT_MODE_OFF) 0.5f else 1f) },
                Modifier.size(PREVIEW_ICON_SIZE),
                stringResource(R.string.repeat_mode),
            )
        }
        Spacer(Modifier.width(8.dp))

        // center (play/pause, next, prev)
        Row(
//            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
        ) {
            TileButton(
                enabled = !isDetached,
                onClick = actions.previous,
                modifier = Modifier.size(36.dp, PREVIEW_BUTTON_HEIGHT),
                shape = StartShape,
                container = scheme.colorProducer { if (isDetached) this.surfaceContainerLow else tertiaryContainer },
            ) {
                TintedIcon(
                    Icons.Outlined.SkipPrevious,
                    scheme.colorProducer { onTertiaryContainer },
                    Modifier.size(PREVIEW_ICON_SIZE),
                    stringResource(R.string.skip_previous),
                )
            }
            Spacer(Modifier.width(3.dp))
            TileButton(
                onClick = {
                    if (isDetached) {
                        mqState.loadDetached()
                    } else {
                        actions.playPause()
                    }
                },
                modifier = Modifier.size(40.dp, PREVIEW_BUTTON_HEIGHT),
                shape = MiddleShape,
                container = scheme.colorProducer { primaryContainer },
            ) {
                PlayPauseIcon(
                    playing = !isDetached && player.showPause,
                    tint = scheme.colorProducer { onPrimaryContainer },
                    modifier = Modifier.size(PREVIEW_ICON_SIZE),
                    contentDescription = stringResource(R.string.play),
                )
            }
            Spacer(Modifier.width(3.dp))
            // Rounded off at the end of the pair
            TileButton(
                enabled = !isDetached,
                onClick = actions.next,
                modifier = Modifier.size(36.dp, PREVIEW_BUTTON_HEIGHT),
                shape = EndShape,
                container = scheme.colorProducer { if (isDetached) this.surfaceContainerLow else tertiaryContainer },
            ) {
                TintedIcon(
                    Icons.Outlined.SkipNext,
                    scheme.colorProducer { onTertiaryContainer },
                    Modifier.size(PREVIEW_ICON_SIZE),
                    stringResource(R.string.skip_next),
                )
            }

        }
        Spacer(Modifier.width(8.dp))

        // right (shuffle)
        TileButton(
            enabled = !isDetached,
            onClick = {
                actions.toggleShuffle(!shuffleModeEnabled)
            },
            modifier = Modifier.size(40.dp, PREVIEW_BUTTON_HEIGHT),
            shape = MiddleShape,
            container = scheme.colorProducer { if (isDetached) this.surfaceContainerLow else secondaryContainer },
        ) {
            TintedIcon(
                Icons.Outlined.Shuffle,
                scheme.colorProducer { onSecondaryContainer.copy(if (shuffleModeEnabled) 1f else 0.5f) },
                Modifier.size(PREVIEW_ICON_SIZE),
                stringResource(R.string.shuffle),
            )
        }
    }
}


val StartShape = RoundedCornerShape(
    topStart = PREVIEW_BUTTON_END_CORNER,
    topEnd = PREVIEW_BUTTON_CORNER,
    bottomEnd = PREVIEW_BUTTON_CORNER,
    bottomStart = PREVIEW_BUTTON_END_CORNER,
)

val MiddleShape = RoundedCornerShape(PREVIEW_BUTTON_CORNER)

val EndShape = RoundedCornerShape(
    topStart = PREVIEW_BUTTON_CORNER,
    topEnd = PREVIEW_BUTTON_END_CORNER,
    bottomEnd = PREVIEW_BUTTON_END_CORNER,
    bottomStart = PREVIEW_BUTTON_CORNER,
)