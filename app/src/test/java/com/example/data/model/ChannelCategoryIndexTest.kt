package com.example.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ChannelCategoryIndexTest {
    @Test
    fun categoriesAreUniqueCaseInsensitiveAndSortedByFrequency() {
        val channels = buildList {
            repeat(3) { add(ChannelEntity(url = "https://a.test/$it", name = "A$it", groupTitle = "Sports")) }
            repeat(2) { add(ChannelEntity(url = "https://b.test/$it", name = "B$it", groupTitle = "NEWS")) }
            add(ChannelEntity(url = "https://c.test/1", name = "C", groupTitle = "sports"))
            add(ChannelEntity(url = "https://d.test/1", name = "D", groupTitle = "Other"))
            add(ChannelEntity(url = "https://e.test/1", name = "E", groupTitle = " "))
        }

        assertEquals(listOf("Sports", "NEWS", "Other"), ChannelCategoryIndex.categories(channels))
    }

    @Test
    fun shelvesGroupChannelsInOneCaseInsensitiveCategoryAndRespectLimit() {
        val channels = buildList {
            repeat(25) { add(ChannelEntity(url = "https://sports.test/$it", name = "Sports $it", groupTitle = if (it % 2 == 0) "Sports" else "SPORTS")) }
            add(ChannelEntity(url = "https://news.test/1", name = "News", groupTitle = "News"))
        }

        val shelves = ChannelCategoryIndex.shelves(channels, listOf("Sports", "News"), maxPerCategory = 20)

        assertEquals(20, shelves.getValue("Sports").size)
        assertEquals(1, shelves.getValue("News").size)
        assertEquals("https://sports.test/0", shelves.getValue("Sports").first().url)
    }
}
