package com.example.shalatku

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.shalatku.ui.theme.ShalatkuTheme

@Composable
fun HomeScreen(
    prayers: List<Prayer>,
    selectedDay: Int,
    onSelectDay: (Int) -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    reminder: String? = null,
    qiblaDirection: Double? = null,
    locationLabel: String? = null,
    onLoad: () -> Unit = {},
    onLoadWithError: () -> Unit = {},
    onCancel: () -> Unit = {}
) {
    if (expanded) {
        Row(modifier) {
            PrayerList(
                prayers, selectedDay, onSelectDay,
                isLoading, errorMessage, reminder,
                onLoad, onLoadWithError, onCancel,
                Modifier.weight(1f)
            )
            QiblaCard(
                qiblaDirection, locationLabel,
                Modifier.weight(1f).fillMaxHeight().padding(16.dp)
            )
        }
    } else {
        PrayerList(
            prayers, selectedDay, onSelectDay,
            isLoading, errorMessage, reminder,
            onLoad, onLoadWithError, onCancel,
            modifier,
            qiblaContent = {
                QiblaCard(qiblaDirection, locationLabel, Modifier.padding(horizontal = 16.dp))
            }
        )
    }
}

@Composable
private fun PrayerList(
    prayers: List<Prayer>,
    selectedDay: Int,
    onSelectDay: (Int) -> Unit,
    isLoading: Boolean,
    errorMessage: String?,
    reminder: String?,
    onLoad: () -> Unit,
    onLoadWithError: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    qiblaContent: (@Composable () -> Unit)? = null
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            DateStrip(sampleDays, selectedDay, onSelectDay, Modifier.padding(bottom = 8.dp))
        }
        item {
            HeroCard(sampleDays.getOrNull(selectedDay), Modifier.padding(horizontal = 16.dp))
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onLoad,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) { Text("Load") }
                Button(
                    onClick = onLoadWithError,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) { Text("Load (fail)") }
                Button(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) { Text("Cancel") }
            }
        }
        if (isLoading) {
            item {
                Box(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
        errorMessage?.let { msg ->
            item {
                Text(
                    "Error: $msg",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
        reminder?.let { r ->
            item {
                Text(
                    r,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
        item {
            Text(
                "Today's prayer times",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        items(prayers, key = { it.name }) { prayer ->
            PrayerCard(prayer, Modifier.padding(horizontal = 16.dp))
        }
        qiblaContent?.let { content -> item { content() } }
    }
}

@Composable
private fun HeroCard(day: DayLabel?, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Box(Modifier.padding(16.dp)) {
            Text(
                text = if (day != null) "Shalatku · ${day.weekday} ${day.date}" else "Shalatku",
                style = MaterialTheme.typography.headlineMedium
            )
        }
    }
}

@Composable
fun PrayerCard(prayer: Prayer, modifier: Modifier = Modifier) {
    Card(
        modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "${prayer.name}, ${prayer.time}"
            }
    ) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(prayer.name, style = MaterialTheme.typography.titleMedium)
            Text(prayer.time, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    ShalatkuTheme {
        HomeScreen(samplePrayers, selectedDay = 2, onSelectDay = {})
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun HomeScreenDarkPreview() {
    ShalatkuTheme {
        HomeScreen(samplePrayers, selectedDay = 2, onSelectDay = {})
    }
}