// Copyright 2026 Bruno0416
// SPDX-License-Identifier: Apache-2.0

package io.github.bruno0416.fluent.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Builds a 24x24dp, black-filled vector so that `Icon` tint applies. Used by generated code. */
internal inline fun fluentVector(
    name: String,
    autoMirror: Boolean,
    block: ImageVector.Builder.() -> Unit,
): ImageVector =
    ImageVector.Builder(
        name = "Fluent.$name",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirror,
    ).apply(block).build()

/** Adds one SVG path (parsed lazily when the vector is first built). Used by generated code. */
internal fun ImageVector.Builder.fluentPath(
    pathData: String,
    evenOdd: Boolean = false,
    alpha: Float = 1f,
): ImageVector.Builder =
    addPath(
        pathData = addPathNodes(pathData),
        pathFillType = if (evenOdd) PathFillType.EvenOdd else PathFillType.NonZero,
        fill = SolidColor(Color.Black),
        fillAlpha = alpha,
    )
