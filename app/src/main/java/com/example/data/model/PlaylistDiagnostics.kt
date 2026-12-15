package com.example.data.model

import com.example.data.parser.M3uParser

data class PlaylistDiagnosticReport(
    val totalChannels: Int,
    val invalidUrls: Int,
    val insecureHttpUrls: Int,
    val missingLogos: Int,
    val missingCategories: Int
)

object PlaylistDiagnostics {
    fun analyze(channels: List<ChannelEntity>): PlaylistDiagnosticReport =
        PlaylistDiagnosticReport(
            totalChannels = channels.size,
            invalidUrls = channels.count { !M3uParser.isValidStreamUrl(it.url) },
            insecureHttpUrls = channels.count {
                M3uParser.isValidStreamUrl(it.url) && it.url.startsWith("http://", ignoreCase = true)
            },
            missingLogos = channels.count { it.logoUrl.isBlank() },
            missingCategories = channels.count { it.groupTitle.isBlank() || it.groupTitle.equals("Other", true) }
        )
}
