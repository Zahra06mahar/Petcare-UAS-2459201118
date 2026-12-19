package com.example.data.local

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

class PetCareJsonDatabase private constructor(
    private val appContext: Context
) {
    private val mutex = Mutex()
    private val dbFile = File(appContext.filesDir, DATABASE_FILE_NAME)

    private val _snapshot = MutableStateFlow(loadOrSeedInitial())
    val snapshot: StateFlow<PetCareDatabaseSnapshot> = _snapshot.asStateFlow()

    val databaseFilePath: String
        get() = dbFile.absolutePath

    private fun loadOrSeedInitial(): PetCareDatabaseSnapshot {
        if (dbFile.exists()) {
            val loaded = runCatching {
                PetCareJsonMapper.fromJsonString(dbFile.readText())
            }.getOrNull()
            if (loaded != null && loaded.users.isNotEmpty()) {
                return loaded
            }
        }
        val seedJson = appContext.assets.open(DATABASE_FILE_NAME).bufferedReader().use { it.readText() }
        val seeded = PetCareJsonMapper.fromJsonString(seedJson)
        writeFileAtomically(PetCareJsonMapper.toJsonString(seeded))
        return seeded
    }

    suspend fun <T> mutate(transform: (PetCareDatabaseSnapshot) -> Pair<PetCareDatabaseSnapshot, T>): T {
        return mutex.withLock {
            withContext(Dispatchers.IO) {
                val (updated, result) = transform(_snapshot.value)
                writeFileAtomically(PetCareJsonMapper.toJsonString(updated))
                _snapshot.value = updated
                result
            }
        }
    }

    suspend fun update(transform: (PetCareDatabaseSnapshot) -> PetCareDatabaseSnapshot) {
        mutate { current -> transform(current) to Unit }
    }

    suspend fun resetFromAssets(): PetCareDatabaseSnapshot {
        return mutex.withLock {
            withContext(Dispatchers.IO) {
                val seedJson = appContext.assets.open(DATABASE_FILE_NAME).bufferedReader().use { it.readText() }
                val seeded = PetCareJsonMapper.fromJsonString(seedJson)
                writeFileAtomically(PetCareJsonMapper.toJsonString(seeded))
                _snapshot.value = seeded
                seeded
            }
        }
    }

    private fun writeFileAtomically(content: String) {
        dbFile.parentFile?.mkdirs()
        val tempFile = File(dbFile.parentFile, "$DATABASE_FILE_NAME.tmp")
        tempFile.writeText(content)
        if (!tempFile.renameTo(dbFile)) {
            dbFile.writeText(content)
            tempFile.delete()
        }
    }

    companion object {
        const val DATABASE_FILE_NAME = "petcare_database.json"

        @Volatile
        private var instance: PetCareJsonDatabase? = null

        fun getInstance(context: Context): PetCareJsonDatabase {
            return instance ?: synchronized(this) {
                instance ?: PetCareJsonDatabase(context.applicationContext).also { instance = it }
            }
        }
    }
}
