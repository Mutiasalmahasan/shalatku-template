
package com.example.shalatku

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun QiblaCard(
    direction: Double?,
    locationLabel: String?,
    modifier: Modifier = Modifier
) {
    if (direction == null) return

    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Arah Kiblat",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                "${direction.roundToInt()}° dari Utara"
            )

            locationLabel?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Compass(direction.toFloat())
        }
    }
}

@Composable
private fun Compass(qiblaDirection: Float) {
    val context = LocalContext.current

    val sensorManager = remember {
        context.getSystemService(
            Context.SENSOR_SERVICE
        ) as SensorManager
    }

    val sensor = remember {
        sensorManager.getDefaultSensor(
            Sensor.TYPE_ROTATION_VECTOR
        )
    }

    if (sensor == null) {
        Text("Sensor kompas tidak tersedia di perangkat ini.")
        return
    }

    var heading by remember {
        mutableStateOf(0f)
    }

    DisposableEffect(sensor) {
        val listener = object : SensorEventListener {

            override fun onSensorChanged(event: SensorEvent) {
                val matrix = FloatArray(9)

                SensorManager.getRotationMatrixFromVector(
                    matrix,
                    event.values
                )

                val orientation = FloatArray(3)

                SensorManager.getOrientation(
                    matrix,
                    orientation
                )

                heading = Math.toDegrees(
                    orientation[0].toDouble()
                ).toFloat()
            }

            override fun onAccuracyChanged(
                sensor: Sensor,
                accuracy: Int
            ) = Unit
        }

        sensorManager.registerListener(
            listener,
            sensor,
            SensorManager.SENSOR_DELAY_UI
        )

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    val angle = (qiblaDirection - heading + 360f) % 360f

    Text(
        "↑",
        style = MaterialTheme.typography.displayLarge,
        modifier = Modifier.graphicsLayer {
            rotationZ = angle
        }
    )
}
