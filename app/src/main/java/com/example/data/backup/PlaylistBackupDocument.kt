package com.example.data.backup

import com.example.data.model.ChannelEntity
import com.example.data.model.PlaylistEntity
import org.json.JSONArray
import org.json.JSONObject

data class PlaylistBackupData(
    val channels: List<ChannelEntity>,
    val playlists: List<PlaylistEntity>
)

/** JSON payload kept inside the encrypted backup envelope. */
object PlaylistBackupDocument {
    private const val VERSION = 1

    fun encode(channels: List<ChannelEntity>, playlists: List<PlaylistEntity>): ByteArray {
        val root = JSONObject().put("version", VERSION)
        val channelArray = JSONArray()
        channels.forEach { channel ->
            channelArray.put(JSONObject()
                .put("url", channel.url)
                .put("name", channel.name)
                .put("groupTitle", channel.groupTitle)
                .put("logoUrl", channel.logoUrl)
                .put("tvgId", channel.tvgId)
                .put("source", channel.source)
                .put("headersJson", channel.headersJson)
                .put("isFavorite", channel.isFavorite)
                .put("addedAt", channel.addedAt))
        }
        val playlistArray = JSONArray()
        playlists.forEach { playlist ->
            playlistArray.put(JSONObject()
                .put("url", playlist.url)
                .put("title", playlist.title)
                .put("channelCount", playlist.channelCount)
                .put("lastRefreshedAt", playlist.lastRefreshedAt))
        }
        root.put("channels", channelArray)
        root.put("playlists", playlistArray)
        return root.toString().toByteArray(Charsets.UTF_8)
    }

    fun decode(bytes: ByteArray): PlaylistBackupData {
        val root = JSONObject(bytes.toString(Charsets.UTF_8))
        require(root.optInt("version", -1) == VERSION) { "Unsupported Ashika backup version." }
        val channels = buildList {
            val array = root.optJSONArray("channels") ?: JSONArray()
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                val url = item.optString("url").trim()
                val name = item.optString("name").trim()
                if (url.isNotBlank() && name.isNotBlank()) {
                    add(
                        ChannelEntity(
                            url = url,
                            name = name,
                            groupTitle = item.optString("groupTitle", "Other"),
                            logoUrl = item.optString("logoUrl"),
                            tvgId = item.optString("tvgId"),
                            source = item.optString("source", "playlist"),
                            headersJson = item.optString("headersJson"),
                            isFavorite = item.optBoolean("isFavorite", false),
                            addedAt = item.optLong("addedAt", System.currentTimeMillis())
                        )
                    )
                }
            }
        }
        val playlists = buildList {
            val array = root.optJSONArray("playlists") ?: JSONArray()
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                val url = item.optString("url").trim()
                val title = item.optString("title").trim()
                if (url.isNotBlank() && title.isNotBlank()) {
                    add(
                        PlaylistEntity(
                            url = url,
                            title = title,
                            channelCount = item.optInt("channelCount", 0),
                            lastRefreshedAt = item.optLong("lastRefreshedAt", System.currentTimeMillis())
                        )
                    )
                }
            }
        }
        return PlaylistBackupData(channels, playlists)
    }
}
