/*
 *     Copyright (C) 2026 Akane Foundation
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

import android.net.Uri
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.Player
import org.akanework.gramophone.logic.showsPause
import org.akanework.gramophone.logic.utils.AudioFormatDetector

/**
 * Playback state the mini bar and the full player render, written from the MediaController and
 * the service by the sheet's host. Snapshot state, only written on the main thread.
 */
@Stable
class PlayerSheetPlayerState(
    /** Where playback is, shared with the lyrics. */
    val clock: PlaybackClock,
) {
    var isPlaying by mutableStateOf(false)

    /** What the play/pause buttons show, see [showsPause]. */
    var showPause by mutableStateOf(false)
    var title by mutableStateOf<CharSequence?>(null)
    var artist by mutableStateOf<CharSequence?>(null)
    var artworkUri by mutableStateOf<Uri?>(null)
    val positionFraction: Float
        get() = clock.fraction

    // Full player
    val positionMs: Long
        get() = clock.positionMs
    val durationMs: Long
        get() = clock.durationMs
    var repeatMode by mutableIntStateOf(Player.REPEAT_MODE_OFF)
    var shuffleMode by mutableStateOf(false)
    var isFavorite by mutableStateOf(false)
    var timerActive by mutableStateOf(false)
    var qualityIcon by mutableStateOf<Int?>(null)
    var qualityText by mutableStateOf<String?>(null)

    /** The playback path the service last reported, shown in the audio signal chain dialog. */
    var audioFormat by mutableStateOf<AudioFormatDetector.AudioFormats?>(null)
}

/** Actions the mini bar and the full player trigger on the MediaController / host. */
class FullPlayerActions(
    val playPause: () -> Unit,
    val previous: () -> Unit,
    val next: () -> Unit,
    val seekBack: () -> Unit,
    val seekForward: () -> Unit,
    val seekTo: (Long) -> Unit,
    val minimize: () -> Unit,
    val cycleRepeat: () -> Unit,
    val toggleShuffle: (Boolean) -> Unit,
    val toggleFavorite: (Boolean) -> Unit,
    val showLyrics: () -> Unit,
    val openAlbum: () -> Unit,
    val openArtist: () -> Unit,
    /** The expanded cover was tapped: open the song's details. */
    val openSongDetails: () -> Unit,
)
