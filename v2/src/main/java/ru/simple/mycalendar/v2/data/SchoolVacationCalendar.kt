package ru.simple.mycalendar.v2.data

import java.time.LocalDate
import java.time.format.DateTimeFormatterBuilder
import java.time.format.ResolverStyle
import java.util.Locale

class SchoolVacationSchedule internal constructor(
    private val vacations: List<ClosedRange<LocalDate>>,
    private val firstGradeVacations: List<ClosedRange<LocalDate>>
) {
    fun contains(date: LocalDate): Boolean = vacations.any { date in it }

    fun isRecommendedForFirstGrade(date: LocalDate): Boolean =
        firstGradeVacations.any { date in it }
}

object SchoolVacationCalendar {
    const val DEFAULT_VACATIONS =
        "26.10.2026-03.11.2026\n31.12.2026-10.01.2027\n27.03.2027-04.04.2027\n27.05.2027-31.08.2027"
    const val DEFAULT_FIRST_GRADE_VACATIONS = "15.02.2027-21.02.2027"
    private val dateFormat = DateTimeFormatterBuilder()
        .appendPattern("d.M.uuuu")
        .toFormatter(Locale.ROOT)
        .withResolverStyle(ResolverStyle.STRICT)
    private val rangeFormat = Regex(
        "^\\s*(\\d{1,2}\\.\\d{1,2}\\.\\d{4})\\s*[-–—]\\s*(\\d{1,2}\\.\\d{1,2}\\.\\d{4})\\s*$"
    )
    private val defaultSchedule = parse(DEFAULT_VACATIONS, DEFAULT_FIRST_GRADE_VACATIONS)

    fun parse(vacations: String, firstGradeVacations: String): SchoolVacationSchedule =
        SchoolVacationSchedule(
            parseRanges(vacations, "Основные каникулы"),
            parseRanges(firstGradeVacations, "Каникулы первоклассников")
        )

    fun contains(date: LocalDate): Boolean = defaultSchedule.contains(date)

    fun isRecommendedForFirstGrade(date: LocalDate): Boolean =
        defaultSchedule.isRecommendedForFirstGrade(date)

    private fun parseRanges(text: String, title: String): List<ClosedRange<LocalDate>> {
        require(text.length <= MAX_TEXT_LENGTH) { "$title: слишком много данных." }
        val lines = text.lineSequence().filter(String::isNotBlank).toList()
        require(lines.size <= MAX_RANGES) { "$title: не больше $MAX_RANGES периодов." }
        return lines.mapIndexed { index, line ->
            val match = rangeFormat.matchEntire(line)
                ?: throw IllegalArgumentException(
                    "$title, строка ${index + 1}: нужен формат 5.10.2026-11.10.2026."
                )
            val start = runCatching { LocalDate.parse(match.groupValues[1], dateFormat) }
                .getOrElse {
                    throw IllegalArgumentException("$title, строка ${index + 1}: неверная дата начала.")
                }
            val end = runCatching { LocalDate.parse(match.groupValues[2], dateFormat) }
                .getOrElse {
                    throw IllegalArgumentException("$title, строка ${index + 1}: неверная дата окончания.")
                }
            require(!end.isBefore(start)) {
                "$title, строка ${index + 1}: дата окончания раньше даты начала."
            }
            start..end
        }
    }

    private const val MAX_TEXT_LENGTH = 4_000
    private const val MAX_RANGES = 32
}
