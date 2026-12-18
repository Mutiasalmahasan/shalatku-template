
package com.example.shalatku.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class LocationProvider(private val context: Context) {

    @SuppressLint("MissingPermission")
    suspend fun getLastLocation(): Pair<Double, Double> =
        suspendCancellableCoroutine { cont ->

            val fineGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            val coarseGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (!fineGranted && !coarseGranted) {
                Log.e("LOKASI", "Izin lokasi belum diberikan")
                cont.resume(FALLBACK)
                return@suspendCancellableCoroutine
            }

            val client =
                LocationServices.getFusedLocationProviderClient(context)

            val cancellationToken = CancellationTokenSource()

            cont.invokeOnCancellation {
                cancellationToken.cancel()
            }

            try {
                client.getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    cancellationToken.token
                )
                    .addOnSuccessListener { location ->
                        if (!cont.isActive) return@addOnSuccessListener

                        if (location != null) {
                            val result =
                                location.latitude to location.longitude

                            Log.d(
                                "LOKASI",
                                "Latitude: ${location.latitude}, Longitude: ${location.longitude}"
                            )

                            cont.resume(result)
                        } else {
                            Log.e(
                                "LOKASI",
                                "Lokasi tidak ditemukan, menggunakan fallback"
                            )
                            cont.resume(FALLBACK)
                        }
                    }
                    .addOnFailureListener { error ->
                        if (!cont.isActive) return@addOnFailureListener

                        Log.e("LOKASI", "Gagal mengambil lokasi", error)
                        cont.resume(FALLBACK)
                    }

            } catch (error: SecurityException) {
                Log.e("LOKASI", "Izin lokasi bermasalah", error)
                if (cont.isActive) cont.resume(FALLBACK)
            }
        }

    companion object {
        val FALLBACK = -7.7956 to 110.3695
    }
}
