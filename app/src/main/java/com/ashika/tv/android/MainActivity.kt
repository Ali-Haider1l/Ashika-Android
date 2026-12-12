package com.ashika.tv.android

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

data class TvChannel(val name: String, val streamUrl: String)

class MainActivity : Activity() {
    private lateinit var playerView: PlayerView
    private lateinit var channelPanel: LinearLayout
    private lateinit var statusText: TextView
    private var player: ExoPlayer? = null
    private val channels = mutableListOf<TvChannel>()
    private val prefs by lazy { getSharedPreferences("ashika_tv", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

        buildInterface()
        player = ExoPlayer.Builder(this).build().also { exo ->
            playerView.player = exo
            exo.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    statusText.text = when (playbackState) {
                        Player.STATE_BUFFERING -> "Buffering…"
                        Player.STATE_READY -> "Playing"
                        Player.STATE_ENDED -> "Playback ended"
                        Player.STATE_IDLE -> "Ready"
                        else -> "Ashika TV"
                    }
                }
                override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                    statusText.text = "Playback error: ${error.errorCodeName}"
                    Toast.makeText(this@MainActivity, "Unable to play this stream", Toast.LENGTH_LONG).show()
                }
            })
        }
        loadSavedPlaylist()
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(24, 18, 24, 18)
            setBackgroundColor(0xFF080B12.toInt())
        }
        val left = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        val heading = TextView(this).apply {
            text = "ASHIKA TV  •  LIVE"
            textSize = 24f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(4, 0, 0, 8)
        }
        statusText = TextView(this).apply {
            text = "Add an M3U playlist to begin"
            textSize = 13f
            setTextColor(0xFFB7C2D8.toInt())
            setPadding(4, 0, 0, 8)
        }
        playerView = PlayerView(this).apply {
            useController = true
            setBackgroundColor(0xFF000000.toInt())
            isFocusable = true
        }
        left.addView(heading)
        left.addView(statusText)
        left.addView(playerView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))

        val right = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 0, 0, 0)
        }
        val channelTitle = TextView(this).apply {
            text = "LIVE CHANNELS"
            textSize = 18f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 4, 0, 8)
        }
        val addButton = Button(this).apply {
            text = "＋  Add playlist"
            isFocusable = true
            setOnClickListener { showPlaylistDialog() }
        }
        val scroll = ScrollView(this)
        channelPanel = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(channelPanel)
        right.addView(channelTitle)
        right.addView(addButton)
        right.addView(scroll, LinearLayout.LayoutParams(
            (resources.displayMetrics.widthPixels * 0.29f).toInt(), 0, 1f
        ))

        root.addView(left, LinearLayout.LayoutParams(0, -1, 0.70f))
        root.addView(right, LinearLayout.LayoutParams(0, -1, 0.30f))
        setContentView(root)
        renderChannels()
    }

    private fun showPlaylistDialog() {
        val input = EditText(this).apply {
            hint = "https://example.com/playlist.m3u"
            setSingleLine(true)
            setText(prefs.getString("playlist_url", ""))
        }
        AlertDialog.Builder(this)
            .setTitle("Add M3U playlist")
            .setMessage("Enter a direct M3U or M3U8 playlist URL.")
            .setView(input)
            .setPositiveButton("Load") { _, _ ->
                val address = input.text.toString().trim()
                if (address.startsWith("http://") || address.startsWith("https://")) {
                    prefs.edit().putString("playlist_url", address).apply()
                    loadPlaylist(address)
                } else {
                    Toast.makeText(this, "Enter a valid http(s) playlist URL", Toast.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun loadSavedPlaylist() {
        val saved = prefs.getString("playlist_url", null)
        if (!saved.isNullOrBlank()) loadPlaylist(saved)
    }

    private fun loadPlaylist(address: String) {
        statusText.text = "Loading playlist…"
        thread {
            try {
                val connection = (URL(address).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15000
                    readTimeout = 20000
                    setRequestProperty("User-Agent", "AshikaTV/2.0")
                    instanceFollowRedirects = true
                }
                if (connection.responseCode !in 200..299) throw IllegalStateException("HTTP ${connection.responseCode}")
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()
                val parsed = parseM3u(body)
                runOnUiThread {
                    channels.clear()
                    channels.addAll(parsed)
                    renderChannels()
                    statusText.text = if (channels.isEmpty()) "No playable entries found" else "${channels.size} channels loaded"
                    if (channels.isNotEmpty()) playChannel(channels.first())
                }
            } catch (e: Exception) {
                runOnUiThread {
                    statusText.text = "Playlist could not be loaded"
                    Toast.makeText(this, e.message ?: "Network error", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun parseM3u(text: String): List<TvChannel> {
        val result = mutableListOf<TvChannel>()
        var pendingName = "Live channel"
        text.lineSequence().forEach { raw ->
            val line = raw.trim()
            when {
                line.startsWith("#EXTINF", ignoreCase = true) -> {
                    pendingName = line.substringAfter(',', "Live channel").trim().ifBlank { line.substringAfter("tvg-name=\"", "Live channel").substringBefore("\"").ifBlank { "Live channel" } }
                }
                line.isNotBlank() && !line.startsWith("#") &&
                    (line.startsWith("http://") || line.startsWith("https://")) -> {
                    result += TvChannel(pendingName, line)
                    pendingName = "Live channel"
                }
            }
        }
        return result
    }

    private fun renderChannels() {
        channelPanel.removeAllViews()
        if (channels.isEmpty()) {
            channelPanel.addView(TextView(this).apply {
                text = "No channels yet. Select Add playlist."
                setTextColor(0xFFB7C2D8.toInt())
                textSize = 14f
                setPadding(4, 14, 4, 14)
            })
            return
        }
        channels.forEachIndexed { index, channel ->
            channelPanel.addView(Button(this).apply {
                text = "${index + 1}. ${channel.name}"
                textSize = 13f
                gravity = Gravity.START or Gravity.CENTER_VERTICAL
                isFocusable = true
                setOnClickListener { playChannel(channel) }
            }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 4 })
        }
    }

    private fun playChannel(channel: TvChannel) {
        val exo = player ?: return
        statusText.text = "Loading: ${channel.name}"
        exo.setMediaItem(MediaItem.fromUri(channel.streamUrl))
        exo.prepare()
        exo.playWhenReady = true
    }

    override fun onStop() {
        super.onStop()
        player?.pause()
    }

    override fun onDestroy() {
        playerView.player = null
        player?.release()
        player = null
        super.onDestroy()
    }
}
