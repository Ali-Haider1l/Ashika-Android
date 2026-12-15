package com.example.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaylistDiagnosticsTest {
    @Test
    fun countsInvalidInsecureAndIncompleteChannels() {
        val channels = listOf(
            ChannelEntity(
                url = "https://streams.example/one.m3u8",
                name = "One",
                groupTitle = "News",
                logoUrl = "https://images.example/one.png"
            ),
            ChannelEntity(
                url = "http://streams.example/two.m3u8",
                name = "Two",
                groupTitle = "Other"
            ),
            ChannelEntity(
                url = "not-a-url",
                name = "Broken",
                groupTitle = ""
            )
        )

        assertEquals(
            PlaylistDiagnosticReport(
                totalChannels = 3,
                invalidUrls = 1,
                insecureHttpUrls = 1,
                missingLogos = 2,
                missingCategories = 2
            ),
            PlaylistDiagnostics.analyze(channels)
        )
    }

    @Test
    fun emptyPlaylistHasZeroCounts() {
        assertEquals(
            PlaylistDiagnosticReport(0, 0, 0, 0, 0),
            PlaylistDiagnostics.analyze(emptyList())
        )
    }
}
