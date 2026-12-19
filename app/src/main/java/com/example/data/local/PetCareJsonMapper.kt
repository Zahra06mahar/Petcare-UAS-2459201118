package com.example.data.local

import com.example.data.model.AppNotification
import com.example.data.model.Booking
import com.example.data.model.CareLog
import com.example.data.model.EmergencyContact
import com.example.data.model.Payment
import com.example.data.model.Pet
import com.example.data.model.PetRoom
import com.example.data.model.PetService
import com.example.data.model.RoomAvailabilitySlot
import com.example.data.model.StaffMember
import com.example.data.model.UserProfile
import org.json.JSONArray
import org.json.JSONObject

data class PetCareDatabaseSnapshot(
    val users: List<UserProfile> = emptyList(),
    val staff: List<StaffMember> = emptyList(),
    val services: List<PetService> = emptyList(),
    val rooms: List<PetRoom> = emptyList(),
    val pets: List<Pet> = emptyList(),
    val emergencyContacts: List<EmergencyContact> = emptyList(),
    val bookings: List<Booking> = emptyList(),
    val roomAvailability: List<RoomAvailabilitySlot> = emptyList(),
    val payments: List<Payment> = emptyList(),
    val careLogs: List<CareLog> = emptyList(),
    val notifications: List<AppNotification> = emptyList()
)

internal object PetCareJsonMapper {
    fun fromJsonString(rawJson: String): PetCareDatabaseSnapshot {
        val root = JSONObject(rawJson)
        return PetCareDatabaseSnapshot(
            users = root.optJSONArray("users").mapObjects(::parseUser),
            staff = root.optJSONArray("staff").mapObjects(::parseStaff),
            services = root.optJSONArray("services").mapObjects(::parseService),
            rooms = root.optJSONArray("rooms").mapObjects(::parseRoom),
            pets = root.optJSONArray("pets").mapObjects(::parsePet),
            emergencyContacts = root.optJSONArray("emergency_contacts").mapObjects(::parseEmergencyContact),
            bookings = root.optJSONArray("bookings").mapObjects(::parseBooking),
            roomAvailability = root.optJSONArray("room_availability").mapObjects(::parseRoomSlot),
            payments = root.optJSONArray("payments").mapObjects(::parsePayment),
            careLogs = root.optJSONArray("care_logs").mapObjects(::parseCareLog),
            notifications = root.optJSONArray("notifications").mapObjects(::parseNotification)
        )
    }

    fun toJsonString(snapshot: PetCareDatabaseSnapshot): String {
        val root = JSONObject()
        root.put("users", snapshot.users.toJsonArray(::userToJson))
        root.put("staff", snapshot.staff.toJsonArray(::staffToJson))
        root.put("services", snapshot.services.toJsonArray(::serviceToJson))
        root.put("rooms", snapshot.rooms.toJsonArray(::roomToJson))
        root.put("pets", snapshot.pets.toJsonArray(::petToJson))
        root.put("emergency_contacts", snapshot.emergencyContacts.toJsonArray(::contactToJson))
        root.put("bookings", snapshot.bookings.toJsonArray(::bookingToJson))
        root.put("room_availability", snapshot.roomAvailability.toJsonArray(::slotToJson))
        root.put("payments", snapshot.payments.toJsonArray(::paymentToJson))
        root.put("care_logs", snapshot.careLogs.toJsonArray(::careLogToJson))
        root.put("notifications", snapshot.notifications.toJsonArray(::notificationToJson))
        return root.toString(2)
    }

    private fun parseUser(o: JSONObject) = UserProfile(
        id = o.optString("id"),
        userId = o.optString("userId", o.optString("id")),
        name = o.optString("name"),
        email = o.optString("email"),
        password = o.optString("password"),
        phone = o.optString("phone"),
        photoKey = o.optString("photoKey", "cat_mochi"),
        photoUri = o.optNullableString("photoUri"),
        role = o.optString("role", "customer"),
        activePortal = o.optString("activePortal", o.optString("role", "customer")),
        createdAt = o.optNullableLong("createdAt"),
        updatedAt = o.optNullableLong("updatedAt")
    )

