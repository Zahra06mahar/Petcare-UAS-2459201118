package com.example.ui.screens.staff

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Booking
import com.example.data.util.persistPickedImageLocally
import com.example.ui.components.ErrorBanner
import com.example.ui.components.FilterChipRow
import com.example.ui.components.PeachCard
import com.example.ui.components.PeachPrimaryButton
import com.example.ui.components.PeachTopBar
import com.example.ui.components.PhotoPickerBox
import com.example.ui.screens.customer.PeachFormField
import com.example.ui.theme.PeachLight
import com.example.ui.theme.PeachPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmCream

@Composable
fun StaffMealLogScreen(
    booking: Booking,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSaveMealLog: (mealTime: String, foodType: String, portion: String, eatenStatus: String, note: String) -> Unit
) {
    var mealTime by remember(booking.id) { mutableStateOf("Pagi") }
    var foodType by remember(booking.id) { mutableStateOf("Dry food Royal Canin") }
    var portion by remember(booking.id) { mutableStateOf("100 gram") }
    var eatenStatus by remember(booking.id) { mutableStateOf("Habis") }
    var note by remember(booking.id) { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(WarmCream)) {
        PeachTopBar(title = "Catat Makan", subtitle = booking.petNames.joinToString(", "), onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Waktu Makan", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            FilterChipRow(
                options = listOf("Pagi" to "Pagi", "Siang" to "Siang", "Sore" to "Sore"),
                selectedKey = mealTime,
                onSelect = { mealTime = it }
            )
            PeachFormField(value = foodType, onValueChange = { foodType = it }, label = "Jenis Makanan")
            PeachFormField(value = portion, onValueChange = { portion = it }, label = "Porsi")
            Text("Status Makan", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            FilterChipRow(
                options = listOf("Habis" to "Habis", "Setengah" to "Setengah", "Tidak Mau" to "Tidak Mau"),
                selectedKey = eatenStatus,
                onSelect = { eatenStatus = it }
            )
            PeachFormField(value = note, onValueChange = { note = it }, label = "Catatan Tambahan", singleLine = false)

            PeachPrimaryButton(
                text = "Simpan Catatan Makan",
                loading = isBusy,
                testTag = "save_meal_log_button",
                onClick = { onSaveMealLog(mealTime, foodType, portion, eatenStatus, note) }
            )
        }
    }
}

@Composable
fun StaffActivityLogScreen(
    booking: Booking,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSaveActivityLog: (activityType: String, durationMinutes: Long, note: String) -> Unit
) {
    var activityType by remember(booking.id) { mutableStateOf("Bermain") }
    var durationText by remember(booking.id) { mutableStateOf("30") }
    var note by remember(booking.id) { mutableStateOf("Ceria dan aktif di area bermain.") }

    Column(modifier = Modifier.fillMaxSize().background(WarmCream)) {
        PeachTopBar(title = "Catat Aktivitas", subtitle = booking.petNames.joinToString(", "), onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Jenis Aktivitas", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            FilterChipRow(
                options = listOf("Bermain" to "Bermain", "Jalan-jalan" to "Jalan-jalan", "Grooming" to "Grooming", "Istirahat" to "Istirahat"),
                selectedKey = activityType,
                onSelect = { activityType = it }
            )
            PeachFormField(
                value = durationText,
                onValueChange = { durationText = it },
                label = "Durasi (menit)",
                keyboardType = KeyboardType.Number
            )
            PeachFormField(value = note, onValueChange = { note = it }, label = "Deskripsi Aktivitas", singleLine = false)

            PeachPrimaryButton(
                text = "Simpan Aktivitas",
                loading = isBusy,
                testTag = "save_activity_log_button",
                onClick = {
                    val mins = (durationText.toLongOrNull() ?: 20L).coerceIn(1L, 1440L)
                    onSaveActivityLog(activityType, mins, note)
                }
            )
        }
    }
}

@Composable
fun StaffConditionLogScreen(
    booking: Booking,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSaveConditionLog: (conditionStatus: String, description: String, contactEmergency: Boolean) -> Unit
) {
    var condition by remember(booking.id) { mutableStateOf("sehat") }
    var description by remember(booking.id) { mutableStateOf("") }
    var contactEmergency by remember(booking.id) { mutableStateOf(false) }
    var errorMsg by remember(booking.id) { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(WarmCream)) {
        PeachTopBar(title = "Catat Kondisi / Darurat", subtitle = booking.petNames.joinToString(", "), onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Status Kondisi", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            FilterChipRow(
                options = listOf("sehat" to "Sehat", "perhatian" to "Perlu Perhatian", "darurat" to "Darurat"),
                selectedKey = condition,
                onSelect = {
                    condition = it
                    if (it == "darurat") contactEmergency = true
                }
            )
            PeachFormField(
                value = description,
                onValueChange = { description = it },
                label = "Observasi / Gejala",
                singleLine = false
            )
            PeachCard(containerColor = PeachLight.copy(alpha = 0.65f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Kirim peringatan ke pemilik", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("Pemilik menerima notifikasi prioritas di aplikasi.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Switch(
                        checked = contactEmergency,
                        onCheckedChange = { contactEmergency = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = PeachPrimary)
                    )
                }
            }
            if (errorMsg != null) ErrorBanner(errorMsg!!)
            PeachPrimaryButton(
                text = "Simpan Kondisi",
                loading = isBusy,
                testTag = "save_condition_log_button",
                onClick = {
                    if (description.trim().isEmpty()) {
                        errorMsg = "Tuliskan observasi kondisi hewan terlebih dahulu."
                    } else {
                        errorMsg = null
                        onSaveConditionLog(condition, description, contactEmergency)
                    }
                }
            )
        }
    }
}

@Composable
fun StaffUploadPhotoScreen(
    booking: Booking,
    isBusy: Boolean,
    onBack: () -> Unit,
    onUploadPhoto: (photoUri: String?, caption: String, showToOwner: Boolean) -> Unit
) {
    val context = LocalContext.current
    var photoUri by remember(booking.id) { mutableStateOf<String?>(null) }
    var caption by remember(booking.id) { mutableStateOf("") }
    var showToOwner by remember(booking.id) { mutableStateOf(true) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            photoUri = persistPickedImageLocally(context, uri, "care_${booking.bookingCode}") ?: uri.toString()
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(WarmCream)) {
        PeachTopBar(title = "Upload Foto Hewan", subtitle = booking.petNames.joinToString(", "), onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PhotoPickerBox(
                label = "Pilih foto terbaru hewan",
                photoUri = photoUri,
                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                height = 180.dp
            )
            PeachFormField(
                value = caption,
                onValueChange = { caption = it },
                label = "Keterangan foto untuk pemilik",
                singleLine = false
            )
            PeachCard(containerColor = PeachLight.copy(alpha = 0.65f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Tampilkan di Live Pet Update", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("Kirim notifikasi foto terbaru ke pemilik hewan.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Switch(
                        checked = showToOwner,
                        onCheckedChange = { showToOwner = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = PeachPrimary)
                    )
                }
            }
            PeachPrimaryButton(
                text = "Kirim Update Foto",
                loading = isBusy,
                testTag = "save_photo_log_button",
                onClick = { onUploadPhoto(photoUri, caption.ifBlank { "Foto kondisi terbaru" }, showToOwner) }
            )
        }
    }
}
