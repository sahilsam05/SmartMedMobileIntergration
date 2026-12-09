package com.example.smartmedmobileapplication.live

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.smartmedmobileapplication.R
import com.example.smartmedmobileapplication.model.Alert
import com.example.smartmedmobileapplication.model.AlertType
import com.example.smartmedmobileapplication.model.Reading
import com.example.smartmedmobileapplication.model.TemperatureLimits
import com.example.smartmedmobileapplication.model.TemperatureStatus
import com.example.smartmedmobileapplication.model.formatDateTime
import com.example.smartmedmobileapplication.model.formatTime
import com.example.smartmedmobileapplication.model.temperatureStatus
import com.example.smartmedmobileapplication.ui.theme.ColdBlue
import com.example.smartmedmobileapplication.ui.theme.HotRed
import com.example.smartmedmobileapplication.ui.theme.SmartMedMobileApplicationTheme
import com.example.smartmedmobileapplication.ui.theme.SafeGreen
import com.example.smartmedmobileapplication.ui.theme.color

/**
 * Shows loading, error or the live data
 */
@Composable
fun MonitorScreen(
    uiState: MonitorUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (uiState) {
        is MonitorUiState.Loading -> LoadingScreen(modifier = modifier)
        is MonitorUiState.Success -> MonitorContent(uiState = uiState, modifier = modifier)
        is MonitorUiState.Error -> ErrorScreen(message = uiState.message, onRetry = onRetry, modifier = modifier)
    }
}

@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Text(text = stringResource(R.string.loading), modifier = Modifier.padding(top = 16.dp))
    }
}

@Composable
fun ErrorScreen(message: Int, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Filled.Warning,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(48.dp)
        )
        Text(
            text = stringResource(message),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(16.dp)
        )
        Button(onClick = onRetry) {
            Text(stringResource(R.string.retry))
        }
    }
}

@Composable
fun MonitorContent(uiState: MonitorUiState.Success, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AnimatedVisibility(visible = uiState.connectionProblem) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.connection_problem),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
        item {
            if (uiState.latestReading != null) {
                CurrentTemperatureCard(reading = uiState.latestReading)
            } else {
                Text(text = stringResource(R.string.no_readings))
            }
        }
        item {
            Text(
                text = stringResource(R.string.last_updated, uiState.lastUpdated),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (uiState.recentReadings.size >= 2) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.chart_title, uiState.recentReadings.size),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        TemperatureChart(readings = uiState.recentReadings)
                    }
                }
            }
        }
        item {
            Text(
                text = stringResource(R.string.alerts_title, uiState.alerts.size),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        if (uiState.alerts.isEmpty()) {
            item { Text(text = stringResource(R.string.no_alerts)) }
        } else {
            items(uiState.alerts, key = { it.key }) { alert ->
                AlertCard(alert = alert)
            }
        }
    }
}

/**
 * Big card with the latest temperature.
 * Animations: background colour fades between statuses, the number counts to the
 * new value, the status text animates, and the icon pulses when out of range.
 */
