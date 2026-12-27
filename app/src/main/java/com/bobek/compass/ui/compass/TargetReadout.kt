/*
 * This file is part of Compass.
 * Copyright (C) 2026 Philipp Bobek <philipp.bobek@mailbox.org>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Compass is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package com.bobek.compass.ui.compass

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.bobek.compass.R
import com.bobek.compass.data.Azimuth
import com.bobek.compass.ui.TestConstants

/** The red of the arrow towards a direction that another app asked for. */
internal val TargetArrowColor = Color(0xFFE53935)

/**
 * Says what the red arrow points at: its name, if the other app gave one, and its [azimuth] on the scale that the
 * compass shows. The button removes the arrow.
 */
@Composable
fun TargetReadout(
    azimuth: Azimuth,
    label: String?,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.testTag(TestConstants.TARGET), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f, fill = false)) {
            label?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.titleMedium,
                    color = TargetArrowColor,
                )
            }
            Text(
                text = stringResource(R.string.degrees, azimuth.roundedDegrees),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        IconButton(onClick = onRemove, shapes = IconButtonDefaults.shapes()) {
            Icon(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = stringResource(R.string.remove_arrow),
            )
        }
    }
}

@Composable
@Preview(showBackground = true)
private fun TargetReadoutPreview() {
    TargetReadout(azimuth = Azimuth(228f), label = "Sunset", onRemove = {})
}
