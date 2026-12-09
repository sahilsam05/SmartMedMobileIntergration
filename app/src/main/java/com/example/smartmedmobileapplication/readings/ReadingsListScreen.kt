package com.example.smartmedmobileapplication.readings

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.smartmedmobileapplication.R
import com.example.smartmedmobileapplication.data.Datasource
import com.example.smartmedmobileapplication.model.Reading
import com.example.smartmedmobileapplication.model.Sensor
import com.example.smartmedmobileapplication.model.TemperatureStatus
import com.example.smartmedmobileapplication.model.formattedTime
import com.example.smartmedmobileapplication.model.status
import com.example.smartmedmobileapplication.ui.theme.SmartMedMobileApplicationTheme
import com.example.smartmedmobileapplication.ui.theme.color

import com.example.smartmedmobileapplication.data.UserPreferencesRepository

/**
 * Scrollable list of readings (LazyColumn of Cards, like the Affirmations codelab),
 * with a summary card at the top.
 */
@Composable
fun ReadingsListScreen(
    readings: List<Reading>,
    sensors: List<Sensor>,
    onReadingClick: (Reading) -> Unit,
    isFahrenheit: Boolean = false,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            SummaryCard(readings = readings, isFahrenheit = isFahrenheit, modifier = Modifier.padding(bottom = 8.dp))
        }
        items(readings, key = { it.id }) { reading ->
            ReadingCard(
                reading = reading,
                sensorName = sensors.find { it.id == reading.sensorId }?.name
                    ?: stringResource(R.string.unknown_sensor),
                isFahrenheit = isFahrenheit,
                onClick = { onReadingClick(reading) }
            )
        }
    }
}

@Composable
fun SummaryCard(readings: List<Reading>, isFahrenheit: Boolean = false, modifier: Modifier = Modifier) {
    val average = if (readings.isEmpty()) 0.0 else readings.map { it.temperature }.average()
    val outOfRange = readings.count { it.status() != TemperatureStatus.SAFE }
    val avgText = UserPreferencesRepository.formatTemperature(average, isFahrenheit)

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.summary_title),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.padding(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SummaryStat(label = stringResource(R.string.summary_total), value = readings.size.toString())
                SummaryStat(
                    label = stringResource(R.string.summary_average),
                    value = avgText
                )
                SummaryStat(label = stringResource(R.string.summary_out_of_range), value = outOfRange.toString())
            }
        }
    }
}

@Composable
private fun SummaryStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleLarge)
        Text(text = label, style = MaterialTheme.typography.labelLarge)
    }
}

/**
 * One reading in the list.
 */
@Composable
fun ReadingCard(
    reading: Reading,
    sensorName: String,
    onClick: () -> Unit,
    isFahrenheit: Boolean = false,
    modifier: Modifier = Modifier
) {
    val status = reading.status()
    val tempText = UserPreferencesRepository.formatTemperature(reading.temperature, isFahrenheit)
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusIcon(status = status)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tempText,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "${reading.formattedTime()} · $sensorName",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusBadge(status = status)
        }
    }
}

@Composable
fun StatusIcon(status: TemperatureStatus, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(44.dp)
            .background(status.color().copy(alpha = 0.15f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (status == TemperatureStatus.SAFE) Icons.Filled.CheckCircle else Icons.Filled.Warning,
            contentDescription = stringResource(status.labelRes),
            tint = status.color()
        )
    }
}

@Composable
fun StatusBadge(status: TemperatureStatus, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = status.color(),
        contentColor = Color.White,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = stringResource(status.labelRes),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ReadingCardPreview() {
    SmartMedMobileApplicationTheme {
        ReadingCard(
            reading = Reading(id = 1, sensorId = 1, temperature = 31.4, timestamp = "2026-12-05T12:20:00"),
            sensorName = "Travel Case Sensor",
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ReadingsListScreenPreview() {
    val datasource = Datasource()
    SmartMedMobileApplicationTheme {
        ReadingsListScreen(
            readings = datasource.loadReadings(),
            sensors = datasource.loadSensors(),
            onReadingClick = {}
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun ReadingsListScreenDarkPreview() {
    val datasource = Datasource()
    SmartMedMobileApplicationTheme(darkTheme = true) {
        Surface {
            ReadingsListScreen(
                readings = datasource.loadReadings(),
                sensors = datasource.loadSensors(),
                onReadingClick = {}
            )
        }
    }
}

@Preview(name = "Readings List Fahrenheit", showBackground = true)
@Composable
fun ReadingsListScreenFahrenheitPreview() {
    val datasource = Datasource()
    SmartMedMobileApplicationTheme {
        ReadingsListScreen(
            readings = datasource.loadReadings(),
            sensors = datasource.loadSensors(),
            isFahrenheit = true,
            onReadingClick = {}
        )
    }
}
