package com.dailyreminderpro.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dailyreminderpro.domain.model.DailyStat
import com.dailyreminderpro.presentation.ui.theme.ChartCompleted
import com.dailyreminderpro.presentation.ui.theme.ChartMissed

/**
 * Circular progress chart for streak statistics.
 */
@Composable
fun StreakCircularChart(
    completed: Int,
    missed: Int,
    modifier: Modifier = Modifier
) {
    val total = completed + missed
    val completedRatio = if (total > 0) completed.toFloat() / total else 0f
    
    Box(
        modifier = modifier.size(120.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 12.dp.toPx()
            val radius = (size.minDimension - strokeWidth) / 2
            val center = Offset(size.width / 2, size.height / 2)
            
            // Background circle (missed)
            drawCircle(
                color = ChartMissed.copy(alpha = 0.3f),
                radius = radius,
                center = center,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            
            // Foreground arc (completed)
            if (completedRatio > 0) {
                drawArc(
                    color = ChartCompleted,
                    startAngle = -90f,
                    sweepAngle = 360f * completedRatio,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }
        
        // Center text
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${(completedRatio * 100).toInt()}%",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = ChartCompleted
            )
            Text(
                text = "Complete",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Bar chart for daily statistics.
 */
@Composable
fun DailyStatsBarChart(
    dailyStats: List<DailyStat>,
    modifier: Modifier = Modifier
) {
    if (dailyStats.isEmpty()) return
    
    val maxValue = dailyStats.maxOfOrNull { it.completed + it.missed } ?: 1
    
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(100.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        dailyStats.takeLast(7).forEach { stat ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.weight(1f)
            ) {
                // Stacked bars
                Box(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier.fillMaxHeight(),
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        val total = stat.completed + stat.missed
                        val height = if (maxValue > 0) total.toFloat() / maxValue else 0f
                        
                        // Missed bar (on top)
                        if (stat.missed > 0) {
                            val missedHeight = stat.missed.toFloat() / maxValue
                            Canvas(
                                modifier = Modifier
                                    .width(16.dp)
                                    .height((missedHeight * 80).dp)
                            ) {
                                drawRoundRect(
                                    color = ChartMissed,
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())
                                )
                            }
                        }
                        
                        // Completed bar (bottom)
                        if (stat.completed > 0) {
                            val completedHeight = stat.completed.toFloat() / maxValue
                            Canvas(
                                modifier = Modifier
                                    .width(16.dp)
                                    .height((completedHeight * 80).dp)
                            ) {
                                drawRoundRect(
                                    color = ChartCompleted,
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())
                                )
                            }
                        }
                    }
                }
                
                // Day label
                val dayLabel = stat.date.takeLast(2)
                Text(
                    text = dayLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Legend for charts.
 */
@Composable
fun ChartLegend(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        LegendItem(color = ChartCompleted, label = "Completed")
        LegendItem(color = ChartMissed, label = "Missed")
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Canvas(modifier = Modifier.size(12.dp)) {
            drawCircle(color = color)
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
