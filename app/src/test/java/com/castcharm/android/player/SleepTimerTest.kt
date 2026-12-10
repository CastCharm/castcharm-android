package com.castcharm.android.player

import com.castcharm.android.player.SleepTimer.Mode
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SleepTimerTest {

    @After
    fun reset() {
        SleepTimer.cancel()
        SleepTimer.playbackResumed()
    }

    @Test
    fun endOfEpisodeStopsWhenThatEpisodeFinishes() {
        SleepTimer.setEpisodes(1)
        assertTrue(SleepTimer.episodeFinished())
        assertEquals(Mode.Off, SleepTimer.mode.value)
        assertTrue(SleepTimer.stoppedPlayback)
        SleepTimer.playbackResumed()
        assertFalse(SleepTimer.stoppedPlayback)
    }

    @Test
    fun aCountStopsAfterThatManyEpisodes() {
        SleepTimer.setEpisodes(3)
        assertFalse(SleepTimer.episodeFinished())
        assertEquals(Mode.Episodes(2), SleepTimer.mode.value)
        assertFalse(SleepTimer.episodeFinished())
        assertFalse(SleepTimer.stoppedPlayback)
        assertTrue(SleepTimer.episodeFinished())
        // Once off, further episode ends change nothing.
        assertFalse(SleepTimer.episodeFinished())
    }

    @Test
    fun episodesDoNotCountAgainstATimeLimitOrNoTimer() {
        assertFalse(SleepTimer.episodeFinished())
        SleepTimer.setMinutes(15, nowElapsedMs = 0)
        assertFalse(SleepTimer.episodeFinished())
        assertEquals(Mode.Minutes(15 * 60_000L), SleepTimer.mode.value)
        SleepTimer.setMinutes(0, nowElapsedMs = 0)
        assertEquals(Mode.Off, SleepTimer.mode.value)
    }

    @Test
    fun labels() {
        assertNull(SleepTimer.label(Mode.Off, nowElapsedMs = 0))
        assertEquals("End of episode", SleepTimer.label(Mode.Episodes(1), nowElapsedMs = 0))
        assertEquals("End", SleepTimer.label(Mode.Episodes(1), short = true, nowElapsedMs = 0))
        assertEquals("2 episodes", SleepTimer.label(Mode.Episodes(2), nowElapsedMs = 0))
        assertEquals("2 eps", SleepTimer.label(Mode.Episodes(2), short = true, nowElapsedMs = 0))
        assertEquals("14:30", SleepTimer.label(Mode.Minutes(15 * 60_000L), nowElapsedMs = 30_000))
        assertEquals("0:00", SleepTimer.label(Mode.Minutes(1_000L), nowElapsedMs = 5_000))
    }
}
