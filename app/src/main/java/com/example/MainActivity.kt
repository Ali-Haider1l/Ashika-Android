package com.example

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import com.example.media.AshikaPlaybackEngine
import com.example.ui.AshikaAuthGate
import com.example.ui.theme.AshikaLiveTvTheme

@UnstableApi
class MainActivity : ComponentActivity() {

    private var isInSystemPipMode by mutableStateOf(false)
    private val playbackPlayer by lazy { AshikaPlaybackEngine.getPlayer(applicationContext) }
    private val playbackListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            updateKeepScreenOn(isPlaying)
        }
    }

    private fun updateKeepScreenOn(isPlaying: Boolean) {
        if (isPlaying) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            isInSystemPipMode = isInPictureInPictureMode
        }

        playbackPlayer.addListener(playbackListener)
        updateKeepScreenOn(playbackPlayer.isPlaying)

        addOnPictureInPictureModeChangedListener { info ->
            isInSystemPipMode = info.isInPictureInPictureMode
        }

        setContent {
            AshikaLiveTvTheme {
                AshikaAuthGate(isInSystemPipMode = isInSystemPipMode)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateKeepScreenOn(playbackPlayer.isPlaying)
    }

    override fun onPause() {
        updateKeepScreenOn(isInSystemPipMode && playbackPlayer.isPlaying)
        super.onPause()
    }

    override fun onDestroy() {
        playbackPlayer.removeListener(playbackListener)
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        super.onDestroy()
    }
}
