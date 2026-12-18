package com.example.shalatku.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.dataStore by preferencesDataStore(name = "salatku_settings")

object SalatKuPreferencesKeys {
    val ROUND_SIZE = intPreferencesKey("round_size")
}

interface SettingsStore {
    val roundSize: Flow<Int>
    suspend fun setRoundSize(size: Int)
}

class SalatKuSettingsRepository(private val context: Context) : SettingsStore {
    override val roundSize: Flow<Int> = context.dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs -> prefs[SalatKuPreferencesKeys.ROUND_SIZE] ?: 33 }

    override suspend fun setRoundSize(size: Int) {
        context.dataStore.edit { it[SalatKuPreferencesKeys.ROUND_SIZE] = size }
    }
}