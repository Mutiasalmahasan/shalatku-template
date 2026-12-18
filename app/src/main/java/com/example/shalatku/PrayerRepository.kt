
package com.example.shalatku.data

import com.example.shalatku.Prayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PrayerRepository {

    // Tahap 4: Jadwal salat dari AlAdhan API
    suspend fun getPrayersFromApi(
        latitude: Double,
        longitude: Double
    ): List<Prayer> = withContext(Dispatchers.IO) {

        val today = SimpleDateFormat(
            "dd-MM-yyyy",
            Locale.US
        ).format(Date())

        val response = AladhanClient.api.getTimings(
            date = today,
            latitude = latitude,
            longitude = longitude,
            method = 4
        )

        val timings = response.data.timings

        fun time(key: String): String {
            return timings[key]?.take(5) ?: "--:--"
        }

        listOf(
            Prayer("Subuh", time("Fajr")),
            Prayer("Dzuhur", time("Dhuhr")),
            Prayer("Ashar", time("Asr")),
            Prayer("Maghrib", time("Maghrib")),
            Prayer("Isya", time("Isha"))
        )
    }

    // Tahap 5: Mengambil arah kiblat dari AlAdhan API
    suspend fun getQiblaDirection(
        latitude: Double,
        longitude: Double
    ): Pair<Double, String> = withContext(Dispatchers.IO) {

        val response = AladhanClient.api.getQibla(
            latitude = latitude,
            longitude = longitude
        )

        val direction = response.data.direction

        val locationLabel = String.format(
            Locale.US,
            "Lokasi: %.4f, %.4f",
            latitude,
            longitude
        )

        Pair(direction, locationLabel)
    }

    // Pengujian kondisi gagal
    suspend fun getPrayersWithFailure(): List<Prayer> =
        withContext(Dispatchers.IO) {
            delay(1000L)
            throw IOException("No connection")
        }

    // Tahap 1: Reminder Retrofit
    suspend fun getReminder(): String =
        withContext(Dispatchers.IO) {
            RetrofitClient.api.getReminder(1).title
        }
}
