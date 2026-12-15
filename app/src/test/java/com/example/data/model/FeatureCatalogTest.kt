package com.example.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FeatureCatalogTest {
    @Test
    fun exposesUniqueStableIdsForEveryFeatureArea() {
        val ids = FeatureCatalog.areas.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(ids.all { it.isNotBlank() })
    }

    @Test
    fun identifiesExistingCoreAndGatedFeaturesWithoutOverclaiming() {
        assertEquals(FeatureReadiness.AVAILABLE, FeatureCatalog.find("live_tv")?.readiness)
        assertEquals(FeatureReadiness.AVAILABLE, FeatureCatalog.find("guide")?.readiness)
        assertEquals(FeatureReadiness.CAPABILITY_GATED, FeatureCatalog.find("recording")?.readiness)
        assertEquals(FeatureReadiness.CONFIGURATION_REQUIRED, FeatureCatalog.find("sports")?.readiness)
        assertEquals(FeatureReadiness.AVAILABLE, FeatureCatalog.find("media_library")?.readiness)
        assertEquals(FeatureReadiness.AVAILABLE, FeatureCatalog.find("subtitles")?.readiness)
        assertEquals(FeatureReadiness.AVAILABLE, FeatureCatalog.find("backup")?.readiness)
        assertNull(FeatureCatalog.find("kids"))
    }

    @Test
    fun returnsNullForUnknownFeatureAndCountsReadiness() {
        assertNull(FeatureCatalog.find("not-a-feature"))
        assertNotNull(FeatureCatalog.find("privacy"))
        assertEquals(12, FeatureCatalog.count(FeatureReadiness.AVAILABLE))
    }
}
