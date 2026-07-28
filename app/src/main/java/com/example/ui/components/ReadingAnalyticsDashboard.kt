package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BurgundyPrimary
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavySecondary

data class DailyReadingStat(
    val dayLabel: String,       // e.g., "Mon", "Tue", "Wed"
    val fullDate: String,       // e.g., "Jul 21"
    val minutesSpent: Int,      // e.g., 35
    val chaptersRead: Int,      // e.g., 3
    val versesStudied: Int      // e.g., 18
)

data class CategoryDistribution(
    val categoryName: String,
    val percentage: Float,
    val color: Color
)

@Composable
fun ReadingAnalyticsDashboard(
    modifier: Modifier = Modifier,
    totalStreakDays: Int = 0,
    weeklyTargetMinutes: Int = 210,
    dailyStatsInput: List<DailyReadingStat>? = null,
    categoryDistributionsInput: List<CategoryDistribution>? = null
) {
    val dailyStats = remember(dailyStatsInput) {
        dailyStatsInput ?: listOf(
            DailyReadingStat("Mon", "Day 1", minutesSpent = 0, chaptersRead = 0, versesStudied = 0),
            DailyReadingStat("Tue", "Day 2", minutesSpent = 0, chaptersRead = 0, versesStudied = 0),
            DailyReadingStat("Wed", "Day 3", minutesSpent = 0, chaptersRead = 0, versesStudied = 0),
            DailyReadingStat("Thu", "Day 4", minutesSpent = 0, chaptersRead = 0, versesStudied = 0),
            DailyReadingStat("Fri", "Day 5", minutesSpent = 0, chaptersRead = 0, versesStudied = 0),
            DailyReadingStat("Sat", "Day 6", minutesSpent = 0, chaptersRead = 0, versesStudied = 0),
            DailyReadingStat("Sun", "Day 7", minutesSpent = 0, chaptersRead = 0, versesStudied = 0)
        )
    }

    val categoryDistributions = remember(categoryDistributionsInput) {
        categoryDistributionsInput ?: emptyList()
    }

    var selectedMetric by remember { mutableStateOf("time") } // "time", "chapters", "verses"
    var selectedTimeframe by remember { mutableStateOf("7days") } // "7days", "30days"
    var tappedBarIndex by remember { mutableStateOf<Int?>(6) } // Default to today (index 6)

    val totalTimeThisWeek = dailyStats.sumOf { it.minutesSpent }
    val totalChaptersThisWeek = dailyStats.sumOf { it.chaptersRead }
    val totalVersesThisWeek = dailyStats.sumOf { it.versesStudied }
    val avgTimePerDay = totalTimeThisWeek / dailyStats.size

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("reading_analytics_dashboard_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(BurgundyPrimary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoGraph,
                            contentDescription = null,
                            tint = BurgundyPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Reading Analytics Dashboard",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Daily activity, time spent & chapters read",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = GoldAccent.copy(alpha = 0.15f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$totalStreakDays Day Streak",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Metric Selector Chips Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedMetric == "time",
                    onClick = { selectedMetric = "time" },
                    label = { Text("⏱️ Time Spent", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("metric_chip_time")
                )
                FilterChip(
                    selected = selectedMetric == "chapters",
                    onClick = { selectedMetric = "chapters" },
                    label = { Text("📖 Chapters", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("metric_chip_chapters")
                )
                FilterChip(
                    selected = selectedMetric == "verses",
                    onClick = { selectedMetric = "verses" },
                    label = { Text("📜 Verses", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("metric_chip_verses")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Summary KPI Stat Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Time Card
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = BurgundyPrimary.copy(alpha = 0.08f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = BurgundyPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Weekly Time",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${totalTimeThisWeek}m",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = BurgundyPrimary
                        )
                        Text(
                            text = "Avg $avgTimePerDay m/day",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Chapters Card
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = GoldAccent.copy(alpha = 0.08f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Book,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Chapters Read",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$totalChaptersThisWeek",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                        Text(
                            text = "2.7 ch/day avg",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Goal Completion Card
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = ForestGreen.copy(alpha = 0.08f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.TrendingUp,
                                contentDescription = null,
                                tint = ForestGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Goal Progress",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        val goalPercent = ((totalTimeThisWeek.toFloat() / weeklyTargetMinutes.toFloat()) * 100).toInt().coerceAtMost(100)
                        Text(
                            text = "$goalPercent%",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen
                        )
                        Text(
                            text = "Target: $weeklyTargetMinutes m/wk",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Visual Bar Chart Canvas Section
            Text(
                text = when (selectedMetric) {
                    "time" -> "Daily Reading Time (Minutes)"
                    "chapters" -> "Daily Chapters Completed"
                    else -> "Daily Bible Verses Studied"
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            val maxValue = when (selectedMetric) {
                "time" -> dailyStats.maxOf { it.minutesSpent }.toFloat().coerceAtLeast(60f)
                "chapters" -> dailyStats.maxOf { it.chaptersRead }.toFloat().coerceAtLeast(6f)
                else -> dailyStats.maxOf { it.versesStudied }.toFloat().coerceAtLeast(50f)
            }

            val chartPrimaryColor = when (selectedMetric) {
                "time" -> BurgundyPrimary
                "chapters" -> GoldAccent
                else -> ForestGreen
            }

            val chartSecondaryColor = when (selectedMetric) {
                "time" -> Color(0xFFC06C84)
                "chapters" -> Color(0xFFF8B195)
                else -> Color(0xFF6C5CE7)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(12.dp)
                    .testTag("reading_activity_chart_canvas")
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(selectedMetric) {
                            detectTapGestures { offset ->
                                val width = size.width
                                val totalBars = dailyStats.size
                                val barSpacing = width / totalBars
                                val clickedIdx = (offset.x / barSpacing).toInt().coerceIn(0, totalBars - 1)
                                tappedBarIndex = clickedIdx
                            }
                        }
                ) {
                    val canvasWidth = size.width
                    val canvasHeight = size.height - 30.dp.toPx() // Leave room for X labels

                    // Draw reference horizontal gridlines
                    val gridLines = 3
                    for (i in 1..gridLines) {
                        val y = canvasHeight * (1f - i.toFloat() / gridLines)
                        drawLine(
                            color = Color.LightGray.copy(alpha = 0.4f),
                            start = Offset(0f, y),
                            end = Offset(canvasWidth, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        )
                    }

                    // Draw Bars
                    val totalBars = dailyStats.size
                    val barWidth = (canvasWidth / totalBars) * 0.55f
                    val barSpacing = canvasWidth / totalBars

                    dailyStats.forEachIndexed { index, stat ->
                        val value = when (selectedMetric) {
                            "time" -> stat.minutesSpent.toFloat()
                            "chapters" -> stat.chaptersRead.toFloat()
                            else -> stat.versesStudied.toFloat()
                        }

                        val barHeight = (value / maxValue) * canvasHeight
                        val left = (index * barSpacing) + (barSpacing - barWidth) / 2f
                        val top = canvasHeight - barHeight

                        val isSelected = tappedBarIndex == index

                        val barBrush = Brush.verticalGradient(
                            colors = if (isSelected) listOf(chartPrimaryColor, chartSecondaryColor)
                            else listOf(chartPrimaryColor.copy(alpha = 0.75f), chartPrimaryColor.copy(alpha = 0.4f))
                        )

                        // Draw Rounded Bar
                        drawRoundRect(
                            brush = barBrush,
                            topLeft = Offset(left, top),
                            size = Size(barWidth, barHeight.coerceAtLeast(4.dp.toPx())),
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                        )

                        // If bar is selected, draw highlight ring around top
                        if (isSelected) {
                            drawRoundRect(
                                color = chartPrimaryColor,
                                topLeft = Offset(left - 2.dp.toPx(), top - 2.dp.toPx()),
                                size = Size(barWidth + 4.dp.toPx(), barHeight + 2.dp.toPx()),
                                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                    }
                }

                // X-Axis Day Labels below chart canvas
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    dailyStats.forEachIndexed { index, stat ->
                        val isSelected = tappedBarIndex == index
                        Text(
                            text = stat.dayLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) chartPrimaryColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clickable { tappedBarIndex = index }
                                .padding(2.dp)
                        )
                    }
                }
            }

            // Interactive Tooltip Card for selected day
            tappedBarIndex?.let { idx ->
                val selectedStat = dailyStats.getOrNull(idx)
                if (selectedStat != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = chartPrimaryColor.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = chartPrimaryColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${selectedStat.dayLabel} (${selectedStat.fullDate}):",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = chartPrimaryColor
                                )
                            }

                            Text(
                                text = "⏱️ ${selectedStat.minutesSpent}m  |  📖 ${selectedStat.chaptersRead} ch  |  📜 ${selectedStat.versesStudied} v",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Category Reading Distribution Donut / Progress Breakdown
            Text(
                text = "Reading Distribution by Genre / Category",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (categoryDistributions.isEmpty()) {
                Text(
                    text = "No reading category data logged yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categoryDistributions.forEach { cat ->
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(cat.color)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = cat.categoryName,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Text(
                                    text = "${cat.percentage.toInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = cat.color
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(cat.percentage / 100f)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(cat.color)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
