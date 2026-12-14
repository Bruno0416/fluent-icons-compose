// Copyright 2026 Bruno0416
// SPDX-License-Identifier: Apache-2.0

package io.github.bruno0416.fluent.icons

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Entry point of the Fluent UI System Icons library.
 *
 * ```
 * Icon(FluentIcons.Regular.Search, contentDescription = null)
 * Icon(FluentIcons.Filled.Heart, contentDescription = "Favourite")
 * Icon(FluentIcons.pick(selected, FluentIcons.Regular.Heart, FluentIcons.Filled.Heart), null)
 * ```
 *
 * Every icon is a 24x24dp [ImageVector] with a black fill, so `Icon` tints it with
 * `LocalContentColor`. Vectors are built on first access and cached; unused icons are removed by
 * R8 in the consuming app. Directional glyphs (arrows, chevrons, back/forward, undo, ...) set
 * `autoMirror`, so they flip in right-to-left layouts.
 */
public object FluentIcons {
    /** Outline style. */
    public val Regular: RegularIcons get() = RegularIcons

    /** Solid style, typically used for the selected or active state. */
    public val Filled: FilledIcons get() = FilledIcons

    /** Returns [filled] when [selected], otherwise [regular]. No animation is involved. */
    public fun pick(selected: Boolean, regular: ImageVector, filled: ImageVector): ImageVector =
        if (selected) filled else regular

    /** Conventional icon sizes. Pass to `Modifier.size`; the vectors are authored at 24dp. */
    public object Size {
        public val Small: Dp = 16.dp
        public val Medium: Dp = 20.dp
        public val Default: Dp = 24.dp
        public val Large: Dp = 32.dp
        public val ExtraLarge: Dp = 48.dp
    }
}
