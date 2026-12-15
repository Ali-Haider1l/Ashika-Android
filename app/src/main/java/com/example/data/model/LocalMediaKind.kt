package com.example.data.model

enum class LocalMediaKind {
    VIDEO, AUDIO, IMAGE, OTHER;

    companion object {
        fun fromMimeType(mimeType: String?): LocalMediaKind = when {
            mimeType.isNullOrBlank() -> OTHER
            mimeType.startsWith("video/", ignoreCase = true) -> VIDEO
            mimeType.startsWith("audio/", ignoreCase = true) -> AUDIO
            mimeType.startsWith("image/", ignoreCase = true) -> IMAGE
            else -> OTHER
        }
    }
}
