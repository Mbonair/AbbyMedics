package com.abbymedics.app

import com.abbymedics.app.data.ClockTime
import com.abbymedics.app.data.formatDoseOrdinal
import com.abbymedics.app.data.normalizePlanTimes
import com.abbymedics.app.data.parseClockTime
import com.abbymedics.app.data.scheduledMinuteOfDay
import com.abbymedics.app.data.scheduledSecondOfDay
import com.abbymedics.app.data.suggestNextDoseTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScheduledTimeUtilsTest {
    @Test
    fun parseClockTime_supportsHourMinuteAndSeconds() {
        assertEquals(ClockTime(6, 0, 0), parseClockTime("06:00"))
        assertEquals(ClockTime(17, 3, 6), parseClockTime("17:03:06"))
        assertEquals(ClockTime(23, 59, 59), parseClockTime("23:59:59"))
        assertEquals(ClockTime(8, 5, 0), parseClockTime("8:05"))
        assertNull(parseClockTime("24:00"))
        assertNull(parseClockTime("12:60"))
        assertNull(parseClockTime("12:00:60"))
        assertNull(parseClockTime("bad"))
    }

    @Test
    fun storageFormat_preservesLegacyWhenZeroSeconds() {
        assertEquals("06:00", ClockTime(6, 0, 0).formatStorage24h())
        assertEquals("17:03:06", ClockTime(17, 3, 6).formatStorage24h())
        assertEquals("06:00:00", ClockTime(6, 0, 0).formatPadded24h())
    }

    @Test
    fun normalizePlanTimes_sortsChronologicallyAndRejectsDuplicates() {
        val sorted = normalizePlanTimes(
            listOf(ClockTime(22, 0, 0), ClockTime(6, 0, 0), ClockTime(14, 0, 15))
        )
        assertEquals(listOf("06:00", "14:00:15", "22:00"), sorted)

        val duplicate = normalizePlanTimes(
            listOf(ClockTime(6, 0, 0), ClockTime(6, 0, 0))
        )
        assertNull(duplicate)
    }

    @Test
    fun secondsAndMinutesOfDay_matchExpectedValues() {
        assertEquals(6 * 60 + 30, scheduledMinuteOfDay("06:30:45"))
        assertEquals(6 * 3600 + 30 * 60 + 45, scheduledSecondOfDay("06:30:45"))
    }

    @Test
    fun ordinalLabels_handleSpecialCases() {
        assertEquals("1st dose", formatDoseOrdinal(0))
        assertEquals("2nd dose", formatDoseOrdinal(1))
        assertEquals("3rd dose", formatDoseOrdinal(2))
        assertEquals("4th dose", formatDoseOrdinal(3))
        assertEquals("11th dose", formatDoseOrdinal(10))
        assertEquals("12th dose", formatDoseOrdinal(11))
        assertEquals("13th dose", formatDoseOrdinal(12))
    }

    @Test
    fun suggestNextDoseTime_returnsUniqueNextSlot() {
        val existing = listOf(ClockTime(6, 0, 0), ClockTime(14, 0, 0), ClockTime(22, 0, 0))
        val next = suggestNextDoseTime(existing)
        assertEquals(ClockTime(4, 0, 0), next)
    }
}
