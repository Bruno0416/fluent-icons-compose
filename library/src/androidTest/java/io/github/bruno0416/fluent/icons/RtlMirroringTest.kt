// Copyright 2026 Bruno0416
// SPDX-License-Identifier: Apache-2.0

package io.github.bruno0416.fluent.icons

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test

class RtlMirroringTest {
    @get:Rule val rule = createComposeRule()

    private fun render(direction: LayoutDirection, vector: ImageVector): List<Int> {
        rule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                Image(rememberVectorPainter(vector), null, Modifier.size(48.dp).testTag("icon"))
            }
        }
        val bmp = rule.onNodeWithTag("icon").captureToImage()
        val px = IntArray(bmp.width * bmp.height)
        bmp.readPixels(px)
        return px.toList()
    }

    @Test
    fun directionalGlyphFlipsInRtl() {
        val ltr = render(LayoutDirection.Ltr, FluentIcons.Regular.ArrowLeft)
        val rtl = render(LayoutDirection.Rtl, FluentIcons.Regular.ArrowLeft)
        assertNotEquals(ltr, rtl)
    }

    @Test
    fun nonDirectionalGlyphKeepsItsShapeInRtl() {
        val ltr = render(LayoutDirection.Ltr, FluentIcons.Regular.Search)
        val rtl = render(LayoutDirection.Rtl, FluentIcons.Regular.Search)
        assertEquals(ltr, rtl)
    }
}
