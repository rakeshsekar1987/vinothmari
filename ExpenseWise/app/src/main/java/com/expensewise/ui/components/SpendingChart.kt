package com.expensewise.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.expensewise.domain.model.CategorySpending
import com.expensewise.ui.theme.ChartColors
import com.expensewise.ui.theme.getCategoryColor
import com.expensewise.util.CurrencyFormatter

@Composable
fun SpendingChart(
    categorySpending: List<CategorySpending>,
    modifier: Modifier = Modifier
) {
    var animationPlayed by remember { mutableStateOf(false) }
    val animatedProgress by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "chart_animation"
    )
    
    LaunchedEffect(key1 = true) {
        animationPlayed = true
    }
    
    val totalAmount = categorySpending.sumOf { it.totalAmount }
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier.size(160.dp)
        ) {
            val strokeWidth = 24.dp.toPx()
            var startAngle = -90f
            
            categorySpending.forEachIndexed { index, spending ->
                val sweepAngle = (spending.percentage / 100f) * 360f * animatedProgress
                val color = getCategoryColor(spending.category.id)
                
                drawArc(
                    color = color,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                    size = Size(
                        size.width - strokeWidth,
                        size.height - strokeWidth
                    ),
                    style = Stroke(
                        width = strokeWidth,
                        cap = StrokeCap.Round
                    )
                )
                
                startAngle += sweepAngle
            }
        }
        
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Total",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Text(
                CurrencyFormatter.formatCompact(totalAmount),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun BarChart(
    data: List<Pair<String, Double>>,
    modifier: Modifier = Modifier
) {
    val maxValue = data.maxOfOrNull { it.second } ?: 1.0
    
    var animationPlayed by remember { mutableStateOf(false) }
    val animatedProgress by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 800),
        label = "bar_animation"
    )
    
    LaunchedEffect(key1 = true) {
        animationPlayed = true
    }
    
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        data.forEachIndexed { index, (label, value) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.width(40.dp)
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(24.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Background
                        drawRoundRect(
                            color = Color.Gray.copy(alpha = 0.2f),
                            size = size
                        )
                        
                        // Value bar
                        val barWidth = (value / maxValue * size.width * animatedProgress).toFloat()
                        drawRoundRect(
                            color = ChartColors[index % ChartColors.size],
                            size = Size(barWidth, size.height)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Text(
                    CurrencyFormatter.formatCompact(value),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun TrendLine(
    data: List<Double>,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary
) {
    var animationPlayed by remember { mutableStateOf(false) }
    val animatedProgress by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "line_animation"
    )
    
    LaunchedEffect(key1 = true) {
        animationPlayed = true
    }
    
    if (data.isEmpty()) return
    
    val maxValue = data.maxOrNull() ?: 1.0
    val minValue = data.minOrNull() ?: 0.0
    val range = if (maxValue == minValue) 1.0 else maxValue - minValue
    
    Canvas(modifier = modifier) {
        val pointCount = data.size
        if (pointCount < 2) return@Canvas
        
        val stepX = size.width / (pointCount - 1)
        val animatedCount = (pointCount * animatedProgress).toInt().coerceAtLeast(1)
        
        for (i in 0 until animatedCount - 1) {
            val x1 = i * stepX
            val x2 = (i + 1) * stepX
            val y1 = size.height - ((data[i] - minValue) / range * size.height).toFloat()
            val y2 = size.height - ((data[i + 1] - minValue) / range * size.height).toFloat()
            
            drawLine(
                color = lineColor,
                start = Offset(x1, y1),
                end = Offset(x2, y2),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
            
            // Draw point
            drawCircle(
                color = lineColor,
                radius = 4.dp.toPx(),
                center = Offset(x1, y1)
            )
        }
        
        // Draw last point
        if (animatedCount > 0) {
            val lastIndex = animatedCount - 1
            val lastX = lastIndex * stepX
            val lastY = size.height - ((data[lastIndex] - minValue) / range * size.height).toFloat()
            drawCircle(
                color = lineColor,
                radius = 4.dp.toPx(),
                center = Offset(lastX, lastY)
            )
        }
    }
}
