package ru.simple.mycalendar.v2.data

import java.time.LocalDate

object SchoolVacationCalendar {
    private val vacations = listOf(
        LocalDate.parse("2026-10-26")..LocalDate.parse("2026-11-03"),
        LocalDate.parse("2026-12-31")..LocalDate.parse("2027-01-10"),
        LocalDate.parse("2027-03-27")..LocalDate.parse("2027-04-04"),
        LocalDate.parse("2027-05-27")..LocalDate.parse("2027-08-31")
    )
    private val recommendedFirstGradeVacation =
        LocalDate.parse("2027-02-15")..LocalDate.parse("2027-02-21")

    fun contains(date: LocalDate): Boolean = vacations.any { date in it }

    fun isRecommendedForFirstGrade(date: LocalDate): Boolean = date in recommendedFirstGradeVacation
}
