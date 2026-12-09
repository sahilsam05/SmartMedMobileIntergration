package com.example.smartmedmobileapplication

import android.content.res.Configuration
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.smartmedmobileapplication.data.UserPreferencesRepository
import com.example.smartmedmobileapplication.ui.theme.SmartMedMobileApplicationTheme

private const val TAG = "MonitoringScreen"
private val Navy = Color(0xFF142B4A)
private val Teal = Color(0xFF16A6A1)
private val Background = Color(0xFFF4F7FA)

/**
 * Monitoring screen displaying live sensor environmental parameters,
 * Coil images for medical hardware, and screen-size adaptation.
 */
@Composable
fun MonitoringScreen(
    isFahrenheit: Boolean = false,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE || configuration.screenWidthDp >= 600

    Log.d(TAG, "Rendering MonitoringScreen (isLandscape=$isLandscape, isFahrenheit=$isFahrenheit)")

    val tempValue = UserPreferencesRepository.formatTemperature(5.2, isFahrenheit)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "SMARTMED",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Teal
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Environmental Monitoring",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = Navy
        )

        Text(
            text = "Monitor your medication storage conditions in real-time.",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(25.dp))

        // Screen Size Adaptation: Row in Landscape, Column in Portrait
        if (isLandscape) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MonitoringValueCard(
                    title = "Temperature",
                    value = tempValue,
                    status = "Live Sensor Reading",
                    color = Teal,
                    modifier = Modifier.weight(1f)
                )
                MonitoringValueCard(
                    title = "Humidity",
                    value = "45%",
                    status = "Live Sensor Reading",
                    color = Navy,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            MonitoringValueCard(
                title = "Temperature",
                value = tempValue,
                status = "Live Sensor Reading",
                color = Teal,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            MonitoringValueCard(
                title = "Humidity",
                value = "45%",
                status = "Live Sensor Reading",
                color = Navy,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(25.dp))

        // Card displaying coil hardware illustration & info
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = "https://raw.githubusercontent.com/coil-kt/coil/main/logo.svg",
                    contentDescription = "Sensor Module",
                    error = painterResource(R.drawable.ic_launcher_foreground),
                    placeholder = painterResource(R.drawable.ic_launcher_foreground),
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Background)
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = "Monitoring Information",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Insulin travel case temperature and humidity sensors continuously update every 5 seconds.",
                        fontSize = 13.sp,
                        color = Color.DarkGray,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
fun MonitoringValueCard(
    title: String,
    value: String,
    status: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(22.dp)
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = value,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = status,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MonitoringScreenPreview() {
    SmartMedMobileApplicationTheme {
        MonitoringScreen()
    }
}

@Preview(
    name = "Monitoring Landscape / Tablet",
    device = "spec:width=1280dp,height=800dp,dpi=240",
    showBackground = true
)
@Composable
fun MonitoringScreenLandscapePreview() {
    SmartMedMobileApplicationTheme {
        MonitoringScreen()
    }
}

@Preview(name = "Monitoring Fahrenheit", showBackground = true)
@Composable
fun MonitoringScreenFahrenheitPreview() {
    SmartMedMobileApplicationTheme {
        MonitoringScreen(isFahrenheit = true)
    }
}
