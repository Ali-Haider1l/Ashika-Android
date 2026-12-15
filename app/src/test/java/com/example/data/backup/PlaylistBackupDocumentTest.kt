package com.example.data.backup

import com.example.data.model.ChannelEntity
import com.example.data.model.PlaylistEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaylistBackupDocumentTest {
    @Test
    fun roundTripsChannelHeadersAndPlaylistMetadata() {
        val channels = listOf(
            ChannelEntity(
                url = "https://provider.example/live.m3u8",
                name = "News",
                groupTitle = "News",
                logoUrl = "https://provider.example/logo.png",
                tvgId = "news.one",
                headersJson = """{"Authorization":"Bearer private-token"}""",
                isFavorite = true
            )
        )
        val playlists = listOf(
            PlaylistEntity(url = "https://provider.example/list.m3u", title = "My provider", channelCount = 1)
        )

        val decoded = PlaylistBackupDocument.decode(PlaylistBackupDocument.encode(channels, playlists))

        assertEquals(channels, decoded.channels)
        assertEquals(playlists, decoded.playlists)
        assertTrue(decoded.channels.single().headersJson.contains("private-token"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnsupportedBackupVersion() {
        PlaylistBackupDocument.decode("""{"version":2}""".toByteArray())
    }

    @Test
    fun ignoresEntriesMissingRequiredIdentityFields() {
        val invalid = """{"version":1,"channels":[{"url":"","name":"No URL"}],"playlists":[{"url":"https://p.example/list.m3u","title":""}]}"""
        val decoded = PlaylistBackupDocument.decode(invalid.toByteArray())

        assertTrue(decoded.channels.isEmpty())
        assertTrue(decoded.playlists.isEmpty())
    }
}
