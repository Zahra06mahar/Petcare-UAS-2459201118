package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.auth.LocalAuthManager
import com.example.data.local.PetCareJsonDatabase
import com.example.data.local.PetCareJsonMapper
import com.example.data.repository.PetCareRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string and seed local JSON database`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("PetCare", context.getString(R.string.app_name))

        val db = PetCareJsonDatabase.getInstance(context)
        val snap = db.resetFromAssets()
        assertEquals(6, snap.users.size)
        assertEquals(3, snap.services.size)
        assertEquals(5, snap.rooms.size)

        val login = LocalAuthManager.signInWithEmail(context, "rina@email.com", "password123")
        assertTrue(login.isSuccess)

        val repo = PetCareRepository(db, login.getOrThrow().id)
        val created = repo.createBookingWithSlot(
            customerName = "Rina Pratiwi",
            service = snap.services.first { it.id == "srv_deluxe_room" },
            pets = listOf(snap.pets.first { it.id == "pet_mochi" }),
            room = snap.rooms.first { it.id == "room_deluxe_a1" },
            checkInDate = "2026-12-08",
            checkOutDate = "2026-12-10",
            notes = "Check-in di hari check-out sebelumnya"
        )
        assertTrue(created.isSuccess)
        val savedJson = File(db.databaseFilePath).readText()
        assertTrue(PetCareJsonMapper.fromJsonString(savedJson).bookings.any { it.id == created.getOrThrow() })
    }
}
