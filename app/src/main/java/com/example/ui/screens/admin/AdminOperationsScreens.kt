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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Booking
import com.example.data.model.Payment
import com.example.data.model.PetRoom
import com.example.data.model.UiState
import com.example.data.util.formatDateRange
import com.example.data.util.formatRupiah
import com.example.data.util.formatShortRupiah
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.FilterChipRow
import com.example.ui.components.PeachCard
import com.example.ui.components.PeachOutlinedButton
import com.example.ui.components.PeachPrimaryButton
import com.example.ui.components.PeachTopBar
import com.example.ui.components.PetCarePhoto
import com.example.ui.components.StatMiniCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.WeeklyRevenueBarChart
import com.example.ui.screens.customer.PeachFormField
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.PeachPrimary
import com.example.ui.theme.PeachPrimaryDark
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StatusRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmCream
import java.util.Calendar

@Composable
fun AdminBookingsScreen(
    bookingsState: UiState<List<Booking>>,
    onOpenPaymentForBooking: (String) -> Unit,
    onOpenCheckInOut: (mode: String, bookingId: String) -> Unit
) {
    var filter by remember { mutableStateOf("all") }
    var detailBookingId by remember { mutableStateOf<String?>(null) }
    val detailBooking = (bookingsState as? UiState.Success)?.data?.firstOrNull { it.id == detailBookingId }

    if (detailBooking != null) {
        val b = detailBooking
        AlertDialog(
            onDismissRequest = { detailBookingId = null },
            title = { Text("${b.bookingCode} • ${b.customerName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(status = b.status)
                    Text("Layanan: ${b.serviceName}", style = MaterialTheme.typography.bodyMedium)
                    Text("Kamar: ${b.roomName ?: "Daycare"}", style = MaterialTheme.typography.bodySmall)
                    Text("Hewan: ${b.petNames.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                    Text("Tanggal: ${formatDateRange(b.checkInDate, b.checkOutDate)}", style = MaterialTheme.typography.bodySmall)
                    Text("Total: ${formatRupiah(b.totalPrice)}", style = MaterialTheme.typography.titleSmall, color = PeachPrimaryDark)
                    if (b.notes.isNotBlank()) Text("Catatan: ${b.notes}", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                when (b.status) {
                    "menunggu_verifikasi" -> TextButton(onClick = {
                        val code = b.bookingCode
                        detailBookingId = null
                        onOpenPaymentForBooking(code)
                    }) { Text("Verifikasi Pembayaran") }
                    "dikonfirmasi" -> TextButton(onClick = {
                        val id = b.id
                        detailBookingId = null
                        onOpenCheckInOut("checkin", id)
                    }) { Text("Proses Check-in") }
                    "check_in" -> TextButton(onClick = {
                        val id = b.id
                        detailBookingId = null
                        onOpenCheckInOut("checkout", id)
                    }) { Text("Proses Check-out") }
                }
            },
            dismissButton = {
                TextButton(onClick = { detailBookingId = null }) { Text("Tutup") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(title = "Manajemen Booking", subtitle = "Pantau semua reservasi customer")
        Box(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            FilterChipRow(
                options = listOf(
                    "all" to "Semua",
                    "menunggu" to "Menunggu",
                    "aktif" to "Aktif",
                    "selesai" to "Selesai"
                ),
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
                val filtered = bookingsState.data.filter { b ->
                    when (filter) {
                        "menunggu" -> b.status in listOf("menunggu_pembayaran", "menunggu_verifikasi")
                        "aktif" -> b.status in listOf("dikonfirmasi", "check_in")
                        "selesai" -> b.status == "selesai"
                        else -> true
                    }
                }
                if (filtered.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(Icons.Default.ReceiptLong, "Belum ada booking", "Data reservasi akan tampil di sini.")
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.id }) { b ->
                            PeachCard(onClick = { detailBookingId = b.id }) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("${b.bookingCode} • ${b.customerName}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        StatusBadge(status = b.status)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("${b.serviceName} (${b.roomName ?: "Daycare"}) • ${b.petNames.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text(formatDateRange(b.checkInDate, b.checkOutDate), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        Text(formatRupiah(b.totalPrice), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = PeachPrimaryDark)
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
fun AdminPaymentsScreen(
    paymentsState: UiState<List<Payment>>,
    focusBookingCode: String? = null,
    onVerifyOrReject: (Payment, Boolean) -> Unit
) {
    var filter by remember { mutableStateOf("menunggu") }
    var inspectPaymentId by remember { mutableStateOf<String?>(null) }
    var handledFocus by remember(focusBookingCode) { mutableStateOf(false) }
    val allPayments = (paymentsState as? UiState.Success)?.data.orEmpty()
    val inspectPayment = allPayments.firstOrNull { it.id == inspectPaymentId }

    LaunchedEffect(focusBookingCode, allPayments) {
        if (!focusBookingCode.isNullOrBlank() && !handledFocus && allPayments.isNotEmpty()) {
            val target = allPayments.firstOrNull { it.bookingCode == focusBookingCode }
            if (target != null) {
                filter = target.status
                inspectPaymentId = target.id
            } else {
                filter = "all"
            }
            handledFocus = true
        }
    }

    if (inspectPayment != null) {
        val pay = inspectPayment
        AlertDialog(
            onDismissRequest = { inspectPaymentId = null },
            title = { Text("Bukti Transfer ${pay.bookingCode}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (pay.proofUri.isNotBlank() && (pay.proofUri.startsWith("/") || pay.proofUri.startsWith("content://"))) {
                        PetCarePhoto(
                            photoKey = "hero",
                            photoUri = pay.proofUri,
                            contentDescription = "Bukti transfer",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                    Text("Customer: ${pay.customerName}", style = MaterialTheme.typography.bodyMedium)
                    Text("Nominal: ${formatRupiah(pay.amount)}", style = MaterialTheme.typography.titleSmall, color = PeachPrimaryDark)
                    Text("Catatan: ${pay.proofNote}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            },
            confirmButton = {
                if (pay.status == "menunggu") {
                    TextButton(onClick = {
                        onVerifyOrReject(pay, true)
                        inspectPaymentId = null
                    }) { Text("Verifikasi Valid") }
                }
            },
            dismissButton = {
                Row {
                    if (pay.status == "menunggu") {
                        TextButton(onClick = {
                            onVerifyOrReject(pay, false)
                            inspectPaymentId = null
                        }) { Text("Tolak", color = StatusRed) }
                    }
                    TextButton(onClick = { inspectPaymentId = null }) { Text("Tutup") }
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(title = "Verifikasi Pembayaran", subtitle = "Periksa bukti transfer manual customer")
        Box(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            FilterChipRow(
                options = listOf(
                    "menunggu" to "Menunggu",
                    "valid" to "Terverifikasi",
                    "ditolak" to "Ditolak",
                    "all" to "Semua"
                ),
                selectedKey = filter,
                onSelect = { filter = it }
            )
        }
        when (paymentsState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PeachPrimary)
            }
            is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorBanner(paymentsState.message) }
            is UiState.Success -> {
                val filtered = paymentsState.data
                    .filter { filter == "all" || it.status == filter }
                    .sortedByDescending { !focusBookingCode.isNullOrBlank() && it.bookingCode == focusBookingCode }
                if (filtered.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(Icons.Default.VerifiedUser, "Tidak ada pembayaran", "Belum ada transaksi pada status ini.")
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtered, key = { it.id }) { pay ->
                            val isFocused = !focusBookingCode.isNullOrBlank() && pay.bookingCode == focusBookingCode
                            PeachCard(
                                borderColor = if (isFocused) PeachPrimary else BorderSubtle,
                                onClick = { inspectPaymentId = pay.id }
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("${pay.bookingCode} • ${pay.customerName}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        StatusBadge(status = pay.status)
                                    }
                                    Text("${pay.bankName} • ${formatRupiah(pay.amount)}", style = MaterialTheme.typography.titleMedium, color = PeachPrimaryDark)
                                    Text("Catatan: ${pay.proofNote}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    if (pay.status == "menunggu") {
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            PeachOutlinedButton(
                                                text = "Tolak",
                                                borderColor = StatusRed,
                                                textColor = StatusRed,
                                                onClick = { onVerifyOrReject(pay, false) },
                                                testTag = "reject_payment_${pay.id}",
                                                modifier = Modifier.weight(1f)
                                            )
                                            PeachPrimaryButton(
                                                text = "Verifikasi",
                                                onClick = { onVerifyOrReject(pay, true) },
                                                testTag = "approve_payment_${pay.id}",
                                                modifier = Modifier.weight(1f)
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
fun AdminCheckInOutScreen(
    bookingsState: UiState<List<Booking>>,
    isBusy: Boolean,
    initialMode: String = "checkin",
    focusBookingId: String? = null,
    onBack: () -> Unit,
    onCheckIn: (Booking, Boolean, Boolean, Boolean, String, () -> Unit) -> Unit,
    onCheckOut: (Booking) -> Unit
) {
    var mode by remember(initialMode, focusBookingId) {
        mutableStateOf(if (initialMode == "checkout") "checkout" else "checkin")
    }
    var activeBookingId by remember { mutableStateOf<String?>(null) }
    var checkoutBookingId by remember { mutableStateOf<String?>(null) }
    var handledFocus by remember(focusBookingId) { mutableStateOf(false) }

    val allBookings = (bookingsState as? UiState.Success)?.data.orEmpty()
    val activeBooking = allBookings.firstOrNull { it.id == activeBookingId }
    val checkoutBooking = allBookings.firstOrNull { it.id == checkoutBookingId }

    LaunchedEffect(focusBookingId, allBookings) {
        if (!focusBookingId.isNullOrBlank() && !handledFocus && allBookings.isNotEmpty()) {
            val target = allBookings.firstOrNull { it.id == focusBookingId }
            if (target != null) {
                when (target.status) {
                    "dikonfirmasi" -> {
                        mode = "checkin"
                        activeBookingId = target.id
                    }
                    "check_in" -> {
                        mode = "checkout"
                        checkoutBookingId = target.id
                    }
                }
            }
            handledFocus = true
        }
    }

    if (activeBooking != null) {
        val booking = activeBooking
        var physicalOk by remember(booking.id) { mutableStateOf(true) }
        var vaccineOk by remember(booking.id) { mutableStateOf(true) }
        var belongingsOk by remember(booking.id) { mutableStateOf(true) }
        var notes by remember(booking.id) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { activeBookingId = null },
            title = { Text("Checklist Check-in ${booking.bookingCode}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${booking.customerName} • ${booking.petNames.joinToString(", ")}", style = MaterialTheme.typography.titleSmall)
                    ChecklistRow("Kondisi fisik baik", physicalOk) { physicalOk = it }
                    ChecklistRow("Vaksinasi terverifikasi", vaccineOk) { vaccineOk = it }
                    ChecklistRow("Barang bawaan tercatat", belongingsOk) { belongingsOk = it }
                    PeachFormField(value = notes, onValueChange = { notes = it }, label = "Catatan check-in", singleLine = false)
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isBusy,
                    onClick = {
                        onCheckIn(booking, physicalOk, vaccineOk, belongingsOk, notes) {
                            activeBookingId = null
                        }
                    }
                ) { Text("Konfirmasi Check-in") }
            },
            dismissButton = {
                TextButton(onClick = { activeBookingId = null }) { Text("Batal") }
            }
        )
    }

    if (checkoutBooking != null) {
        val booking = checkoutBooking
        AlertDialog(
            onDismissRequest = { checkoutBookingId = null },
            title = { Text("Konfirmasi Check-out ${booking.bookingCode}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Customer: ${booking.customerName}", style = MaterialTheme.typography.bodyMedium)
                    Text("Hewan: ${booking.petNames.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                    Text("Kamar: ${booking.roomName ?: "Daycare"}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        "Pastikan seluruh barang bawaan dan kondisi akhir hewan sudah diperiksa sebelum check-out.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isBusy,
                    onClick = {
                        onCheckOut(booking)
                        checkoutBookingId = null
                    }
                ) { Text("Konfirmasi Check-out") }
            },
            dismissButton = {
                TextButton(onClick = { checkoutBookingId = null }) { Text("Batal") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(title = "Proses Check-in & Check-out", onBack = onBack)
        Box(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            FilterChipRow(
                options = listOf("checkin" to "Siap Check-in", "checkout" to "Siap Check-out"),
                selectedKey = mode,
                onSelect = { mode = it }
            )
        }
        when (bookingsState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PeachPrimary)
            }
            is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorBanner(bookingsState.message) }
            is UiState.Success -> {
                val filtered = bookingsState.data
                    .filter { if (mode == "checkin") it.status == "dikonfirmasi" else it.status == "check_in" }
                    .sortedByDescending { !focusBookingId.isNullOrBlank() && it.id == focusBookingId }
                if (filtered.isEmpty()) {
                    Box(Modifier.padding(16.dp)) {
                        EmptyStateCard(
                            icon = Icons.Default.Hotel,
                            title = if (mode == "checkin") "Tidak ada antrean check-in" else "Tidak ada hewan siap check-out",
                            subtitle = "Daftar booking sesuai status akan muncul otomatis."
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtered, key = { it.id }) { booking ->
                            val isFocused = !focusBookingId.isNullOrBlank() && booking.id == focusBookingId
                            PeachCard(borderColor = if (isFocused) PeachPrimary else BorderSubtle) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("${booking.bookingCode} • ${booking.customerName}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        StatusBadge(status = booking.status)
                                    }
                                    Text("${booking.petNames.joinToString(", ")} • ${booking.roomName ?: "Daycare"}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    if (mode == "checkin") {
                                        PeachPrimaryButton(
                                            text = "Proses Check-in",
                                            onClick = { activeBookingId = booking.id },
                                            testTag = "admin_checkin_btn_${booking.id}"
                                        )
                                    } else {
                                        PeachPrimaryButton(
                                            text = "Konfirmasi Check-out",
                                            loading = isBusy,
                                            onClick = { checkoutBookingId = booking.id },
                                            testTag = "admin_checkout_btn_${booking.id}"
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
private fun ChecklistRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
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
fun AdminReportsScreen(
    bookingsState: UiState<List<Booking>>,
    paymentsState: UiState<List<Payment>>,
    roomsState: UiState<List<PetRoom>>
) {
    var period by remember { mutableStateOf("month") }
    val bookings = (bookingsState as? UiState.Success)?.data.orEmpty()
    val payments = (paymentsState as? UiState.Success)?.data.orEmpty()
    val rooms = (roomsState as? UiState.Success)?.data.orEmpty()

    val now = remember { Calendar.getInstance() }
    val periodDays = when (period) {
        "week" -> 7
        "month" -> 30
        else -> 365
    }
    val cutoffMillis = remember(periodDays) {
        now.timeInMillis - periodDays * 24L * 60L * 60L * 1000L
    }

    val validPayments = payments.filter { p ->
        p.status == "valid" && ((p.createdAt ?: now.timeInMillis) >= cutoffMillis)
    }
    val totalRevenue = validPayments.sumOf { it.amount }
    val periodBookings = bookings.filter { b ->
        (b.createdAt ?: now.timeInMillis) >= cutoffMillis
    }
    val activeCount = periodBookings.count { it.status in listOf("dikonfirmasi", "check_in") }
    val completedCount = periodBookings.count { it.status == "selesai" }
    val occupancyRate = if (rooms.isEmpty()) 0 else ((activeCount.toFloat() / rooms.size.toFloat()) * 100).toInt().coerceIn(0, 100)

    val dayLabels = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
    val dailyTotals = remember(validPayments) {
        val buckets = LongArray(7)
        val cal = Calendar.getInstance()
        validPayments.forEach { pay ->
            val millis = pay.createdAt
            if (millis != null) {
                cal.timeInMillis = millis
                val idx = (cal.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7
                buckets[idx] += pay.amount
            }
        }
        dayLabels.mapIndexed { idx, label -> label to buckets[idx] }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(title = "Laporan & Analitik", subtitle = "Ringkasan pendapatan dan okupansi")
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            FilterChipRow(
                options = listOf("week" to "Minggu ini", "month" to "Bulan ini", "year" to "Tahun ini"),
                selectedKey = period,
                onSelect = { period = it }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatMiniCard(
                    value = formatShortRupiah(totalRevenue),
                    label = "Total Pendapatan",
                    highlighted = true,
                    modifier = Modifier.weight(1f)
                )
                StatMiniCard(
                    value = periodBookings.size.toString(),
                    label = "Total Booking",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatMiniCard(
                    value = "$occupancyRate%",
                    label = "Okupansi Kamar",
                    modifier = Modifier.weight(1f)
                )
                StatMiniCard(
                    value = completedCount.toString(),
                    label = "Booking Selesai",
                    modifier = Modifier.weight(1f)
                )
            }

            WeeklyRevenueBarChart(dailyTotals = dailyTotals)

            PeachCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material3.Icon(Icons.Default.BarChart, contentDescription = null, tint = PeachPrimaryDark)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Distribusi Layanan", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    }
                    HorizontalDivider(color = BorderSubtle)
                    val hotelCount = periodBookings.count { it.serviceType == "hotel" }
                    val daycareCount = periodBookings.count { it.serviceType == "daycare" }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Pet Hotel", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        Text("$hotelCount booking", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    }
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Pet Daycare", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        Text("$daycareCount booking", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
