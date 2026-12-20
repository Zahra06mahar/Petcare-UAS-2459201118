package com.example.data.repository

import android.content.Context
import com.example.data.local.PetCareJsonDatabase
import com.example.data.model.AppNotification
import com.example.data.model.Booking
import com.example.data.model.CareLog
import com.example.data.model.EmergencyContact
import com.example.data.model.Payment
import com.example.data.model.Pet
import com.example.data.model.PetRoom
import com.example.data.model.PetService
import com.example.data.model.PortalRole
import com.example.data.model.RoomAvailabilitySlot
import com.example.data.model.StaffMember
import com.example.data.model.UserProfile
import com.example.data.util.calculateDurationDays
import com.example.data.util.datesOverlap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class PetCareRepository(
    private val jsonDb: PetCareJsonDatabase,
    private val activeUserId: String
) {
    constructor(context: Context, activeUserId: String) : this(
        PetCareJsonDatabase.getInstance(context),
        activeUserId
    )

    val databaseFilePath: String
        get() = jsonDb.databaseFilePath

    fun getCurrentUserSnapshot(): UserProfile? =
        jsonDb.snapshot.value.users.firstOrNull { it.id == activeUserId || it.userId == activeUserId }

    fun isAdminCapable(): Boolean {
        val user = getCurrentUserSnapshot() ?: return false
        return user.role == PortalRole.ADMIN.wireValue ||
            user.email.equals("admin@petcare.id", ignoreCase = true)
    }

    // --- Reactive Streams from Local JSON Database ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        jsonDb.snapshot.map { snap -> snap.users.firstOrNull { it.id == userId || it.userId == userId } }

    fun observeAllUsers(): Flow<List<UserProfile>> =
        jsonDb.snapshot.map { it.users }

    fun observeEmergencyContacts(userId: String): Flow<List<EmergencyContact>> =
        jsonDb.snapshot.map { snap -> snap.emergencyContacts.filter { it.userId == userId } }

    fun observeNotifications(userId: String): Flow<List<AppNotification>> =
        jsonDb.snapshot.map { snap ->
            snap.notifications
                .filter { it.userId == userId }
                .sortedByDescending { it.createdAt ?: 0L }
        }

    fun observeServices(includeInactive: Boolean): Flow<List<PetService>> =
        jsonDb.snapshot.map { snap ->
            if (includeInactive) snap.services else snap.services.filter { it.activeService }
        }

    fun observeRooms(): Flow<List<PetRoom>> =
        jsonDb.snapshot.map { snap ->
            snap.rooms
                .filter { it.status in listOf("aktif", "perawatan") }
                .sortedBy { it.roomName }
        }

    fun observeActiveRoomSlots(): Flow<List<RoomAvailabilitySlot>> =
        jsonDb.snapshot.map { snap -> snap.roomAvailability.filter { it.activeSlot } }

    fun observeMyPets(userId: String): Flow<List<Pet>> =
        jsonDb.snapshot.map { snap -> snap.pets.filter { it.userId == userId }.sortedBy { it.name } }

    fun observeAllPets(): Flow<List<Pet>> =
        jsonDb.snapshot.map { snap -> snap.pets.sortedBy { it.name } }

    fun observeMyBookings(userId: String): Flow<List<Booking>> =
        jsonDb.snapshot.map { snap ->
            snap.bookings.filter { it.userId == userId }.sortedByDescending { it.createdAt ?: 0L }
        }

    fun observeAllBookings(): Flow<List<Booking>> =
        jsonDb.snapshot.map { snap -> snap.bookings.sortedByDescending { it.createdAt ?: 0L } }

    fun observeMyPayments(userId: String): Flow<List<Payment>> =
        jsonDb.snapshot.map { snap ->
            snap.payments.filter { it.userId == userId }.sortedByDescending { it.createdAt ?: 0L }
        }

    fun observeAllPayments(): Flow<List<Payment>> =
        jsonDb.snapshot.map { snap -> snap.payments.sortedByDescending { it.createdAt ?: 0L } }

    fun observeMyCareLogs(userId: String): Flow<List<CareLog>> =
        jsonDb.snapshot.map { snap ->
            snap.careLogs.filter { it.userId == userId }.sortedByDescending { it.createdAt ?: 0L }
        }

    fun observeAllCareLogs(): Flow<List<CareLog>> =
        jsonDb.snapshot.map { snap -> snap.careLogs.sortedByDescending { it.createdAt ?: 0L } }

    fun observeStaff(): Flow<List<StaffMember>> =
        jsonDb.snapshot.map { snap -> snap.staff.sortedBy { it.name } }

    // --- Mutations ---

    suspend fun resetSampleDatabase(): Result<Unit> = runSafe {
        jsonDb.resetFromAssets()
    }

    suspend fun updateUserProfile(
        name: String,
        phone: String,
        photoKey: String,
        photoUri: String?
    ): Result<Unit> = runSafe {
        require(name.trim().isNotEmpty()) { "Nama lengkap wajib diisi." }
        val now = System.currentTimeMillis()
        jsonDb.update { snap ->
            snap.copy(
                users = snap.users.map { u ->
                    if (u.id == activeUserId) {
                        u.copy(
                            name = name.trim().take(100),
                            phone = phone.trim().take(30),
                            photoKey = photoKey.take(120),
                            photoUri = photoUri?.take(500) ?: u.photoUri,
                            updatedAt = now
                        )
                    } else u
                }
            )
        }
    }

    suspend fun updateActivePortal(role: PortalRole): Result<Unit> = runSafe {
        val now = System.currentTimeMillis()
        jsonDb.update { snap ->
            snap.copy(
                users = snap.users.map { u ->
                    if (u.id == activeUserId) u.copy(activePortal = role.wireValue, updatedAt = now) else u
                }
            )
        }
    }

    suspend fun savePet(pet: Pet, ownerName: String): Result<Unit> = runSafe {
        require(pet.name.trim().isNotEmpty()) { "Nama hewan wajib diisi." }
        require(pet.breed.trim().isNotEmpty()) { "Ras hewan wajib diisi." }
        require(pet.weightKg > 0.0 && pet.weightKg <= 200.0) { "Berat badan harus lebih dari 0 kg." }
        val now = System.currentTimeMillis()
        val isCreate = pet.id.isBlank()
        val petId = if (isCreate) newId("pet") else pet.id
        val normalized = pet.copy(
            id = petId,
            userId = if (isCreate) activeUserId else pet.userId.ifBlank { activeUserId },
            ownerName = ownerName.trim().ifBlank { "Pemilik" }.take(100),
            name = pet.name.trim().take(100),
            species = if (pet.species == "dog") "dog" else "cat",
            breed = pet.breed.trim().take(100),
            ageLabel = pet.ageLabel.trim().ifBlank { "1 tahun" }.take(40),
            birthDate = pet.birthDate.trim().take(30),
            gender = if (pet.gender == "M") "M" else "F",
            photoKey = pet.photoKey.ifBlank { if (pet.species == "dog") "dog_bruno" else "cat_mochi" },
            photoUri = pet.photoUri?.take(500),
            allergies = pet.allergies.trim().ifBlank { "Tidak ada" }.take(300),
            specialNeeds = pet.specialNeeds.trim().ifBlank { "Tidak ada" }.take(300),
            medicalNotes = pet.medicalNotes.trim().take(500),
            vaccineName = pet.vaccineName.trim().ifBlank { "Lengkap" }.take(120),
            vaccinatedAt = pet.vaccinatedAt.trim().take(30),
            vaccineValidUntil = pet.vaccineValidUntil.trim().take(30),
            createdAt = if (isCreate) now else (pet.createdAt ?: now),
            updatedAt = now
        )
        jsonDb.update { snap ->
            val updatedList = if (isCreate) {
                snap.pets + normalized
            } else {
                snap.pets.map { if (it.id == petId) normalized else it }
            }
            snap.copy(pets = updatedList)
        }
    }

    suspend fun deletePet(petId: String): Result<Unit> = runSafe {
        val admin = isAdminCapable()
        jsonDb.update { snap ->
            snap.copy(pets = snap.pets.filterNot { it.id == petId && (it.userId == activeUserId || admin) })
        }
    }

    suspend fun verifyPetVaccine(petId: String, verified: Boolean): Result<Unit> = runSafe {
        val now = System.currentTimeMillis()
        jsonDb.update { snap ->
            snap.copy(
                pets = snap.pets.map { p ->
                    if (p.id == petId) p.copy(vaccineVerified = verified, updatedAt = now) else p
                }
            )
        }
    }

    suspend fun saveEmergencyContact(contact: EmergencyContact): Result<Unit> = runSafe {
        require(contact.name.trim().isNotEmpty()) { "Nama kontak wajib diisi." }
        require(contact.relationship.trim().isNotEmpty()) { "Hubungan wajib diisi." }
        require(contact.phone.trim().length >= 3) { "Nomor telepon tidak valid." }
        val now = System.currentTimeMillis()
        val isCreate = contact.id.isBlank()
        val id = if (isCreate) newId("ec") else contact.id
        val normalized = contact.copy(
            id = id,
            userId = if (isCreate) activeUserId else contact.userId.ifBlank { activeUserId },
            name = contact.name.trim().take(100),
            relationship = contact.relationship.trim().take(50),
            phone = contact.phone.trim().take(30),
            createdAt = if (isCreate) now else (contact.createdAt ?: now),
            updatedAt = now
        )
        jsonDb.update { snap ->
            val list = if (isCreate) {
                snap.emergencyContacts + normalized
            } else {
                snap.emergencyContacts.map { if (it.id == id) normalized else it }
            }
            snap.copy(emergencyContacts = list)
        }
    }

    suspend fun deleteEmergencyContact(contactId: String): Result<Unit> = runSafe {
        val admin = isAdminCapable()
        jsonDb.update { snap ->
            snap.copy(emergencyContacts = snap.emergencyContacts.filterNot { it.id == contactId && (it.userId == activeUserId || admin) })
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> = runSafe {
        jsonDb.update { snap ->
            snap.copy(
                notifications = snap.notifications.map { n ->
                    if (n.id == notificationId) n.copy(readStatus = true) else n
                }
            )
        }
    }

    suspend fun createBookingWithSlot(
        customerName: String,
        service: PetService,
        pets: List<Pet>,
        room: PetRoom?,
        checkInDate: String,
        checkOutDate: String,
        notes: String
    ): Result<String> = runSafeWithValue {
        require(pets.isNotEmpty() && pets.size <= 5) { "Pilih 1 hingga 5 hewan peliharaan." }
        require(checkInDate.length == 10 && checkOutDate.length == 10 && checkOutDate >= checkInDate) {
            "Rentang tanggal check-in dan check-out tidak valid."
        }

        val now = System.currentTimeMillis()
        val bookingId = newId("bk")
        val bookingCode = "PC-${(1000..9999).random()}"

        jsonDb.mutate { snap ->
            val activeSlots = snap.roomAvailability.filter { it.activeSlot }

            if (service.type == "hotel") {
                val chosenRoom = room ?: throw IllegalStateException("Kamar Pet Hotel wajib dipilih.")
                require(chosenRoom.status == "aktif") { "Kamar sedang dalam perawatan." }
                require(pets.size <= chosenRoom.capacity) {
                    "Kapasitas kamar ${chosenRoom.roomName} maksimal ${chosenRoom.capacity} hewan."
                }
                val allowedSpecies = chosenRoom.speciesAllowed.split(",").map { it.trim() }
                require(pets.all { it.species in allowedSpecies }) {
                    "Jenis hewan tidak sesuai dengan kamar ${chosenRoom.roomName} (${chosenRoom.speciesAllowed})."
                }
                val hasOverlap = activeSlots.any { slot ->
                    slot.roomId == chosenRoom.id && datesOverlap(slot.checkInDate, slot.checkOutDate, checkInDate, checkOutDate)
                }
                require(!hasOverlap) { "Kamar ${chosenRoom.roomName} sudah dipesan pada tanggal tersebut." }
            } else {
                val daycareCount = activeSlots.count { slot ->
                    slot.serviceType == "daycare" && slot.checkInDate == checkInDate
                }
                require(daycareCount < service.dailyQuota) {
                    "Kuota harian Daycare pada tanggal tersebut sudah penuh."
                }
            }

            val durationDays = calculateDurationDays(checkInDate, checkOutDate, service.type)
            val ratePerPet = if (service.type == "hotel" && room != null) room.pricePerDay else service.basePrice
            val totalPrice = ratePerPet * durationDays * pets.size

            val newBooking = Booking(
                id = bookingId,
                bookingCode = bookingCode,
                userId = activeUserId,
                customerName = customerName.trim().ifBlank { "Customer" }.take(100),
                serviceId = service.id,
                serviceName = service.name.take(100),
                serviceType = service.type,
                roomId = room?.id,
                roomName = room?.roomName,
                petIds = pets.map { it.id },
                petNames = pets.map { it.name },
                petSpecies = pets.map { it.species },
                checkInDate = checkInDate,
                checkOutDate = checkOutDate,
                durationDays = durationDays,
                totalPrice = totalPrice,
                notes = notes.trim().take(400),
                status = "menunggu_pembayaran",
                createdAt = now,
                updatedAt = now
            )

            val newSlot = RoomAvailabilitySlot(
                id = bookingId,
                bookingId = bookingId,
                userId = activeUserId,
                roomId = room?.id,
                serviceId = service.id,
                serviceType = service.type,
                checkInDate = checkInDate,
                checkOutDate = checkOutDate,
                activeSlot = true,
                createdAt = now,
                updatedAt = now
            )

            val newNotif = AppNotification(
                id = newId("notif"),
                userId = activeUserId,
                title = "Booking $bookingCode dibuat",
                message = "Silakan selesaikan transfer manual untuk mengonfirmasi penitipan ${pets.joinToString { it.name }}.",
                readStatus = false,
                bookingId = bookingId,
                createdAt = now
            )

            snap.copy(
                bookings = snap.bookings + newBooking,
                roomAvailability = snap.roomAvailability + newSlot,
                notifications = snap.notifications + newNotif
            ) to bookingId
        }
    }

    suspend fun cancelBooking(bookingId: String): Result<Unit> = runSafe {
        val now = System.currentTimeMillis()
        val admin = isAdminCapable()
        jsonDb.update { snap ->
            val target = snap.bookings.firstOrNull { it.id == bookingId && (it.userId == activeUserId || admin) }
                ?: throw IllegalStateException("Booking tidak ditemukan atau tidak memiliki akses.")
            snap.copy(
                bookings = snap.bookings.map { b ->
                    if (b.id == target.id) b.copy(status = "dibatalkan", updatedAt = now) else b
                },
                roomAvailability = snap.roomAvailability.map { s ->
                    if (s.bookingId == target.id || s.id == target.id) s.copy(activeSlot = false, updatedAt = now) else s
                }
            )
        }
    }

    suspend fun submitPaymentProof(
        booking: Booking,
        proofUri: String,
        proofNote: String
    ): Result<Unit> = runSafe {
        val now = System.currentTimeMillis()
        val payment = Payment(
            id = newId("pay"),
            bookingId = booking.id,
            bookingCode = booking.bookingCode,
            userId = activeUserId,
            customerName = booking.customerName,
            amount = maxOf(1L, booking.totalPrice),
            proofUri = proofUri.ifBlank { "onboarding" }.take(500),
            proofNote = proofNote.trim().ifBlank { "Transfer manual ${booking.bookingCode}" }.take(300),
            status = "menunggu",
            createdAt = now,
            updatedAt = now
        )
        val notif = AppNotification(
            id = newId("notif"),
            userId = activeUserId,
            title = "Bukti pembayaran terkirim",
            message = "Bukti transfer ${booking.bookingCode} sedang menunggu verifikasi Admin.",
            readStatus = false,
            bookingId = booking.id,
            createdAt = now
        )
        jsonDb.update { snap ->
            snap.copy(
                payments = snap.payments + payment,
                bookings = snap.bookings.map { b ->
                    if (b.id == booking.id) b.copy(status = "menunggu_verifikasi", updatedAt = now) else b
                },
                notifications = snap.notifications + notif
            )
        }
    }

    suspend fun verifyOrRejectPayment(payment: Payment, approve: Boolean): Result<Unit> = runSafe {
        val now = System.currentTimeMillis()
        val newPayStatus = if (approve) "valid" else "ditolak"
        val newBookingStatus = if (approve) "dikonfirmasi" else "ditolak"
        val notif = AppNotification(
            id = newId("notif"),
            userId = payment.userId,
            title = if (approve) "Pembayaran ${payment.bookingCode} valid" else "Pembayaran ${payment.bookingCode} ditolak",
            message = if (approve) {
                "Booking Anda telah dikonfirmasi! Kami siap menyambut hewan kesayangan Anda."
            } else {
                "Mohon unggah ulang bukti transfer yang jelas."
            },
            readStatus = false,
            bookingId = payment.bookingId,
            createdAt = now
        )
        jsonDb.update { snap ->
            snap.copy(
                payments = snap.payments.map { p ->
                    if (p.id == payment.id) {
                        p.copy(status = newPayStatus, verifiedBy = activeUserId, verifiedAt = now, updatedAt = now)
                    } else p
                },
                bookings = snap.bookings.map { b ->
                    if (b.id == payment.bookingId) b.copy(status = newBookingStatus, updatedAt = now) else b
                },
                notifications = snap.notifications + notif
            )
        }
    }

    suspend fun checkInBooking(
        booking: Booking,
        physicalOk: Boolean,
        vaccineOk: Boolean,
        belongingsOk: Boolean,
        checkInNotes: String
    ): Result<Unit> = runSafe {
        val now = System.currentTimeMillis()
        val notif = AppNotification(
            id = newId("notif"),
            userId = booking.userId,
            title = "${booking.petNames.joinToString()} sudah Check-in",
            message = "Hewan Anda telah tiba di PetCare (${booking.roomName ?: booking.serviceName}). Pantau terus lewat Live Pet Update!",
            readStatus = false,
            bookingId = booking.id,
            createdAt = now
        )
        jsonDb.update { snap ->
            snap.copy(
                bookings = snap.bookings.map { b ->
                    if (b.id == booking.id) {
                        b.copy(
                            status = "check_in",
                            checkInPhysicalOk = physicalOk,
                            checkInVaccineOk = vaccineOk,
                            checkInBelongingsOk = belongingsOk,
                            checkInNotes = checkInNotes.trim().take(400),
                            checkedInAt = now,
                            updatedAt = now
                        )
                    } else b
                },
                notifications = snap.notifications + notif
            )
        }
    }

    suspend fun checkOutBooking(booking: Booking): Result<Unit> = runSafe {
        val now = System.currentTimeMillis()
        val notif = AppNotification(
            id = newId("notif"),
            userId = booking.userId,
            title = "Penitipan ${booking.bookingCode} Selesai",
            message = "${booking.petNames.joinToString()} telah selesai check-out. Terima kasih telah mempercayakan perawatan ke PetCare!",
            readStatus = false,
            bookingId = booking.id,
            createdAt = now
        )
        jsonDb.update { snap ->
            snap.copy(
                bookings = snap.bookings.map { b ->
                    if (b.id == booking.id) b.copy(status = "selesai", checkedOutAt = now, updatedAt = now) else b
                },
                roomAvailability = snap.roomAvailability.map { s ->
                    if (s.bookingId == booking.id || s.id == booking.id) s.copy(activeSlot = false, updatedAt = now) else s
                },
                notifications = snap.notifications + notif
            )
        }
    }

    suspend fun addCareLog(
        booking: Booking,
        petId: String,
        petName: String,
        staffName: String,
        logType: String,
        title: String,
        description: String,
        conditionStatus: String,
        mealTime: String? = null,
        foodType: String? = null,
        portion: String? = null,
        eatenStatus: String? = null,
        activityType: String? = null,
        durationMinutes: Long = 0L,
        photoKey: String? = null,
        photoUri: String? = null,
        photoCaption: String? = null,
        showToOwner: Boolean = true,
        contactedEmergency: Boolean = false
    ): Result<Unit> = runSafe {
        val now = System.currentTimeMillis()
        val careLog = CareLog(
            id = newId("log"),
            bookingId = booking.id,
            userId = booking.userId,
            petId = petId,
            petName = petName.take(100),
            roomName = (booking.roomName ?: "Daycare").take(100),
            staffId = activeUserId,
            staffName = staffName.ifBlank { "Staf PetCare" }.take(100),
            logType = logType,
            title = title.trim().take(120),
            description = description.trim().take(600),
            conditionStatus = conditionStatus,
            mealTime = mealTime?.take(30),
            foodType = foodType?.take(120),
            portion = portion?.take(80),
            eatenStatus = eatenStatus?.take(40),
            activityType = activityType?.take(40),
            durationMinutes = maxOf(0L, durationMinutes),
            photoKey = photoKey?.take(120),
            photoUri = photoUri?.take(500),
            photoCaption = photoCaption?.take(255),
            showToOwner = showToOwner,
            contactedEmergency = contactedEmergency,
            createdAt = now
        )
        val extraNotifs = if (showToOwner || conditionStatus == "darurat") {
            listOf(
                AppNotification(
                    id = newId("notif"),
                    userId = booking.userId,
                    title = if (conditionStatus == "darurat") "Perhatian Darurat: $petName" else "Update Perawatan: $petName",
                    message = "$title — $description".take(500),
                    readStatus = false,
                    bookingId = booking.id,
                    createdAt = now
                )
            )
        } else emptyList()

        jsonDb.update { snap ->
            snap.copy(
                careLogs = snap.careLogs + careLog,
                notifications = snap.notifications + extraNotifs
            )
        }
    }

    suspend fun saveStaffMember(staff: StaffMember): Result<Unit> = runSafe {
        require(staff.name.trim().isNotEmpty()) { "Nama staf wajib diisi." }
        require(staff.email.trim().contains("@")) { "Email staf tidak valid." }
        val now = System.currentTimeMillis()
        val isCreate = staff.id.isBlank()
        val id = if (isCreate) newId("staff") else staff.id
        val normalized = staff.copy(
            id = id,
            name = staff.name.trim().take(100),
            email = staff.email.trim().take(120),
            position = staff.position.trim().ifBlank { "Perawat Hewan" }.take(80),
            shift = if (staff.shift == "sore") "sore" else "pagi",
            status = if (staff.status == "cuti") "cuti" else "aktif",
            joinedDate = staff.joinedDate.ifBlank { "2026-12-06" }.take(30),
            createdAt = if (isCreate) now else (staff.createdAt ?: now),
            updatedAt = now
        )
        jsonDb.update { snap ->
            val list = if (isCreate) snap.staff + normalized else snap.staff.map { if (it.id == id) normalized else it }
            snap.copy(staff = list)
        }
    }

    suspend fun saveService(service: PetService): Result<Unit> = runSafe {
        require(service.name.trim().isNotEmpty()) { "Nama layanan wajib diisi." }
        val now = System.currentTimeMillis()
        val isCreate = service.id.isBlank()
        val id = if (isCreate) newId("srv") else service.id
        val normalized = service.copy(
            id = id,
            name = service.name.trim().take(100),
            type = if (service.type == "daycare") "daycare" else "hotel",
            description = service.description.trim().take(600),
            basePrice = maxOf(0L, service.basePrice),
            durationInfo = service.durationInfo.ifBlank { "per malam" }.take(50),
            dailyQuota = maxOf(1L, service.dailyQuota),
            facilities = service.facilities.filter { it.isNotBlank() }.take(10),
            photoKey = service.photoKey.ifBlank { "hero" }.take(120),
            createdAt = if (isCreate) now else (service.createdAt ?: now),
            updatedAt = now
        )
        jsonDb.update { snap ->
            val list = if (isCreate) snap.services + normalized else snap.services.map { if (it.id == id) normalized else it }
            snap.copy(services = list)
        }
    }

    suspend fun saveRoom(room: PetRoom): Result<Unit> = runSafe {
        require(room.roomName.trim().isNotEmpty()) { "Nama kamar wajib diisi." }
        val now = System.currentTimeMillis()
        val isCreate = room.id.isBlank()
        val id = if (isCreate) newId("room") else room.id
        val normalized = room.copy(
            id = id,
            roomName = room.roomName.trim().take(100),
            floor = maxOf(1L, room.floor),
            capacity = maxOf(1L, room.capacity),
            facilities = room.facilities.filter { it.isNotBlank() }.take(10),
            pricePerDay = maxOf(0L, room.pricePerDay),
            status = if (room.status == "perawatan") "perawatan" else "aktif",
            speciesAllowed = room.speciesAllowed.ifBlank { "dog,cat" },
            photoKey = room.photoKey.ifBlank { "hero" }.take(120),
            description = room.description.trim().take(500),
            createdAt = if (isCreate) now else (room.createdAt ?: now),
            updatedAt = now
        )
        jsonDb.update { snap ->
            val list = if (isCreate) snap.rooms + normalized else snap.rooms.map { if (it.id == id) normalized else it }
            snap.copy(rooms = list)
        }
    }

    private fun newId(prefix: String): String =
        "${prefix}_${UUID.randomUUID().toString().take(8)}"

    private suspend inline fun runSafe(crossinline block: suspend () -> Unit): Result<Unit> {
        return try {
            block()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend inline fun <T> runSafeWithValue(crossinline block: suspend () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
