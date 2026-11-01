package com.devpaul.profile.domain.entity

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.time.Instant

class DailyCommentPolicyTest {
    @Test
    fun `day changes at midnight in Peru instead of UTC midnight`() {
        val before = Instant.parse("2026-11-02T04:59:59Z")
        val after = Instant.parse("2026-11-02T05:00:00Z")
        assertEquals(DailyCommentPolicy.dayIndex(before) + 1, DailyCommentPolicy.dayIndex(after))
    }

    @Test
    fun `all submissions in the same Peruvian day share a document`() {
        assertEquals(
            DailyCommentPolicy.documentId("user-1", Instant.parse("2026-11-01T05:00:00Z")),
            DailyCommentPolicy.documentId("user-1", Instant.parse("2026-11-02T04:59:59Z"))
        )
    }

    @Test
    fun `accounts have independent daily documents`() {
        val instant = Instant.parse("2026-11-01T12:00:00Z")
        assertNotEquals(
            DailyCommentPolicy.documentId("user-1", instant),
            DailyCommentPolicy.documentId("user-2", instant)
        )
    }

    @Test
    fun `new Peruvian day allows a new document`() {
        assertNotEquals(
            DailyCommentPolicy.documentId("user-1", Instant.parse("2026-11-02T04:59:59Z")),
            DailyCommentPolicy.documentId("user-1", Instant.parse("2026-11-02T05:00:00Z"))
        )
    }

    @Test
    fun `reset waits until next Peruvian midnight`() {
        assertEquals(1000L, DailyCommentPolicy.millisUntilNextDay(Instant.parse("2026-11-02T04:59:59Z")))
        assertEquals(86400000L, DailyCommentPolicy.millisUntilNextDay(Instant.parse("2026-11-02T05:00:00Z")))
    }
}
