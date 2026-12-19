package com.example.data.auth

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.PetCareJsonDatabase
import com.example.data.model.PortalRole
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.authDataStore by preferencesDataStore(name = "petcare_session")
private val KEY_CURRENT_USER_ID = stringPreferencesKey("current_user_id")

object LocalAuthManager {

    fun observeCurrentUserId(context: Context): Flow<String?> {
        val appContext = context.applicationContext
        return appContext.authDataStore.data.map { prefs ->
            prefs[KEY_CURRENT_USER_ID]?.takeIf { it.isNotBlank() }
        }
    }

    suspend fun signInWithEmail(
        context: Context,
        email: String,
        password: String
    ): Result<UserProfile> {
        val cleanEmail = email.trim().lowercase()
        val cleanPassword = password.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Masukkan alamat email yang valid."))
        }
        if (cleanPassword.length < 4) {
            return Result.failure(IllegalArgumentException("Kata sandi minimal 4 karakter."))
        }

        val db = PetCareJsonDatabase.getInstance(context)
        val user = db.snapshot.value.users.firstOrNull {
            it.email.trim().equals(cleanEmail, ignoreCase = true)
        } ?: return Result.failure(IllegalArgumentException("Email atau kata sandi tidak sesuai."))

        if (user.password.isEmpty() || user.password != cleanPassword) {
            return Result.failure(IllegalArgumentException("Email atau kata sandi tidak sesuai."))
        }

        setActiveUser(context, user.id)
        return Result.success(user)
    }

    suspend fun registerCustomer(
        context: Context,
        name: String,
        email: String,
        phone: String,
        password: String
    ): Result<UserProfile> {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        val cleanPhone = phone.trim()
        val cleanPassword = password.trim()

        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("Nama lengkap wajib diisi."))
        }
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Masukkan alamat email yang valid."))
        }
        if (cleanPhone.length < 6) {
            return Result.failure(IllegalArgumentException("Nomor telepon tidak valid."))
        }
        if (cleanPassword.length < 6) {
            return Result.failure(IllegalArgumentException("Kata sandi minimal 6 karakter."))
        }

        val db = PetCareJsonDatabase.getInstance(context)
        val duplicate = db.snapshot.value.users.any {
            it.email.trim().equals(cleanEmail, ignoreCase = true)
        }
        if (duplicate) {
            return Result.failure(IllegalArgumentException("Email sudah terdaftar. Silakan masuk."))
        }

        val now = System.currentTimeMillis()
        val uid = "user_${UUID.randomUUID().toString().take(8)}"
        val newUser = UserProfile(
            id = uid,
            userId = uid,
            name = cleanName.take(100),
            email = cleanEmail.take(120),
            password = cleanPassword.take(80),
            phone = cleanPhone.take(30),
            photoKey = "cat_mochi",
            photoUri = null,
            role = PortalRole.CUSTOMER.wireValue,
            activePortal = PortalRole.CUSTOMER.wireValue,
            createdAt = now,
            updatedAt = now
        )

        db.update { current ->
            current.copy(users = current.users + newUser)
        }
        setActiveUser(context, uid)
        return Result.success(newUser)
    }

    suspend fun signOut(context: Context) {
        context.applicationContext.authDataStore.edit { prefs ->
            prefs.remove(KEY_CURRENT_USER_ID)
        }
    }

    private suspend fun setActiveUser(context: Context, userId: String) {
        context.applicationContext.authDataStore.edit { prefs ->
            prefs[KEY_CURRENT_USER_ID] = userId
        }
    }
}