    private fun userToJson(u: UserProfile) = JSONObject().apply {
        put("id", u.id)
        put("userId", u.userId)
        put("name", u.name)
        put("email", u.email)
        put("password", u.password)
        put("phone", u.phone)
        put("photoKey", u.photoKey)
        putNullable("photoUri", u.photoUri)
        put("role", u.role)
        put("activePortal", u.activePortal)
        putNullable("createdAt", u.createdAt)
        putNullable("updatedAt", u.updatedAt)
    }

    private fun parseStaff(o: JSONObject) = StaffMember(
        id = o.optString("id"),
        staffUid = o.optNullableString("staffUid"),
        name = o.optString("name"),
        email = o.optString("email"),
        position = o.optString("position"),
        shift = o.optString("shift", "pagi"),
        status = o.optString("status", "aktif"),
        joinedDate = o.optString("joinedDate"),
        createdAt = o.optNullableLong("createdAt"),
        updatedAt = o.optNullableLong("updatedAt")
    )

    private fun staffToJson(s: StaffMember) = JSONObject().apply {
        put("id", s.id)
        putNullable("staffUid", s.staffUid)
        put("name", s.name)
        put("email", s.email)
        put("position", s.position)
        put("shift", s.shift)
        put("status", s.status)
        put("joinedDate", s.joinedDate)
        putNullable("createdAt", s.createdAt)
        putNullable("updatedAt", s.updatedAt)
    }

    private fun parseService(o: JSONObject) = PetService(
        id = o.optString("id"),
        name = o.optString("name"),
        type = o.optString("type", "hotel"),
        description = o.optString("description"),
        basePrice = o.optLong("basePrice", 0L),
        durationInfo = o.optString("durationInfo", "per malam"),
        dailyQuota = o.optLong("dailyQuota", 10L),
        facilities = o.optJSONArray("facilities").toStringList(),
        photoKey = o.optString("photoKey", "hero"),
        activeService = o.optBoolean("activeService", true),
        createdAt = o.optNullableLong("createdAt"),
        updatedAt = o.optNullableLong("updatedAt")
    )

    private fun serviceToJson(s: PetService) = JSONObject().apply {
        put("id", s.id)
        put("name", s.name)
        put("type", s.type)
        put("description", s.description)
        put("basePrice", s.basePrice)
        put("durationInfo", s.durationInfo)
        put("dailyQuota", s.dailyQuota)
        put("facilities", JSONArray(s.facilities))
        put("photoKey", s.photoKey)
        put("activeService", s.activeService)
        putNullable("createdAt", s.createdAt)
        putNullable("updatedAt", s.updatedAt)
    }

    private fun parseRoom(o: JSONObject) = PetRoom(
        id = o.optString("id"),
        roomName = o.optString("roomName"),
        floor = o.optLong("floor", 1L),
        capacity = o.optLong("capacity", 1L),
        facilities = o.optJSONArray("facilities").toStringList(),
        pricePerDay = o.optLong("pricePerDay", 0L),
        status = o.optString("status", "aktif"),
        speciesAllowed = o.optString("speciesAllowed", "dog,cat"),
        photoKey = o.optString("photoKey", "hero"),
        description = o.optString("description"),
        createdAt = o.optNullableLong("createdAt"),
        updatedAt = o.optNullableLong("updatedAt")
    )

    private fun roomToJson(r: PetRoom) = JSONObject().apply {
        put("id", r.id)
        put("roomName", r.roomName)
        put("floor", r.floor)
        put("capacity", r.capacity)
        put("facilities", JSONArray(r.facilities))
        put("pricePerDay", r.pricePerDay)
        put("status", r.status)
        put("speciesAllowed", r.speciesAllowed)
        put("photoKey", r.photoKey)
        put("description", r.description)
        putNullable("createdAt", r.createdAt)
        putNullable("updatedAt", r.updatedAt)
    }

