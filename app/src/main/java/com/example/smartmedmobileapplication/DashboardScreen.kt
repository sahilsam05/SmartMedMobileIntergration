package com.example.smartmedmobileapplication

import android.content.res.Configuration
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.smartmedmobileapplication.data.UserPreferencesRepository
import com.example.smartmedmobileapplication.ui.theme.SmartMedMobileApplicationTheme

private const val TAG = "DashboardScreen"
private val Navy = Color(0xFF142B4A)
private val Teal = Color(0xFF16A6A1)
private val Background = Color(0xFFF4F7FA)

/**
 * Dashboard screen with responsive layout adaptation for landscape/tablets,
 * Coil image loading, temperature unit preferences, and Material 3 design.
 */
@Composable
fun DashboardScreen(
    isFahrenheit: Boolean = false,
    onUnitToggle: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE || configuration.screenWidthDp >= 600

    Log.d(TAG, "Rendering DashboardScreen (isLandscape=$isLandscape, isFahrenheit=$isFahrenheit)")

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Header Row with Unit Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SMARTMED",
                        color = Teal,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Dashboard",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy
                    )
                }

                // Temperature Unit Switch (°C / °F) - DataStore Independent Learning
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    tonalElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isFahrenheit) "°F" else "°C",
                            fontWeight = FontWeight.Bold,
                            color = Navy,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Switch(
                            checked = isFahrenheit,
                            onCheckedChange = { useFahrenheit ->
                                Log.d(TAG, "Unit toggled: Fahrenheit=$useFahrenheit")
                                onUnitToggle(useFahrenheit)
                            }
                        )
                    }
                }
            }

            Text(
                text = "Medication storage monitoring",
                color = Color.Gray,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Screen Size Adaptation: Landscape uses Row, Portrait uses Column
            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SystemStatusCard(modifier = Modifier.weight(1f))
                    EnvironmentalOverviewCards(
                        isFahrenheit = isFahrenheit,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                SystemStatusCard(modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Environmental Overview",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy
                )
                Spacer(modifier = Modifier.height(12.dp))
                EnvironmentalOverviewCards(
                    isFahrenheit = isFahrenheit,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Device and Activity Cards (Responsive Row for Landscape)
            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    DeviceInformationCard(modifier = Modifier.weight(1f))
                    RecentActivityCard(modifier = Modifier.weight(1f))
                }
            } else {
                DeviceInformationCard(modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(20.dp))
                RecentActivityCard(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun SystemStatusCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Navy)
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Text(
                text = "SYSTEM STATUS",
                color = Color.LightGray,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF4ADE80),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "System Operational",
                    color = Color(0xFF4ADE80),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Your medication monitoring system is active.",
                color = Color.White,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun EnvironmentalOverviewCards(
    isFahrenheit: Boolean,
    modifier: Modifier = Modifier
) {
    val tempText = UserPreferencesRepository.formatTemperature(5.2, isFahrenheit)

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MonitoringCard(
            title = "Temperature",
            value = tempText,
            status = "Normal (Safe Range)",
            modifier = Modifier.weight(1f)
        )
        MonitoringCard(
            title = "Humidity",
            value = "45%",
            status = "Optimal",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun DeviceInformationCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Load Device Image using Coil (Core Topic requirement)
            AsyncImage(
                model = "https://raw.githubusercontent.com/coil-kt/coil/main/logo.svg",
                contentDescription = "Connected Device Image",
                error = painterResource(R.drawable.ic_launcher_foreground),
                placeholder = painterResource(R.drawable.ic_launcher_foreground),
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Background)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = "Connected Device",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy
                )
                Text(
                    text = "Raspberry Pi (SmartMed Hub)",
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Teal, RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Connected & Polling",
                        fontSize = 12.sp,
                        color = Teal,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun RecentActivityCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Recent Activity",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Navy
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = Teal,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "All systems normal",
                    color = Teal,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "No active temperature warnings recorded.",
                color = Color.Gray,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun MonitoringCard(
    title: String,
    value: String,
    status: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, color = Color.Gray, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Navy
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = status,
                color = Teal,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DashboardScreenPreview() {
    SmartMedMobileApplicationTheme {
        DashboardScreen()
    }
}

@Preview(
    name = "Dashboard Landscape / Tablet",
    device = "spec:width=1280dp,height=800dp,dpi=240",
    showBackground = true
)
@Composable
fun DashboardScreenLandscapePreview() {
    SmartMedMobileApplicationTheme {
        DashboardScreen()
    }
}

@Preview(name = "Dashboard Fahrenheit Mode", showBackground = true)
@Composable
fun DashboardScreenFahrenheitPreview() {
    SmartMedMobileApplicationTheme {
        DashboardScreen(isFahrenheit = true)
    }
}
