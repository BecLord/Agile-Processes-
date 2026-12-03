package com.example.scamshield.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * ScamRiskMeter
 *
 * Renders a color-coded scam probability gauge and risk indicator.
 * Displays messages like "80% likely to be a scam call" with High/Medium/Low risk colors.
 */
@Composable
fun ScamRiskMeter(
    scamPercentage: Int,
    modifier: Modifier = Modifier
) {
    val progress = (scamPercentage.coerceIn(0, 100)) / 100f

    val (riskLabel, riskColor, backgroundColor) = when {
        scamPercentage >= 70 -> Triple("HIGH RISK", Color(0xFFD32F2F), Color(0xFFFFEBEE))
        scamPercentage >= 40 -> Triple("MEDIUM RISK", Color(0xFFED6C02), Color(0xFFFFF4E5))
        else -> Triple("LOW RISK / SAFE", Color(0xFF2E7D32), Color(0xFFE8F5E9))
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🔴 $scamPercentage% likely to be a scam call",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = riskColor
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(riskColor)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = riskLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp)),
            color = riskColor,
            trackColor = riskColor.copy(alpha = 0.2f)
        )
    }
}
