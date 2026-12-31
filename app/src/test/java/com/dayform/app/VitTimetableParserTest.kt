package com.dayform.app

import com.dayform.app.academic.VitTimetableParser
import com.dayform.app.notifications.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

class VitTimetableParserTest {

    @Test
    fun parsesVitTimetableRowsWithoutFabrication() {
        val ocrSample = """
            MONDAY
            09:00 - 09:50 BCSE301L Software Engineering A1 SJT-401
            10:00 - 10:50 MAT2001 Statistics for Engineers B1 TT-104
            WEDNESDAY
            02:00 PM - 03:40 PM BCSE301P Software Engineering Lab L31+L32 SJT-512
        """.trimIndent()

        val parsed = VitTimetableParser.parseRawText(ocrSample)
        assertEquals(3, parsed.size)

        assertEquals(1, parsed[0].dayOfWeek)
        assertEquals("09:00", parsed[0].startTime)
        assertEquals("09:50", parsed[0].endTime)
        assertEquals("BCSE301L", parsed[0].courseCode)
        assertEquals("A1", parsed[0].slotCode)
        assertEquals("SJT-401", parsed[0].roomNumber)

        assertEquals(3, parsed[2].dayOfWeek)
        assertEquals("14:00", parsed[2].startTime)
        assertEquals("15:40", parsed[2].endTime)
        assertEquals("L31+L32", parsed[2].slotCode)
    }

    @Test
    fun parsesMultiLineVitianCardWithGroundFloorRoomAndCombinedSlot() {
        val vitianSample = """
            MON TUE WED THU FRI
            TUE
            08:00 AM - 08:50 AM
            Design Patterns - TH
            B1+TB1 - SJTG08
            SJTG08
            05:40 PM - 07:20 PM
            Embedded Systems and IoT Lab - LO
            L41+L42 - SJT212
            SJT212
        """.trimIndent()

        val parsed = VitTimetableParser.parseRawText(vitianSample)
        assertEquals(2, parsed.size)
        assertEquals(2, parsed[0].dayOfWeek)
        assertEquals("08:00", parsed[0].startTime)
        assertEquals("Design Patterns", parsed[0].courseTitle)
        assertEquals("B1+TB1", parsed[0].slotCode)
        assertEquals("SJTG08", parsed[0].roomNumber)

        assertEquals(2, parsed[1].dayOfWeek)
        assertEquals("17:40", parsed[1].startTime)
        assertEquals("19:20", parsed[1].endTime)
        assertEquals("L41+L42", parsed[1].slotCode)
        assertEquals("SJT212", parsed[1].roomNumber)
    }

    @Test
    fun emptyOrIrrelevantTextProducesZeroDrafts() {
        assertTrue(VitTimetableParser.parseRawText("").isEmpty())
        assertTrue(VitTimetableParser.parseRawText("Random receipt 12345").isEmpty())
    }

    @Test
    fun quietHoursHandlesOvernightWrap() {
        assertTrue(ReminderScheduler.isInQuietHours(LocalTime.of(23, 30), true, "22:00", "07:00"))
        assertTrue(ReminderScheduler.isInQuietHours(LocalTime.of(6, 15), true, "22:00", "07:00"))
        assertFalse(ReminderScheduler.isInQuietHours(LocalTime.of(10, 0), true, "22:00", "07:00"))
        assertFalse(ReminderScheduler.isInQuietHours(LocalTime.of(23, 30), false, "22:00", "07:00"))
    }
}