    private fun parsePet(o: JSONObject) = Pet(
        id = o.optString("id"),
        userId = o.optString("userId"),
        ownerName = o.optString("ownerName"),
        name = o.optString("name"),
        species = o.optString("species", "cat"),
        breed = o.optString("breed"),
        ageLabel = o.optString("ageLabel"),
        birthDate = o.optString("birthDate"),
        gender = o.optString("gender", "F"),
        weightKg = o.optDouble("weightKg", 1.0),
        photoKey = o.optString("photoKey", "cat_mochi"),
        photoUri = o.optNullableString("photoUri"),
        allergies = o.optString("allergies", "Tidak ada"),
        specialNeeds = o.optString("specialNeeds", "Tidak ada"),
        medicalNotes = o.optString("medicalNotes"),
        vaccineName = o.optString("vaccineName"),
        vaccinatedAt = o.optString("vaccinatedAt"),
        vaccineValidUntil = o.optString("vaccineValidUntil"),
        vaccineVerified = o.optBoolean("vaccineVerified", false),
        createdAt = o.optNullableLong("createdAt"),
        updatedAt = o.optNullableLong("updatedAt")
    )

    private fun petToJson(p: Pet) = JSONObject().apply {
        put("id", p.id)
        put("userId", p.userId)
        put("ownerName", p.ownerName)
        put("name", p.name)
        put("species", p.species)
        put("breed", p.breed)
        put("ageLabel", p.ageLabel)
        put("birthDate", p.birthDate)
        put("gender", p.gender)
        put("weightKg", p.weightKg)
        put("photoKey", p.photoKey)
        putNullable("photoUri", p.photoUri)
        put("allergies", p.allergies)
        put("specialNeeds", p.specialNeeds)
        put("medicalNotes", p.medicalNotes)
        put("vaccineName", p.vaccineName)
        put("vaccinatedAt", p.vaccinatedAt)
        put("vaccineValidUntil", p.vaccineValidUntil)
        put("vaccineVerified", p.vaccineVerified)
        putNullable("createdAt", p.createdAt)
        putNullable("updatedAt", p.updatedAt)
    }

    private fun parseEmergencyContact(o: JSONObject) = EmergencyContact(
        id = o.optString("id"),
        userId = o.optString("userId"),
        name = o.optString("name"),
        relationship = o.optString("relationship"),
        phone = o.optString("phone"),
        primaryContact = o.optBoolean("primaryContact", false),
        createdAt = o.optNullableLong("createdAt"),
        updatedAt = o.optNullableLong("updatedAt")
    )

    private fun contactToJson(c: EmergencyContact) = JSONObject().apply {
        put("id", c.id)
        put("userId", c.userId)
        put("name", c.name)
        put("relationship", c.relationship)
        put("phone", c.phone)
        put("primaryContact", c.primaryContact)
        putNullable("createdAt", c.createdAt)
        putNullable("updatedAt", c.updatedAt)
    }

    private fun parseBooking(o: JSONObject) = Booking(
        id = o.optString("id"),
        bookingCode = o.optString("bookingCode"),
        userId = o.optString("userId"),
        customerName = o.optString("customerName"),
        serviceId = o.optString("serviceId"),
        serviceName = o.optString("serviceName"),
        serviceType = o.optString("serviceType", "hotel"),
        roomId = o.optNullableString("roomId"),
        roomName = o.optNullableString("roomName"),
        petIds = o.optJSONArray("petIds").toStringList(),
        petNames = o.optJSONArray("petNames").toStringList(),
        petSpecies = o.optJSONArray("petSpecies").toStringList(),
        checkInDate = o.optString("checkInDate"),
        checkOutDate = o.optString("checkOutDate"),
        durationDays = o.optLong("durationDays", 1L),
        totalPrice = o.optLong("totalPrice", 0L),
        notes = o.optString("notes"),
        status = o.optString("status", "menunggu_pembayaran"),
        checkInPhysicalOk = o.optBoolean("checkInPhysicalOk", false),
        checkInVaccineOk = o.optBoolean("checkInVaccineOk", false),
        checkInBelongingsOk = o.optBoolean("checkInBelongingsOk", false),
        checkInNotes = o.optString("checkInNotes"),
        checkedInAt = o.optNullableLong("checkedInAt"),
        checkedOutAt = o.optNullableLong("checkedOutAt"),
        createdAt = o.optNullableLong("createdAt"),
        updatedAt = o.optNullableLong("updatedAt")
    )

