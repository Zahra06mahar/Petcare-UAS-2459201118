package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Booking
import com.example.data.model.Payment
import com.example.data.model.Pet
import com.example.data.model.PetRoom
import com.example.data.model.PetService
import com.example.data.model.PortalRole
import com.example.data.model.RoomAvailabilitySlot
import com.example.data.model.StaffMember
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.util.formatDateRange
import com.example.data.util.formatRupiah
import com.example.data.util.todayIsoDate
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.FilterChipRow
import com.example.ui.components.PeachCard
import com.example.ui.components.PeachOutlinedButton
import com.example.ui.components.PeachPrimaryButton
import com.example.ui.components.PeachTopBar
import com.example.ui.components.PetCareLogoBadge
import com.example.ui.components.PetCarePhoto
import com.example.ui.components.StatMiniCard
import com.example.ui.components.StatusBadge
import com.example.ui.screens.customer.PeachFormField
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.PeachLight
import com.example.ui.theme.PeachPrimary
import com.example.ui.theme.PeachPrimaryDark
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmCream

@Composable
fun AdminDashboardScreen(
    bookingsState: UiState<List<Booking>>,
    paymentsState: UiState<List<Payment>>,
    roomsState: UiState<List<PetRoom>>,
    slotsState: UiState<List<RoomAvailabilitySlot>>,
    onOpenPayments: () -> Unit,
    onOpenPaymentForBooking: (String) -> Unit,
    onOpenCheckInOut: () -> Unit,
    onOpenCheckInOutForBooking: (mode: String, bookingId: String) -> Unit,
    onOpenRooms: () -> Unit,
    onOpenStaff: () -> Unit,
    onOpenServices: () -> Unit,
    onOpenCustomers: () -> Unit,
    onOpenPets: () -> Unit
) {
    val bookings = (bookingsState as? UiState.Success)?.data.orEmpty()
    val payments = (paymentsState as? UiState.Success)?.data.orEmpty()
    val rooms = (roomsState as? UiState.Success)?.data.orEmpty()
    val slots = (slotsState as? UiState.Success)?.data.orEmpty()
    val today = remember { todayIsoDate() }
    var selectedBookingId by remember { mutableStateOf<String?>(null) }
    val selectedBooking = bookings.firstOrNull { it.id == selectedBookingId }

    if (selectedBooking != null) {
        AlertDialog(
            onDismissRequest = { selectedBookingId = null },
            title = { Text("${selectedBooking.bookingCode} • ${selectedBooking.customerName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(status = selectedBooking.status)
                    Text("Layanan: ${selectedBooking.serviceName}", style = MaterialTheme.typography.bodyMedium)
                    Text("Kamar: ${selectedBooking.roomName ?: "Daycare"}", style = MaterialTheme.typography.bodySmall)
                    Text("Hewan: ${selectedBooking.petNames.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        "Tanggal: ${formatDateRange(selectedBooking.checkInDate, selectedBooking.checkOutDate)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "Total: ${formatRupiah(selectedBooking.totalPrice)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = PeachPrimaryDark
                    )
                    if (selectedBooking.notes.isNotBlank()) {
                        Text("Catatan: ${selectedBooking.notes}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                when (selectedBooking.status) {
                    "menunggu_verifikasi" -> TextButton(onClick = {
                        val code = selectedBooking.bookingCode
                        selectedBookingId = null
                        onOpenPaymentForBooking(code)
                    }) { Text("Verifikasi Pembayaran") }
                    "dikonfirmasi" -> TextButton(onClick = {
                        val id = selectedBooking.id
                        selectedBookingId = null
                        onOpenCheckInOutForBooking("checkin", id)
                    }) { Text("Proses Check-in") }
                    "check_in" -> TextButton(onClick = {
                        val id = selectedBooking.id
                        selectedBookingId = null
                        onOpenCheckInOutForBooking("checkout", id)
                    }) { Text("Proses Check-out") }
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedBookingId = null }) { Text("Tutup") }
            }
        )
    }

    val checkInTodayCount = bookings.count { it.checkInDate == today && it.status in listOf("dikonfirmasi", "check_in") }
    val pendingPaymentCount = payments.count { it.status == "menunggu" }
    val activeCheckedInCount = bookings.count { it.status == "check_in" }
    val occupiedRoomsCount = slots.mapNotNull { it.roomId }.distinct().size

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        item {
            Column {
                PetCareLogoBadge(darkText = true)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Dashboard Pengelola", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
            }
        }

        if (pendingPaymentCount > 0) {
            item {
                PeachCard(containerColor = PeachLight, onClick = onOpenPayments) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = PeachPrimaryDark)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "$pendingPaymentCount pembayaran menunggu verifikasi",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text("Ketuk untuk memeriksa bukti transfer", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StatMiniCard(value = checkInTodayCount.toString(), label = "Check-in Hari Ini", highlighted = true, modifier = Modifier.weight(1f))
                    StatMiniCard(value = "$occupiedRoomsCount/${rooms.size}", label = "Kamar Terisi", modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StatMiniCard(value = pendingPaymentCount.toString(), label = "Perlu Verifikasi", modifier = Modifier.weight(1f))
                    StatMiniCard(value = activeCheckedInCount.toString(), label = "Sedang Dititipkan", modifier = Modifier.weight(1f))
                }
            }
        }

        item {
            Text("Manajemen Cepat", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    PeachOutlinedButton(text = "Kamar", onClick = onOpenRooms, modifier = Modifier.weight(1f), testTag = "admin_menu_rooms")
                    PeachOutlinedButton(text = "Layanan", onClick = onOpenServices, modifier = Modifier.weight(1f), testTag = "admin_menu_services")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    PeachOutlinedButton(text = "Staf", onClick = onOpenStaff, modifier = Modifier.weight(1f), testTag = "admin_menu_staff")
                    PeachOutlinedButton(text = "Check-in/out", onClick = onOpenCheckInOut, modifier = Modifier.weight(1f), testTag = "admin_menu_checkin")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    PeachOutlinedButton(text = "Customer", onClick = onOpenCustomers, modifier = Modifier.weight(1f), testTag = "admin_menu_customers")
                    PeachOutlinedButton(text = "Data Hewan", onClick = onOpenPets, modifier = Modifier.weight(1f), testTag = "admin_menu_pets")
                }
            }
        }

        item {
            Text("Antrean Booking Terbaru", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }
        items(bookings.take(5), key = { it.id }) { booking ->
            PeachCard(onClick = { selectedBookingId = booking.id }) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(14.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${booking.bookingCode} • ${booking.customerName}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text(
                            "${booking.petNames.joinToString(", ")} • ${formatDateRange(booking.checkInDate, booking.checkOutDate)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    StatusBadge(status = booking.status)
                }
            }
        }
    }
}

@Composable
fun AdminCustomersScreen(
    usersState: UiState<List<UserProfile>>,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var roleFilter by remember { mutableStateOf("customer") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(title = "Manajemen Customer", onBack = onBack)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            placeholder = { Text("Cari nama atau email") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PeachPrimary,
                unfocusedBorderColor = BorderSubtle,
                focusedContainerColor = PureWhite,
                unfocusedContainerColor = PureWhite
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        )
        Box(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            FilterChipRow(
                options = listOf("customer" to "Customer", "all" to "Semua Akun"),
                selectedKey = roleFilter,
                onSelect = { roleFilter = it }
            )
        }

        when (usersState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PeachPrimary)
            }
            is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorBanner(usersState.message) }
            is UiState.Success -> {
                val filtered = usersState.data.filter { user ->
                    val matchesRole = roleFilter == "all" || PortalRole.fromWire(user.role) == PortalRole.CUSTOMER
                    val matchesQuery = query.isBlank() || user.name.contains(query, true) || user.email.contains(query, true)
                    matchesRole && matchesQuery
                }
                if (filtered.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(Icons.Default.People, "Tidak ada akun", "Data akun pada filter ini akan muncul di sini.")
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.id }) { user ->
                            val roleEnum = PortalRole.fromWire(user.role)
                            PeachCard {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(14.dp)) {
                                    PetCarePhoto(
                                        photoKey = user.photoKey,
                                        photoUri = user.photoUri,
                                        contentDescription = user.name,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(user.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        Text(user.email, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        Text(user.phone, style = MaterialTheme.typography.labelSmall, color = PeachPrimaryDark)
                                    }
                                    StatusBadge(
                                        status = if (roleEnum == PortalRole.CUSTOMER) "aktif" else "check_in",
                                        customLabel = roleEnum.label
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminPetsScreen(
    petsState: UiState<List<Pet>>,
    onBack: () -> Unit,
    onToggleVaccineVerify: (String, Boolean) -> Unit
) {
    var filter by remember { mutableStateOf("all") }
    var selectedPetId by remember { mutableStateOf<String?>(null) }
    val selectedPet = (petsState as? UiState.Success)?.data?.firstOrNull { it.id == selectedPetId }

    if (selectedPet != null) {
        val pet = selectedPet
        AlertDialog(
            onDismissRequest = { selectedPetId = null },
            title = { Text("${pet.name} (${pet.breed})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Pemilik: ${pet.ownerName}", style = MaterialTheme.typography.bodyMedium)
                    Text("Berat: ${pet.weightKg} kg • Usia: ${pet.ageLabel}", style = MaterialTheme.typography.bodySmall)
                    Text("Vaksin: ${pet.vaccineName} (s.d. ${pet.vaccineValidUntil})", style = MaterialTheme.typography.bodySmall)
                    Text("Alergi: ${pet.allergies}", style = MaterialTheme.typography.bodySmall)
                    Text("Kebutuhan Khusus: ${pet.specialNeeds}", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onToggleVaccineVerify(pet.id, !pet.vaccineVerified)
                    selectedPetId = null
                }) {
                    Text(if (pet.vaccineVerified) "Cabut Verifikasi" else "Verifikasi Vaksin")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedPetId = null }) { Text("Tutup") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(title = "Manajemen Hewan", onBack = onBack)
        Box(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            FilterChipRow(
                options = listOf("all" to "Semua", "cat" to "Kucing", "dog" to "Anjing"),
                selectedKey = filter,
                onSelect = { filter = it }
            )
        }
        when (petsState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PeachPrimary)
            }
            is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorBanner(petsState.message) }
            is UiState.Success -> {
                val filtered = petsState.data.filter { filter == "all" || it.species == filter }
                if (filtered.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(Icons.Default.Pets, "Belum ada data hewan", "Data hewan pelanggan akan tampil di sini.")
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.id }) { pet ->
                            PeachCard(onClick = { selectedPetId = pet.id }) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(14.dp)) {
                                    PetCarePhoto(
                                        photoKey = pet.photoKey,
                                        photoUri = pet.photoUri,
                                        contentDescription = pet.name,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${pet.name} • ${pet.ownerName}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        Text("${pet.breed} • ${pet.weightKg} kg", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    StatusBadge(
                                        status = if (pet.vaccineVerified) "valid" else "menunggu",
                                        customLabel = if (pet.vaccineVerified) "Vaksin OK" else "Belum"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminStaffScreen(
    staffState: UiState<List<StaffMember>>,
    onBack: () -> Unit,
    onSaveStaff: (StaffMember) -> Unit
) {
    var editing by remember { mutableStateOf<StaffMember?>(null) }
    var showForm by remember { mutableStateOf(false) }

    if (showForm) {
        var name by remember(editing) { mutableStateOf(editing?.name ?: "") }
        var email by remember(editing) { mutableStateOf(editing?.email ?: "") }
        var position by remember(editing) { mutableStateOf(editing?.position ?: "Perawat Hewan") }
        var shift by remember(editing) { mutableStateOf(editing?.shift ?: "pagi") }
        var status by remember(editing) { mutableStateOf(editing?.status ?: "aktif") }
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (editing == null) "Tambah Staf" else "Edit Staf") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PeachFormField(value = name, onValueChange = { name = it }, label = "Nama Staf")
                    PeachFormField(value = email, onValueChange = { email = it }, label = "Email Staf", keyboardType = KeyboardType.Email)
                    PeachFormField(value = position, onValueChange = { position = it }, label = "Jabatan")
                    FilterChipRow(
                        options = listOf("pagi" to "Shift Pagi", "sore" to "Shift Sore"),
                        selectedKey = shift,
                        onSelect = { shift = it }
                    )
                    FilterChipRow(
                        options = listOf("aktif" to "Aktif", "cuti" to "Cuti"),
                        selectedKey = status,
                        onSelect = { status = it }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.trim().isNotEmpty() && email.contains("@")) {
                        onSaveStaff(
                            StaffMember(
                                id = editing?.id ?: "",
                                staffUid = editing?.staffUid,
                                name = name.trim(),
                                email = email.trim(),
                                position = position.trim(),
                                shift = shift,
                                status = status,
                                joinedDate = editing?.joinedDate ?: todayIsoDate()
                            )
                        )
                        showForm = false
                    }
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showForm = false }) { Text("Batal") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(
            title = "Manajemen Staf",
            onBack = onBack,
            trailingAction = {
                IconButton(onClick = { editing = null; showForm = true }, modifier = Modifier.testTag("admin_add_staff")) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah staf", tint = PeachPrimaryDark)
                }
            }
        )
        when (staffState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PeachPrimary)
            }
            is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorBanner(staffState.message) }
            is UiState.Success -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(staffState.data, key = { it.id }) { member ->
                        PeachCard(onClick = { editing = member; showForm = true }) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(14.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(member.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text("${member.position} • Shift ${member.shift}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Text(member.email, style = MaterialTheme.typography.labelSmall, color = PeachPrimaryDark)
                                }
                                StatusBadge(status = member.status)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.Default.Edit, contentDescription = "Edit staf", tint = TextSecondary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminServicesScreen(
    servicesState: UiState<List<PetService>>,
    onBack: () -> Unit,
    onSaveService: (PetService) -> Unit
) {
    var editing by remember { mutableStateOf<PetService?>(null) }
    var showForm by remember { mutableStateOf(false) }

    if (showForm) {
        var name by remember(editing) { mutableStateOf(editing?.name ?: "") }
        var type by remember(editing) { mutableStateOf(editing?.type ?: "hotel") }
        var priceText by remember(editing) { mutableStateOf(editing?.basePrice?.toString() ?: "150000") }
        var quotaText by remember(editing) { mutableStateOf(editing?.dailyQuota?.toString() ?: "8") }
        var desc by remember(editing) { mutableStateOf(editing?.description ?: "") }
        var active by remember(editing) { mutableStateOf(editing?.activeService ?: true) }
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (editing == null) "Tambah Layanan" else "Edit Layanan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PeachFormField(value = name, onValueChange = { name = it }, label = "Nama Layanan")
                    FilterChipRow(
                        options = listOf("hotel" to "Pet Hotel", "daycare" to "Daycare"),
                        selectedKey = type,
                        onSelect = { type = it }
                    )
                    PeachFormField(value = priceText, onValueChange = { priceText = it }, label = "Harga (Rp)", keyboardType = KeyboardType.Number)
                    PeachFormField(value = quotaText, onValueChange = { quotaText = it }, label = "Kuota Harian", keyboardType = KeyboardType.Number)
                    PeachFormField(value = desc, onValueChange = { desc = it }, label = "Deskripsi", singleLine = false)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Layanan aktif", modifier = Modifier.weight(1f))
                        Switch(
                            checked = active,
                            onCheckedChange = { active = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = PeachPrimary)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val price = priceText.toLongOrNull() ?: 0L
                    val quota = (quotaText.toLongOrNull() ?: 1L).coerceAtLeast(1L)
                    if (name.trim().isNotEmpty()) {
                        onSaveService(
                            PetService(
                                id = editing?.id ?: "",
                                name = name.trim(),
                                type = type,
                                description = desc.trim(),
                                basePrice = price,
                                durationInfo = if (type == "daycare") "per hari" else "per malam",
                                dailyQuota = quota,
                                facilities = editing?.facilities ?: listOf("AC", "Makan", "Update foto"),
                                photoKey = editing?.photoKey ?: if (type == "daycare") "onboarding" else "hero",
                                activeService = active
                            )
                        )
                        showForm = false
                    }
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showForm = false }) { Text("Batal") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(
            title = "Manajemen Layanan",
            onBack = onBack,
            trailingAction = {
                IconButton(onClick = { editing = null; showForm = true }, modifier = Modifier.testTag("admin_add_service")) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah layanan", tint = PeachPrimaryDark)
                }
            }
        )
        when (servicesState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PeachPrimary)
            }
            is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorBanner(servicesState.message) }
            is UiState.Success -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(servicesState.data, key = { it.id }) { service ->
                        PeachCard(onClick = { editing = service; showForm = true }) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(14.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(service.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(
                                        "${formatRupiah(service.basePrice)} ${service.durationInfo} • Kuota ${service.dailyQuota}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                StatusBadge(
                                    status = if (service.activeService) "aktif" else "perawatan",
                                    customLabel = if (service.activeService) "Aktif" else "Nonaktif"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminRoomsScreen(
    roomsState: UiState<List<PetRoom>>,
    slotsState: UiState<List<RoomAvailabilitySlot>>,
    onBack: () -> Unit,
    onSaveRoom: (PetRoom) -> Unit
) {
    var filter by remember { mutableStateOf("all") }
    var editing by remember { mutableStateOf<PetRoom?>(null) }
    var showForm by remember { mutableStateOf(false) }
    val slots = (slotsState as? UiState.Success)?.data.orEmpty()

    if (showForm) {
        var roomName by remember(editing) { mutableStateOf(editing?.roomName ?: "") }
        var floorText by remember(editing) { mutableStateOf(editing?.floor?.toString() ?: "1") }
        var capText by remember(editing) { mutableStateOf(editing?.capacity?.toString() ?: "1") }
        var priceText by remember(editing) { mutableStateOf(editing?.pricePerDay?.toString() ?: "180000") }
        var speciesAllowed by remember(editing) { mutableStateOf(editing?.speciesAllowed ?: "dog,cat") }
        var status by remember(editing) { mutableStateOf(editing?.status ?: "aktif") }
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (editing == null) "Tambah Kamar" else "Edit Kamar") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PeachFormField(value = roomName, onValueChange = { roomName = it }, label = "Nama Kamar")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PeachFormField(value = floorText, onValueChange = { floorText = it }, label = "Lantai", keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
                        PeachFormField(value = capText, onValueChange = { capText = it }, label = "Kapasitas", keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
                    }
                    PeachFormField(value = priceText, onValueChange = { priceText = it }, label = "Harga / Malam", keyboardType = KeyboardType.Number)
                    FilterChipRow(
                        options = listOf("dog,cat" to "Semua", "cat" to "Kucing", "dog" to "Anjing"),
                        selectedKey = speciesAllowed,
                        onSelect = { speciesAllowed = it }
                    )
                    FilterChipRow(
                        options = listOf("aktif" to "Aktif", "perawatan" to "Perawatan"),
                        selectedKey = status,
                        onSelect = { status = it }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (roomName.trim().isNotEmpty()) {
                        onSaveRoom(
                            PetRoom(
                                id = editing?.id ?: "",
                                roomName = roomName.trim(),
                                floor = (floorText.toLongOrNull() ?: 1L).coerceAtLeast(1L),
                                capacity = (capText.toLongOrNull() ?: 1L).coerceAtLeast(1L),
                                facilities = editing?.facilities ?: listOf("AC", "Update foto"),
                                pricePerDay = priceText.toLongOrNull() ?: 150000L,
                                status = status,
                                speciesAllowed = speciesAllowed,
                                photoKey = editing?.photoKey ?: "hero",
                                description = editing?.description ?: "Kamar nyaman PetCare"
                            )
                        )
                        showForm = false
                    }
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showForm = false }) { Text("Batal") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(
            title = "Manajemen Kamar",
            onBack = onBack,
            trailingAction = {
                IconButton(onClick = { editing = null; showForm = true }, modifier = Modifier.testTag("admin_add_room")) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah kamar", tint = PeachPrimaryDark)
                }
            }
        )
        Box(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            FilterChipRow(
                options = listOf("all" to "Semua", "kosong" to "Kosong", "terisi" to "Terisi", "perawatan" to "Perawatan"),
                selectedKey = filter,
                onSelect = { filter = it }
            )
        }
        when (roomsState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PeachPrimary)
            }
            is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorBanner(roomsState.message) }
            is UiState.Success -> {
                val occupiedIds = slots.mapNotNull { it.roomId }.toSet()
                val filtered = roomsState.data.filter { room ->
                    when (filter) {
                        "kosong" -> room.status == "aktif" && room.id !in occupiedIds
                        "terisi" -> room.id in occupiedIds
                        "perawatan" -> room.status == "perawatan"
                        else -> true
                    }
                }
                if (filtered.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(Icons.Default.Hotel, "Tidak ada kamar", "Tidak ada kamar pada filter ini.")
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.id }) { room ->
                            val occupied = room.id in occupiedIds
                            PeachCard(onClick = { editing = room; showForm = true }) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(14.dp)) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${room.roomName} • Lantai ${room.floor}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        Text(
                                            "Maks ${room.capacity} hewan • ${formatRupiah(room.pricePerDay)}/malam",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    StatusBadge(
                                        status = when {
                                            room.status == "perawatan" -> "perawatan"
                                            occupied -> "check_in"
                                            else -> "tersedia"
                                        },
                                        customLabel = when {
                                            room.status == "perawatan" -> "Perawatan"
                                            occupied -> "Terisi"
                                            else -> "Kosong"
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
