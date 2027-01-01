/*
 * Copyright (c) 2027 Bolle - https://github.com/Bolle1987
 * This program is free software: you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation, version 3 of the License.
 * This program is distributed WITHOUT ANY WARRANTY. See <https://www.gnu.org/licenses/>.
 */
package digital.boll.rechner.feature.settings.shortcuts

import digital.boll.rechner.feature.settings.components.LocalRowStyle
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import digital.boll.rechner.core.ui.SegmentRow
import digital.boll.rechner.core.ui.SyllableText
import digital.boll.rechner.feature.settings.R

@Composable
internal fun ShortcutStyleOptions(graphite: Boolean, onChange: (Boolean) -> Unit) {
    val groupLabel = stringResource(R.string.shortcut_style_label)
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(
        horizontal = if (LocalRowStyle.current.cards) 16.dp else 20.dp, vertical = 11.dp,
    )) {
        SyllableText(stringResource(R.string.shortcut_section_symbols), MaterialTheme.typography.bodyLarge)
        SegmentRow(
            labels = listOf(stringResource(R.string.shortcut_style_transparent), stringResource(R.string.shortcut_style_graphite)),
            selected = if (graphite) 1 else 0,
            onSelect = { onChange(it == 1) },
            modifier = Modifier.padding(top = 8.dp).semantics { contentDescription = groupLabel },
            colors = SegmentedButtonDefaults.colors(
                activeContainerColor = colors.primaryContainer,
                activeContentColor = colors.onPrimaryContainer,
            ),
        )
    }
}
