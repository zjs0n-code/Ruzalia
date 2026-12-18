package com.metrolist.shared.update

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReleaseVersionTest {
    @Test
    fun parsesAndComparesFourPartRuzaliaVersions() {
        val base = assertNotNull(ReleaseVersion.parse("14.2.0"))
        val rev1 = assertNotNull(ReleaseVersion.parse("14.2.0.1"))
        val rev2 = assertNotNull(ReleaseVersion.parse("v14.2.0.2"))

        assertEquals(0, base.revision)
        assertEquals(1, rev1.revision)
        assertEquals(2, rev2.revision)
        assertTrue(rev1 > base)
        assertTrue(rev2 > rev1)
    }

    @Test
    fun latestReleaseTargetsRuzaliaAndRecognizesRevisionBump() {
        assertTrue(LATEST_RELEASE_URL.contains("zjs0n-code/Ruzalia"))
        val json = """{"tag_name":"v14.2.0.2","html_url":"https://github.com/zjs0n-code/Ruzalia/releases/tag/v14.2.0.2"}"""
        val newer = assertNotNull(newerLatestRelease(json, "14.2.0.1"))
        assertEquals("14.2.0.2", newer.version)
        assertNull(newerLatestRelease(json, "14.2.0.2"))
    }
}
