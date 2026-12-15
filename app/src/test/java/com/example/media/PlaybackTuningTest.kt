package com.example.media

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackTuningTest {
    @Test
    fun maintainsSensibleBufferThresholdsForLiveAndLocalPlayback() {
        assertTrue(PlaybackTuning.MIN_BUFFER_MS >= PlaybackTuning.START_BUFFER_MS)
        assertTrue(PlaybackTuning.MAX_BUFFER_MS >= PlaybackTuning.MIN_BUFFER_MS)
        assertTrue(PlaybackTuning.REBUFFER_MS >= PlaybackTuning.START_BUFFER_MS)
        assertEquals(0, PlaybackTuning.BACK_BUFFER_MS)
    }
}
