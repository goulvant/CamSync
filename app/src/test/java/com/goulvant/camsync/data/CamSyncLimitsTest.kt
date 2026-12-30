package com.goulvant.camsync.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CamSyncLimitsTest {

    @Test
    fun `clamps flight number within safe bounds`() {
        assertEquals(1, CamSyncLimits.clampFlightNumber(0))
        assertEquals(1, CamSyncLimits.clampFlightNumber(-5))
        assertEquals(42, CamSyncLimits.clampFlightNumber(42))
        assertEquals(CamSyncLimits.MAX_FLIGHT_NUMBER, CamSyncLimits.clampFlightNumber(100_000))
    }

    @Test
    fun `clamps start delay seconds within safe bounds`() {
        assertEquals(0, CamSyncLimits.clampStartDelaySeconds(-1))
        assertEquals(3, CamSyncLimits.clampStartDelaySeconds(3))
        assertEquals(CamSyncLimits.MAX_START_DELAY_SECONDS, CamSyncLimits.clampStartDelaySeconds(Int.MAX_VALUE))
    }

    @Test
    fun `sanitizes and truncates single-line fields`() {
        val raw = "Spot\u0000\n\r Nord " + "A".repeat(120)
        val result = CamSyncLimits.sanitizeSingleLine(raw)
        assertEquals(CamSyncLimits.MAX_FLIGHT_FIELD_LENGTH, result.length)
        assertFalse(result.contains('\n'))
        assertFalse(result.contains('\r'))
        assertFalse(result.contains('\u0000'))
    }

    @Test
    fun `sanitizes notes preserving newlines and truncating`() {
        val raw = "Ligne 1\u0000\nLigne 2 " + "B".repeat(300)
        val result = CamSyncLimits.sanitizeNotes(raw)
        assertEquals(CamSyncLimits.MAX_FLIGHT_NOTES_LENGTH, result.length)
        assertEquals("Ligne 1\nLigne 2", result.substring(0, 15))
        assertFalse(result.contains('\u0000'))
    }
}
