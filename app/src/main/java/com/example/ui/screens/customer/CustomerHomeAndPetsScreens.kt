package com.example.ui.screens.customer

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppNotification
import com.example.data.model.Booking
import com.example.data.model.Pet
import com.example.data.model.PetService
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.util.formatDateRange
import com.example.data.util.formatRupiah
import com.example.data.util.persistPickedImageLocally
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.InfoKeyValueRow
import com.example.ui.components.PeachCard
import com.example.ui.components.PeachOutlinedButton
import com.example.ui.components.PeachPrimaryButton
import com.example.ui.components.PeachTopBar
import com.example.ui.components.PetCarePhoto
import com.example.ui.components.PhotoPickerBox
import com.example.ui.components.StatusBadge
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.PeachLight
import com.example.ui.theme.PeachPrimary
import com.example.ui.theme.PeachPrimaryDark
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenBg
import com.example.ui.theme.StatusRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmChipBg
import com.example.ui.theme.WarmCream

@Composable
fun CustomerHomeScreen(
    userProfileState: UiState<UserProfile?>,
    petsState: UiState<List<Pet>>,
    servicesState: UiState<List<PetService>>,
    bookingsState: UiState<List<Booking>>,
    notificationsState: UiState<List<AppNotification>>,
    onOpenNotifications: () -> Unit,
    onOpenAllServices: () -> Unit,
    onOpenServiceDetail: (PetService) -> Unit,
    onOpenPetForm: () -> Unit,
    onOpenPetDetail: (Pet) -> Unit,
    onOpenBookingDetail: (Booking) -> Unit,
    onOpenPayment: (Booking) -> Unit,
    onOpenPetUpdate: (Booking) -> Unit
) {
    val profile = (userProfileState as? UiState.Success)?.data
    val pets = (petsState as? UiState.Success)?.data.orEmpty()
    val services = (servicesState as? UiState.Success)?.data.orEmpty()
    val bookings = (bookingsState as? UiState.Success)?.data.orEmpty()
    val unreadCount = (notificationsState as? UiState.Success)?.data?.count { !it.readStatus } ?: 0

    val activeBooking = remember(bookings) {
        bookings.firstOrNull {
            it.status in listOf("check_in", "dikonfirmasi", "menunggu_verifikasi", "menunggu_pembayaran")
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                PetCarePhoto(
                    photoKey = profile?.photoKey ?: pets.firstOrNull()?.photoKey ?: "cat_mochi",
                    photoUri = profile?.photoUri ?: pets.firstOrNull()?.photoUri,
                    contentDescription = "Foto profil",
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .border(2.dp, PeachPrimary, CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Halo, ${profile?.name?.substringBefore(" ") ?: "Sahabat"}!",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Rawat & pantau anabul dengan tenang",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = PeachLight,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("notifications_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge(containerColor = PeachPrimaryDark) {
                                        Text(
                                            text = unreadCount.coerceAtMost(99).toString(),
                                            color = PureWhite
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifikasi",
                                tint = PeachPrimaryDark
                            )
                        }
                    }
                }
            }
        }

        // Hero Quick Action Banner
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 3.dp,
                onClick = onOpenAllServices,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                colors = listOf(PeachPrimary, PeachPrimaryDark)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            color = PureWhite.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "Pet Hotel & Daycare",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Booking penitipan bebas bentrok",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Pilih tanggal & kamar nyaman untuk kucing atau anjingmu.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.9f)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    PetCarePhoto(
                        photoKey = "hero",
                        contentDescription = "PetCare Hotel",
                        modifier = Modifier
                            .size(86.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(2.dp, PureWhite.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                    )
                }
            }
        }

        // Active Booking Card
        item {
            Column {
                Text(
                    text = "Penitipan Aktif",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (activeBooking != null) {
                    PeachCard(
                        onClick = { onOpenBookingDetail(activeBooking) },
                        modifier = Modifier.testTag("active_booking_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${activeBooking.bookingCode} • ${activeBooking.serviceName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                StatusBadge(status = activeBooking.status)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Hewan: ${activeBooking.petNames.joinToString(", ")}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${activeBooking.roomName ?: "Daycare"} • ${formatDateRange(activeBooking.checkInDate, activeBooking.checkOutDate)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                when (activeBooking.status) {
                                    "menunggu_pembayaran", "ditolak" -> {
                                        PeachPrimaryButton(
                                            text = "Bayar Sekarang",
                                            onClick = { onOpenPayment(activeBooking) },
                                            testTag = "home_pay_now_button",
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    "check_in" -> {
                                        PeachPrimaryButton(
                                            text = "Live Pet Update",
                                            onClick = { onOpenPetUpdate(activeBooking) },
                                            testTag = "home_live_update_button",
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    else -> {
                                        PeachOutlinedButton(
                                            text = "Lihat Detail",
                                            onClick = { onOpenBookingDetail(activeBooking) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    EmptyStateCard(
                        icon = Icons.Default.Hotel,
                        title = "Belum ada penitipan aktif",
                        subtitle = "Pesan Pet Hotel atau Daycare sekarang untuk anabul kesayanganmu.",
                        actionText = "Pilih Layanan",
                        onAction = onOpenAllServices
                    )
                }
            }
        }

        // My Pets Horizontal Row
        item {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Hewan Saya",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    TextButton(onClick = onOpenPetForm, modifier = Modifier.testTag("home_add_pet_button")) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = PeachPrimaryDark
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tambah", color = PeachPrimaryDark)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (pets.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Default.Pets,
                        title = "Belum ada profil hewan",
                        subtitle = "Tambahkan data hewan dan riwayat vaksinasi agar proses booking lebih cepat.",
                        actionText = "Tambah Hewan",
                        onAction = onOpenPetForm
                    )
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(pets, key = { it.id }) { pet ->
                            PeachCard(
                                onClick = { onOpenPetDetail(pet) },
                                modifier = Modifier
                                    .width(136.dp)
                                    .testTag("home_pet_card_${pet.id}")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    PetCarePhoto(
                                        photoKey = pet.photoKey,
                                        photoUri = pet.photoUri,
                                        contentDescription = pet.name,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = pet.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (pet.species == "dog") "Anjing" else "Kucing",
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

        // Popular Services Carousel
        item {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Layanan Populer",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    TextButton(onClick = onOpenAllServices) {
                        Text("Lihat Semua", color = PeachPrimaryDark)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                when (servicesState) {
                    is UiState.Loading -> {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                        ) {
                            CircularProgressIndicator(color = PeachPrimary)
                        }
                    }
                    is UiState.Error -> ErrorBanner(message = servicesState.message)
                    is UiState.Success -> {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(services, key = { it.id }) { service ->
                                PeachCard(
                                    onClick = { onOpenServiceDetail(service) },
                                    modifier = Modifier
                                        .width(220.dp)
                                        .testTag("home_service_${service.id}")
                                ) {
                                    Column {
                                        PetCarePhoto(
                                            photoKey = service.photoKey,
                                            contentDescription = service.name,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(104.dp)
                                        )
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            StatusBadge(
                                                status = "aktif",
                                                customLabel = if (service.type == "hotel") "Pet Hotel" else "Daycare"
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = service.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "${formatRupiah(service.basePrice)} ${service.durationInfo}",
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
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
    }
}

@Composable
fun CustomerPetsScreen(
    petsState: UiState<List<Pet>>,
    onAddPet: () -> Unit,
    onOpenPetDetail: (Pet) -> Unit
) {
    Scaffold(
        containerColor = WarmCream,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddPet,
                containerColor = PeachPrimary,
                contentColor = PureWhite,
                modifier = Modifier.testTag("fab_add_pet")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah hewan")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PeachTopBar(
                title = "Hewan Peliharaan",
                subtitle = "Kelola profil dan catatan kesehatan anabul"
            )
            when (petsState) {
                is UiState.Loading -> Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) { CircularProgressIndicator(color = PeachPrimary) }

                is UiState.Error -> Box(modifier = Modifier.padding(16.dp)) {
                    ErrorBanner(message = petsState.message)
                }

                is UiState.Success -> {
                    val pets = petsState.data
                    if (pets.isEmpty()) {
                        Box(modifier = Modifier.padding(16.dp)) {
                            EmptyStateCard(
                                icon = Icons.Default.Pets,
                                title = "Belum ada data hewan",
                                subtitle = "Tambahkan kucing atau anjingmu beserta info vaksin dan alergi.",
                                actionText = "Tambah Hewan",
                                onAction = onAddPet
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(pets, key = { it.id }) { pet ->
                                PeachCard(
                                    onClick = { onOpenPetDetail(pet) },
                                    modifier = Modifier.testTag("pet_list_card_${pet.id}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(14.dp)
                                    ) {
                                        PetCarePhoto(
                                            photoKey = pet.photoKey,
                                            photoUri = pet.photoUri,
                                            contentDescription = pet.name,
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                        )
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = pet.name,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = TextPrimary
                                                )
                                                if (pet.vaccineVerified) {
                                                    Icon(
                                                        imageVector = Icons.Default.CheckCircle,
                                                        contentDescription = "Vaksin terverifikasi",
                                                        tint = StatusGreen,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "${if (pet.species == "dog") "Anjing" else "Kucing"} • ${pet.breed}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                StatusBadge(
                                                    status = "aktif",
                                                    customLabel = "${pet.weightKg} kg"
                                                )
                                                StatusBadge(
                                                    status = if (pet.vaccineVerified) "valid" else "menunggu",
                                                    customLabel = if (pet.vaccineVerified) "Vaksin Terverifikasi" else "Vaksin: ${pet.vaccineName.ifBlank { "-" }}"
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
}

@Composable
fun PetFormScreen(
    existingPet: Pet?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSave: (Pet) -> Unit
) {
    val context = LocalContext.current
    var name by remember(existingPet) { mutableStateOf(existingPet?.name ?: "") }
    var species by remember(existingPet) { mutableStateOf(existingPet?.species ?: "cat") }
    var breed by remember(existingPet) { mutableStateOf(existingPet?.breed ?: "") }
    var ageLabel by remember(existingPet) { mutableStateOf(existingPet?.ageLabel ?: "2 tahun") }
    var gender by remember(existingPet) { mutableStateOf(existingPet?.gender ?: "F") }
    var weightText by remember(existingPet) { mutableStateOf(existingPet?.weightKg?.toString() ?: "4.0") }
    var allergies by remember(existingPet) { mutableStateOf(existingPet?.allergies ?: "Tidak ada") }
    var specialNeeds by remember(existingPet) { mutableStateOf(existingPet?.specialNeeds ?: "Tidak ada") }
    var medicalNotes by remember(existingPet) { mutableStateOf(existingPet?.medicalNotes ?: "") }
    var vaccineName by remember(existingPet) { mutableStateOf(existingPet?.vaccineName ?: "F3 / Rabies") }
    var vaccinatedAt by remember(existingPet) { mutableStateOf(existingPet?.vaccinatedAt ?: "2026-01-15") }
    var vaccineValidUntil by remember(existingPet) { mutableStateOf(existingPet?.vaccineValidUntil ?: "2027-01-15") }
    var photoUri by remember(existingPet) { mutableStateOf(existingPet?.photoUri) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            photoUri = persistPickedImageLocally(context, uri, "pet") ?: uri.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(
            title = if (existingPet == null) "Tambah Hewan" else "Edit Hewan",
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PhotoPickerBox(
                label = "Pilih foto hewan",
                photoUri = photoUri,
                onClick = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            )

            Text("Jenis Hewan", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("cat" to "Kucing", "dog" to "Anjing").forEach { (key, label) ->
                    val selected = species == key
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) PeachPrimary else PureWhite,
                        border = BorderStroke(1.dp, if (selected) PeachPrimary else BorderSubtle),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { species = key }
                            .testTag("species_option_$key")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) PureWhite else TextPrimary
                            )
                        }
                    }
                }
            }

            PeachFormField(value = name, onValueChange = { name = it }, label = "Nama Hewan *", testTag = "pet_name_input")
            PeachFormField(value = breed, onValueChange = { breed = it }, label = "Ras *", testTag = "pet_breed_input")

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PeachFormField(
                    value = ageLabel,
                    onValueChange = { ageLabel = it },
                    label = "Usia",
                    modifier = Modifier.weight(1f)
                )
                PeachFormField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = "Berat (kg) *",
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Jenis Kelamin", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("F" to "Betina", "M" to "Jantan").forEach { (key, label) ->
                    val selected = gender == key
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) PeachLight else PureWhite,
                        border = BorderStroke(1.dp, if (selected) PeachPrimary else BorderSubtle),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { gender = key }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) PeachPrimaryDark else TextSecondary
                            )
                        }
                    }
                }
            }

            Text("Pet Health Record & Vaksinasi", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            PeachFormField(value = vaccineName, onValueChange = { vaccineName = it }, label = "Nama Vaksin")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PeachFormField(
                    value = vaccinatedAt,
                    onValueChange = { vaccinatedAt = it },
                    label = "Tanggal Vaksin",
                    modifier = Modifier.weight(1f)
                )
                PeachFormField(
                    value = vaccineValidUntil,
                    onValueChange = { vaccineValidUntil = it },
                    label = "Berlaku Hingga",
                    modifier = Modifier.weight(1f)
                )
            }
            PeachFormField(value = allergies, onValueChange = { allergies = it }, label = "Alergi Makanan / Obat")
            PeachFormField(value = specialNeeds, onValueChange = { specialNeeds = it }, label = "Kebutuhan Khusus")
            PeachFormField(
                value = medicalNotes,
                onValueChange = { medicalNotes = it },
                label = "Catatan Medis Tambahan",
                singleLine = false
            )

            if (validationError != null) {
                ErrorBanner(message = validationError!!)
            }

            PeachPrimaryButton(
                text = if (existingPet == null) "Simpan Hewan" else "Perbarui Data Hewan",
                loading = isBusy,
                testTag = "save_pet_button",
                onClick = {
                    val weight = weightText.replace(",", ".").toDoubleOrNull()
                    when {
                        name.trim().isEmpty() -> validationError = "Nama hewan wajib diisi."
                        breed.trim().isEmpty() -> validationError = "Ras hewan wajib diisi."
                        weight == null || weight <= 0.0 -> validationError = "Masukkan berat badan yang valid (> 0 kg)."
                        else -> {
                            validationError = null
                            onSave(
                                Pet(
                                    id = existingPet?.id ?: "",
                                    userId = existingPet?.userId ?: "",
                                    ownerName = existingPet?.ownerName ?: "",
                                    name = name.trim(),
                                    species = species,
                                    breed = breed.trim(),
                                    ageLabel = ageLabel.trim().ifBlank { "1 tahun" },
                                    birthDate = existingPet?.birthDate ?: "",
                                    gender = gender,
                                    weightKg = weight,
                                    photoKey = if (existingPet != null && existingPet.species == species) {
                                        existingPet.photoKey
                                    } else if (species == "dog") "dog_bruno" else "cat_mochi",
                                    photoUri = photoUri,
                                    allergies = allergies.trim().ifBlank { "Tidak ada" },
                                    specialNeeds = specialNeeds.trim().ifBlank { "Tidak ada" },
                                    medicalNotes = medicalNotes.trim(),
                                    vaccineName = vaccineName.trim(),
                                    vaccinatedAt = vaccinatedAt.trim(),
                                    vaccineValidUntil = vaccineValidUntil.trim(),
                                    vaccineVerified = existingPet?.vaccineVerified ?: false
                                )
                            )
                        }
                    }
                }
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun PetDetailScreen(
    pet: Pet,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onBookNow: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus ${pet.name}?") },
            text = { Text("Profil hewan dan catatan kesehatannya akan dihapus dari akun Anda.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDelete()
                }) {
                    Text("Hapus", color = StatusRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Batal")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        PeachTopBar(
            title = pet.name,
            onBack = onBack,
            trailingAction = {
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_pet_button")) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit hewan", tint = PeachPrimaryDark)
                    }
                    IconButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.testTag("delete_pet_button")) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus hewan", tint = StatusRed)
                    }
                }
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PetCarePhoto(
                photoKey = pet.photoKey,
                photoUri = pet.photoUri,
                contentDescription = pet.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(20.dp))
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PetStatPill(label = "Jenis", value = if (pet.species == "dog") "Anjing" else "Kucing", modifier = Modifier.weight(1f))
                PetStatPill(label = "Berat", value = "${pet.weightKg} kg", modifier = Modifier.weight(1f))
                PetStatPill(label = "Kelamin", value = if (pet.gender == "M") "Jantan" else "Betina", modifier = Modifier.weight(1f))
            }

            PeachCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.HealthAndSafety,
                            contentDescription = null,
                            tint = PeachPrimaryDark
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Pet Health Record",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    InfoKeyValueRow(
                        icon = Icons.Default.Vaccines,
                        label = "Vaksin",
                        value = "${pet.vaccineName.ifBlank { "-" }} (${if (pet.vaccineVerified) "Terverifikasi" else "Menunggu"})"
                    )
                    InfoKeyValueRow(
                        icon = Icons.Default.CalendarMonth,
                        label = "Berlaku Hingga",
                        value = pet.vaccineValidUntil.ifBlank { "-" }
                    )
                    InfoKeyValueRow(
                        icon = Icons.Default.WarningAmber,
                        label = "Alergi",
                        value = pet.allergies.ifBlank { "Tidak ada" }
                    )
                    InfoKeyValueRow(
                        icon = Icons.Default.MedicalServices,
                        label = "Kebutuhan Khusus",
                        value = pet.specialNeeds.ifBlank { "Tidak ada" }
                    )
                    if (pet.medicalNotes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = PeachLight.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Catatan medis: ${pet.medicalNotes}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            PeachPrimaryButton(
                text = "Titipkan ${pet.name}",
                onClick = onBookNow,
                testTag = "book_this_pet_button"
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PetStatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
        }
    }
}

@Composable
fun PeachFormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    testTag: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PeachPrimary,
            unfocusedBorderColor = BorderSubtle,
            focusedContainerColor = PureWhite,
            unfocusedContainerColor = PureWhite,
            focusedLabelColor = PeachPrimaryDark
        ),
        modifier = modifier
            .fillMaxWidth()
            .let { if (testTag != null) it.testTag(testTag) else it }
    )
}
