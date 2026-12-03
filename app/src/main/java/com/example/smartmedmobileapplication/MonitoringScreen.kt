package com.example.smartmedmobileapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MonitoringScreen() {

    val navy = Color(0xFF142B4A)
    val teal = Color(0xFF16A6A1)
    val background = Color(0xFFF4F7FA)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Text(
            text = "SMARTMED",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = teal
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Environmental Monitoring",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = navy
        )

        Text(
            text = "Monitor your medication storage conditions.",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(25.dp))

        MonitoringValueCard(
            title = "Temperature",
            value = "5.2°C",
            status = "Demo reading",
            color = teal
        )

        Spacer(modifier = Modifier.height(16.dp))

        MonitoringValueCard(
            title = "Humidity",
            value = "45%",
            status = "Demo reading",
            color = navy
        )

        Spacer(modifier = Modifier.height(25.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {

                Text(
                    text = "Monitoring Information",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = navy
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Temperature and humidity readings will be displayed here. " +
                            "Live sensor integration will be added later.",
                    fontSize = 14.sp,
                    color = Color.DarkGray,
                    lineHeight = 21.sp
                )
            }
        }
    }
}

@Composable
fun MonitoringValueCard(
    title: String,
    value: String,
    status: String,
    color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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