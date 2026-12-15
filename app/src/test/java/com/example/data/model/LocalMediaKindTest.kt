package com.example.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class LocalMediaKindTest {
    @Test
    fun classifiesSupportedLocalMediaTypes() {
        assertEquals(LocalMediaKind.VIDEO, LocalMediaKind.fromMimeType("video/mp4"))
        assertEquals(LocalMediaKind.AUDIO, LocalMediaKind.fromMimeType("audio/mpeg"))
        assertEquals(LocalMediaKind.IMAGE, LocalMediaKind.fromMimeType("image/jpeg"))
        assertEquals(LocalMediaKind.OTHER, LocalMediaKind.fromMimeType("application/pdf"))
    }

    @Test
    fun treatsMissingMimeTypeAsOther() {
        assertEquals(LocalMediaKind.OTHER, LocalMediaKind.fromMimeType(null))
        assertEquals(LocalMediaKind.OTHER, LocalMediaKind.fromMimeType(""))
    }
}
