package ru.simple.mycalendar.v2.sync

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.json.JSONObject
import ru.simple.mycalendar.v2.data.PurgeEntity
import ru.simple.mycalendar.v2.data.TaskEntity
import ru.simple.mycalendar.v2.data.UserProfileEntity
import java.security.MessageDigest

class SnapshotCodecTest {
    @Test
    fun allTaskAndTombstoneFieldsRoundTrip() {
        val original = SyncSnapshot(
            tasks = listOf(TaskEntity(
                id = "id", seriesId = "series", title = "Деревня", note = "Пять дней",
                localDate = "2026-08-08", timeMinutes = 845, important = true,
                color = 0xFF3F6FE5, repeatRule = "weekly", repeatAnchor = "2026-08-08",
                repeatPreviewRange = "year",
                reminderMinutesBefore = 30, notifyAtStart = false, reminderSound = "loud",
                notifyAllUsers = false, notifyUserIds = "user-a;user-b",
                revisionVector = "phone-a=5",
                completedAt = null, orderKey = 7,
                createdAt = 8, updatedAt = 9, deletedAt = 10
            )),
            purges = listOf(PurgeEntity("gone", 11)),
            profiles = listOf(
                UserProfileEntity(
                    id = "user-a",
                    displayName = "Мама",
                    revisionVector = "phone-a=2",
                    createdAt = 12,
                    updatedAt = 13
                )
            )
        )
        val restored = SnapshotCodec.decode(SnapshotCodec.encode(original))
        assertEquals(original, restored)
    }

    @Test
    fun olderSnapshotDefaultsRepeatPreviewToOneMonth() {
        val task = TaskEntity(title = "Футбол", localDate = "2026-09-01", repeatRule = "weekly")
        val root = JSONObject(SnapshotCodec.encode(SyncSnapshot(listOf(task), emptyList())).toString(Charsets.UTF_8))
        root.getJSONArray("tasks").getJSONObject(0).remove("repeatPreviewRange")

        val restored = SnapshotCodec.decode(root.toString().toByteArray()).tasks.single()

        assertEquals("month", restored.repeatPreviewRange)
    }

    @Test
    fun bluetoothFingerprintMatchesOlderPayloadAndTracksRevisions() {
        val base = TaskEntity(
            id = "id",
            title = "Футбол",
            localDate = "2026-09-01",
            repeatRule = "weekly",
            repeatPreviewRange = "month",
            revisionVector = "phone-a=2",
            createdAt = 1,
            updatedAt = 2
        )
        val oldAppEquivalent = base.copy(repeatPreviewRange = "year")
        val changed = base.copy(revisionVector = "phone-a=3", updatedAt = 3)
        val olderPayload = JSONObject(
            SnapshotCodec.encode(SyncSnapshot(listOf(base), emptyList())).toString(Charsets.UTF_8)
        ).apply {
            getJSONArray("tasks").getJSONObject(0).remove("repeatPreviewRange")
        }.toString().toByteArray()

        assertArrayEquals(
            SnapshotStateFingerprint.digest(SyncSnapshot(listOf(base), emptyList())),
            SnapshotStateFingerprint.digest(SyncSnapshot(listOf(oldAppEquivalent), emptyList()))
        )
        assertArrayEquals(
            MessageDigest.getInstance("SHA-256").digest(olderPayload),
            SnapshotStateFingerprint.digest(SyncSnapshot(listOf(base), emptyList()))
        )
        assertFalse(
            SnapshotStateFingerprint.digest(SyncSnapshot(listOf(base), emptyList())).contentEquals(
                SnapshotStateFingerprint.digest(SyncSnapshot(listOf(changed), emptyList()))
            )
        )
    }
}
