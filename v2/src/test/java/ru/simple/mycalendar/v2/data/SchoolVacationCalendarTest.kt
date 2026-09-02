package ru.simple.mycalendar.v2.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SchoolVacationCalendarTest {
    @Test
    fun `contains regular 2026-2027 quarter vacations`() {
        listOf(
            "2026-10-26", "2026-11-03",
            "2026-12-31", "2027-01-10",
            "2027-03-27", "2027-04-04",
            "2027-05-27", "2027-08-31"
        ).forEach { assertTrue(SchoolVacationCalendar.contains(LocalDate.parse(it))) }
    }

    @Test
    fun `contains recommended additional first-grade vacation`() {
        listOf("2027-02-15", "2027-02-21")
            .map(LocalDate::parse)
            .forEach {
                assertFalse(SchoolVacationCalendar.contains(it))
                assertTrue(SchoolVacationCalendar.isRecommendedForFirstGrade(it))
            }
    }

    @Test
    fun `excludes school days outside vacation ranges`() {
        listOf("2026-10-25", "2026-11-04", "2027-02-14", "2027-02-22", "2027-05-26", "2027-09-01")
            .map(LocalDate::parse)
            .forEach {
                assertFalse(SchoolVacationCalendar.contains(it))
                assertFalse(SchoolVacationCalendar.isRecommendedForFirstGrade(it))
            }
    }

    @Test
    fun `accepts custom inclusive ranges with one or two digit dates`() {
        val schedule = SchoolVacationCalendar.parse(
            "5.10.2026-11.10.2026\n16.11.2026-22.11.2026",
            "1.2.2027-7.2.2027"
        )

        listOf("2026-10-05", "2026-10-11", "2026-11-16", "2026-11-22")
            .map(LocalDate::parse)
            .forEach { assertTrue(schedule.contains(it)) }
        assertFalse(schedule.contains(LocalDate.parse("2026-10-12")))
        assertTrue(schedule.isRecommendedForFirstGrade(LocalDate.parse("2027-02-07")))
    }

    @Test
    fun `rejects invalid or reversed custom ranges`() {
        listOf(
            "31.2.2027-5.3.2027",
            "11.10.2026-5.10.2026",
            "5/10/2026-11/10/2026"
        ).forEach { value ->
            assertThrows(IllegalArgumentException::class.java) {
                SchoolVacationCalendar.parse(value, "")
            }
        }
    }
}
