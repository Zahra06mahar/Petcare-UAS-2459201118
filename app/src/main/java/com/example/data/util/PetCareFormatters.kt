package com.example.data.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

private val indonesiaLocale = Locale.forLanguageTag("id-ID")
private val isoDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
private val displayDateFormat = SimpleDateFormat("dd MMM yyyy", indonesiaLocale)
private val shortDateFormat = SimpleDateFormat("dd MMM", indonesiaLocale)
private val timeFormat = SimpleDateFormat("HH.mm", indonesiaLocale)

fun formatRupiah(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(indonesiaLocale)
    return "Rp${formatter.format(amount)}"
}

fun formatShortRupiah(amount: Long): String {
    return when {
        amount >= 1_000_000L -> {
            val jt = amount / 1_000_000.0
            val formatted = if (jt % 1.0 == 0.0) jt.toInt().toString() else String.format(indonesiaLocale, "%.1f", jt)
            "Rp${formatted}jt"
        }
        amount >= 1_000L -> "Rp${amount / 1_000L}rb"
        else -> formatRupiah(amount)
    }
}

fun todayIsoDate(): String = synchronized(isoDateFormat) {
    isoDateFormat.format(Date())
}

fun addDaysIsoDate(baseIso: String, days: Int): String {
    val parsed = parseIsoDate(baseIso) ?: Date()
    val cal = Calendar.getInstance()
    cal.time = parsed
    cal.add(Calendar.DAY_OF_MONTH, days)
    return synchronized(isoDateFormat) { isoDateFormat.format(cal.time) }
}

fun millisToIsoDate(millis: Long): String = synchronized(isoDateFormat) {
    isoDateFormat.format(Date(millis))
}

fun parseIsoDate(iso: String): Date? = try {
    if (iso.length != 10) null else synchronized(isoDateFormat) { isoDateFormat.parse(iso) }
} catch (_: Exception) {
    null
}

fun formatDisplayDate(iso: String): String {
    val d = parseIsoDate(iso) ?: return iso
    return synchronized(displayDateFormat) { displayDateFormat.format(d) }
}

fun formatDateRange(checkInIso: String, checkOutIso: String): String {
    val dIn = parseIsoDate(checkInIso) ?: return "$checkInIso - $checkOutIso"
    val dOut = parseIsoDate(checkOutIso) ?: return "$checkInIso - $checkOutIso"
    return if (checkInIso == checkOutIso) {
        synchronized(displayDateFormat) { displayDateFormat.format(dIn) }
    } else {
        val start = synchronized(shortDateFormat) { shortDateFormat.format(dIn) }
        val end = synchronized(displayDateFormat) { displayDateFormat.format(dOut) }
        "$start - $end"
    }
}

fun calculateDurationDays(checkInIso: String, checkOutIso: String, serviceType: String): Long {
    if (serviceType == "daycare") return 1L
    val start = parseIsoDate(checkInIso) ?: return 1L
    val end = parseIsoDate(checkOutIso) ?: return 1L
    val diff = TimeUnit.MILLISECONDS.toDays(end.time - start.time)
    return maxOf(1L, diff)
}

fun formatTimestampTime(millis: Long?): String {
    val d = millis?.let { Date(it) } ?: return "Baru saja"
    return synchronized(timeFormat) { timeFormat.format(d) }
}

fun formatTimestampDate(millis: Long?): String {
    val d = millis?.let { Date(it) } ?: return "-"
    return synchronized(shortDateFormat) { shortDateFormat.format(d) }
}

/**
 * Smart Room Availability overlap check:
 * Check-out day MAY equal next booking's check-in day (existing.checkIn < newCheckOut && existing.checkOut > newCheckIn).
 */
fun datesOverlap(
    existingCheckIn: String,
    existingCheckOut: String,
    newCheckIn: String,
    newCheckOut: String
): Boolean {
    if (existingCheckIn.isBlank() || existingCheckOut.isBlank()) return false
    return existingCheckIn < newCheckOut && existingCheckOut > newCheckIn
}

fun persistPickedImageLocally(context: Context, uri: Uri, prefix: String): String? {
    return try {
        val dir = File(context.filesDir, "petcare_photos").apply { mkdirs() }
        val file = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        file.absolutePath
    } catch (_: Exception) {
        null
    }
}

fun statusLabel(status: String): String = when (status) {
    "menunggu_pembayaran" -> "Menunggu Pembayaran"
    "menunggu_verifikasi" -> "Menunggu Verifikasi"
    "dikonfirmasi" -> "Dikonfirmasi"
    "check_in" -> "Sedang Dititipkan"
    "selesai" -> "Selesai"
    "dibatalkan" -> "Dibatalkan"
    "ditolak" -> "Ditolak"
    "menunggu" -> "Menunggu"
    "valid" -> "Terverifikasi"
    "sehat" -> "Sehat"
    "perhatian" -> "Perlu Perhatian"
    "darurat" -> "Darurat"
    "aktif" -> "Aktif"
    "perawatan" -> "Perawatan"
    "cuti" -> "Cuti"
    else -> status.replaceFirstChar { it.uppercase() }
}
