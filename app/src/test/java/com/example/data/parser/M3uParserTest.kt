package com.example.data.parser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class M3uParserTest {

    @Test
    fun parsesChannelMetadataAndDeduplicatesUrls() {
        val playlist = """
            #EXTM3U
            #EXTINF:-1 tvg-id="news.bd" tvg-name="Bangla News" tvg-logo="https://cdn.example/logo.png" group-title="News",Bangla News HD
            https://stream.example/live/news.m3u8
            #EXTINF:-1 group-title="News",Duplicate label
            https://stream.example/live/news.m3u8
        """.trimIndent()

        val result = M3uParser.parseWithMetadata(playlist)

        assertEquals(1, result.channels.size)
        val channel = result.channels.single()
        assertEquals("Bangla News HD", channel.name)
        assertEquals("News", channel.groupTitle)
        assertEquals("https://cdn.example/logo.png", channel.logoUrl)
        assertEquals("news.bd", channel.tvgId)
        assertEquals("playlist", channel.source)
    }

    @Test
    fun parsesRequestHeadersAndRoundTripsThem() {
        val playlist = """
            #EXTM3U
            #EXTINF:-1 group-title="Sports",Sports Live
            #EXTVLCOPT:http-user-agent=Ashika TV
            #EXTVLCOPT:http-referrer=https://example.com/
            https://stream.example/sports/index.m3u8
        """.trimIndent()

        val channel = M3uParser.parse(playlist).single()
        val headers = M3uParser.parseHeadersMap(channel.headersJson)

        assertEquals("Ashika TV", headers["User-Agent"])
        assertEquals("https://example.com/", headers["Referer"])
    }

    @Test
    fun ignoresInvalidAndNonHttpStreamLines() {
        val playlist = """
            #EXTM3U
            #EXTINF:-1,Valid
            https://stream.example/live.m3u8
            #EXTINF:-1,Invalid
            file:///storage/emulated/0/video.mp4
            #EXTINF:-1,TooShort
            http://x
        """.trimIndent()

        val channels = M3uParser.parse(playlist)

        assertEquals(1, channels.size)
        assertEquals("Valid", channels.single().name)
        assertTrue(M3uParser.isValidStreamUrl("https://example.com/live.m3u8"))
        assertFalse(M3uParser.isValidStreamUrl("file:///storage/video.mp4"))
        assertFalse(M3uParser.isValidStreamUrl("http://!!!!!!!!!!"))
        assertFalse(M3uParser.isValidStreamUrl("https://"))
    }

    @Test
    fun parsesJsonChannelFeedAndSkipsMalformedEntries() {
        val json = """
            {
              "channels": [
                {"name":"Bangla One","url":"https://stream.example/one.m3u8","category":"News"},
                {"name":"Broken","url":"not-a-stream"},
                {"url":"https://stream.example/no-name.m3u8"}
              ]
            }
        """.trimIndent()

        val channels = M3uParser.parse(json)

        assertEquals(1, channels.size)
        assertEquals("Bangla One", channels.single().name)
        assertEquals("News", channels.single().groupTitle)
    }
}
