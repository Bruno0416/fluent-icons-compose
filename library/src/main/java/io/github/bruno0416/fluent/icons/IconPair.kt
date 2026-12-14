// Copyright 2026 Bruno0416
// SPDX-License-Identifier: Apache-2.0

package io.github.bruno0416.fluent.icons

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * A regular/filled glyph pair, for controls that switch style with a selected state.
 *
 * Both sides are supplied as providers, so declaring a pair never builds a vector; each side is
 * built (once) when first read.
 *
 * ```
 * val Favourite = IconPair({ FluentIcons.Regular.Heart }, { FluentIcons.Filled.Heart })
 * Icon(Favourite.resolve(selected), contentDescription = null)
 * ```
 */
@Immutable
public class IconPair(
    private val regularProvider: () -> ImageVector,
    private val filledProvider: () -> ImageVector,
) {
    /** The outline glyph. */
    public val regular: ImageVector get() = regularProvider()

    /** The solid glyph. */
    public val filled: ImageVector get() = filledProvider()

    /** [filled] when [selected], otherwise [regular]. */
    public fun resolve(selected: Boolean): ImageVector = if (selected) filled else regular

    public companion object {
        /** A pair whose two states use the same glyph (icons without a filled variant). */
        public fun same(icon: () -> ImageVector): IconPair = IconPair(icon, icon)
    }
}
