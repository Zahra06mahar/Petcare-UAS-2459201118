package com.example.data.model

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class PortalRole(val wireValue: String, val label: String) {
    CUSTOMER("customer", "Customer"),
    ADMIN("admin", "Admin"),
    STAFF("staff", "Pet Care Staff");

    companion object {
        fun fromWire(raw: String?): PortalRole {
            val normalized = raw?.trim()?.lowercase()
            return entries.firstOrNull { it.wireValue == normalized } ?: CUSTOMER
        }
    }
}

data class UserProfile(
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val phone: String = "",
    val photoKey: String = "cat_mochi",
    val photoUri: String? = null,
    val role: String = "customer",
    val activePortal: String = "customer",
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)

data class EmergencyContact(
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val relationship: String = "",
    val phone: String = "",
    val primaryContact: Boolean = false,
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)

data class AppNotification(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val readStatus: Boolean = false,
    val bookingId: String? = null,
    val createdAt: Long? = null
)

data class StaffMember(
    val id: String = "",
    val staffUid: String? = null,
    val name: String = "",
    val email: String = "",
    val position: String = "",
    val shift: String = "pagi",
    val status: String = "aktif",
    val joinedDate: String = "",
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)

data class PetService(
    val id: String = "",
    val name: String = "",
    val type: String = "hotel", // "hotel" | "daycare"
    val description: String = "",
    val basePrice: Long = 0L,
    val durationInfo: String = "per malam",
    val dailyQuota: Long = 10L,
    val facilities: List<String> = emptyList(),
    val photoKey: String = "hero",
    val activeService: Boolean = true,
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)

data class PetRoom(
    val id: String = "",
    val roomName: String = "",
    val floor: Long = 1L,
    val capacity: Long = 1L,
    val facilities: List<String> = emptyList(),
    val pricePerDay: Long = 0L,
    val status: String = "aktif", // "aktif" | "perawatan"
    val speciesAllowed: String = "dog,cat", // "dog" | "cat" | "dog,cat"
    val photoKey: String = "hero",
    val description: String = "",
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)

data class RoomAvailabilitySlot(
    val id: String = "",
    val bookingId: String = "",
    val userId: String = "",
    val roomId: String? = null,
    val serviceId: String = "",
    val serviceType: String = "hotel",
    val checkInDate: String = "",
    val checkOutDate: String = "",
    val activeSlot: Boolean = true,
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)

data class Pet(
    val id: String = "",
    val userId: String = "",
    val ownerName: String = "",
    val name: String = "",
    val species: String = "cat", // "cat" | "dog"
    val breed: String = "",
    val ageLabel: String = "",
    val birthDate: String = "",
    val gender: String = "F", // "M" | "F"
    val weightKg: Double = 1.0,
    val photoKey: String = "cat_mochi",
    val photoUri: String? = null,
    val allergies: String = "-",
    val specialNeeds: String = "-",
    val medicalNotes: String = "",
    val vaccineName: String = "",
    val vaccinatedAt: String = "",
    val vaccineValidUntil: String = "",
    val vaccineVerified: Boolean = false,
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)

data class Booking(
    val id: String = "",
    val bookingCode: String = "",
    val userId: String = "",
    val customerName: String = "",
    val serviceId: String = "",
    val serviceName: String = "",
    val serviceType: String = "hotel",
    val roomId: String? = null,
    val roomName: String? = null,
    val petIds: List<String> = emptyList(),
    val petNames: List<String> = emptyList(),
    val petSpecies: List<String> = emptyList(),
    val checkInDate: String = "",
    val checkOutDate: String = "",
    val durationDays: Long = 1L,
    val totalPrice: Long = 0L,
    val notes: String = "",
    val status: String = "menunggu_pembayaran",
    val checkInPhysicalOk: Boolean = false,
    val checkInVaccineOk: Boolean = false,
    val checkInBelongingsOk: Boolean = false,
    val checkInNotes: String = "",
    val checkedInAt: Long? = null,
    val checkedOutAt: Long? = null,
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)

data class Payment(
    val id: String = "",
    val bookingId: String = "",
    val bookingCode: String = "",
    val userId: String = "",
    val customerName: String = "",
    val amount: Long = 0L,
    val bankName: String = "Bank BCA",
    val accountNumber: String = "1234567890",
    val accountHolder: String = "PetCare Indonesia",
    val proofUri: String = "",
    val proofNote: String = "",
    val status: String = "menunggu", // "menunggu" | "valid" | "ditolak"
    val verifiedBy: String? = null,
    val verifiedAt: Long? = null,
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)

data class CareLog(
    val id: String = "",
    val bookingId: String = "",
    val userId: String = "",
    val petId: String = "",
    val petName: String = "",
    val roomName: String = "",
    val staffId: String = "",
    val staffName: String = "",
    val logType: String = "makan", // "makan" | "aktivitas" | "kondisi" | "darurat" | "foto"
    val title: String = "",
    val description: String = "",
    val conditionStatus: String = "sehat", // "sehat" | "perhatian" | "darurat"
    val mealTime: String? = null,
    val foodType: String? = null,
    val portion: String? = null,
    val eatenStatus: String? = null,
    val activityType: String? = null,
    val durationMinutes: Long = 0L,
    val photoKey: String? = null,
    val photoUri: String? = null,
    val photoCaption: String? = null,
    val showToOwner: Boolean = true,
    val contactedEmergency: Boolean = false,
    val createdAt: Long? = null
)

data class BookingDraft(
    val service: PetService? = null,
    val selectedPetIds: List<String> = emptyList(),
    val checkInDate: String = "",
    val checkOutDate: String = "",
    val selectedRoom: PetRoom? = null,
    val notes: String = ""
)
