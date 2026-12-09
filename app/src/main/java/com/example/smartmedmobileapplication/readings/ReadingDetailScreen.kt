package com.example.smartmedmobileapplication.readings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.smartmedmobileapplication.R
import com.example.smartmedmobileapplication.data.UserPreferencesRepository
import com.example.smartmedmobileapplication.model.Reading
import com.example.smartmedmobileapplication.model.Sensor
import com.example.smartmedmobileapplication.model.TemperatureLimits
import com.example.smartmedmobileapplication.model.TemperatureStatus
import com.example.smartmedmobileapplication.model.formattedDateTime
import com.example.smartmedmobileapplication.model.status
import com.example.smartmedmobileapplication.ui.theme.SmartMedMobileApplicationTheme
import com.example.smartmedmobileapplication.ui.theme.color

@Composable
fun ReadingDetailScreen(
    reading: Reading?,
    sensor: Sensor?,
    isFahrenheit: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (reading == null) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(text = stringResource(R.string.reading_not_found))
        }
        return
    }

    val status = reading.status()
    val tempText = UserPreferencesRepository.formatTemperature(reading.temperature, isFahrenheit)

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Big temperature card coloured by status
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = status.color().copy(alpha = 0.12f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                StatusIcon(status = status, modifier = Modifier.size(56.dp))
                Text(
                    text = tempText,
                    style = MaterialTheme.typography.displayMedium,
                    color = status.color(),
                    modifier = Modifier.padding(top = 8.dp)
                )
                StatusBadge(status = status, modifier = Modifier.padding(top = 8.dp))
                Text(
                    text = stringResource(
                        when (status) {
                            TemperatureStatus.SAFE -> R.string.advice_safe
                            TemperatureStatus.TOO_HIGH -> R.string.advice_too_high
                            TemperatureStatus.TOO_LOW -> R.string.advice_too_low
                        }
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }

        // Coil Image Card for Sensor hardware illustration
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = "https://raw.githubusercontent.com/coil-kt/coil/main/logo.svg",
                    contentDescription = "Sensor Location",
                    error = painterResource(R.drawable.ic_launcher_foreground),
                    placeholder = painterResource(R.drawable.ic_launcher_foreground),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
                Spacer(modifier = Modifier.size(16.dp))
                Column {
                    Text(
                        text = sensor?.name ?: stringResource(R.string.unknown_sensor),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Location: ${sensor?.location ?: "-"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Details card
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                DetailRow(stringResource(R.string.time_label), reading.formattedDateTime())
                HorizontalDivider()
                DetailRow(
                    stringResource(R.string.sensor_label),
                    sensor?.name ?: stringResource(R.string.unknown_sensor)
                )
                HorizontalDivider()
                DetailRow(stringResource(R.string.location_label), sensor?.location ?: "-")
                HorizontalDivider()
                DetailRow(stringResource(R.string.reading_id_label), "#${reading.id}")
                HorizontalDivider()
                DetailRow(
                    stringResource(R.string.safe_range_label),
                    stringResource(
                        R.string.safe_range_value,
                        TemperatureLimits.MIN_TEMPERATURE,
                        TemperatureLimits.MAX_TEMPERATURE
                    )
                )
                HorizontalDivider()
                DetailRow(
                    stringResource(R.string.difference_label),
                    when (status) {
                        TemperatureStatus.TOO_HIGH -> stringResource(
                            R.string.over_limit,
                            reading.temperature - TemperatureLimits.MAX_TEMPERATURE
                        )
                        TemperatureStatus.TOO_LOW -> stringResource(
                            R.string.under_limit,
                            TemperatureLimits.MIN_TEMPERATURE - reading.temperature
                        )
                        TemperatureStatus.SAFE -> stringResource(R.string.within_limits)
                    }
                )
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = value, style = MaterialTheme.typography.labelLarge)
    }
}

@Preview(showBackground = true)
@Composable
fun ReadingDetailScreenPreview() {
    SmartMedMobileApplicationTheme {
        ReadingDetailScreen(
            reading = Reading(id = 13, sensorId = 1, temperature = 32.2, timestamp = "2026-12-05T12:00:00"),
            sensor = Sensor(id = 1, name = "Travel Case Sensor", location = "Insulin travel case"),
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Preview(name = "Reading Detail - Safe Range", showBackground = true)
@Composable
fun ReadingDetailScreenSafePreview() {
    SmartMedMobileApplicationTheme {
        ReadingDetailScreen(
            reading = Reading(id = 1, sensorId = 1, temperature = 22.4, timestamp = "2026-12-05T08:00:00"),
            sensor = Sensor(id = 1, name = "Travel Case Sensor", location = "Insulin travel case"),
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Preview(name = "Reading Detail - Too Low", showBackground = true)
@Composable
fun ReadingDetailScreenTooLowPreview() {
    SmartMedMobileApplicationTheme {
        ReadingDetailScreen(
            reading = Reading(id = 22, sensorId = 1, temperature = 12.1, timestamp = "2026-12-05T15:00:00"),
            sensor = Sensor(id = 1, name = "Travel Case Sensor", location = "Insulin travel case"),
            isFahrenheit = true,
            modifier = Modifier.fillMaxSize()
        )
    }
}
