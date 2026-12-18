package com.metrolist.shared.ui.theme.nuclear

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.test.Test
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** Contrast guarantees for the ported nuclear palettes. */
class NuclearPaletteTest {
    private fun contrast(
        a: Color,
        b: Color,
    ): Float {
        val la = a.luminance() + 0.05f
        val lb = b.luminance() + 0.05f
        return if (la > lb) la / lb else lb / la
    }

    private val palettes: List<Pair<String, NuclearPalette>>
        get() =
            NuclearThemeId.entries.flatMap { theme ->
                listOf(
                    "${theme.name} light" to theme.palette(dark = false),
                    "${theme.name} dark" to theme.palette(dark = true),
                )
            }

    @Test
    fun bodyTextClearsAALargeOnEveryPreset() {
        palettes.forEach { (name, p) ->
            val ratio = contrast(p.foreground, p.background)
            assertTrue(ratio >= 4.5f, "$name: body text is $ratio:1 on the page")
        }
    }

    @Test
    fun derivedAccentIsReadableAsText() {
        palettes.forEach { (name, p) ->
            val ink = p.primary.readableOn(p.background, p.isDark)
            val ratio = contrast(ink, p.background)
            assertTrue(ratio >= 4.4f, "$name: derived ink is $ratio:1 on the page")
        }
    }

    @Test
    fun secondaryTextStaysReadableButSubordinateToBodyText() {
        palettes.forEach { (name, p) ->
            val muted = p.mutedText()
            val mutedRatio = contrast(muted, p.background)
            val bodyRatio = contrast(p.foreground, p.background)
            assertTrue(mutedRatio >= 4.4f, "$name: secondary text is $mutedRatio:1")
            assertTrue(
                mutedRatio < bodyRatio,
                "$name: secondary text ($mutedRatio:1) should sit under body text ($bodyRatio:1)",
            )
        }
    }

    @Test
    fun contentColorOnFillIsReadableOnThatFill() {
        palettes.forEach { (name, p) ->
            listOf(
                "primary" to p.primary,
                "card" to p.backgroundSecondary,
                "accent red" to p.accents.red,
                "accent green" to p.accents.green,
                "accent purple" to p.accents.purple,
            ).forEach { (label, fill) ->
                val ratio = contrast(p.contentColorOn(fill), fill)
                assertTrue(ratio >= 4.5f, "$name: content on $label is $ratio:1")
            }
        }
    }

    @Test
    fun hardShadowIsVisibleAgainstPage() {
        palettes.forEach { (name, p) ->
            val ratio = contrast(p.shadow, p.background)
            assertTrue(ratio >= 1.5f, "$name: shadow is only $ratio:1 against the page")
        }
    }

    @Test
    fun pureBlackDoesNotSwallowShadow() {
        palettes.filter { it.second.isDark }.forEach { (name, p) ->
            val pureBlack = p.withPureBlack(true)
            assertNotEquals(Color.Black, pureBlack.shadow, "$name: shadow is black on black")
            val ratio = contrast(pureBlack.shadow, pureBlack.background)
            assertTrue(ratio >= 1.5f, "$name: pure-black shadow is only $ratio:1")
        }
    }

    @Test
    fun readableOnTerminatesEvenWhenNoBlendCanReachTarget() {
        val page = Color(0xFF808080)
        val result = page.readableOn(page, isDark = false)
        assertTrue(result.alpha > 0f, "readableOn returned a colour")
    }
}
