// Copyright 2026 Bruno0416
// SPDX-License-Identifier: Apache-2.0

package io.github.bruno0416.fluent.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Method

/** Public surface and per-icon guarantees; complements [FluentIconsTest]. */
class FluentIconsApiTest {
    private val catalog = FluentIconCatalog

    @Test
    fun publicApiIsPresent() {
        val pkg = "io.github.bruno0416.fluent.icons"
        for (cls in listOf("FluentIcons", "FluentIcons\$Size", "RegularIcons", "FilledIcons", "IconPair")) {
            assertNotNull(cls, Class.forName("$pkg.$cls"))
        }
        assertSame(RegularIcons, FluentIcons.Regular)
        assertSame(FilledIcons, FluentIcons.Filled)
        val screen = Class.forName("$pkg.FluentIconCatalogScreenKt").methods.map { it.name }
        assertTrue(screen.contains("FluentIconCatalogScreen"))
        assertNotNull(IconPair.same { FluentIcons.Regular.Search })
    }

    @Test
    fun everyRegularAndFilledNameResolves() {
        val regular = vectorGetters(RegularIcons::class.java)
        val filled = vectorGetters(FilledIcons::class.java)
        assertEquals(catalog.map { it.name }.toSet(), regular.keys)
        assertEquals(catalog.filter { it.filled != null }.map { it.name }.toSet(), filled.keys)
        regular.forEach { (name, getter) -> assertResolves("Regular.$name", getter.invoke(RegularIcons)) }
        filled.forEach { (name, getter) -> assertResolves("Filled.$name", getter.invoke(FilledIcons)) }
    }

    @Test
    fun pairedNamesHaveDistinctRegularAndFilledVectors() {
        val filled = vectorGetters(FilledIcons::class.java)
        for (e in catalog) {
            val filledProvider = e.filled ?: continue
            val f = filledProvider()
            val r = e.regular()
            assertNotSame(e.id, r, f)
            assertSame(e.id, f, filled.getValue(e.name).invoke(FilledIcons))
            assertEquals("Fluent.Regular.${e.name}", r.name)
            assertEquals("Fluent.Filled.${e.name}", f.name)
            val pair = IconPair(e.regular, filledProvider)
            assertSame(r, pair.regular)
            assertSame(f, pair.filled)
        }
    }

    @Test
    fun defaultSizeIs24dpAndSizeScaleIsStable() {
        assertEquals(24.dp, FluentIcons.Size.Default)
        assertEquals(16.dp, FluentIcons.Size.Small)
        assertEquals(20.dp, FluentIcons.Size.Medium)
        assertEquals(32.dp, FluentIcons.Size.Large)
        assertEquals(48.dp, FluentIcons.Size.ExtraLarge)
        for (e in catalog) {
            for (v in listOfNotNull(e.regular(), e.filled?.invoke())) {
                assertEquals(e.id, FluentIcons.Size.Default, v.defaultWidth)
                assertEquals(e.id, FluentIcons.Size.Default, v.defaultHeight)
            }
        }
    }

    @Test
    fun autoMirrorFollowsTheDirectionalNameRule() {
        // Mirrors MIRROR_TOKENS / NEVER_MIRROR of scripts/generate.py: the generated flags and the
        // documented rule must agree for every icon, in both styles.
        val mirror = Regex(
            "(^|_)(left|right|back|forward|previous|next|undo|redo|reply|send|sign_in|sign_out|" +
                "text_indent|text_wrap)(_|$)|^open$|^arrow_turn|^arrow_curve|^arrow_bounce|^arrow_redo|^arrow_undo",
        )
        val never = Regex("align|compass|sort")
        for (e in catalog) {
            val expected = mirror.containsMatchIn(e.id) && !never.containsMatchIn(e.id)
            assertEquals(e.id, expected, e.autoMirror)
            assertEquals(e.id, expected, e.regular().autoMirror)
            e.filled?.let { assertEquals(e.id, expected, it().autoMirror) }
        }
        assertTrue(catalog.count { it.autoMirror } > 10)
    }

    @Test
    fun everyPathUsesASolidFillSoIconTintApplies() {
        // Icon() tints with ColorFilter.tint(LocalContentColor, SrcIn): it needs opaque solid fills
        // and no strokes, otherwise parts of a glyph would keep their own colour.
        for (e in catalog) {
            for (v in listOfNotNull(e.regular(), e.filled?.invoke())) {
                for (p in collectPaths(v)) {
                    assertEquals(e.id, SolidColor(Color.Black), p.fill)
                    assertNull(e.id, p.stroke)
                    assertTrue(e.id, p.fillAlpha > 0f && p.fillAlpha <= 1f)
                }
                assertEquals(e.id, Color.Unspecified, v.tintColor)
            }
        }
    }

    @Test
    fun unknownNamesDoNotResolve() {
        assertNull(catalog.firstOrNull { it.id == "not_an_icon" })
        assertNull(catalog.firstOrNull { it.name == "NotAnIcon" })
        assertNull(catalog.firstOrNull { it.id == "Heart" }) // ids are lower snake case, not names
        assertFalse(vectorGetters(RegularIcons::class.java).containsKey("NotAnIcon"))
        val idRule = Regex("[a-z][a-z0-9_]*")
        val nameRule = Regex("[A-Z][A-Za-z0-9]*")
        catalog.forEach {
            assertTrue(it.id, idRule.matches(it.id))
            assertTrue(it.name, nameRule.matches(it.name))
        }
    }

    private fun assertResolves(label: String, value: Any?) {
        val vector = value as? ImageVector
        assertNotNull(label, vector)
        assertTrue(label, collectPaths(vector!!).isNotEmpty())
    }

    /** Public `ImageVector` getters of a style object, keyed by icon name. */
    private fun vectorGetters(style: Class<*>): Map<String, Method> =
        style.methods
            .filter { it.name.startsWith("get") && it.parameterCount == 0 && it.returnType == ImageVector::class.java }
            .associateBy { it.name.removePrefix("get") }

    private fun collectPaths(v: ImageVector): List<VectorPath> {
        val out = mutableListOf<VectorPath>()
        fun walk(g: VectorGroup) {
            for (n in g) {
                when (n) {
                    is VectorPath -> out += n
                    is VectorGroup -> walk(n)
                }
            }
        }
        walk(v.root)
        return out
    }
}
