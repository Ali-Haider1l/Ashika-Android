package com.example.data.epg

import com.example.data.model.ChannelEntity
import com.example.data.model.ChannelEpgStatus
import com.example.data.model.EpgChannelEntity
import com.example.data.model.EpgProgramEntity
import java.text.Normalizer
import java.util.Locale

/**
 * Resolves XMLTV programme IDs to playlist channels.
 *
 * Exact tvg-id matches always win. Display-name matching is deliberately
 * conservative: ambiguous aliases are ignored rather than attaching the
 * wrong programme guide to a channel.
 */
object EpgChannelMatcher {

    fun build(
        channels: List<ChannelEntity>,
        epgChannels: List<EpgChannelEntity>,
        epgPrograms: List<EpgProgramEntity>,
        nowMillis: Long
    ): Map<String, ChannelEpgStatus> {
        if (channels.isEmpty() || epgPrograms.isEmpty()) return emptyMap()

        val programsById = epgPrograms
            .asSequence()
            .filter { it.channelId.isNotBlank() }
            .groupBy { it.channelId.trim().lowercase(Locale.ROOT) }
            .mapValues { (_, values) -> values.sortedBy(EpgProgramEntity::startMillis) }

        val aliasCandidates = HashMap<String, MutableSet<String>>()
        fun addAlias(alias: String, id: String) {
            val key = normalize(alias)
            if (key.isNotEmpty()) {
                aliasCandidates.getOrPut(key) { linkedSetOf() }.add(id)
            }
        }

        epgChannels.forEach { channel ->
            val id = channel.epgId.trim().lowercase(Locale.ROOT)
            if (id in programsById) {
                addAlias(channel.epgId, id)
                addAlias(channel.displayName, id)
            }
        }
        programsById.keys.forEach { id -> addAlias(id, id) }

        // Keep only unambiguous aliases. Exact IDs are still checked separately.
        val uniqueAliases = aliasCandidates.mapNotNull { (alias, ids) ->
            ids.singleOrNull()?.let { alias to it }
        }.toMap()

        val result = LinkedHashMap<String, ChannelEpgStatus>()
        channels.forEach { channel ->
            val exactTvgId = channel.tvgId.trim().lowercase(Locale.ROOT)
            val programId = when {
                exactTvgId in programsById -> exactTvgId
                normalize(channel.tvgId).isNotEmpty() ->
                    uniqueAliases[normalize(channel.tvgId)]
                else -> null
            } ?: uniqueAliases[normalize(channel.name)] ?: return@forEach

            val programmes = programsById[programId] ?: return@forEach
            val current = programmes.firstOrNull {
                nowMillis >= it.startMillis && nowMillis < it.endMillis
            }
            val upcoming = programmes.filter { it.endMillis > nowMillis }.take(24)
            val next = if (current != null) {
                programmes.firstOrNull { it.startMillis >= current.endMillis }
            } else {
                upcoming.firstOrNull()
            }

            if (current != null || next != null || upcoming.isNotEmpty()) {
                result[channel.url] = ChannelEpgStatus(
                    now = current,
                    next = next,
                    upcoming = upcoming
                )
            }
        }
        return result
    }

    private fun normalize(value: String): String {
        if (value.isBlank()) return ""
        return Normalizer.normalize(value, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .lowercase(Locale.ROOT)
            .replace(Regex("\\b(hd|fhd|sd|uhd|4k|live|tv)\\b"), "")
            .replace(Regex("[^a-z0-9]"), "")
    }
}
