package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.model.AppNotification
import com.example.data.model.Booking
import com.example.data.model.BookingDraft
import com.example.data.model.CareLog
import com.example.data.model.EmergencyContact
import com.example.data.model.Payment
import com.example.data.model.Pet
import com.example.data.model.PetRoom
import com.example.data.model.PetService
import com.example.data.model.PortalRole
import com.example.data.model.RoomAvailabilitySlot
import com.example.data.model.StaffMember
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.repository.PetCareRepository
import com.example.data.util.addDaysIsoDate
import com.example.data.util.todayIsoDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PetCareViewModel(
    private val repository: PetCareRepository,
    val currentUserId: String
) : ViewModel() {

    private val initialPortal: PortalRole = run {
        val user = repository.getCurrentUserSnapshot()
        PortalRole.fromWire(user?.role)
    }

    private val _selectedPortal = MutableStateFlow(initialPortal)
    val selectedPortal: StateFlow<PortalRole> = _selectedPortal.asStateFlow()

    private val _bookingDraft = MutableStateFlow(
        BookingDraft(
            checkInDate = todayIsoDate(),
            checkOutDate = addDaysIsoDate(todayIsoDate(), 3)
        )
    )
    val bookingDraft: StateFlow<BookingDraft> = _bookingDraft.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    val isAdminCapable: Boolean get() = repository.isAdminCapable()
    val databaseFilePath: String get() = repository.databaseFilePath

    private fun <T> Flow<T>.toUiStateFlow(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing $label", error)
                emit(UiState.Error(error.localizedMessage ?: "Gagal memuat $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toUiStateFlow("profil pengguna")

    val myPets: StateFlow<UiState<List<Pet>>> =
        repository.observeMyPets(currentUserId).toUiStateFlow("daftar hewan")

    val services: StateFlow<UiState<List<PetService>>> =
        repository.observeServices(includeInactive = isAdminCapable).toUiStateFlow("katalog layanan")

    val rooms: StateFlow<UiState<List<PetRoom>>> =
        repository.observeRooms().toUiStateFlow("daftar kamar")

    val activeRoomSlots: StateFlow<UiState<List<RoomAvailabilitySlot>>> =
        repository.observeActiveRoomSlots().toUiStateFlow("ketersediaan kamar")

    val myBookings: StateFlow<UiState<List<Booking>>> =
        repository.observeMyBookings(currentUserId).toUiStateFlow("riwayat booking")

    val myPayments: StateFlow<UiState<List<Payment>>> =
        repository.observeMyPayments(currentUserId).toUiStateFlow("pembayaran")

    val myCareLogs: StateFlow<UiState<List<CareLog>>> =
        repository.observeMyCareLogs(currentUserId).toUiStateFlow("update perawatan")

    val emergencyContacts: StateFlow<UiState<List<EmergencyContact>>> =
        repository.observeEmergencyContacts(currentUserId).toUiStateFlow("kontak darurat")

    val notifications: StateFlow<UiState<List<AppNotification>>> =
        repository.observeNotifications(currentUserId).toUiStateFlow("notifikasi")

    @OptIn(ExperimentalCoroutinesApi::class)
    val allBookings: StateFlow<UiState<List<Booking>>> = _selectedPortal
        .flatMapLatest { portal ->
            if (portal == PortalRole.ADMIN || portal == PortalRole.STAFF) {
                repository.observeAllBookings()
            } else {
                flowOf(emptyList())
            }
        }
        .toUiStateFlow("semua booking")

    @OptIn(ExperimentalCoroutinesApi::class)
    val allPets: StateFlow<UiState<List<Pet>>> = _selectedPortal
        .flatMapLatest { portal ->
            if (portal == PortalRole.ADMIN || portal == PortalRole.STAFF) {
                repository.observeAllPets()
            } else {
                flowOf(emptyList())
            }
        }
        .toUiStateFlow("semua hewan")

    @OptIn(ExperimentalCoroutinesApi::class)
    val allPayments: StateFlow<UiState<List<Payment>>> = _selectedPortal
        .flatMapLatest { portal ->
            if (portal == PortalRole.ADMIN) {
                repository.observeAllPayments()
            } else {
                flowOf(emptyList())
            }
        }
        .toUiStateFlow("semua pembayaran")

    @OptIn(ExperimentalCoroutinesApi::class)
    val allCareLogs: StateFlow<UiState<List<CareLog>>> = _selectedPortal
        .flatMapLatest { portal ->
            if (portal == PortalRole.ADMIN || portal == PortalRole.STAFF) {
                repository.observeAllCareLogs()
            } else {
                flowOf(emptyList())
            }
        }
        .toUiStateFlow("riwayat perawatan")

    @OptIn(ExperimentalCoroutinesApi::class)
    val allUsers: StateFlow<UiState<List<UserProfile>>> = _selectedPortal
        .flatMapLatest { portal ->
            if (portal == PortalRole.ADMIN) {
                repository.observeAllUsers()
            } else {
                flowOf(emptyList())
            }
        }
        .toUiStateFlow("daftar customer")

    @OptIn(ExperimentalCoroutinesApi::class)
    val staffList: StateFlow<UiState<List<StaffMember>>> = _selectedPortal
        .flatMapLatest { portal ->
            if (portal == PortalRole.ADMIN) {
                repository.observeStaff()
            } else {
                flowOf(emptyList())
            }
        }
        .toUiStateFlow("daftar staf")

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun showMessage(msg: String) {
        _actionMessage.value = msg
    }

    fun startBookingWithService(service: PetService) {
        val defaultIn = todayIsoDate()
        val defaultOut = if (service.type == "daycare") defaultIn else addDaysIsoDate(defaultIn, 3)
        _bookingDraft.update {
            it.copy(
                service = service,
                checkInDate = defaultIn,
                checkOutDate = defaultOut,
                selectedRoom = null
            )
        }
    }

    fun startBookingWithPet(petId: String, service: PetService?) {
        val defaultIn = todayIsoDate()
        val defaultOut = if (service?.type == "daycare") defaultIn else addDaysIsoDate(defaultIn, 3)
        _bookingDraft.update {
            it.copy(
                service = service ?: it.service,
                selectedPetIds = listOf(petId),
                checkInDate = defaultIn,
                checkOutDate = defaultOut,
                selectedRoom = null
            )
        }
    }

    fun toggleDraftPet(petId: String) {
        _bookingDraft.update { draft ->
            val current = draft.selectedPetIds.toMutableList()
            if (petId in current) current.remove(petId) else if (current.size < 5) current.add(petId)
            draft.copy(selectedPetIds = current, selectedRoom = null)
        }
    }

    fun updateDraftDates(checkIn: String, checkOut: String) {
        _bookingDraft.update {
            it.copy(checkInDate = checkIn, checkOutDate = checkOut, selectedRoom = null)
        }
    }

    fun updateDraftNotes(notes: String) {
        _bookingDraft.update { it.copy(notes = notes) }
    }

    fun selectDraftRoom(room: PetRoom?) {
        _bookingDraft.update { it.copy(selectedRoom = room) }
    }

    private fun runAction(
        successMsg: String? = null,
        onSuccess: () -> Unit = {},
        block: suspend () -> Result<Unit>
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = block()
            _isBusy.value = false
            result.onSuccess {
                if (successMsg != null) _actionMessage.value = successMsg
                onSuccess()
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Terjadi kesalahan."
            }
        }
    }

    fun savePet(pet: Pet, onSaved: () -> Unit) {
        val ownerName = (userProfile.value as? UiState.Success)?.data?.name ?: "Pemilik"
        runAction("Data hewan berhasil disimpan", onSaved) {
            repository.savePet(pet, ownerName)
        }
    }

    fun deletePet(petId: String, onDeleted: () -> Unit) {
        runAction("Data hewan dihapus", onDeleted) {
            repository.deletePet(petId)
        }
    }

    fun verifyPetVaccine(petId: String, verified: Boolean) {
        runAction(if (verified) "Vaksinasi diverifikasi" else "Verifikasi vaksinasi dibatalkan") {
            repository.verifyPetVaccine(petId, verified)
        }
    }

    fun updateProfile(name: String, phone: String, photoKey: String, photoUri: String?, onDone: () -> Unit = {}) {
        runAction("Profil diperbarui", onDone) {
            repository.updateUserProfile(name, phone, photoKey, photoUri)
        }
    }

    fun saveEmergencyContact(contact: EmergencyContact, onDone: () -> Unit = {}) {
        runAction("Kontak darurat disimpan", onDone) {
            repository.saveEmergencyContact(contact)
        }
    }

    fun deleteEmergencyContact(contactId: String) {
        runAction("Kontak darurat dihapus") {
            repository.deleteEmergencyContact(contactId)
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    fun submitBooking(onCreated: (String) -> Unit) {
        val draft = _bookingDraft.value
        val service = draft.service ?: run {
            _actionMessage.value = "Pilih layanan terlebih dahulu."
            return
        }
        val allMyPets = (myPets.value as? UiState.Success)?.data.orEmpty()
        val chosenPets = allMyPets.filter { it.id in draft.selectedPetIds }
        val customerName = (userProfile.value as? UiState.Success)?.data?.name ?: "Customer"

        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createBookingWithSlot(
                customerName = customerName,
                service = service,
                pets = chosenPets,
                room = draft.selectedRoom,
                checkInDate = draft.checkInDate,
                checkOutDate = draft.checkOutDate,
                notes = draft.notes
            )
            _isBusy.value = false
            res.onSuccess { bookingId ->
                _actionMessage.value = "Pemesanan dibuat! Lanjutkan ke pembayaran."
                onCreated(bookingId)
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Gagal membuat booking."
            }
        }
    }

    fun cancelBooking(bookingId: String) {
        runAction("Booking dibatalkan") {
            repository.cancelBooking(bookingId)
        }
    }

    fun submitPaymentProof(booking: Booking, proofUri: String, proofNote: String, onDone: () -> Unit) {
        runAction("Bukti transfer dikirim. Menunggu verifikasi Admin.", onDone) {
            repository.submitPaymentProof(booking, proofUri, proofNote)
        }
    }

    fun verifyOrRejectPayment(payment: Payment, approve: Boolean) {
        runAction(if (approve) "Pembayaran diverifikasi & booking dikonfirmasi" else "Pembayaran ditolak") {
            repository.verifyOrRejectPayment(payment, approve)
        }
    }

    fun checkInBooking(
        booking: Booking,
        physicalOk: Boolean,
        vaccineOk: Boolean,
        belongingsOk: Boolean,
        notes: String,
        onDone: () -> Unit
    ) {
        runAction("Check-in berhasil dicatat", onDone) {
            repository.checkInBooking(booking, physicalOk, vaccineOk, belongingsOk, notes)
        }
    }

    fun checkOutBooking(booking: Booking, onDone: () -> Unit = {}) {
        runAction("Check-out berhasil dicatat", onDone) {
            repository.checkOutBooking(booking)
        }
    }

    fun addCareLog(
        booking: Booking,
        petId: String,
        petName: String,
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
        contactedEmergency: Boolean = false,
        onDone: () -> Unit
    ) {
        val staffName = (userProfile.value as? UiState.Success)?.data?.name ?: "Staf PetCare"
        runAction("Catatan perawatan tersimpan", onDone) {
            repository.addCareLog(
                booking = booking,
                petId = petId,
                petName = petName,
                staffName = staffName,
                logType = logType,
                title = title,
                description = description,
                conditionStatus = conditionStatus,
                mealTime = mealTime,
                foodType = foodType,
                portion = portion,
                eatenStatus = eatenStatus,
                activityType = activityType,
                durationMinutes = durationMinutes,
                photoKey = photoKey,
                photoUri = photoUri,
                photoCaption = photoCaption,
                showToOwner = showToOwner,
                contactedEmergency = contactedEmergency
            )
        }
    }

    fun saveStaffMember(staff: StaffMember, onDone: () -> Unit) {
        runAction("Data staf disimpan", onDone) {
            repository.saveStaffMember(staff)
        }
    }

    fun saveService(service: PetService, onDone: () -> Unit) {
        runAction("Layanan disimpan", onDone) {
            repository.saveService(service)
        }
    }

    fun saveRoom(room: PetRoom, onDone: () -> Unit) {
        runAction("Data kamar disimpan", onDone) {
            repository.saveRoom(room)
        }
    }

    companion object {
        private const val TAG = "PetCareVM"
        private const val STOP_TIMEOUT_MILLIS = 5000L

        fun factory(currentUserId: String) = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                PetCareViewModel(PetCareRepository(app, currentUserId), currentUserId)
            }
        }
    }
}
