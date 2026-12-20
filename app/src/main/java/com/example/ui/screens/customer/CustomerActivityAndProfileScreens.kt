package com.example.ui.screens.customer

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppNotification
import com.example.data.model.Booking
import com.example.data.model.CareLog
import com.example.data.model.EmergencyContact
import com.example.data.model.Pet
import com.example.data.model.PortalRole
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.util.formatDateRange
import com.example.data.util.formatRupiah
import com.example.data.util.formatTimestampDate
import com.example.data.util.formatTimestampTime
import com.example.data.util.persistPickedImageLocally
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.FilterChipRow
import com.example.ui.components.InfoKeyValueRow
import com.example.ui.components.PeachCard
import com.example.ui.components.PeachOutlinedButton
import com.example.ui.components.PeachPrimaryButton
import com.example.ui.components.PeachTopBar
import com.example.ui.components.PetCarePhoto
import com.example.ui.components.PhotoPickerBox
import com.example.ui.components.StatMiniCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TimelineEntryRow
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.PeachLight
import com.example.ui.theme.PeachPrimary
import com.example.ui.theme.PeachPrimaryDark
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StatusRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmCream

@Composable
fun PaymentScreen(
    booking: Booking,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSubmitProof: (proofUri: String, note: String) -> Unit
) {
    val context = LocalContext.current
    var proofUri by remember(booking.id) { mutableStateOf("") }
    var proofNote by remember(booking.id) { mutableStateOf("") }
    var validationError by remember(booking.id) { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            proofUri = persistPickedImageLocally(context, uri, "payment_${booking.bookingCode}") ?: uri.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(
            title = "Pembayaran",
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
            PeachCard(containerColor = PeachLight.copy(alpha = 0.7f)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccountBalance, contentDescription = null, tint = PeachPrimaryDark)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Transfer Manual Bank BCA", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    HorizontalDivider(color = BorderSubtle)
                    Text("No. Rekening: 1234567890", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Text("Atas Nama: PetCare Indonesia", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Total Transfer: ${formatRupiah(booking.totalPrice)}",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = PeachPrimaryDark
                    )
                }
            }

            Text("Unggah Bukti Transfer", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            PhotoPickerBox(
                label = "Pilih foto bukti transfer",
                photoUri = proofUri.takeIf { it.isNotBlank() },
                onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            )

            PeachFormField(
                value = proofNote,
                onValueChange = { proofNote = it },
                label = "Nama pengirim / catatan transfer",
                singleLine = false,
                testTag = "payment_note_input"
            )

            if (validationError != null) {
                ErrorBanner(validationError!!)
            }

            PeachPrimaryButton(
                text = "Kirim Bukti Pembayaran",
                loading = isBusy,
                testTag = "submit_payment_button",
                onClick = {
                    if (proofUri.isBlank() && proofNote.trim().isEmpty()) {
                        validationError = "Unggah foto bukti transfer atau isi catatan pengirim terlebih dahulu."
                    } else {
                        validationError = null
                        onSubmitProof(proofUri, proofNote)
                    }
                }
            )
        }
    }
}

