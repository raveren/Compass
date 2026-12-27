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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CompassTargetTest {

    @Test
    fun fromExternalRejectsBearingsThatAreNotFinite() {
        assertNull(CompassTarget.fromExternal(Float.NaN, 0f, null))
        assertNull(CompassTarget.fromExternal(Float.POSITIVE_INFINITY, 0f, null))
        assertNull(CompassTarget.fromExternal(Float.NEGATIVE_INFINITY, 0f, null))
    }

    @Test
    fun fromExternalBringsTheBearingIntoTheCircle() {
        assertEquals(228f, CompassTarget.fromExternal(228f, 0f, null)?.trueBearing)
        assertEquals(90f, CompassTarget.fromExternal(450f, 0f, null)?.trueBearing)
        assertEquals(270f, CompassTarget.fromExternal(-90f, 0f, null)?.trueBearing)
        assertEquals(270f, CompassTarget.fromExternal(-810f, 0f, null)?.trueBearing)
    }

    @Test
    fun fromExternalDropsADeclinationThatMakesNoSense() {
        assertEquals(8.5f, CompassTarget.fromExternal(10f, 8.5f, null)?.declination)
        assertEquals(-12f, CompassTarget.fromExternal(10f, -12f, null)?.declination)
        assertNull(CompassTarget.fromExternal(10f, Float.NaN, null)?.declination)
        assertNull(CompassTarget.fromExternal(10f, 500f, null)?.declination)
    }

    @Test
    fun fromExternalCutsTheLabelToOneShortLine() {
        assertEquals("Sunset", CompassTarget.fromExternal(10f, 0f, "  Sunset\nmore ")?.label)
        assertEquals(40, CompassTarget.fromExternal(10f, 0f, "x".repeat(500))?.label?.length)
        assertNull(CompassTarget.fromExternal(10f, 0f, "   ")?.label)
        assertNull(CompassTarget.fromExternal(10f, 0f, null)?.label)
    }

    @Test
    fun onATrueNorthScaleTheArrowIsAtTheTrueBearing() {
        assertEquals(Azimuth(228f), CompassTarget(228f, 8.5f).azimuthOnScale(scaleIsTrueNorth = true))
    }

    @Test
    fun onAMagneticScaleTheArrowIsAtTheBearingLessTheDeclination() {
        assertEquals(Azimuth(219.5f), CompassTarget(228f, 8.5f).azimuthOnScale(scaleIsTrueNorth = false))
        assertEquals(Azimuth(355f), CompassTarget(5f, 10f).azimuthOnScale(scaleIsTrueNorth = false))
        assertEquals(Azimuth(5f), CompassTarget(355f, -10f).azimuthOnScale(scaleIsTrueNorth = false))
    }

    @Test
    fun theLocalDeclinationIsOnlyUsedWhenTheSenderGaveNone() {
        assertEquals(Azimuth(222f), CompassTarget(228f).azimuthOnScale(false, localDeclination = 6f))
        assertEquals(Azimuth(219.5f), CompassTarget(228f, 8.5f).azimuthOnScale(false, localDeclination = 6f))
        assertEquals(Azimuth(228f), CompassTarget(228f).azimuthOnScale(true, localDeclination = 6f))
    }

    @Test
    fun withoutADeclinationTheArrowStaysAtTheBearing() {
        assertEquals(Azimuth(228f), CompassTarget(228f).azimuthOnScale(scaleIsTrueNorth = false))
    }
}