@Composable
fun CurrentTemperatureCard(reading: Reading, modifier: Modifier = Modifier) {
    val status = temperatureStatus(reading.temperature)

    val backgroundColor by animateColorAsState(
        targetValue = status.color(),
        animationSpec = tween(durationMillis = 600),
        label = "statusColor"
    )
    val animatedTemperature by animateFloatAsState(
        targetValue = reading.temperature.toFloat(),
        animationSpec = tween(durationMillis = 800),
        label = "temperature"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(animation = tween(600), repeatMode = RepeatMode.Reverse),
        label = "pulseScale"
    )
    val iconScale = if (status == TemperatureStatus.SAFE) 1f else pulseScale

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = backgroundColor, contentColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = if (status == TemperatureStatus.SAFE) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                contentDescription = null,
                modifier = Modifier
                    .size(48.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
            )
            Text(
                text = stringResource(R.string.current_temperature),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = stringResource(R.string.temperature_value, animatedTemperature),
                style = MaterialTheme.typography.displayMedium
            )
            AnimatedContent(targetState = status, label = "statusText") { targetStatus ->
                Text(
                    text = stringResource(targetStatus.labelRes),
                    style = MaterialTheme.typography.titleLarge
                )
            }
            Text(
                text = stringResource(
                    R.string.safe_range,
                    TemperatureLimits.MIN_TEMPERATURE,
                    TemperatureLimits.MAX_TEMPERATURE
                ),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

/**
 * Simple line chart drawn with Canvas. The green band is the safe range and
 * each point is coloured by its status.
 */
@Composable
fun TemperatureChart(readings: List<Reading>, modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.primary
    val safeBandColor = SafeGreen.copy(alpha = 0.15f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
    ) {
        if (readings.size < 2) return@Canvas
        val temperatures = readings.map { it.temperature }
        val minY = minOf(temperatures.min(), TemperatureLimits.MIN_TEMPERATURE) - 2
        val maxY = maxOf(temperatures.max(), TemperatureLimits.MAX_TEMPERATURE) + 2

        fun yFor(temperature: Double): Float =
            (size.height * (1 - (temperature - minY) / (maxY - minY))).toFloat()

        val stepX = size.width / (readings.size - 1)

        // Safe range band
        val bandTop = yFor(TemperatureLimits.MAX_TEMPERATURE)
        val bandBottom = yFor(TemperatureLimits.MIN_TEMPERATURE)
        drawRect(
            color = safeBandColor,
            topLeft = Offset(0f, bandTop),
            size = Size(size.width, bandBottom - bandTop)
        )

        // Line
        val path = Path()
        temperatures.forEachIndexed { index, temperature ->
            val x = index * stepX
            val y = yFor(temperature)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path = path, color = lineColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))

        // Points
        temperatures.forEachIndexed { index, temperature ->
            drawCircle(
                color = temperatureStatus(temperature).color(),
                radius = 4.dp.toPx(),
                center = Offset(index * stepX, yFor(temperature))
            )
        }
    }
}

/**
 * Alert card that expands to show more details.
 */
@Composable
fun AlertCard(alert: Alert, modifier: Modifier = Modifier) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val alertColor = if (alert.type == AlertType.HIGH) HotRed else ColdBlue

    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Filled.Warning, contentDescription = null, tint = alertColor)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(
                            if (alert.type == AlertType.HIGH) R.string.alert_high else R.string.alert_low
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = alertColor
                    )
                    Text(
                        text = "${stringResource(R.string.temperature_value, alert.temperature)} · ${formatTime(alert.timestamp)}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = stringResource(if (expanded) R.string.collapse else R.string.expand)
                    )
                }
            }
            if (expanded) {
                Column(modifier = Modifier.padding(start = 36.dp, top = 8.dp)) {
                    Text(stringResource(R.string.alert_limit, alert.limit))
                    Text(
                        stringResource(
                            if (alert.type == AlertType.HIGH) R.string.alert_over else R.string.alert_under,
                            alert.amount
                        )
                    )
                    Text(stringResource(R.string.alert_reading, alert.readingId, alert.sensorId))
                    Text(stringResource(R.string.alert_time, formatDateTime(alert.timestamp)))
                }
            }
        }
    }
}

// ---------- Previews ----------

private val previewReadings = listOf(22.0, 24.5, 27.8, 30.6, 32.1, 31.0, 28.2, 24.9, 19.7, 14.3)
    .mapIndexed { i, t -> Reading(id = i + 1, sensorId = 1, temperature = t, timestamp = "2026-12-05T12:00:${(i * 5).toString().padStart(2, '0')}") }

private val previewAlerts = listOf(
    Alert(1, AlertType.HIGH, 5, 1, 32.1, 30.0, 2.1, "2026-12-05T12:00:20"),
    Alert(1, AlertType.LOW, 10, 1, 14.3, 15.0, 0.7, "2026-12-05T12:00:45")
)

@Preview(showBackground = true)
@Composable
fun CurrentTemperatureCardPreview() {
    SmartMedMobileApplicationTheme {
        CurrentTemperatureCard(reading = previewReadings[4])
    }
}

@Preview(showBackground = true)
@Composable
fun AlertCardPreview() {
    SmartMedMobileApplicationTheme {
        AlertCard(alert = previewAlerts[0])
    }
}

@Preview(showBackground = true)
@Composable
fun MonitorContentPreview() {
    SmartMedMobileApplicationTheme {
        MonitorContent(
            uiState = MonitorUiState.Success(
                latestReading = previewReadings.last(),
                recentReadings = previewReadings,
                alerts = previewAlerts,
                lastUpdated = "12:00:45"
            ),
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ErrorScreenPreview() {
    SmartMedMobileApplicationTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            ErrorScreen(message = R.string.error_no_server, onRetry = {}, modifier = Modifier.fillMaxSize())
        }
    }
}
