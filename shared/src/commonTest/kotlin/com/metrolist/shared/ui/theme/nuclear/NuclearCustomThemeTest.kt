package com.metrolist.shared.ui.theme.nuclear

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Guarantees for the custom and advanced nuclear themes. */
class NuclearCustomThemeTest {
    private fun contrast(
        a: Color,
        b: Color,
    ): Float {
        val la = a.luminance() + 0.05f
        val lb = b.luminance() + 0.05f
        return if (la > lb) la / lb else lb / la
    }

    private val spectrum: List<Color>
        get() = (0 until 360 step 15).map { Color.hsv(it.toFloat(), 0.8f, 0.75f) }

    @Test
    fun seededPaletteKeepsBodyTextReadableAtEveryHue() {
        spectrum.forEach { seed ->
            listOf(false, true).forEach { dark ->
                val p = seedPalette(seed, dark)
                val ratio = contrast(p.foreground, p.background)
                assertTrue(
                    ratio >= 4.5f,
                    "hue ${seed.toHex()} dark=$dark: body text is $ratio:1",
                )
            }
        }
    }

    @Test
    fun seededPaletteKeepsDerivedAccentAndSecondaryTextReadable() {
        spectrum.forEach { seed ->
            listOf(false, true).forEach { dark ->
                val p = seedPalette(seed, dark)
                val ink = contrast(p.primary.readableOn(p.background, dark), p.background)
                assertTrue(ink >= 4.4f, "hue ${seed.toHex()} dark=$dark: ink is $ink:1")

                val muted = contrast(p.mutedText(), p.background)
                assertTrue(muted >= 4.4f, "hue ${seed.toHex()} dark=$dark: muted is $muted:1")
            }
        }
    }

    @Test
    fun extremePicksStillProduceUsablePalette() {
        listOf(Color.Black, Color.White, Color(0xFF808080)).forEach { seed ->
            listOf(false, true).forEach { dark ->
                val p = seedPalette(seed, dark)
                assertTrue(
                    p.background != p.backgroundSecondary,
                    "seed ${seed.toHex()} dark=$dark: page and card are identical",
                )
                assertTrue(
                    contrast(p.foreground, p.background) >= 4.5f,
                    "seed ${seed.toHex()} dark=$dark: text is unreadable",
                )
            }
        }
    }

    @Test
    fun themeSurvivesRoundTripThroughFileFormat() {
        val light = seedPalette(Color(0xFF3366CC), dark = false)
        val dark = seedPalette(Color(0xFF3366CC), dark = true)
        val encoded = NuclearThemeFile.from("Round trip", light, dark).encode()

        val decoded = assertNotNull(NuclearThemeFile.decodeOrNull(encoded), "encoded theme failed to parse")
        assertEquals("Round trip", decoded.name)

        assertEquals(light.toMap(), decoded.palette(false).toMap())
        assertEquals(dark.toMap(), decoded.palette(true).toMap())
    }

    @Test
    fun importingJunkFailsRatherThanThrowing() {
        listOf("", "not json", "{}", "[1,2,3]", "{\"version\":1}").forEach { text ->
            assertNull(NuclearThemeFile.decodeOrNull(text), "accepted junk: $text")
        }
    }

    @Test
    fun importedThemeFallsBackPerTokenRatherThanFailingWholesale() {
        val partial = """{"version":1,"name":"Partial","vars":{"primary":"#123456"}}"""
        val decoded = assertNotNull(NuclearThemeFile.decodeOrNull(partial))
        val palette = decoded.palette(false)
        assertEquals("#123456", palette.primary.toHex())
        assertEquals(
            NuclearThemeId.Default
                .palette(false)
                .background
                .toHex(),
            palette.background.toHex(),
        )
    }

    @Test
    fun hexParsingRoundTripsAndRejectsNonsense() {
        val parsed = assertNotNull("#FF9CB4".toColorOrNull())
        assertEquals(Color(0xFFFF9CB4).toHex(), parsed.toHex())
        assertNull("#GGGGGG".toColorOrNull())
        assertNull("#FFF".toColorOrNull())
        assertNull("".toColorOrNull())
    }

    @Test
    fun oklchSurvivesConversionRoundTrip() {
        spectrum.forEach { color ->
            val back = color.toOklch().toColor()
            listOf(color.red to back.red, color.green to back.green, color.blue to back.blue)
                .forEach { (a, b) ->
                    assertTrue(
                        kotlin.math.abs(a - b) < 0.02f,
                        "round trip drifted for ${color.toHex()} -> ${back.toHex()}",
                    )
                }
        }
    }
}
