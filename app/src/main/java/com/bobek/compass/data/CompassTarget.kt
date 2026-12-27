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

package com.bobek.compass.data

import kotlin.math.abs

/**
 * A direction that another app asked the compass to point out. It is shown as a red arrow.
 *
 * @param trueBearing the direction in degrees, clockwise from true north, from 0 up to 360
 * @param declination the magnetic declination in degrees at the place the bearing belongs to, if the sender knows it.
 *   With it the arrow also points the right way while the compass shows magnetic north
 * @param label a short name for what lies in that direction, for example "Sunset"
 */
data class CompassTarget(
    val trueBearing: Float,
    val declination: Float? = null,
    val label: String? = null,
) {
    /**
     * Where the arrow belongs on the scale that the compass shows right now: on a true-north scale at the true bearing,
     * on a magnetic-north scale at the true bearing less the declination. [localDeclination] stands in when the sender
     * gave none.
     */
    fun azimuthOnScale(scaleIsTrueNorth: Boolean, localDeclination: Float? = null): Azimuth =
        if (scaleIsTrueNorth) {
            Azimuth(trueBearing)
        } else {
            Azimuth(trueBearing - (declination ?: localDeclination ?: 0f))
        }

    companion object {
        /** Intent action that shows the arrow. Opening the app from its icon removes it again. */
        const val ACTION_SHOW_BEARING = "com.bobek.compass.action.SHOW_BEARING"

        /** Float extra, required: degrees clockwise from true north. */
        const val EXTRA_BEARING = "com.bobek.compass.extra.BEARING"

        /** Float extra, optional: magnetic declination at the place, in degrees, east positive. */
        const val EXTRA_DECLINATION = "com.bobek.compass.extra.DECLINATION"

        /** String extra, optional: a short name for the direction. */
        const val EXTRA_LABEL = "com.bobek.compass.extra.LABEL"

        private const val FULL_CIRCLE = 360f
        private const val MAX_DECLINATION = 180f
        private const val MAX_LABEL_LENGTH = 40

        /**
         * Builds a target from values that come from outside the app, which may be anything. Returns null unless the
         * bearing is a finite number; a declination that makes no sense is dropped and the label is cut to a short
         * single line.
         */
        fun fromExternal(bearing: Float, declination: Float, label: String?): CompassTarget? {
            if (!bearing.isFinite()) return null
            return CompassTarget(
                trueBearing = ((bearing % FULL_CIRCLE) + FULL_CIRCLE) % FULL_CIRCLE,
                declination = declination.takeIf { it.isFinite() && abs(it) <= MAX_DECLINATION },
                label =
                    label?.lineSequence()?.firstOrNull()?.trim()?.take(MAX_LABEL_LENGTH)?.takeIf { it.isNotEmpty() },
            )
        }
    }
}