    private fun bookingToJson(b: Booking) = JSONObject().apply {
        put("id", b.id)
        put("bookingCode", b.bookingCode)
        put("userId", b.userId)
        put("customerName", b.customerName)
        put("serviceId", b.serviceId)
        put("serviceName", b.serviceName)
        put("serviceType", b.serviceType)
        putNullable("roomId", b.roomId)
        putNullable("roomName", b.roomName)
        put("petIds", JSONArray(b.petIds))
        put("petNames", JSONArray(b.petNames))
        put("petSpecies", JSONArray(b.petSpecies))
        put("checkInDate", b.checkInDate)
        put("checkOutDate", b.checkOutDate)
        put("durationDays", b.durationDays)
        put("totalPrice", b.totalPrice)
        put("notes", b.notes)
        put("status", b.status)
        put("checkInPhysicalOk", b.checkInPhysicalOk)
        put("checkInVaccineOk", b.checkInVaccineOk)
        put("checkInBelongingsOk", b.checkInBelongingsOk)
        put("checkInNotes", b.checkInNotes)
        putNullable("checkedInAt", b.checkedInAt)
        putNullable("checkedOutAt", b.checkedOutAt)
        putNullable("createdAt", b.createdAt)
        putNullable("updatedAt", b.updatedAt)
    }

    private fun parseRoomSlot(o: JSONObject) = RoomAvailabilitySlot(
        id = o.optString("id"),
        bookingId = o.optString("bookingId"),
        userId = o.optString("userId"),
        roomId = o.optNullableString("roomId"),
        serviceId = o.optString("serviceId"),
        serviceType = o.optString("serviceType", "hotel"),
        checkInDate = o.optString("checkInDate"),
        checkOutDate = o.optString("checkOutDate"),
        activeSlot = o.optBoolean("activeSlot", true),
        createdAt = o.optNullableLong("createdAt"),
        updatedAt = o.optNullableLong("updatedAt")
    )

    private fun slotToJson(s: RoomAvailabilitySlot) = JSONObject().apply {
        put("id", s.id)
        put("bookingId", s.bookingId)
        put("userId", s.userId)
        putNullable("roomId", s.roomId)
        put("serviceId", s.serviceId)
        put("serviceType", s.serviceType)
        put("checkInDate", s.checkInDate)
        put("checkOutDate", s.checkOutDate)
        put("activeSlot", s.activeSlot)
        putNullable("createdAt", s.createdAt)
        putNullable("updatedAt", s.updatedAt)
    }

    private fun parsePayment(o: JSONObject) = Payment(
        id = o.optString("id"),
        bookingId = o.optString("bookingId"),
        bookingCode = o.optString("bookingCode"),
        userId = o.optString("userId"),
        customerName = o.optString("customerName"),
        amount = o.optLong("amount", 0L),
        bankName = o.optString("bankName", "Bank BCA"),
        accountNumber = o.optString("accountNumber", "1234567890"),
        accountHolder = o.optString("accountHolder", "PetCare Indonesia"),
        proofUri = o.optString("proofUri"),
        proofNote = o.optString("proofNote"),
        status = o.optString("status", "menunggu"),
        verifiedBy = o.optNullableString("verifiedBy"),
        verifiedAt = o.optNullableLong("verifiedAt"),
        createdAt = o.optNullableLong("createdAt"),
        updatedAt = o.optNullableLong("updatedAt")
    )

    private fun paymentToJson(p: Payment) = JSONObject().apply {
        put("id", p.id)
        put("bookingId", p.bookingId)
        put("bookingCode", p.bookingCode)
        put("userId", p.userId)
        put("customerName", p.customerName)
        put("amount", p.amount)
        put("bankName", p.bankName)
        put("accountNumber", p.accountNumber)
        put("accountHolder", p.accountHolder)
        put("proofUri", p.proofUri)
        put("proofNote", p.proofNote)
        put("status", p.status)
        putNullable("verifiedBy", p.verifiedBy)
        putNullable("verifiedAt", p.verifiedAt)
        putNullable("createdAt", p.createdAt)
        putNullable("updatedAt", p.updatedAt)
    }

