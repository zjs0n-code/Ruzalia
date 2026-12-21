package com.metrolist.android.utils

import com.metrolist.android.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class AppIconTest {
    private val resDir: File =
        listOf(File("src/main/res"), File("androidApp/src/main/res"))
            .first { it.isDirectory }

    private val manifestFile: File =
        listOf(File("src/main/AndroidManifest.xml"), File("androidApp/src/main/AndroidManifest.xml"))
            .first { it.isFile }

    private val documentBuilder =
        DocumentBuilderFactory
            .newInstance()
            .apply {
                isNamespaceAware = true
                setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            }.newDocumentBuilder()

    @Test
    fun onlyOriginalIconIsEnabledByDefaultAndAliasesAreUnique() {
        val entries = AppIcon.entries
        assertEquals(25, entries.size)
        assertTrue(AppIcon.ORIGINAL.enabledByDefault)
        assertEquals(1, entries.count { it.enabledByDefault })
        assertEquals(entries.size, entries.map { it.aliasName }.distinct().size)
        entries.forEach { icon ->
            assertEquals(icon, AppIcon.fromPreference(icon.name))
            assertTrue("${icon.name} previewRes must be set", icon.previewRes != 0)
            assertNotNull("${icon.name} previewBackgroundRes must be set", icon.previewBackgroundRes)
            assertTrue("${icon.name} previewBackgroundRes must be non-zero", icon.previewBackgroundRes != 0)
        }
        assertEquals(AppIcon.ORIGINAL, AppIcon.fromPreference("UNKNOWN_ICON"))
    }

    @Test
    fun everyIconDrawableIsAVectorOrRasterAsset() {
        val drawableNamesById =
            R.drawable::class.java.fields
                .filter { it.type == Int::class.javaPrimitiveType }
                .associate { it.getInt(null) to it.name }

        AppIcon.entries.forEach { icon ->
            listOf(icon.previewRes, requireNotNull(icon.previewBackgroundRes)).forEach { resId ->
                val name = requireNotNull(drawableNamesById[resId]) { "No drawable name for ${icon.name} resId=$resId" }
                val xmlFile = File(resDir, "drawable/$name.xml")
                val rasterFile =
                    listOf("webp", "png")
                        .map { ext -> File(resDir, "drawable-nodpi/$name.$ext") }
                        .firstOrNull { it.isFile }
                assertTrue(
                    "Expected vector XML or raster asset for ${icon.name}: $name",
                    xmlFile.isFile || rasterFile != null,
                )
                if (xmlFile.isFile) {
                    val rootTag = documentBuilder.parse(xmlFile).documentElement.tagName
                    assertEquals("Drawable $name for ${icon.name} must be <vector> (not <shape>)", "vector", rootTag)
                }
            }
        }
    }

    @Test
    fun everyIconHasMatchingManifestAliasAndAdaptiveResources() {
        val manifest = documentBuilder.parse(manifestFile).documentElement
        val aliases = manifest.getElementsByTagName("activity-alias")
        val aliasMap = mutableMapOf<String, Element>()
        for (i in 0 until aliases.length) {
            val el = aliases.item(i) as Element
            val name = el.getAttributeNS("http://schemas.android.com/apk/res/android", "name").removePrefix(".")
            aliasMap[name] = el
        }

        AppIcon.entries.forEach { icon ->
            val alias = requireNotNull(aliasMap[icon.aliasName]) { "Missing activity-alias for ${icon.aliasName}" }
            val enabled = alias.getAttributeNS("http://schemas.android.com/apk/res/android", "enabled")
            if (icon == AppIcon.ORIGINAL) {
                assertEquals("true", enabled)
            } else {
                assertFalse("${icon.aliasName} should be disabled by default", enabled == "true")
            }
            val mipmapName =
                alias
                    .getAttributeNS("http://schemas.android.com/apk/res/android", "icon")
                    .removePrefix("@mipmap/")
            assertTrue(
                "Missing v26 adaptive icon XML for $mipmapName",
                File(resDir, "mipmap-anydpi-v26/$mipmapName.xml").isFile,
            )
            assertTrue(
                "Missing pre-v26 layer-list icon XML for $mipmapName",
                File(resDir, "mipmap-anydpi/$mipmapName.xml").isFile,
            )
        }
    }

    @Test
    fun defaultLauncherIconBackgroundIsRuzaliaPinkOnAllAndroidVersions() {
        listOf("values/colors.xml", "values-v31/colors.xml").forEach { relPath ->
            val file = File(resDir, relPath)
            assertTrue("Missing $relPath", file.isFile)
            val colors = documentBuilder.parse(file).documentElement.getElementsByTagName("color")
            val map = mutableMapOf<String, String>()
            for (i in 0 until colors.length) {
                val el = colors.item(i) as Element
                map[el.getAttribute("name")] = el.textContent.trim().uppercase()
            }
            assertEquals("Expected candy pink in $relPath", "#FFFF9CB4", map["ic_launcher_background"])
            assertEquals("Expected white glyph in $relPath", "#FFFFFFFF", map["ic_launcher_glyph"])
        }
    }
}
