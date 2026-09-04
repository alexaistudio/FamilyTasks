package ru.simple.mycalendar.v2.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RepeatPreviewTest {
    @Test
    fun weeklyTaskProjectsGhostsWithoutCopyingCompletedHistory() {
        val completed = TaskEntity(
            id = "completed",
            seriesId = "football",
            title = "Футбол",
            localDate = "2026-08-25",
            repeatRule = RepeatRule.WEEKLY.value,
            completedAt = 1L
        )
        val active = completed.copy(
            id = "active",
            localDate = "2026-09-01",
            repeatPreviewRange = RepeatPreviewRange.TWO_WEEKS.value,
            completedAt = null,
            color = 0xFF3F6FE5
        )

        val previews = repeatPreviews(listOf(completed, active), LocalDate.of(2026, 9, 1))

        assertEquals(listOf("2026-09-08", "2026-09-15"), previews.map { it.localDate })
        assertTrue(previews.all { it.isRepeatPreview() })
        assertTrue(previews.all { it.color == null })
    }

    @Test
    fun disabledAndDeletedSeriesDoNotProject() {
        val disabled = TaskEntity(title = "Разово", localDate = "2026-09-01")
        val deleted = disabled.copy(
            id = "deleted",
            repeatRule = RepeatRule.DAILY.value,
            deletedAt = 1L
        )

        assertTrue(repeatPreviews(listOf(disabled, deleted), LocalDate.of(2026, 9, 1)).isEmpty())
    }
}
