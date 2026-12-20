package com.example.ui.screens.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BookingDraft
import com.example.data.model.Pet
import com.example.data.model.PetRoom
import com.example.data.model.PetService
import com.example.data.model.RoomAvailabilitySlot
import com.example.data.model.UiState
import com.example.data.util.addDaysIsoDate
import com.example.data.util.calculateDurationDays
import com.example.data.util.datesOverlap
import com.example.data.util.formatDateRange
import com.example.data.util.formatDisplayDate
import com.example.data.util.formatRupiah
import com.example.data.util.millisToIsoDate
import com.example.data.util.todayIsoDate
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.FilterChipRow
import com.example.ui.components.InfoKeyValueRow
import com.example.ui.components.PeachCard
import com.example.ui.components.PeachPrimaryButton
import com.example.ui.components.PeachTopBar
import com.example.ui.components.PetCarePhoto
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.PeachLight
import com.example.ui.theme.PeachPrimary
import com.example.ui.theme.PeachPrimaryDark
import com.example.ui.theme.PeachSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StatusAmberBg
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenBg
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.WarmChipBg
import com.example.ui.theme.WarmCream
import java.util.Calendar
import java.util.Locale

@Composable
fun ServicesCatalogScreen(
    servicesState: UiState<List<PetService>>,
    onOpenServiceDetail: (PetService) -> Unit
) {
    var selectedTab by remember { mutableStateOf("all") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(
            title = "Katalog Layanan",
            subtitle = "Pilih Pet Hotel atau Daycare terbaik"
        )
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            FilterChipRow(
                options = listOf("all" to "Semua", "hotel" to "Pet Hotel", "daycare" to "Daycare"),
                selectedKey = selectedTab,
                onSelect = { selectedTab = it }
            )
        }
        Spacer(modifier = Modifier.height(6.dp))

        when (servicesState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PeachPrimary)
            }
            is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorBanner(servicesState.message) }
            is UiState.Success -> {
                val filtered = servicesState.data.filter {
                    selectedTab == "all" || it.type == selectedTab
                }
                if (filtered.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(
                            icon = Icons.Default.Pets,
                            title = "Layanan belum tersedia",
                            subtitle = "Admin sedang menyiapkan daftar paket layanan PetCare."
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(filtered, key = { it.id }) { service ->
                            PeachCard(
                                onClick = { onOpenServiceDetail(service) },
                                modifier = Modifier.testTag("service_card_${service.id}")
                            ) {
                                Column {
                                    PetCarePhoto(
                                        photoKey = service.photoKey,
                                        contentDescription = service.name,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(150.dp)
                                    )
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = service.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = TextPrimary
                                            )
                                            StatusBadge(
                                                status = "aktif",
                                                customLabel = if (service.type == "hotel") "Pet Hotel" else "Daycare"
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = service.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "${formatRupiah(service.basePrice)} ${service.durationInfo}",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = PeachPrimaryDark
                                            )
                                            Text(
                                                text = "Kuota: ${service.dailyQuota}/hari",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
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
    }
}

@Composable
fun ServiceDetailScreen(
    service: PetService,
    onBack: () -> Unit,
    onBookNow: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(title = service.name, onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PetCarePhoto(
                photoKey = service.photoKey,
                contentDescription = service.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(20.dp))
            )

            PeachCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StatusBadge(
                            status = "aktif",
                            customLabel = if (service.type == "hotel") "Pet Hotel" else "Pet Daycare"
                        )
                        Text(
                            text = "${formatRupiah(service.basePrice)} ${service.durationInfo}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PeachPrimaryDark
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = service.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }

            Text("Fasilitas Termasuk", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            val facilityList = service.facilities.ifEmpty { listOf("AC", "Makan Terjadwal", "Update Foto", "Pengawasan Staf") }
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                facilityList.take(4).forEachIndexed { idx, facility ->
                    val icon = when (idx) {
                        0 -> Icons.Default.AcUnit
                        1 -> Icons.Default.Restaurant
                        2 -> Icons.Default.PhotoCamera
                        else -> Icons.Default.SportsEsports
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp)
                        ) {
                            Icon(icon, contentDescription = null, tint = PeachPrimaryDark, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = facility,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            PeachCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Jadwal Operasional", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    if (service.type == "hotel") {
                        InfoKeyValueRow(Icons.Default.Schedule, "Jam Check-in", "14.00 WIB")
                        InfoKeyValueRow(Icons.Default.Schedule, "Jam Check-out", "12.00 WIB")
                    } else {
                        InfoKeyValueRow(Icons.Default.Schedule, "Jam Penitipan Harian", "08.00 – 17.00 WIB")
                        InfoKeyValueRow(Icons.Default.Pets, "Kuota Harian", "${service.dailyQuota} hewan/hari")
                    }
                }
            }

            PeachPrimaryButton(
                text = "Pesan Sekarang",
                onClick = onBookNow,
                testTag = "service_book_now_button"
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingFormScreen(
    draft: BookingDraft,
    petsState: UiState<List<Pet>>,
    onTogglePet: (String) -> Unit,
    onUpdateDates: (String, String) -> Unit,
    onUpdateNotes: (String) -> Unit,
    onAddNewPet: () -> Unit,
    onBack: () -> Unit,
    onCheckAvailability: () -> Unit
) {
    val service = draft.service
    val pets = (petsState as? UiState.Success)?.data.orEmpty()
    var pickingFor by remember { mutableStateOf<String?>(null) } // "checkin" | "checkout"
    var formError by remember { mutableStateOf<String?>(null) }

    if (pickingFor != null) {
        val currentIso = if (pickingFor == "checkin") draft.checkInDate else draft.checkOutDate
        val initialMillis = com.example.data.util.parseIsoDate(currentIso)?.time
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { pickingFor = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            val picked = millisToIsoDate(millis)
                            if (pickingFor == "checkin") {
                                val nextOut = if (service?.type == "daycare") picked else {
                                    if (draft.checkOutDate <= picked) addDaysIsoDate(picked, 2) else draft.checkOutDate
                                }
                                onUpdateDates(picked, nextOut)
                            } else {
                                val safeOut = if (picked < draft.checkInDate) addDaysIsoDate(draft.checkInDate, 1) else picked
                                onUpdateDates(draft.checkInDate, safeOut)
                            }
                        }
                        pickingFor = null
                    }
                ) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { pickingFor = null }) { Text("Batal") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(
            title = "Form Booking",
            subtitle = service?.name ?: "Penitipan",
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Pilih Hewan (Maks. 5)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            if (pets.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.Pets,
                    title = "Belum ada data hewan",
                    subtitle = "Tambahkan profil hewan terlebih dahulu untuk melanjutkan booking.",
                    actionText = "Tambah Hewan",
                    onAction = onAddNewPet
                )
            } else {
                pets.forEach { pet ->
                    val selected = pet.id in draft.selectedPetIds
                    PeachCard(
                        containerColor = if (selected) PeachLight else PureWhite,
                        onClick = { onTogglePet(pet.id) },
                        modifier = Modifier.testTag("booking_select_pet_${pet.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            PetCarePhoto(
                                photoKey = pet.photoKey,
                                photoUri = pet.photoUri,
                                contentDescription = pet.name,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pet.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(
                                    "${if (pet.species == "dog") "Anjing" else "Kucing"} • ${pet.breed}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Checkbox(
                                checked = selected,
                                onCheckedChange = { onTogglePet(pet.id) },
                                colors = CheckboxDefaults.colors(checkedColor = PeachPrimary)
                            )
                        }
                    }
                }
            }

            Text("Tanggal Penitipan", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                DateSelectCard(
                    label = "Check-in",
                    dateText = formatDisplayDate(draft.checkInDate),
                    onClick = { pickingFor = "checkin" },
                    testTag = "pick_checkin_date",
                    modifier = Modifier.weight(1f)
                )
                if (service?.type != "daycare") {
                    DateSelectCard(
                        label = "Check-out",
                        dateText = formatDisplayDate(draft.checkOutDate),
                        onClick = { pickingFor = "checkout" },
                        testTag = "pick_checkout_date",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            PeachFormField(
                value = draft.notes,
                onValueChange = onUpdateNotes,
                label = "Catatan Khusus (makanan, kebiasaan, dll)",
                singleLine = false,
                testTag = "booking_notes_input"
            )

            if (formError != null) {
                ErrorBanner(formError!!)
            }

            PeachPrimaryButton(
                text = "Cek Ketersediaan",
                testTag = "check_availability_button",
                onClick = {
                    when {
                        draft.selectedPetIds.isEmpty() -> formError = "Pilih minimal 1 hewan peliharaan."
                        draft.checkOutDate < draft.checkInDate -> formError = "Tanggal check-out tidak boleh sebelum check-in."
                        service?.type == "hotel" && draft.checkOutDate == draft.checkInDate ->
                            formError = "Pet Hotel minimal menginap 1 malam."
                        else -> {
                            formError = null
                            onCheckAvailability()
                        }
                    }
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DateSelectCard(
    label: String,
    dateText: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp)
        ) {
            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = PeachPrimaryDark, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text(dateText, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            }
        }
    }
}

@Composable
fun AvailabilityCalendarScreen(
    draft: BookingDraft,
    roomsState: UiState<List<PetRoom>>,
    slotsState: UiState<List<RoomAvailabilitySlot>>,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val rooms = (roomsState as? UiState.Success)?.data.orEmpty().filter { it.status == "aktif" }
    val slots = (slotsState as? UiState.Success)?.data.orEmpty()
    val service = draft.service
    val calNow = remember { Calendar.getInstance() }
    var monthOffset by remember { mutableIntStateOf(0) }

    val displayCal = remember(monthOffset) {
        (calNow.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }
    val year = displayCal.get(Calendar.YEAR)
    val month = displayCal.get(Calendar.MONTH)
    val daysInMonth = displayCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = (displayCal.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7
    val monthName = java.text.SimpleDateFormat("MMMM yyyy", Locale.forLanguageTag("id-ID")).format(displayCal.time)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(
            title = "Kalender Ketersediaan",
            subtitle = formatDateRange(draft.checkInDate, draft.checkOutDate),
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PeachCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(onClick = { monthOffset-- }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Bulan sebelumnya")
                        }
                        Text(
                            text = monthName.replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        IconButton(onClick = { monthOffset++ }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Bulan berikutnya")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min").forEach { day ->
                            Text(
                                text = day,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    val totalCells = firstDayOfWeek + daysInMonth
                    val rows = (totalCells + 6) / 7
                    for (r in 0 until rows) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            for (c in 0 until 7) {
                                val cellIndex = r * 7 + c
                                val dayNum = cellIndex - firstDayOfWeek + 1
                                if (dayNum in 1..daysInMonth) {
                                    val iso = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayNum)
                                    val nextIso = addDaysIsoDate(iso, 1)
                                    val isInRange = iso >= draft.checkInDate && iso <= draft.checkOutDate
                                    val isFullDay = if (service?.type == "daycare") {
                                        slots.count { it.serviceType == "daycare" && it.checkInDate == iso } >= (service.dailyQuota)
                                    } else {
                                        rooms.isNotEmpty() && rooms.all { room ->
                                            slots.any { s -> s.roomId == room.id && datesOverlap(s.checkInDate, s.checkOutDate, iso, nextIso) }
                                        }
                                    }
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                when {
                                                    isFullDay -> StatusRedBg
                                                    isInRange -> PeachPrimary
                                                    else -> WarmChipBg.copy(alpha = 0.55f)
                                                }
                                            )
                                    ) {
                                        Text(
                                            text = dayNum.toString(),
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = if (isInRange) FontWeight.Bold else FontWeight.Normal,
                                                textDecoration = if (isFullDay) TextDecoration.LineThrough else null
                                            ),
                                            color = when {
                                                isFullDay -> StatusRed
                                                isInRange -> PureWhite
                                                else -> TextPrimary
                                            }
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                LegendChip(color = PeachPrimary, label = "Tanggal dipilih", modifier = Modifier.weight(1f))
                LegendChip(color = StatusRedBg, label = "Penuh / Terisi", modifier = Modifier.weight(1f))
            }

            PeachCard(containerColor = PeachLight.copy(alpha = 0.65f)) {
                Text(
                    text = "Smart Room Availability memastikan tanggal menginap tidak bentrok antar booking. Hewan yang check-out pada tanggal yang sama tetap mengizinkan tamu baru check-in di hari itu.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary,
                    modifier = Modifier.padding(14.dp)
                )
            }

            PeachPrimaryButton(
                text = if (service?.type == "daycare") "Lanjut ke Ringkasan" else "Pilih Kamar Tersedia",
                onClick = onContinue,
                testTag = "calendar_continue_button"
            )
        }
    }
}

@Composable
private fun LegendChip(color: androidx.compose.ui.graphics.Color, label: String, modifier: Modifier = Modifier) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}

@Composable
fun RoomSelectionScreen(
    draft: BookingDraft,
    selectedPets: List<Pet>,
    roomsState: UiState<List<PetRoom>>,
    slotsState: UiState<List<RoomAvailabilitySlot>>,
    onSelectRoom: (PetRoom) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val rooms = (roomsState as? UiState.Success)?.data.orEmpty()
    val slots = (slotsState as? UiState.Success)?.data.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(
            title = "Pilih Kamar",
            subtitle = formatDateRange(draft.checkInDate, draft.checkOutDate),
            onBack = onBack
        )
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(rooms, key = { it.id }) { room ->
                val allowedSpecies = room.speciesAllowed.split(",").map { it.trim() }
                val speciesOk = selectedPets.all { it.species in allowedSpecies }
                val capacityOk = selectedPets.size <= room.capacity
                val hasOverlap = slots.any { slot ->
                    slot.roomId == room.id &&
                        datesOverlap(slot.checkInDate, slot.checkOutDate, draft.checkInDate, draft.checkOutDate)
                }
                val isAvailable = room.status == "aktif" && speciesOk && capacityOk && !hasOverlap
                val reasonLabel = when {
                    room.status == "perawatan" -> "Perawatan"
                    hasOverlap -> "Penuh"
                    !capacityOk -> "Kapasitas maks ${room.capacity}"
                    !speciesOk -> "Khusus ${room.speciesAllowed}"
                    else -> "Tersedia"
                }
                val isSelected = draft.selectedRoom?.id == room.id

                PeachCard(
                    containerColor = if (isSelected) PeachLight else PureWhite,
                    onClick = if (isAvailable) ({ onSelectRoom(room) }) else null,
                    modifier = Modifier
                        .then(
                            if (isSelected) Modifier.border(2.dp, PeachPrimary, RoundedCornerShape(18.dp)) else Modifier
                        )
                        .testTag("room_option_${room.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        PetCarePhoto(
                            photoKey = room.photoKey,
                            contentDescription = room.roomName,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(room.roomName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                StatusBadge(
                                    status = if (isAvailable) "tersedia" else "penuh",
                                    customLabel = reasonLabel
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Lantai ${room.floor} • Maks ${room.capacity} hewan",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = room.facilities.joinToString(" • "),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${formatRupiah(room.pricePerDay)} / malam",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = PeachPrimaryDark
                            )
                        }
                    }
                }
            }
        }
        Box(modifier = Modifier.padding(16.dp)) {
            PeachPrimaryButton(
                text = "Lanjut ke Ringkasan",
                enabled = draft.selectedRoom != null,
                onClick = onContinue,
                testTag = "room_continue_button"
            )
        }
    }
}

@Composable
fun BookingSummaryScreen(
    draft: BookingDraft,
    selectedPets: List<Pet>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSubmitBooking: () -> Unit
) {
    val service = draft.service ?: return
    val duration = calculateDurationDays(draft.checkInDate, draft.checkOutDate, service.type)
    val unitPrice = if (service.type == "hotel" && draft.selectedRoom != null) draft.selectedRoom.pricePerDay else service.basePrice
    val petCount = selectedPets.size.coerceAtLeast(1)
    val total = unitPrice * duration * petCount

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(title = "Ringkasan Booking", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PeachCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(service.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    InfoKeyValueRow(Icons.Default.Pets, "Hewan", selectedPets.joinToString(", ") { it.name })
                    if (draft.selectedRoom != null) {
                        InfoKeyValueRow(Icons.Default.Check, "Kamar", draft.selectedRoom.roomName)
                    }
                    InfoKeyValueRow(
                        Icons.Default.CalendarMonth,
                        "Tanggal",
                        formatDateRange(draft.checkInDate, draft.checkOutDate)
                    )
                    InfoKeyValueRow(
                        Icons.Default.Schedule,
                        "Durasi",
                        if (service.type == "daycare") "1 hari" else "$duration malam"
                    )
                    if (draft.notes.isNotBlank()) {
                        HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 4.dp))
                        Text("Catatan: ${draft.notes}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }

            PeachCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Rincian Biaya", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "${formatRupiah(unitPrice)} x $duration ${if (service.type == "daycare") "hari" else "malam"} x $petCount hewan",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Text(formatRupiah(total), style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    }
                    HorizontalDivider(color = BorderSubtle)
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Total Pembayaran", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text(
                            text = formatRupiah(total),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PeachPrimaryDark
                        )
                    }
                }
            }

            PeachPrimaryButton(
                text = "Buat Pemesanan",
                loading = isBusy,
                onClick = onSubmitBooking,
                testTag = "submit_booking_button"
            )
        }
    }
}
