package com.example.chillflow.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chillflow.engine.LocalPerformanceAdapter
import com.example.chillflow.engine.PerformanceTier

@Composable
fun PerformanceDashboard(
    modifier: Modifier = Modifier
) {
    val adapter = LocalPerformanceAdapter.current
    val config = adapter.config

    Column(
        modifier = modifier
            .width(200.dp)
            .background(
                color = Color.Black.copy(alpha = 0.6f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "PERFORMANCE",
            color = Color.White.copy(alpha = 0.9f),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        InfoRow(label = "Tier", value = adapter.tier.name)
        InfoRow(label = "RAM", value = "${adapter.totalRamGb} GB")
        InfoRow(label = "Power Save", value = if (config.isPowerSaving) "ON" else "OFF", valueColor = if (config.isPowerSaving) Color.Yellow else Color.Green)
        InfoRow(label = "Thermal", value = if (config.thermalThrottled) "THROTTLED" else "NORMAL", valueColor = if (config.thermalThrottled) Color.Red else Color.Green)
        InfoRow(label = "Target FPS", value = "${config.targetFps}")
        
        Text(
            text = "Constraints: Particles capped at ${config.maxParticles}",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 10.sp,
            lineHeight = 12.sp,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String,
    valueColor: Color = Color.White
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 11.sp
        )
        Text(
            text = value,
            color = valueColor.copy(alpha = 0.8f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
