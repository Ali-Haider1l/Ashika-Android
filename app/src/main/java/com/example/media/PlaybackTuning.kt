package com.example.media

import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl

/** Shared buffering policy for user-supplied live streams and local media. */
@UnstableApi
object PlaybackTuning {
    const val MIN_BUFFER_MS = 25_000
    const val MAX_BUFFER_MS = 60_000
    const val START_BUFFER_MS = 2_500
    const val REBUFFER_MS = 5_000
    const val BACK_BUFFER_MS = 0

    fun createLoadControl(): DefaultLoadControl =
        DefaultLoadControl.Builder()
            .setBufferDurationsMs(MIN_BUFFER_MS, MAX_BUFFER_MS, START_BUFFER_MS, REBUFFER_MS)
            .setBackBuffer(BACK_BUFFER_MS, true)
            .build()
}
