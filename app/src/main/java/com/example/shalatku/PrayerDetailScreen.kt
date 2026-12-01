package com.example.shalatku   // samakan dengan TrackerScreen.kt

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PrayerDetailScreen(
    prayer: Prayer?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        if (prayer == null) {
            Text("Prayer not found")
        } else {
            Text(prayer.name, style = MaterialTheme.typography.headlineMedium)
            Text(prayer.time)
        }
        Button(onClick = onBack) { Text("Back") }
    }
}