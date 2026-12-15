package com.example.data.parser

import com.example.data.model.ChannelEntity

/** Serializes the user-provided channel list to a portable M3U document. */
object M3uExporter {
    fun export(channels: List<ChannelEntity>): String = buildString {
        appendLine("#EXTM3U")
        channels.forEach { channel ->
            val attributes = buildList {
                channel.tvgId.takeIf(String::isNotBlank)?.let { add("tvg-id=\"" + attribute(it) + "\"") }
                channel.logoUrl.takeIf(String::isNotBlank)?.let { add("tvg-logo=\"" + attribute(it) + "\"") }
                channel.groupTitle.takeIf(String::isNotBlank)?.let { add("group-title=\"" + attribute(it) + "\"") }
            }.joinToString(" ")
            append("#EXTINF:-1")
            if (attributes.isNotEmpty()) append(" ").append(attributes)
            append(",").appendLine(lineValue(channel.name))
            M3uParser.parseHeadersMap(channel.headersJson).forEach { (key, value) ->
                val safeKey = lineValue(key).lowercase()
                val safeValue = lineValue(value)
                val option = when (safeKey) {
                    "user-agent" -> "user-agent"
                    "referer" -> "referrer"
                    else -> safeKey.removePrefix("http-")
                }
                if (option.isNotBlank() && safeValue.isNotBlank()) {
                    appendLine("#EXTVLCOPT:http-" + option + "=" + safeValue)
                }
            }
            appendLine(lineValue(channel.url))
        }
    }.trimEnd() + "\n"

    private fun attribute(value: String): String =
        lineValue(value).replace("\\", "\\\\").replace("\"", "\\\"")

    private fun lineValue(value: String): String =
        value.replace("\r", " ").replace("\n", " ").trim()
}
