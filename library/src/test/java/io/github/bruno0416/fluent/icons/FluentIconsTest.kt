// Copyright 2026 Bruno0416
// SPDX-License-Identifier: Apache-2.0

package io.github.bruno0416.fluent.icons

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class FluentIconsTest {
    private val catalog = FluentIconCatalog

    @Test
    fun idsAndNamesAreUnique() {
        assertEquals(catalog.size, catalog.map { it.id }.toSet().size)
        assertEquals(catalog.size, catalog.map { it.name }.toSet().size)
        assertTrue(catalog.size >= 150)
    }

    @Test
    fun everyRegularHasAFilledPartnerWhenUpstreamProvidesOne() {
        // The generator drops a filled style only when upstream has no 24dp filled SVG.
        val withoutFilled = catalog.filter { it.filled == null }.map { it.id }
        assertTrue("unexpected missing filled: $withoutFilled", withoutFilled.size < catalog.size / 10)
        for (e in catalog) {
            val filled = e.filled ?: continue
            assertEquals(e.id, e.regular().autoMirror, filled().autoMirror)
        }
    }

    @Test
    fun everyVectorIs24dpWith24ViewportAndNonEmptyPaths() {
        for (e in catalog) {
            for (v in listOfNotNull(e.regular(), e.filled?.invoke())) {
                assertEquals(e.id, 24f, v.viewportWidth)
                assertEquals(e.id, 24f, v.viewportHeight)
                assertEquals(e.id, 24f, v.defaultWidth.value)
                assertEquals(e.id, 24f, v.defaultHeight.value)
                val paths = collectPaths(v)
                assertTrue("${e.id} has no path", paths.isNotEmpty())
                paths.forEach { assertTrue("${e.id} empty nodes", it.pathData.isNotEmpty()) }
            }
        }
    }

    @Test
    fun vectorsAreCachedAndTintable() {
        assertSame(FluentIcons.Regular.Heart, FluentIcons.Regular.Heart)
        assertNotNull(collectPaths(FluentIcons.Filled.Heart).first().fill)
        assertTrue(FluentIcons.Regular.Heart !== FluentIcons.Filled.Heart)
    }

    @Test
    fun directionalGlyphsAutoMirror() {
        val mirrored = listOf(
            FluentIcons.Regular.ArrowLeft,
            FluentIcons.Regular.ArrowRight,
            FluentIcons.Regular.ChevronLeft,
            FluentIcons.Regular.ChevronRight,
            FluentIcons.Regular.ArrowUndo,
            FluentIcons.Regular.Open,
            FluentIcons.Filled.ArrowLeft,
            FluentIcons.Filled.ChevronRight,
        )
        mirrored.forEach { assertTrue(it.name, it.autoMirror) }
        val plain = listOf(
            FluentIcons.Regular.Heart,
            FluentIcons.Regular.Search,
            FluentIcons.Regular.ChevronDown,
            FluentIcons.Regular.TextAlignLeft,
            FluentIcons.Regular.ArrowSort,
        )
        plain.forEach { assertTrue(it.name, !it.autoMirror) }
        assertEquals(
            catalog.filter { it.autoMirror }.map { it.id },
            catalog.filter { it.regular().autoMirror }.map { it.id },
        )
    }

    @Test
    fun pickAndIconPairResolve() {
        val r = FluentIcons.Regular.Heart
        val f = FluentIcons.Filled.Heart
        assertSame(r, FluentIcons.pick(false, r, f))
        assertSame(f, FluentIcons.pick(true, r, f))
        val pair = IconPair({ r }, { f })
        assertSame(r, pair.resolve(false))
        assertSame(f, pair.resolve(true))
    }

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
