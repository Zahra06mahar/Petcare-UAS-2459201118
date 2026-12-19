package com.example

import com.example.data.util.calculateDurationDays
import com.example.data.util.datesOverlap
import com.example.data.util.formatRupiah
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ExampleUnitTest {

    @Test
    fun `bundled petcare_database json asset exists and has expected sections`() {
        val seedFile = listOf(
            File("src/main/assets/petcare_database.json"),
            File("app/src/main/assets/petcare_database.json")
        ).first { it.exists() }
        val text = seedFile.readText()
        assertTrue(text.contains("\"users\""))
        assertTrue(text.contains("\"rina@email.com\""))
        assertTrue(text.contains("\"admin@petcare.id\""))
        assertTrue(text.contains("\"ayu@petcare.id\""))
        assertTrue(text.contains("\"bookings\""))
        assertTrue(text.contains("\"care_logs\""))
    }

    @Test
    fun `smart room availability overlap and duration calculations work`() {
        assertTrue(datesOverlap("2026-12-05", "2026-12-08", "2026-12-06", "2026-12-09"))
        assertFalse(datesOverlap("2026-12-05", "2026-12-08", "2026-12-08", "2026-12-10"))
        assertEquals(3L, calculateDurationDays("2026-12-05", "2026-12-08", "hotel"))
        assertEquals(1L, calculateDurationDays("2026-12-06", "2026-12-06", "daycare"))
        assertTrue(formatRupiah(180000L).contains("180"))
    }
}
