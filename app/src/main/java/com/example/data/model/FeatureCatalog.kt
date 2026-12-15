package com.example.data.model

enum class FeatureReadiness {
    AVAILABLE,
    CONFIGURATION_REQUIRED,
    CAPABILITY_GATED,
    PLANNED
}

data class FeatureArea(
    val id: String,
    val title: String,
    val summary: String,
    val readiness: FeatureReadiness,
    val prerequisite: String = ""
)

object FeatureCatalog {
    val areas = listOf(
        FeatureArea("live_tv", "Live TV", "Play channels from playlists you provide; favourites, recent channels, search and player controls.", FeatureReadiness.AVAILABLE),
        FeatureArea("guide", "Programme Guide", "XMLTV listings, now/next information and channel mapping.", FeatureReadiness.AVAILABLE),
        FeatureArea("player", "Advanced Player", "Media3 playback, track selection, picture-in-picture and stream diagnostics.", FeatureReadiness.AVAILABLE),
        FeatureArea("sports", "Sports Centre", "Sports channel discovery and score-provider integration.", FeatureReadiness.CONFIGURATION_REQUIRED, "Live data requires an authorized sports data provider."),
        FeatureArea("profiles", "Family Profiles", "Local profiles with separate favourites and viewing history.", FeatureReadiness.AVAILABLE),
        FeatureArea("pairing", "Device Pairing", "Local QR pairing foundation for companion controls.", FeatureReadiness.CONFIGURATION_REQUIRED, "A companion controller and authenticated local transport are still required."),
        FeatureArea("media_library", "Movies & Series Library", "Browse and play videos selected from local storage using Android file access.", FeatureReadiness.AVAILABLE),
        FeatureArea("downloads", "Offline Downloads", "Manage offline copies of media you are authorized to download.", FeatureReadiness.CAPABILITY_GATED, "Only supported sources with explicit download permission can be used."),
        FeatureArea("recording", "Recording & Catch-up", "Optional recording or provider catch-up playback.", FeatureReadiness.CAPABILITY_GATED, "Requires provider support, content rights, storage and device capability."),
        FeatureArea("assistant", "Ashika AI Assistant", "Natural-language channel search, playback help and optional AI integration.", FeatureReadiness.CONFIGURATION_REQUIRED, "Requires your Ashika AI endpoint and secure user-managed configuration."),
        FeatureArea("voice", "Voice Search & Spoken Replies", "Bengali and English speech input and spoken navigation.", FeatureReadiness.PLANNED, "Requires voice UI, runtime permission handling and device speech services."),
        FeatureArea("kids", "Kids & Parental Controls", "Child-friendly profile, PIN-protected restrictions and optional usage limits.", FeatureReadiness.PLANNED),
        FeatureArea("backup", "Encrypted Backup", "Password-encrypted export and restore of saved channels, playlist URLs and request headers.", FeatureReadiness.AVAILABLE),
        FeatureArea("dashboard", "Smart Home Dashboard", "Customizable home cards for recently watched items, weather and sports.", FeatureReadiness.PLANNED, "Weather and live scores require configured data sources."),
        FeatureArea("widgets", "Widgets & Shortcuts", "Android home-screen widgets, shortcuts and playback notifications.", FeatureReadiness.PLANNED),
        FeatureArea("casting", "Casting & Connected Devices", "Send supported media to compatible external playback devices.", FeatureReadiness.CAPABILITY_GATED, "Requires compatible receiver, protocols and provider permission."),
        FeatureArea("radio", "Radio & Music", "Play local audio files in Ashika; internet radio is available through compatible user-provided playlists.", FeatureReadiness.AVAILABLE),
        FeatureArea("gallery", "Photo & Video Gallery", "Browse selected local photos and videos without broad storage access.", FeatureReadiness.AVAILABLE),
        FeatureArea("subtitles", "Subtitle Studio", "Attach selected local SRT or WebVTT subtitle files to local video playback.", FeatureReadiness.AVAILABLE),
        FeatureArea("accessibility", "Accessibility & Languages", "Bengali-first UX, English support, screen-reader labels and large-text layouts.", FeatureReadiness.PLANNED),
        FeatureArea("privacy", "Privacy & Security Centre", "Review permissions, local data, credential protection and diagnostics exports.", FeatureReadiness.PLANNED),
        FeatureArea("health", "App Health & Recovery", "Diagnostics, cache controls, recovery guidance and regression checks.", FeatureReadiness.AVAILABLE),
        FeatureArea("playback_performance", "Playback Performance", "Shared Media3 buffer tuning, with bounded buffering and reduced back-buffer retention.", FeatureReadiness.AVAILABLE),
        FeatureArea("playlist_tools", "Playlist Export & Diagnostics", "Export your loaded M3U playlist and inspect invalid URLs, insecure HTTP links and missing metadata.", FeatureReadiness.AVAILABLE),
        FeatureArea("integrations", "Platform Integrations", "Android Auto, Wear OS, Assistant and TV integrations where officially supported.", FeatureReadiness.CAPABILITY_GATED, "Each integration needs a supported Android form factor and platform API.")
    )

    fun find(id: String): FeatureArea? = areas.firstOrNull { it.id == id }

    fun count(readiness: FeatureReadiness): Int = areas.count { it.readiness == readiness }
}
