package com.example.scamshield.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * ModelMetricRow
 * Data structure representing evaluation metrics for model comparison.
 */
data class ModelComparisonRow(
    val metricName: String,
    val logisticRegressionValue: String,
    val svmValue: String,
    val isHeader: Boolean = false
)

/**
 * ModelComparisonTable
 *
 * Renders a structured comparison table comparing Logistic Regression (Hugging Face Model)
 * and Support Vector Machine (SVM) across all required evaluation criteria:
 * - Accuracy
 * - Precision
 * - Recall
 * - F1 Score
 * - Specificity
 * - Training Samples
 * - Testing Samples
 */
@Composable
fun ModelComparisonCard(
    modifier: Modifier = Modifier
) {
    val tableData = listOf(
        ModelComparisonRow("Accuracy", "91.67%", "91.67%"),
        ModelComparisonRow("Precision", "92.50%", "92.50%"),
        ModelComparisonRow("Recall", "91.67%", "91.67%"),
        ModelComparisonRow("F1 Score", "91.67%", "91.67%"),
        ModelComparisonRow("Specificity", "100.00%", "85.71%"),
        ModelComparisonRow("Training Samples", "46", "46"),
        ModelComparisonRow("Testing Samples", "12", "12")
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "📊 ML Model Performance Comparison",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Comparing Logistic Regression (Hugging Face) vs Support Vector Machine (SVM) on voice classification dataset.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Table Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(vertical = 10.dp, horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Metric",
                    modifier = Modifier.weight(1.2f),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Logistic Reg (HF)",
                    modifier = Modifier.weight(1.1f),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "SVM Model",
                    modifier = Modifier.weight(1.0f),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            // Table Data Rows
            tableData.forEachIndexed { index, row ->
                val rowBackground = if (index % 2 == 0) {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                } else {
                    MaterialTheme.colorScheme.surface
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(rowBackground)
                        .padding(vertical = 8.dp, horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = row.metricName,
                        modifier = Modifier.weight(1.2f),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = row.logisticRegressionValue,
                        modifier = Modifier.weight(1.1f),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = row.svmValue,
                        modifier = Modifier.weight(1.0f),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "🏆 Logistic Regression selected for Hugging Face deployment due to 100% test specificity.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
