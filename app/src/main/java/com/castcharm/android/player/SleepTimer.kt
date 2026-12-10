package com.castcharm.android.player

// The sleep timer, shared by the player screen (which sets and shows it) and
// PlayerService (which enforces it). It lives here rather than in a screen's
// ViewModel so it keeps running while the app is in the background, in the
// notification or in Android Auto.
//
// Two kinds of timer:
//   - Minutes: PlayerService pauses playback when the time is up.
//   - Episodes: playback stops when this many more episodes finish; 1 is the
//     end of the current one. PlayerService counts each episode that plays to
//     its end, and has ExoPlayer pause at the end of the last one.

import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object SleepTimer {

    sealed interface Mode {
        data object Off : Mode
        data class Minutes(val endsAtElapsedMs: Long) : Mode
        data class Episodes(val left: Int) : Mode
    }

    private val _mode = MutableStateFlow<Mode>(Mode.Off)
    val mode: StateFlow<Mode> = _mode.asStateFlow()

    /** Set when the timer stopped playback at the end of an episode, so nothing
     *  starts the next one. Cleared as soon as anything plays again. */
    @Volatile
    var stoppedPlayback = false
        private set

    fun setMinutes(minutes: Int, nowElapsedMs: Long = SystemClock.elapsedRealtime()) {
        _mode.value = if (minutes > 0) Mode.Minutes(nowElapsedMs + minutes * 60_000L) else Mode.Off
    }

    fun setEpisodes(count: Int) {
        _mode.value = if (count > 0) Mode.Episodes(count) else Mode.Off
    }

    fun cancel() {
        _mode.value = Mode.Off
    }

    /** An episode played to its end. Returns true when that was the last one
     *  the timer allowed, and playback should stop. */
    fun episodeFinished(): Boolean {
        while (true) {
            val current = _mode.value as? Mode.Episodes ?: return false
            val next = if (current.left <= 1) Mode.Off else Mode.Episodes(current.left - 1)
            if (_mode.compareAndSet(current, next)) {
                if (next == Mode.Off) stoppedPlayback = true
                return next == Mode.Off
            }
        }
    }

    fun playbackResumed() {
        stoppedPlayback = false
    }

    /** What the player shows for the current timer, or null when it's off.
     *  Minutes read as m:ss of what's left; [short] fits the sleep button. */
    fun label(mode: Mode, short: Boolean = false, nowElapsedMs: Long = SystemClock.elapsedRealtime()): String? = when (mode) {
        Mode.Off -> null
        is Mode.Episodes -> when {
            mode.left == 1 -> if (short) "End" else "End of episode"
            else -> if (short) "${mode.left} eps" else "${mode.left} episodes"
        }
        is Mode.Minutes -> {
            val secs = ((mode.endsAtElapsedMs - nowElapsedMs).coerceAtLeast(0) + 999) / 1000
            "%d:%02d".format(secs / 60, secs % 60)
        }
    }
}