    private fun parseCareLog(o: JSONObject) = CareLog(
        id = o.optString("id"),
        bookingId = o.optString("bookingId"),
        userId = o.optString("userId"),
        petId = o.optString("petId"),
        petName = o.optString("petName"),
        roomName = o.optString("roomName"),
        staffId = o.optString("staffId"),
        staffName = o.optString("staffName"),
        logType = o.optString("logType", "makan"),
        title = o.optString("title"),
        description = o.optString("description"),
        conditionStatus = o.optString("conditionStatus", "sehat"),
        mealTime = o.optNullableString("mealTime"),
        foodType = o.optNullableString("foodType"),
        portion = o.optNullableString("portion"),
        eatenStatus = o.optNullableString("eatenStatus"),
        activityType = o.optNullableString("activityType"),
        durationMinutes = o.optLong("durationMinutes", 0L),
        photoKey = o.optNullableString("photoKey"),
        photoUri = o.optNullableString("photoUri"),
        photoCaption = o.optNullableString("photoCaption"),
        showToOwner = o.optBoolean("showToOwner", true),
        contactedEmergency = o.optBoolean("contactedEmergency", false),
        createdAt = o.optNullableLong("createdAt")
    )

    private fun careLogToJson(c: CareLog) = JSONObject().apply {
        put("id", c.id)
        put("bookingId", c.bookingId)
        put("userId", c.userId)
        put("petId", c.petId)
        put("petName", c.petName)
        put("roomName", c.roomName)
        put("staffId", c.staffId)
        put("staffName", c.staffName)
        put("logType", c.logType)
        put("title", c.title)
        put("description", c.description)
        put("conditionStatus", c.conditionStatus)
        putNullable("mealTime", c.mealTime)
        putNullable("foodType", c.foodType)
        putNullable("portion", c.portion)
        putNullable("eatenStatus", c.eatenStatus)
        putNullable("activityType", c.activityType)
        put("durationMinutes", c.durationMinutes)
        putNullable("photoKey", c.photoKey)
        putNullable("photoUri", c.photoUri)
        putNullable("photoCaption", c.photoCaption)
        put("showToOwner", c.showToOwner)
        put("contactedEmergency", c.contactedEmergency)
        putNullable("createdAt", c.createdAt)
    }

    private fun parseNotification(o: JSONObject) = AppNotification(
        id = o.optString("id"),
        userId = o.optString("userId"),
        title = o.optString("title"),
        message = o.optString("message"),
        readStatus = o.optBoolean("readStatus", false),
        bookingId = o.optNullableString("bookingId"),
        createdAt = o.optNullableLong("createdAt")
    )

    private fun notificationToJson(n: AppNotification) = JSONObject().apply {
        put("id", n.id)
        put("userId", n.userId)
        put("title", n.title)
        put("message", n.message)
        put("readStatus", n.readStatus)
        putNullable("bookingId", n.bookingId)
        putNullable("createdAt", n.createdAt)
    }
}

private inline fun <T> JSONArray?.mapObjects(mapper: (JSONObject) -> T): List<T> {
    if (this == null) return emptyList()
    return buildList(length()) {
        for (i in 0 until length()) {
            val obj = optJSONObject(i)
            if (obj != null) add(mapper(obj))
        }
    }
}

private inline fun <T> List<T>.toJsonArray(mapper: (T) -> JSONObject): JSONArray {
    val array = JSONArray()
    for (item in this) {
        array.put(mapper(item))
    }
    return array
}

private fun JSONArray?.toStringList(): List<String> {
    if (this == null) return emptyList()
    return buildList(length()) {
        for (i in 0 until length()) {
            val v = optString(i, "")
            if (v.isNotBlank()) add(v)
        }
    }
}

private fun JSONObject.optNullableString(key: String): String? {
    if (!has(key) || isNull(key)) return null
    val s = optString(key, "")
    return s.takeIf { it.isNotBlank() && it != "null" }
}

private fun JSONObject.optNullableLong(key: String): Long? {
    if (!has(key) || isNull(key)) return null
    return optLong(key)
}

private fun JSONObject.putNullable(key: String, value: Any?) {
    if (value == null) put(key, JSONObject.NULL) else put(key, value)
}
