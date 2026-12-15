package com.example.media

import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

/**
 * Process-scoped playback engine shared by the UI and MediaSessionService.
 * Keeping the player process-scoped prevents a temporary service teardown from
 * leaving a still-live ViewModel with a released ExoPlayer instance.
 */
object AshikaPlaybackEngine {
    @Volatile
    private var playerInstance: ExoPlayer? = null

    @androidx.annotation.OptIn(UnstableApi::class)
    fun getPlayer(context: Context): ExoPlayer {
        return playerInstance ?: synchronized(this) {
            playerInstance ?: ExoPlayer.Builder(context.applicationContext)
                .setLoadControl(PlaybackTuning.createLoadControl())
                .build()
                .also { playerInstance = it }
        }
    }

}

/**
 * Publishes Ashika's live stream player as an Android MediaSession.
 * This enables system media controls and allows playback to outlive UI recreation.
 */
class AshikaPlaybackService : MediaSessionService() {
    private var session: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        val player = AshikaPlaybackEngine.getPlayer(applicationContext)
        val mediaSession = MediaSession.Builder(this, player).build()
        session = mediaSession
        addSession(mediaSession)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = session

    override fun onDestroy() {
        session?.release()
        session = null
        super.onDestroy()
    }
}