@Composable
fun BookingDetailScreen(
    booking: Booking,
    onBack: () -> Unit,
    onPayNow: () -> Unit,
    onViewLiveUpdate: () -> Unit,
    onCancelBooking: () -> Unit
) {
    var showCancelConfirm by remember(booking.id) { mutableStateOf(false) }

    if (showCancelConfirm) {
        AlertDialog(
            onDismissRequest = { showCancelConfirm = false },
            title = { Text("Batalkan Booking ${booking.bookingCode}?") },
            text = { Text("Slot kamar atau kuota pada tanggal ini akan dilepaskan kembali.") },
            confirmButton = {
                TextButton(onClick = {
                    showCancelConfirm = false
                    onCancelBooking()
                }) {
                    Text("Batalkan Booking", color = StatusRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelConfirm = false }) { Text("Kembali") }
            }
        )
    }

    val statusStep = when (booking.status) {
        "menunggu_pembayaran" -> 0
        "menunggu_verifikasi" -> 1
        "dikonfirmasi" -> 2
        "check_in" -> 3
        "selesai" -> 4
        else -> -1
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(
            title = "Detail Booking",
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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(booking.serviceName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        StatusBadge(status = booking.status)
                    }
                    HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 4.dp))
                    InfoKeyValueRow(Icons.Default.Pets, "Hewan", booking.petNames.joinToString(", "))
                    InfoKeyValueRow(Icons.Default.Hotel, "Kamar", booking.roomName ?: "Daycare")
                    InfoKeyValueRow(
                        Icons.Default.CalendarMonth,
                        "Tanggal",
                        formatDateRange(booking.checkInDate, booking.checkOutDate)
                    )
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                    ) {
                        Text("Total Biaya", style = MaterialTheme.typography.titleSmall, color = TextSecondary)
                        Text(
                            text = formatRupiah(booking.totalPrice),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PeachPrimaryDark
                        )
                    }
                }
            }

            if (statusStep >= 0) {
                PeachCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Status Proses", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Spacer(modifier = Modifier.height(12.dp))
                        val steps = listOf(
                            "Booking dibuat" to "Menunggu transfer manual",
                            "Verifikasi pembayaran" to "Admin memeriksa bukti transfer",
                            "Booking dikonfirmasi" to "Kamar siap menyambut anabul",
                            "Hewan check-in" to "Sedang dirawat & dipantau staf",
                            "Penitipan selesai" to "Hewan telah dijemput pulang"
                        )
                        steps.forEachIndexed { idx, (title, sub) ->
                            TimelineEntryRow(
                                title = title,
                                subtitle = sub,
                                timeLabel = if (idx <= statusStep) "Selesai" else "Menunggu",
                                isActive = idx <= statusStep,
                                showConnector = idx < steps.lastIndex
                            )
                        }
                    }
                }
            }

            if (booking.status in listOf("menunggu_pembayaran", "ditolak")) {
                PeachPrimaryButton(
                    text = "Bayar Sekarang",
                    onClick = onPayNow,
                    testTag = "booking_detail_pay_button"
                )
            }
            if (booking.status in listOf("check_in", "selesai")) {
                PeachPrimaryButton(
                    text = "Lihat Live Pet Update",
                    onClick = onViewLiveUpdate,
                    testTag = "booking_detail_updates_button"
                )
            }
            if (booking.status in listOf("menunggu_pembayaran", "menunggu_verifikasi", "ditolak")) {
                PeachOutlinedButton(
                    text = "Batalkan Booking",
                    borderColor = StatusRed,
                    textColor = StatusRed,
                    onClick = { showCancelConfirm = true },
                    testTag = "booking_detail_cancel_button"
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun PetUpdateScreen(
    booking: Booking?,
    careLogsState: UiState<List<CareLog>>,
    onBack: () -> Unit
) {
    val logs = (careLogsState as? UiState.Success)?.data.orEmpty()
        .filter { log ->
            log.showToOwner && (booking == null || log.bookingId == booking.id)
        }
    val photoLog = logs.firstOrNull { !it.photoUri.isNullOrBlank() || !it.photoKey.isNullOrBlank() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(
            title = "Live Pet Update",
            subtitle = booking?.petNames?.joinToString(", ") ?: "Semua update terbaru",
            onBack = onBack
        )

        when (careLogsState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PeachPrimary)
            }
            is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorBanner(careLogsState.message) }
            is UiState.Success -> {
                if (logs.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(
                            icon = Icons.Default.PhotoCamera,
                            title = "Belum ada update perawatan",
                            subtitle = "Staf PetCare akan mengirim foto, jadwal makan, dan aktivitas selama penitipan berlangsung."
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (photoLog != null) {
                            item {
                                PeachCard {
                                    Column {
                                        PetCarePhoto(
                                            photoKey = photoLog.photoKey ?: "onboarding",
                                            photoUri = photoLog.photoUri,
                                            contentDescription = photoLog.photoCaption ?: photoLog.title,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(210.dp)
                                        )
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = photoLog.petName,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = TextPrimary
                                                )
                                                StatusBadge(status = photoLog.conditionStatus)
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = photoLog.photoCaption ?: photoLog.description,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Text("Linimasa Perawatan", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }

                        items(logs, key = { it.id }) { log ->
                            PeachCard {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "${log.petName} • ${log.title}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        StatusBadge(status = log.conditionStatus)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = log.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                    if (!log.photoUri.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        PetCarePhoto(
                                            photoKey = log.photoKey ?: "onboarding",
                                            photoUri = log.photoUri,
                                            contentDescription = log.photoCaption ?: log.title,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(160.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Oleh ${log.staffName} • ${formatTimestampDate(log.createdAt)} ${formatTimestampTime(log.createdAt)}",
                                        style = MaterialTheme.typography.labelSmall,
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

@Composable
fun CustomerHistoryScreen(
    bookingsState: UiState<List<Booking>>,
    onOpenBookingDetail: (Booking) -> Unit
) {
    var filter by remember { mutableStateOf("all") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(title = "Riwayat Penitipan", subtitle = "Pantau semua transaksi & status booking")
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            FilterChipRow(
                options = listOf(
                    "all" to "Semua",
                    "aktif" to "Aktif",
                    "selesai" to "Selesai",
                    "batal" to "Dibatalkan"
                ),
                selectedKey = filter,
                onSelect = { filter = it }
            )
        }
        Spacer(modifier = Modifier.height(6.dp))

        when (bookingsState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PeachPrimary)
            }
            is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorBanner(bookingsState.message) }
            is UiState.Success -> {
                val filtered = bookingsState.data.filter { b ->
                    when (filter) {
                        "aktif" -> b.status in listOf("menunggu_pembayaran", "menunggu_verifikasi", "dikonfirmasi", "check_in")
                        "selesai" -> b.status == "selesai"
                        "batal" -> b.status in listOf("dibatalkan", "ditolak")
                        else -> true
                    }
                }
                if (filtered.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(
                            icon = Icons.Default.History,
                            title = "Belum ada riwayat",
                            subtitle = "Pemesanan penitipan hewanmu akan muncul di sini."
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtered, key = { it.id }) { booking ->
                            PeachCard(
                                onClick = { onOpenBookingDetail(booking) },
                                modifier = Modifier.testTag("history_booking_${booking.id}")
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(booking.bookingCode, style = MaterialTheme.typography.labelLarge, color = PeachPrimaryDark)
                                        StatusBadge(status = booking.status)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "${booking.serviceName} • ${booking.petNames.joinToString(", ")}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = formatDateRange(booking.checkInDate, booking.checkOutDate),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = formatRupiah(booking.totalPrice),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = TextPrimary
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

@Composable
fun CustomerProfileScreen(
    userProfileState: UiState<UserProfile?>,
    petsState: UiState<List<Pet>>,
    bookingsState: UiState<List<Booking>>,
    selectedPortal: PortalRole,
    onUpdateProfile: (name: String, phone: String, photoKey: String, photoUri: String?) -> Unit,
    onOpenEmergencyContacts: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenLiveUpdates: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val profile = (userProfileState as? UiState.Success)?.data
    val pets = (petsState as? UiState.Success)?.data.orEmpty()
    val bookings = (bookingsState as? UiState.Success)?.data.orEmpty()
    var showEditDialog by remember { mutableStateOf(false) }

    if (showEditDialog && profile != null) {
        var name by remember(profile) { mutableStateOf(profile.name) }
        var phone by remember(profile) { mutableStateOf(profile.phone) }
        var photoUri by remember(profile) { mutableStateOf(profile.photoUri) }
        val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                photoUri = persistPickedImageLocally(context, uri, "profile") ?: uri.toString()
            }
        }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Profil") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PhotoPickerBox(
                        label = "Foto profil",
                        photoUri = photoUri,
                        onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        height = 100.dp
                    )
                    PeachFormField(value = name, onValueChange = { name = it }, label = "Nama Lengkap")
                    PeachFormField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = "Nomor HP",
                        keyboardType = KeyboardType.Phone
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateProfile(name, phone, profile.photoKey, photoUri)
                    showEditDialog = false
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Batal") }
            }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        item {
            PeachCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    PetCarePhoto(
                        photoKey = profile?.photoKey?.takeIf { it.isNotBlank() } ?: pets.firstOrNull()?.photoKey ?: "cat_mochi",
                        photoUri = profile?.photoUri ?: pets.firstOrNull()?.photoUri,
                        contentDescription = "Avatar profil",
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .border(2.dp, PeachPrimary, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.name ?: "Pengguna PetCare",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = profile?.email ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = profile?.phone ?: "-",
                            style = MaterialTheme.typography.bodySmall,
                            color = PeachPrimaryDark
                        )
                    }
                    IconButton(onClick = { showEditDialog = true }, modifier = Modifier.testTag("edit_profile_button")) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit profil", tint = PeachPrimaryDark)
                    }
                }
            }
        }

        if (selectedPortal == PortalRole.CUSTOMER) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StatMiniCard(value = pets.size.toString(), label = "Hewan", highlighted = true, modifier = Modifier.weight(1f))
                    StatMiniCard(value = bookings.size.toString(), label = "Booking", modifier = Modifier.weight(1f))
                    StatMiniCard(
                        value = bookings.count { it.status == "selesai" }.toString(),
                        label = "Selesai",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            item {
                PeachCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Column {
                            Text("Peran Akun", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("Hak akses sesuai akun yang masuk", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        StatusBadge(
                            status = "aktif",
                            customLabel = selectedPortal.label
                        )
                    }
                }
            }
        }

        item {
            PeachCard {
                Column {
                    if (selectedPortal == PortalRole.CUSTOMER) {
                        ProfileMenuRow(
                            icon = Icons.Default.ContactPhone,
                            title = "Kontak Darurat",
                            subtitle = "Atur nomor kontak saat kondisi darurat",
                            onClick = onOpenEmergencyContacts,
                            testTag = "menu_emergency_contacts"
                        )
                        HorizontalDivider(color = BorderSubtle)
                    }
                    ProfileMenuRow(
                        icon = Icons.Default.Notifications,
                        title = "Notifikasi",
                        subtitle = "Status verifikasi pembayaran & check-in",
                        onClick = onOpenNotifications,
                        testTag = "menu_notifications"
                    )
                    if (selectedPortal == PortalRole.CUSTOMER) {
                        HorizontalDivider(color = BorderSubtle)
                        ProfileMenuRow(
                            icon = Icons.Default.PhotoCamera,
                            title = "Live Pet Update",
                            subtitle = "Semua foto & catatan perawatan anabul",
                            onClick = onOpenLiveUpdates,
                            testTag = "menu_live_updates"
                        )
                    }
                }
            }
        }

        item {
            PeachOutlinedButton(
                text = "Keluar Akun",
                borderColor = StatusRed,
                textColor = StatusRed,
                onClick = onSignOut,
                testTag = "sign_out_button"
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(PeachLight)
        ) {
            Icon(icon, contentDescription = null, tint = PeachPrimaryDark, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextSecondary)
    }
}

@Composable
fun EmergencyContactsScreen(
    contactsState: UiState<List<EmergencyContact>>,
    onBack: () -> Unit,
    onSaveContact: (EmergencyContact) -> Unit,
    onDeleteContact: (String) -> Unit
) {
    var editingContact by remember { mutableStateOf<EmergencyContact?>(null) }
    var showForm by remember { mutableStateOf(false) }

    if (showForm) {
        var name by remember(editingContact) { mutableStateOf(editingContact?.name ?: "") }
        var relationship by remember(editingContact) { mutableStateOf(editingContact?.relationship ?: "Keluarga") }
        var phone by remember(editingContact) { mutableStateOf(editingContact?.phone ?: "") }
        var isPrimary by remember(editingContact) { mutableStateOf(editingContact?.primaryContact ?: true) }
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (editingContact == null) "Tambah Kontak Darurat" else "Edit Kontak Darurat") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PeachFormField(value = name, onValueChange = { name = it }, label = "Nama Kontak")
                    PeachFormField(value = relationship, onValueChange = { relationship = it }, label = "Hubungan")
                    PeachFormField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = "Nomor Telepon",
                        keyboardType = KeyboardType.Phone
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Jadikan kontak utama", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Switch(
                            checked = isPrimary,
                            onCheckedChange = { isPrimary = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = PeachPrimary)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.trim().isNotEmpty() && phone.trim().length >= 3) {
                        onSaveContact(
                            EmergencyContact(
                                id = editingContact?.id ?: "",
                                userId = editingContact?.userId ?: "",
                                name = name.trim(),
                                relationship = relationship.trim().ifBlank { "Keluarga" },
                                phone = phone.trim(),
                                primaryContact = isPrimary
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
            title = "Kontak Darurat",
            onBack = onBack,
            trailingAction = {
                IconButton(
                    onClick = {
                        editingContact = null
                        showForm = true
                    },
                    modifier = Modifier.testTag("add_emergency_contact_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah kontak", tint = PeachPrimaryDark)
                }
            }
        )
        when (contactsState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PeachPrimary)
            }
            is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorBanner(contactsState.message) }
            is UiState.Success -> {
                val contacts = contactsState.data
                if (contacts.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(
                            icon = Icons.Default.Call,
                            title = "Belum ada kontak darurat",
                            subtitle = "Tambahkan kontak cadangan yang bisa dihubungi staf PetCare saat darurat.",
                            actionText = "Tambah Kontak",
                            onAction = {
                                editingContact = null
                                showForm = true
                            }
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(contacts, key = { it.id }) { contact ->
                            PeachCard {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(14.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(contact.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                            if (contact.primaryContact) {
                                                StatusBadge(status = "aktif", customLabel = "Utama")
                                            }
                                        }
                                        Text("${contact.relationship} • ${contact.phone}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    IconButton(onClick = {
                                        editingContact = contact
                                        showForm = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit kontak", tint = PeachPrimaryDark)
                                    }
                                    IconButton(onClick = { onDeleteContact(contact.id) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus kontak", tint = StatusRed)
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
fun NotificationsScreen(
    notificationsState: UiState<List<AppNotification>>,
    onBack: () -> Unit,
    onNotificationClick: (AppNotification) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(title = "Notifikasi", onBack = onBack)
        when (notificationsState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PeachPrimary)
            }
            is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorBanner(notificationsState.message) }
            is UiState.Success -> {
                val itemsList = notificationsState.data
                if (itemsList.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(
                            icon = Icons.Default.Notifications,
                            title = "Belum ada notifikasi",
                            subtitle = "Informasi booking, pembayaran, dan update hewan akan tampil di sini."
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(itemsList, key = { it.id }) { notif ->
                            PeachCard(
                                containerColor = if (notif.readStatus) PureWhite else PeachLight.copy(alpha = 0.7f),
                                onClick = { onNotificationClick(notif) }
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = notif.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (!notif.readStatus) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(PeachPrimaryDark)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(notif.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "${formatTimestampDate(notif.createdAt)} ${formatTimestampTime(notif.createdAt)}",
                                        style = MaterialTheme.typography.labelSmall,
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
