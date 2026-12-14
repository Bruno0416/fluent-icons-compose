// Copyright 2026 Bruno0416
// SPDX-License-Identifier: Apache-2.0

package io.github.bruno0416.fluent.icons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Developer catalogue: every bundled icon, regular next to filled, with its name.
 * Directional glyphs are marked with an arrow so the RTL preview can be checked at a glance.
 * Not used at runtime; a consuming app strips it with R8.
 */
@Composable
public fun FluentIconCatalogScreen(modifier: Modifier = Modifier) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 104.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(FluentIconCatalog, key = { it.id }) { entry -> CatalogCell(entry) }
    }
}

@Composable
private fun CatalogCell(entry: FluentIconEntry) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CatalogGlyph(entry.regular())
            if (entry.filled != null) CatalogGlyph(entry.filled.invoke())
        }
        BasicText(
            text = (if (entry.autoMirror) "↔ " else "") + entry.name,
            style = TextStyle(fontSize = 10.sp, textAlign = TextAlign.Center, color = Color.Gray),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun CatalogGlyph(vector: androidx.compose.ui.graphics.vector.ImageVector) {
    Image(
        painter = rememberVectorPainter(vector),
        contentDescription = null,
        modifier = Modifier.size(FluentIcons.Size.Default),
        colorFilter = ColorFilter.tint(Color.Black),
        contentScale = ContentScale.Fit,
    )
}

@Preview(name = "Catalogue LTR", widthDp = 420, heightDp = 900, showBackground = true)
@Composable
private fun FluentIconCatalogLtrPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        FluentIconCatalogScreen()
    }
}

@Preview(name = "Catalogue RTL", widthDp = 420, heightDp = 900, showBackground = true)
@Composable
private fun FluentIconCatalogRtlPreview() {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        FluentIconCatalogScreen()
    }
}
