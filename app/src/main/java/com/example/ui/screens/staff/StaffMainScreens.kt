package com.example.ui.screens.staff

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import com.example.data.model.Booking
import com.example.data.model.CareLog
import com.example.data.model.Pet
import com.example.data.model.PortalRole
import com.example.data.model.UiState
import com.example.data.util.formatDateRange
import com.example.data.util.formatTimestampDate
import com.example.data.util.formatTimestampTime
import com.example.data.util.todayIsoDate
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.FilterChipRow
import com.example.ui.components.InfoKeyValueRow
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
fun StaffDashboardScreen(
    bookingsState: UiState<List<Booking>>,
    careLogsState: UiState<List<CareLog>>,
    onOpenPetDetail: (Booking) -> Unit,
    onOpenMealLog: (Booking) -> Unit,
    onOpenPhotoUpload: (Booking) -> Unit
) {
    val bookings = (bookingsState as? UiState.Success)?.data.orEmpty()
    val careLogs = (careLogsState as? UiState.Success)?.data.orEmpty()
    val boarded = bookings.filter { it.status == "check_in" }
    val readyCheckIn = bookings.filter { it.status == "dikonfirmasi" }
    val alerts = careLogs.count { it.conditionStatus in listOf("perhatian", "darurat") }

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
                Text("Dashboard Staf Perawatan", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatMiniCard(value = boarded.size.toString(), label = "Sedang Dirawat", highlighted = true, modifier = Modifier.weight(1f))
                StatMiniCard(value = readyCheckIn.size.toString(), label = "Siap Check-in", modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatMiniCard(value = careLogs.size.toString(), label = "Total Catatan", modifier = Modifier.weight(1f))
                StatMiniCard(value = alerts.toString(), label = "Perhatian/Darurat", modifier = Modifier.weight(1f))
            }
        }

        item {
            Text("Hewan Dalam Perawatan", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }
        if (boarded.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Pets,
                    title = "Belum ada hewan check-in",
                    subtitle = "Proses check-in pada booking berstatus Dikonfirmasi untuk mulai mencatat perawatan."
                )
            }
        } else {
            items(boarded, key = { it.id }) { booking ->
                PeachCard(onClick = { onOpenPetDetail(booking) }) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(booking.petNames.joinToString(", "), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            StatusBadge(status = booking.status)
                        }
                        Text(
                            "${booking.roomName ?: "Daycare"} • Pemilik: ${booking.customerName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PeachOutlinedButton(
                                text = "Catat Makan",
                                onClick = { onOpenMealLog(booking) },
                                modifier = Modifier.weight(1f)
                            )
                            PeachPrimaryButton(
                                text = "Upload Foto",
                                onClick = { onOpenPhotoUpload(booking) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        if (readyCheckIn.isNotEmpty()) {
            item {
                Text("Menunggu Check-in", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }
            items(readyCheckIn, key = { "ready_${it.id}" }) { booking ->
                PeachCard(onClick = { onOpenPetDetail(booking) }) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(14.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${booking.bookingCode} • ${booking.petNames.joinToString(", ")}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("${booking.customerName} • ${formatDateRange(booking.checkInDate, booking.checkOutDate)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        StatusBadge(status = booking.status)
                    }
                }
            }
        }
    }
}

@Composable
fun StaffPetsListScreen(
    bookingsState: UiState<List<Booking>>,
    onOpenPetDetail: (Booking) -> Unit
) {
    var filter by remember { mutableStateOf("all") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(title = "Daftar Hewan Dititipkan", subtitle = "Kelola perawatan & kondisi anabul")
        Box(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            FilterChipRow(
                options = listOf("all" to "Semua", "hotel" to "Hotel", "daycare" to "Daycare"),
                selectedKey = filter,
                onSelect = { filter = it }
            )
        }
        when (bookingsState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PeachPrimary)
            }
            is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorBanner(bookingsState.message) }
            is UiState.Success -> {
                val relevant = bookingsState.data.filter { b ->
                    b.status in listOf("dikonfirmasi", "check_in") && (filter == "all" || b.serviceType == filter)
                }
                if (relevant.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(Icons.Default.Pets, "Tidak ada hewan aktif", "Hewan yang sudah dikonfirmasi atau check-in akan tampil di sini.")
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(relevant, key = { it.id }) { booking ->
                            PeachCard(onClick = { onOpenPetDetail(booking) }) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(14.dp)) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(booking.petNames.joinToString(", "), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text("${booking.serviceName} (${booking.roomName ?: "Daycare"}) • ${booking.customerName}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        Text(formatDateRange(booking.checkInDate, booking.checkOutDate), style = MaterialTheme.typography.labelSmall, color = PeachPrimaryDark)
                                    }
                                    StatusBadge(status = booking.status)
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
fun StaffPetDetailScreen(
    booking: Booking,
    petsState: UiState<List<Pet>>,
    onBack: () -> Unit,
    onToggleVaccineVerify: (String, Boolean) -> Unit,
    onOpenCheckInOut: () -> Unit,
    onOpenMealLog: () -> Unit,
    onOpenActivityLog: () -> Unit,
    onOpenConditionLog: () -> Unit,
    onOpenUploadPhoto: () -> Unit
) {
    val allPets = (petsState as? UiState.Success)?.data.orEmpty()
    val bookingPets = allPets.filter { it.id in booking.petIds }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(
            title = booking.petNames.joinToString(", "),
            subtitle = "${booking.bookingCode} • ${booking.roomName ?: "Daycare"}",
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (bookingPets.isNotEmpty()) {
                bookingPets.forEach { pet ->
                    PetCarePhoto(
                        photoKey = pet.photoKey,
                        photoUri = pet.photoUri,
                        contentDescription = pet.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(18.dp))
                    )
                    PeachCard {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.HealthAndSafety, contentDescription = null, tint = PeachPrimaryDark)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Pet Health Record • ${pet.name}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            InfoKeyValueRow(Icons.Default.Vaccines, "Vaksin", pet.vaccineName.ifBlank { "-" })
                            InfoKeyValueRow(Icons.Default.WarningAmber, "Alergi", pet.allergies)
                            InfoKeyValueRow(Icons.Default.MedicalServices, "Kebutuhan Khusus", pet.specialNeeds)
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text("Verifikasi Vaksinasi", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Switch(
                                    checked = pet.vaccineVerified,
                                    onCheckedChange = { onToggleVaccineVerify(pet.id, it) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = PeachPrimary)
                                )
                            }
                        }
                    }
                }
            } else {
                PeachCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Pemilik: ${booking.customerName}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("Catatan booking: ${booking.notes.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }

            PeachPrimaryButton(
                text = if (booking.status == "dikonfirmasi") "Proses Check-in" else if (booking.status == "check_in") "Proses Check-out" else "Status: ${booking.status}",
                enabled = booking.status in listOf("dikonfirmasi", "check_in"),
                onClick = onOpenCheckInOut,
                testTag = "staff_checkin_out_button"
            )

            if (booking.status == "check_in") {
                Text("Catat Perawatan", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    PeachOutlinedButton(text = "Makan", onClick = onOpenMealLog, modifier = Modifier.weight(1f), testTag = "staff_btn_meal")
                    PeachOutlinedButton(text = "Aktivitas", onClick = onOpenActivityLog, modifier = Modifier.weight(1f), testTag = "staff_btn_activity")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    PeachOutlinedButton(text = "Kondisi", onClick = onOpenConditionLog, modifier = Modifier.weight(1f), testTag = "staff_btn_condition")
                    PeachOutlinedButton(text = "Upload Foto", onClick = onOpenUploadPhoto, modifier = Modifier.weight(1f), testTag = "staff_btn_photo")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun StaffCheckInOutScreen(
    booking: Booking,
    isBusy: Boolean,
    onBack: () -> Unit,
    onConfirmCheckIn: (Boolean, Boolean, Boolean, String) -> Unit,
    onConfirmCheckOut: () -> Unit
) {
    var physicalOk by remember(booking.id) { mutableStateOf(true) }
    var vaccineOk by remember(booking.id) { mutableStateOf(true) }
    var belongingsOk by remember(booking.id) { mutableStateOf(true) }
    var notes by remember(booking.id) { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(
            title = if (booking.status == "dikonfirmasi") "Checklist Check-in" else "Konfirmasi Check-out",
            subtitle = booking.bookingCode,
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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(booking.petNames.joinToString(", "), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("${booking.customerName} • ${booking.roomName ?: "Daycare"}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    HorizontalDivider(color = BorderSubtle)
                    if (booking.status == "dikonfirmasi") {
                        StaffSwitchRow("Kondisi fisik sehat & siap titip", physicalOk) { physicalOk = it }
                        StaffSwitchRow("Kartu vaksinasi valid", vaccineOk) { vaccineOk = it }
                        StaffSwitchRow("Barang bawaan & pakan tercatat", belongingsOk) { belongingsOk = it }
                        PeachFormField(value = notes, onValueChange = { notes = it }, label = "Catatan penerimaan", singleLine = false)
                    } else {
                        Text(
                            text = "Pastikan seluruh barang bawaan pemilik dan kondisi akhir hewan sudah diperiksa sebelum check-out.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            PeachPrimaryButton(
                text = if (booking.status == "dikonfirmasi") "Simpan Check-in" else "Konfirmasi Check-out",
                loading = isBusy,
                onClick = {
                    if (booking.status == "dikonfirmasi") {
                        onConfirmCheckIn(physicalOk, vaccineOk, belongingsOk, notes)
                    } else {
                        onConfirmCheckOut()
                    }
                },
                testTag = "staff_confirm_checkin_out"
            )
        }
    }
}

@Composable
private fun StaffSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = PeachPrimary)
        )
    }
}

@Composable
fun StaffCareHistoryScreen(
    careLogsState: UiState<List<CareLog>>
) {
    var filter by remember { mutableStateOf("all") }
    val today = remember { todayIsoDate() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(title = "Riwayat Perawatan", subtitle = "Log harian semua hewan dititipkan")
        Box(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            FilterChipRow(
                options = listOf("today" to "Hari ini", "all" to "Semua"),
                selectedKey = filter,
                onSelect = { filter = it }
            )
        }
        when (careLogsState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PeachPrimary)
            }
            is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorBanner(careLogsState.message) }
            is UiState.Success -> {
                val filtered = careLogsState.data.filter { log ->
                    if (filter == "today") {
                        val millis = log.createdAt
                        millis == null || java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date(millis)) == today
                    } else true
                }
                if (filtered.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(Icons.Default.History, "Belum ada catatan", "Catatan makan, aktivitas, dan foto akan muncul di sini.")
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.id }) { log ->
                            PeachCard {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("${log.petName} • ${log.title}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        StatusBadge(status = log.conditionStatus)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(log.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        "${log.staffName} • ${formatTimestampDate(log.createdAt)} ${formatTimestampTime(log.createdAt)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PeachPrimaryDark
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
