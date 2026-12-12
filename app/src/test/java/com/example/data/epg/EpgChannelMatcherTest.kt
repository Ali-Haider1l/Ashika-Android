package com.example.data.epg

import com.example.data.model.ChannelEntity
import com.example.data.model.EpgChannelEntity
import com.example.data.model.EpgProgramEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EpgChannelMatcherTest {
    @Test
    fun exactTvgIdWinsAndReturnsCurrentAndNextProgramme() {
        val now = 1_800_000_000_000L
        val channels = listOf(
            ChannelEntity(url = "https://stream.test/a.m3u8", name = "Different Brand HD", tvgId = "news.bd")
        )
        val guideChannels = listOf(EpgChannelEntity("news.bd", "Bangla News"))
        val programmes = listOf(
            EpgProgramEntity(channelId = "news.bd", title = "Earlier", startMillis = now - 7_200_000, endMillis = now - 3_600_000),
            EpgProgramEntity(channelId = "news.bd", title = "Now", startMillis = now - 3_600_000, endMillis = now + 3_600_000),
            EpgProgramEntity(channelId = "news.bd", title = "Next", startMillis = now + 3_600_000, endMillis = now + 7_200_000)
        )

        val status = EpgChannelMatcher.build(channels, guideChannels, programmes, now)
            .getValue(channels.single().url)

        assertEquals("Now", status.now?.title)
        assertEquals("Next", status.next?.title)
        assertEquals(2, status.upcoming.size)
    }

    @Test
    fun normalizedDisplayNameMatchesWhenTvgIdIsMissing() {
        val now = 1_800_000_000_000L
        val channel = ChannelEntity(url = "https://stream.test/a.m3u8", name = "Somoy TV HD")
        val guide = listOf(EpgChannelEntity("somoy.news", "Somoy Television"))
        val programmes = listOf(
            EpgProgramEntity(channelId = "somoy.news", title = "Headlines", startMillis = now - 60_000, endMillis = now + 60_000)
        )

        val result = EpgChannelMatcher.build(listOf(channel), guide, programmes, now)

        assertEquals("Headlines", result[channel.url]?.now?.title)
    }

    @Test
    fun ambiguousDisplayNamesAreNotMatchedToWrongGuide() {
        val now = 1_800_000_000_000L
        val channel = ChannelEntity(url = "https://stream.test/a.m3u8", name = "News TV")
        val guide = listOf(
            EpgChannelEntity("news.one", "News TV"),
            EpgChannelEntity("news.two", "News TV")
        )
        val programmes = listOf(
            EpgProgramEntity(channelId = "news.one", title = "One", startMillis = now - 1, endMillis = now + 1),
            EpgProgramEntity(channelId = "news.two", title = "Two", startMillis = now - 1, endMillis = now + 1)
        )

        val result = EpgChannelMatcher.build(listOf(channel), guide, programmes, now)

        assertNull(result[channel.url])
    }
}
