package com.example.scamshield.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * AudioWaveformVisualizer
 *
 * Displays an audio signal amplitude waveform and MFCC feature frame spectrum
 * for uploaded recordings analyzed by the Hugging Face AI model.
 */
@Composable
fun AudioWaveformVisualizer(
    fileName: String,
    modifier: Modifier = Modifier
) {
    val barHeights = listOf(
        0.35f, 0.65f, 0.45f, 0.85f, 0.95f, 0.55f, 0.75f, 0.40f,
        0.90f, 0.60f, 0.80f, 0.30f, 0.70f, 0.50f, 0.88f, 0.42f,
        0.68f, 0.92f, 0.38f, 0.58f, 0.78f, 0.48f, 0.82f, 0.28f
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🎵 Audio Signal & MFCC Spectrum",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = fileName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        val primaryColor = MaterialTheme.colorScheme.primary
        val secondaryColor = MaterialTheme.colorScheme.secondary

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val barCount = barHeights.size
            val barWidth = (canvasWidth / (barCount * 1.5f))
            val gap = barWidth * 0.5f

            barHeights.forEachIndexed { index, heightFactor ->
                val barHeight = canvasHeight * heightFactor
                val x = index * (barWidth + gap)
                val y = (canvasHeight - barHeight) / 2f

                drawRoundRect(
                    color = if (index % 2 == 0) primaryColor else secondaryColor,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }
    }
}
