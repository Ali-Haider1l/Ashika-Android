package com.example.data.model

import java.util.Locale

/**
 * Builds category navigation and home shelves without repeatedly scanning the
 * complete playlist from sorting comparators or once per category.
 */
object ChannelCategoryIndex {
    private data class CategoryCount(val title: String, val count: Int)

    fun categories(channels: List<ChannelEntity>): List<String> {
        if (channels.isEmpty()) return emptyList()

        val counts = LinkedHashMap<String, CategoryCount>()
        channels.forEach { channel ->
            val title = channel.groupTitle.trim()
            if (title.isNotEmpty()) {
                val key = title.lowercase(Locale.ROOT)
                val previous = counts[key]
                counts[key] = CategoryCount(title = previous?.title ?: title, count = (previous?.count ?: 0) + 1)
            }
        }

        return counts.values
            .sortedWith(
                compareBy<CategoryCount>(
                    { it.title.equals("Other", ignoreCase = true) },
                    { -it.count },
                    { it.title.lowercase(Locale.ROOT) }
                )
            )
            .map(CategoryCount::title)
    }

    fun shelves(
        channels: List<ChannelEntity>,
        categories: List<String>,
        maxPerCategory: Int = 20
    ): Map<String, List<ChannelEntity>> {
        if (channels.isEmpty() || categories.isEmpty() || maxPerCategory <= 0) return emptyMap()

        val grouped = channels
            .asSequence()
            .filter { it.groupTitle.isNotBlank() }
            .groupBy { it.groupTitle.trim().lowercase(Locale.ROOT) }

        return categories.asSequence()
            .filterNot { it.equals("All", ignoreCase = true) }
            .mapNotNull { category ->
                grouped[category.trim().lowercase(Locale.ROOT)]
                    ?.take(maxPerCategory)
                    ?.takeIf { it.isNotEmpty() }
                    ?.let { category to it }
            }
            .toMap()
    }
}
