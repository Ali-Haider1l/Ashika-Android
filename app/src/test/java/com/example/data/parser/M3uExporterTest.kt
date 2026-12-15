package com.example.data.parser

import com.example.data.model.ChannelEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class M3uExporterTest {
    @Test
    fun exportsChannelMetadataAndStreamUrl() {
        val channel = ChannelEntity(
            url = "https://media.example/live.m3u8",
            name = "Bangla News",
            groupTitle = "News",
            logoUrl = "https://media.example/logo.png",
            tvgId = "news.bd",
            headersJson = """{"User-Agent":"Ashika Player","Referer":"https://media.example/"}"""
        )
        val output = M3uExporter.export(listOf(channel))
        assertTrue(output.startsWith("#EXTM3U\n"))
        assertTrue(output.contains("tvg-id=\"news.bd\""))
        assertTrue(output.contains("tvg-logo=\"https://media.example/logo.png\""))
        assertTrue(output.contains("group-title=\"News\""))
        assertTrue(output.contains("#EXTVLCOPT:http-user-agent=Ashika Player\n"))
        assertTrue(output.contains("#EXTVLCOPT:http-referrer=https://media.example/\n"))
        assertTrue(output.contains(",Bangla News\n"))
        assertTrue(output.endsWith("https://media.example/live.m3u8\n"))
    }

    @Test
    fun exportsEmptyPlaylistAndSanitizesMetadataLineBreaks() {
        assertEquals("#EXTM3U\n", M3uExporter.export(emptyList()))
        val channel = ChannelEntity(
            url = "https://media.example/live.m3u8",
            name = "News\n#EXTINF:-1,Injected"
        )
        val output = M3uExporter.export(listOf(channel))
        assertTrue(output.contains(",News #EXTINF:-1,Injected\n"))
        assertEquals(1, output.lines().count { it.startsWith("#EXTINF:") })
    }
}
