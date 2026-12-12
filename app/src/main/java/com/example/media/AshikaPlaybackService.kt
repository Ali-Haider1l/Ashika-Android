package com.example.media

import android.content.Context
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

/**
 * Single-process playback engine shared by the UI and MediaSessionService.
 * The service, not a screen-scoped ViewModel, owns the player lifecycle.
 */
object AshikaPlaybackEngine {
    @Volatile
    private var playerInstance: ExoPlayer? = null

    fun getPlayer(context: Context): ExoPlayer {
        return playerInstance ?: synchronized(this) {
            playerInstance ?: ExoPlayer.Builder(context.applicationContext)
                .build()
                .also { playerInstance = it }
        }
    }

    fun release(player: ExoPlayer) {
        synchronized(this) {
            if (playerInstance === player) {
                player.release()
                playerInstance = null
            }
        }
    }
}

/**
 * Publishes Ashika's live stream player as an Android MediaSession.
 * This enables system media controls and allows playback to outlive UI recreation.
 */
class AshikaPlaybackService : MediaSessionService() {
    private var session: MediaSession? = null
    private var sharedPlayer: ExoPlayer? = null

    override fun onCreate() {
        super.onCreate()
        val player = AshikaPlaybackEngine.getPlayer(applicationContext)
        sharedPlayer = player
        val mediaSession = MediaSession.Builder(this, player).build()
        session = mediaSession
        addSession(mediaSession)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = session

    override fun onDestroy() {
        session?.release()
        session = null
        sharedPlayer?.let { AshikaPlaybackEngine.release(it) }
        sharedPlayer = null
        super.onDestroy()
    }
}
