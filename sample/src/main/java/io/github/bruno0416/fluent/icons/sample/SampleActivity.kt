// Copyright 2026 Bruno0416
// SPDX-License-Identifier: Apache-2.0

package io.github.bruno0416.fluent.icons.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.bruno0416.fluent.icons.FluentIconCatalogScreen
import io.github.bruno0416.fluent.icons.FluentIcons
import io.github.bruno0416.fluent.icons.IconPair

/** Demonstrates the public API, then shows every bundled icon in the developer catalogue. */
class SampleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) { SampleScreen() }
            }
        }
    }
}

private val Favourite = IconPair({ FluentIcons.Regular.Heart }, { FluentIcons.Filled.Heart })

@Composable
private fun SampleScreen() {
    var rtl by rememberSaveable { mutableStateOf(false) }
    val direction = if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            UsageRow(rtl = rtl, onRtlChange = { rtl = it })
            HorizontalDivider()
            Text(
                text = stringResource(R.string.catalogue_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            FluentIconCatalogScreen(Modifier.weight(1f))
        }
    }
}

@Composable
private fun UsageRow(rtl: Boolean, onRtlChange: (Boolean) -> Unit) {
    var selected by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.usage_title), style = MaterialTheme.typography.titleMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Directional glyph: auto-mirrors when the layout direction is RTL.
            IconButton(onClick = {}) {
                Icon(FluentIcons.Regular.ArrowLeft, contentDescription = stringResource(R.string.back))
            }
            // Selected state switches between the regular and filled styles of one glyph.
            IconButton(onClick = { selected = !selected }) {
                Icon(
                    imageVector = Favourite.resolve(selected),
                    contentDescription = stringResource(
                        if (selected) R.string.unfavourite else R.string.favourite,
                    ),
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                )
            }
            // Decorative icon at a conventional size; tint follows LocalContentColor.
            Icon(
                FluentIcons.pick(selected, FluentIcons.Regular.Star, FluentIcons.Filled.Star),
                contentDescription = null,
                modifier = Modifier.size(FluentIcons.Size.Large),
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.rtl_preview), Modifier.weight(1f))
            Switch(checked = rtl, onCheckedChange = onRtlChange)
        }
    }
}
