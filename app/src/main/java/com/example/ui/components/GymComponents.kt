package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.EquipmentEntity
import com.example.data.local.ExerciseItemEntity
import com.example.data.local.MealPlanItemEntity
import com.example.data.local.WeightLogEntity
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.*
import androidx.compose.ui.layout.ContentScale
import kotlin.math.roundToInt
import coil.compose.AsyncImage

@Composable
fun MacroRingChart(
    caloriesCurrent: Int,
    caloriesTarget: Int,
    proteinCurrent: Int,
    proteinTarget: Int,
    carbsCurrent: Int,
    carbsTarget: Int,
    fatsCurrent: Int,
    fatsTarget: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(160.dp)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        val calProgress = (caloriesCurrent.toFloat() / caloriesTarget.coerceAtLeast(1)).coerceIn(0f, 1f)
        val proProgress = (proteinCurrent.toFloat() / proteinTarget.coerceAtLeast(1)).coerceIn(0f, 1f)
        val carbProgress = (carbsCurrent.toFloat() / carbsTarget.coerceAtLeast(1)).coerceIn(0f, 1f)

        val animatedCal by animateFloatAsState(targetValue = calProgress, animationSpec = tween(1000), label = "cal")
        val animatedPro by animateFloatAsState(targetValue = proProgress, animationSpec = tween(1000), label = "pro")
        val animatedCarb by animateFloatAsState(targetValue = carbProgress, animationSpec = tween(1000), label = "carb")

        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 10.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)

            // Track Backgrounds
            drawArc(
                color = SlateBorder,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Calorie Ring (Outer - Vibrant Orange)
            drawArc(
                color = VibrantOrange,
                startAngle = -90f,
                sweepAngle = animatedCal * 360f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Protein Ring (Middle - Royal Blue)
            val pDiameter = diameter - 24.dp.toPx()
            val pTopLeft = Offset((size.width - pDiameter) / 2, (size.height - pDiameter) / 2)
            drawArc(
                color = RoyalBlue,
                startAngle = -90f,
                sweepAngle = animatedPro * 360f,
                useCenter = false,
                topLeft = pTopLeft,
                size = Size(pDiameter, pDiameter),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Carb Ring (Inner - Crisp White)
            val cDiameter = pDiameter - 24.dp.toPx()
            val cTopLeft = Offset((size.width - cDiameter) / 2, (size.height - cDiameter) / 2)
            drawArc(
                color = CrispWhite,
                startAngle = -90f,
                sweepAngle = animatedCarb * 360f,
                useCenter = false,
                topLeft = cTopLeft,
                size = Size(cDiameter, cDiameter),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$caloriesCurrent",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextLightPrimary
            )
            Text(
                text = "/ $caloriesTarget kcal",
                style = MaterialTheme.typography.labelSmall,
                color = TextLightSecondary
            )
        }
    }
}

/**
 * Interactive 30-Day Weight Line Chart Visualization Component
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Weight30DayLineChartCard(
    logs: List<WeightLogEntity>,
    modifier: Modifier = Modifier
) {
    var selectedDaysRange by remember { mutableIntStateOf(30) } // 7, 14, or 30 days
    var selectedIndex by remember { mutableStateOf<Int?>(null) }

    val filteredLogs = remember(logs, selectedDaysRange) {
        val sorted = logs.sortedBy { it.dateMillis }
        if (sorted.isEmpty()) emptyList()
        else {
            val cutoff = System.currentTimeMillis() - (selectedDaysRange * 24 * 60 * 60 * 1000L)
            val rangeLogs = sorted.filter { it.dateMillis >= cutoff }
            if (rangeLogs.size >= 2) rangeLogs else sorted.takeLast(selectedDaysRange)
        }
    }

    val dateFormat = remember { SimpleDateFormat("MMM dd", Locale.getDefault()) }
    val fullDateFormat = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }

    // Summary statistics over the period
    val startWeight = filteredLogs.firstOrNull()?.weightKg
    val currentWeight = filteredLogs.lastOrNull()?.weightKg
    val weightDelta = if (startWeight != null && currentWeight != null) currentWeight - startWeight else 0.0
    val minWeight = filteredLogs.minOfOrNull { it.weightKg } ?: 0.0
    val maxWeight = filteredLogs.maxOfOrNull { it.weightKg } ?: 0.0
    val avgWeight = if (filteredLogs.isNotEmpty()) filteredLogs.map { it.weightKg }.average() else 0.0

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("weight_30day_line_chart_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SlateDarkCard),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.linearGradient(listOf(VibrantOrange.copy(alpha = 0.5f), RoyalBlue.copy(alpha = 0.5f)))
        )
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Row: Title and Range Horizon Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ShowChart,
                            contentDescription = null,
                            tint = VibrantOrange,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "30-Day Weight Line Chart",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = CrispWhite
                        )
                    }
                    Text(
                        text = "Weight trend visualization over time",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextLightSecondary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(7, 14, 30).forEach { range ->
                        val isSelected = selectedDaysRange == range
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedDaysRange = range
                                selectedIndex = null
                            },
                            label = { Text("${range}D", style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VibrantOrange,
                                selectedLabelColor = CrispWhite,
                                containerColor = DarkBackground,
                                labelColor = TextLightMuted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                borderColor = if (isSelected) VibrantOrange else SlateBorder,
                                enabled = true,
                                selected = isSelected
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("chart_range_${range}d")
                        )
                    }
                }
            }

            // Stat Summary Banner
            if (filteredLogs.isNotEmpty()) {
                Surface(
                    color = DarkBackground.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Delta
                        Column {
                            Text("Period Change", style = MaterialTheme.typography.labelSmall, color = TextLightMuted)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val isLoss = weightDelta <= 0
                                Icon(
                                    imageVector = if (isLoss) Icons.Default.TrendingDown else Icons.Default.TrendingUp,
                                    contentDescription = null,
                                    tint = if (isLoss) Color(0xFF4CAF50) else VibrantOrange,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = String.format(Locale.getDefault(), "%+.1f kg", weightDelta),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isLoss) Color(0xFF4CAF50) else VibrantOrange
                                )
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier
                                .height(28.dp)
                                .width(1.dp),
                            color = SlateBorder
                        )

                        // Avg
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Average", style = MaterialTheme.typography.labelSmall, color = TextLightMuted)
                            Text(
                                text = String.format(Locale.getDefault(), "%.1f kg", avgWeight),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CrispWhite
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier
                                .height(28.dp)
                                .width(1.dp),
                            color = SlateBorder
                        )

                        // Min / Max
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Min / Max", style = MaterialTheme.typography.labelSmall, color = TextLightMuted)
                            Text(
                                text = String.format(Locale.getDefault(), "%.1f / %.1f kg", minWeight, maxWeight),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = RoyalBlue
                            )
                        }
                    }
                }
            }

            // Line Chart Plot Area
            if (filteredLogs.size < 2) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(DarkBackground, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Timeline, contentDescription = null, tint = VibrantOrange, modifier = Modifier.size(36.dp))
                        Text(
                            text = if (filteredLogs.isEmpty()) "Log at least 2 entries to view your weight trend line." else "Add 1 more log entry to draw the line chart.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextLightSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                val activeLog = selectedIndex?.let { idx -> filteredLogs.getOrNull(idx) }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Selected Point Callout Banner
                    if (activeLog != null) {
                        Surface(
                            color = RoyalBlue.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp),
                            border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(RoyalBlue, VibrantOrange))),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = fullDateFormat.format(Date(activeLog.dateMillis)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextLightSecondary
                                    )
                                    if (!activeLog.note.isNullOrEmpty()) {
                                        Text(
                                            text = activeLog.note,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CrispWhite
                                        )
                                    }
                                }
                                Text(
                                    text = String.format(Locale.getDefault(), "%.1f kg", activeLog.weightKg),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = VibrantOrange
                                )
                            }
                        }
                    }

                    // Canvas plot
                    val minVal = (minWeight - 0.8).coerceAtLeast(0.0)
                    val maxVal = maxWeight + 0.8
                    val valRange = (maxVal - minVal).coerceAtLeast(1.0)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .background(DarkBackground, RoundedCornerShape(16.dp))
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(filteredLogs) {
                                    detectTapGestures { tapOffset ->
                                        val width = size.width
                                        val count = filteredLogs.size
                                        if (count > 0 && width > 0) {
                                            val stepX = width / (count - 1).coerceAtLeast(1)
                                            val closestIndex = (tapOffset.x / stepX).roundToInt().coerceIn(0, count - 1)
                                            selectedIndex = closestIndex
                                        }
                                    }
                                }
                        ) {
                            val w = size.width
                            val h = size.height
                            val n = filteredLogs.size
                            val stepX = w / (n - 1).coerceAtLeast(1)

                            // 1. Dotted Horizontal Grid Lines
                            val gridLines = 4
                            for (i in 0..gridLines) {
                                val y = h * (i.toFloat() / gridLines)
                                drawLine(
                                    color = SlateBorder.copy(alpha = 0.5f),
                                    start = Offset(0f, y),
                                    end = Offset(w, y),
                                    strokeWidth = 1.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                                )
                            }

                            // Calculate points
                            val points = filteredLogs.mapIndexed { index, log ->
                                val x = index * stepX
                                val normalizedY = ((log.weightKg - minVal) / valRange).toFloat()
                                val y = h - (normalizedY * h)
                                Offset(x, y)
                            }

                            // 2. Draw Area Fill Under Line
                            val areaPath = Path().apply {
                                moveTo(points.first().x, h)
                                points.forEach { pt -> lineTo(pt.x, pt.y) }
                                lineTo(points.last().x, h)
                                close()
                            }
                            drawPath(
                                path = areaPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        VibrantOrange.copy(alpha = 0.40f),
                                        RoyalBlue.copy(alpha = 0.10f),
                                        Color.Transparent
                                    )
                                )
                            )

                            // 3. Draw Smooth Connected Line Plot
                            val linePath = Path().apply {
                                moveTo(points.first().x, points.first().y)
                                for (i in 0 until points.size - 1) {
                                    val p1 = points[i]
                                    val p2 = points[i + 1]
                                    val controlX1 = p1.x + (p2.x - p1.x) / 2f
                                    val controlY1 = p1.y
                                    val controlX2 = p1.x + (p2.x - p1.x) / 2f
                                    val controlY2 = p2.y
                                    cubicTo(controlX1, controlY1, controlX2, controlY2, p2.x, p2.y)
                                }
                            }
                            drawPath(
                                path = linePath,
                                brush = Brush.horizontalGradient(listOf(VibrantOrange, RoyalBlue)),
                                style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                            )

                            // 4. Draw Data Point Circles
                            points.forEachIndexed { index, pt ->
                                val isSelected = index == selectedIndex
                                val radius = if (isSelected) 7.dp.toPx() else 4.dp.toPx()

                                if (isSelected) {
                                    // Highlight vertical indicator line
                                    drawLine(
                                        color = CrispWhite.copy(alpha = 0.6f),
                                        start = Offset(pt.x, 0f),
                                        end = Offset(pt.x, h),
                                        strokeWidth = 1.5.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                                    )
                                    // Outer ring halo
                                    drawCircle(
                                        color = VibrantOrange.copy(alpha = 0.4f),
                                        radius = 12.dp.toPx(),
                                        center = pt
                                    )
                                }

                                drawCircle(
                                    color = if (isSelected) CrispWhite else VibrantOrange,
                                    radius = radius,
                                    center = pt
                                )
                                drawCircle(
                                    color = SlateDarkCard,
                                    radius = radius * 0.5f,
                                    center = pt
                                )
                            }
                        }
                    }

                    // X-Axis Date Labels Row below canvas
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = dateFormat.format(Date(filteredLogs.first().dateMillis)),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextLightMuted
                        )
                        if (filteredLogs.size > 2) {
                            val midLog = filteredLogs[filteredLogs.size / 2]
                            Text(
                                text = dateFormat.format(Date(midLog.dateMillis)),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextLightMuted
                            )
                        }
                        Text(
                            text = dateFormat.format(Date(filteredLogs.last().dateMillis)),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextLightMuted
                        )
                    }
                }
            }
        }
    }
}

/**
 * Bento Statistics Bar Chart (Directly inspired by Screen 3 in reference image)
 */
@Composable
fun BentoStatisticsBarChart(
    logs: List<WeightLogEntity>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = VibrantOrange)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Top Bar Title & Filter Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Weight & Workout Trend",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = CrispWhite
                    )
                    Text(
                        text = "Progress tracking",
                        style = MaterialTheme.typography.bodySmall,
                        color = CrispWhite.copy(alpha = 0.8f)
                    )
                }

                Surface(
                    color = CrispWhite.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "This Week",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = CrispWhite
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = CrispWhite,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Bar Chart Area
            val dataPoints = if (logs.isNotEmpty()) {
                logs.takeLast(6).map { it.weightKg.toFloat() }
            } else {
                emptyList()
            }
            val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
            val maxVal = (dataPoints.maxOrNull() ?: 80f).coerceAtLeast(1f)

            if (dataPoints.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(SlateDarkCard, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No weight records logged yet.\nTap 'Log Weight' below to start tracking progress.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrispWhite.copy(alpha = 0.8f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    dataPoints.forEachIndexed { index, value ->
                        val isPeak = index == dataPoints.indexOfMax()
                        val barHeightRatio = (value / maxVal).coerceIn(0.2f, 1.0f)

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.weight(1f)
                        ) {
                            // Top Value Tag
                            Surface(
                                color = if (isPeak) Color.Black else SlateDarkCard.copy(alpha = 0.8f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                Text(
                                    text = String.format(Locale.getDefault(), "%.1f", value),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = CrispWhite,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }

                            // Vertical Bar
                            Box(
                                modifier = Modifier
                                    .width(28.dp)
                                    .fillMaxHeight(barHeightRatio)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isPeak) Color.Black else SlateDarkCard)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = days.getOrElse(index) { "" },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = CrispWhite.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Bottom Filter Pills (White, Royal Blue, Orange Pill style from reference image)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = CrispWhite,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Goals",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = CrispWhiteText
                        )
                    }
                }

                Surface(
                    color = RoyalBlue,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Rewards",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = CrispWhite
                        )
                    }
                }

                Surface(
                    color = Color.Black,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Support",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = CrispWhite
                        )
                    }
                }
            }
        }
    }
}

/**
 * Bento Profile Header (Modeled after Screen 1 in reference image)
 */
@Composable
fun BentoProfileHeader(
    userName: String = "Gym Member",
    userAge: Int = 26,
    userHeightCm: Double = 175.0,
    userWeightKg: Double = 72.0,
    userGoal: String = "Muscle Building & Strength",
    streakDays: Int = 1,
    completedExercises: Int = 0,
    machinesCount: Int = 0,
    onSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSettingsClick() }
                    .padding(vertical = 4.dp, horizontal = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(listOf(RoyalBlue, VibrantOrange))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "User Avatar",
                        tint = CrispWhite,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = userName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextLightPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$userAge yrs • ${userHeightCm.toInt()} cm • $userWeightKg kg",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = RoyalBlue
                    )
                    Text(
                        text = "Goal: $userGoal",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextLightSecondary,
                        maxLines = 1
                    )
                }
            }

            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(SlateDarkCard)
                    .testTag("open_settings_button")
            ) {
                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = VibrantOrange, modifier = Modifier.size(22.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Dual Bento Stat Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // White Crisp Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(96.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CrispWhite)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$completedExercises",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = CrispWhiteText
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Done",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "Exercises",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CrispWhiteText
                        )
                    }
                }
            }

            // Royal Blue Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(96.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = RoyalBlue)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$machinesCount",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = CrispWhite
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Machines",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrispWhite.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "Added",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CrispWhite
                        )
                    }
                }
            }
        }
    }
}

/**
 * Bento Exercise Item Card (Modeled after Screen 2 in reference image)
 */
@Composable
fun ExerciseCard(
    exercise: ExerciseItemEntity,
    onToggleCompleted: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    index: Int = 0
) {
    // Alternate container colors like in Screen 2 reference image (Vibrant Orange, Royal Blue, Crisp White)
    val cardColor = when (index % 3) {
        0 -> VibrantOrange
        1 -> RoyalBlue
        else -> CrispWhite
    }
    val isWhiteCard = cardColor == CrispWhite
    val contentTextColor = if (isWhiteCard) CrispWhiteText else CrispWhite
    val secondaryTextColor = if (isWhiteCard) TextSecondary else CrispWhite.copy(alpha = 0.85f)
    val splitBlockColor = if (isWhiteCard) SlateDarkCardVariant else Color.Black.copy(alpha = 0.25f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("exercise_card_${exercise.id}")
            .clickable { onToggleCompleted(!exercise.isCompleted) },
        colors = CardDefaults.cardColors(containerColor = cardColor),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(18.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = exercise.isCompleted,
                onCheckedChange = { onToggleCompleted(it) },
                colors = CheckboxDefaults.colors(
                    checkedColor = if (isWhiteCard) RoyalBlue else CrispWhite,
                    checkmarkColor = if (isWhiteCard) CrispWhite else Color.Black,
                    uncheckedColor = contentTextColor.copy(alpha = 0.6f)
                ),
                modifier = Modifier.testTag("checkbox_exercise_${exercise.id}")
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.exerciseName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = contentTextColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${exercise.sets} sets × ${exercise.reps} • Machine: ${exercise.equipmentName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = secondaryTextColor
                )
                if (exercise.instructions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = exercise.instructions,
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Percentage / Split Pill (Modeled after Screen 2 e.g. 64%, 91%, 70%)
            Surface(
                color = splitBlockColor,
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (exercise.isCompleted) "Done" else "Pending",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = CrispWhite
                    )
                }
            }
        }
    }
}

@Composable
fun MealItemCard(
    meal: MealPlanItemEntity,
    onToggleCompleted: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("meal_card_${meal.id}")
            .clickable { onToggleCompleted(!meal.isCompleted) },
        colors = CardDefaults.cardColors(
            containerColor = if (meal.isCompleted) SlateDarkCardVariant.copy(alpha = 0.7f) else SlateDarkCard
        ),
        shape = RoundedCornerShape(22.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = if (meal.isCompleted) Brush.linearGradient(listOf(VibrantOrange.copy(alpha = 0.5f), Color.Transparent)) else Brush.linearGradient(listOf(SlateBorder, Color.Transparent))
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = meal.isCompleted,
                onCheckedChange = { onToggleCompleted(it) },
                colors = CheckboxDefaults.colors(
                    checkedColor = VibrantOrange,
                    checkmarkColor = CrispWhite,
                    uncheckedColor = TextLightMuted
                ),
                modifier = Modifier.testTag("checkbox_meal_${meal.id}")
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = when (meal.mealType.lowercase()) {
                            "breakfast" -> VibrantOrange.copy(alpha = 0.2f)
                            "lunch" -> RoyalBlue.copy(alpha = 0.2f)
                            "dinner" -> CrispWhite.copy(alpha = 0.2f)
                            else -> TextLightMuted.copy(alpha = 0.2f)
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = meal.mealType,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = when (meal.mealType.lowercase()) {
                                "breakfast" -> VibrantOrange
                                "lunch" -> RoyalBlue
                                else -> CrispWhite
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = meal.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (meal.isCompleted) TextLightMuted else TextLightPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = meal.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextLightSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "${meal.calories} kcal",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = VibrantOrange
                    )
                    Text(
                        text = "P: ${meal.proteinG}g",
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalBlue
                    )
                    Text(
                        text = "C: ${meal.carbsG}g",
                        style = MaterialTheme.typography.labelMedium,
                        color = CrispWhite
                    )
                    Text(
                        text = "F: ${meal.fatsG}g",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextLightSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun EquipmentCard(
    equipment: EquipmentEntity,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDetailDialog by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { showDetailDialog = true }
            .testTag("equipment_card_${equipment.id}"),
        colors = CardDefaults.cardColors(containerColor = SlateDarkCard),
        shape = RoundedCornerShape(20.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(SlateBorder, Color.Transparent)))
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Machine Photo Thumbnail if available, or category icon
            if (!equipment.photoUri.isNullOrEmpty()) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SlateBorder)
                ) {
                    AsyncImage(
                        model = equipment.photoUri,
                        contentDescription = equipment.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(VibrantOrange),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (equipment.category.lowercase()) {
                            "cardio" -> Icons.Default.DirectionsRun
                            "cable" -> Icons.Default.FitnessCenter
                            "free weights" -> Icons.Default.SportsGymnastics
                            else -> Icons.Default.FitnessCenter
                        },
                        contentDescription = equipment.name,
                        tint = CrispWhite,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = equipment.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextLightPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${equipment.category} • Target: ${equipment.targetMuscles}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextLightSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = RoyalBlue,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Tap to view setup guide & goal breakdown",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalBlue,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_equipment_${equipment.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete machine",
                    tint = TextLightMuted
                )
            }
        }
    }

    if (showDetailDialog) {
        MachineDetailDialog(
            equipment = equipment,
            onDismiss = { showDetailDialog = false },
            onDelete = {
                showDetailDialog = false
                onDelete()
            }
        )
    }
}

@Composable
fun MachineDetailDialog(
    equipment: EquipmentEntity,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = VibrantOrange, contentColor = CrispWhite),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Got It", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDelete) {
                Text("Remove Machine", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold)
            }
        },
        title = null,
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header Image or Icon Banner
                if (!equipment.photoUri.isNullOrEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(SlateBorder)
                    ) {
                        AsyncImage(
                            model = equipment.photoUri,
                            contentDescription = equipment.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.linearGradient(listOf(VibrantOrange.copy(alpha = 0.3f), RoyalBlue.copy(alpha = 0.3f)))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FitnessCenter,
                            contentDescription = null,
                            tint = VibrantOrange,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }

                // Machine Name & Category
                Column {
                    Text(
                        text = equipment.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = CrispWhite
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = RoyalBlue.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp),
                            border = ButtonDefaults.outlinedButtonBorder().copy(brush = Brush.linearGradient(listOf(RoyalBlue, RoyalBlue)))
                        ) {
                            Text(
                                text = equipment.category,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = RoyalBlue,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        // Gemini API Badge
                        Surface(
                            color = SlateBorder,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = VibrantOrange, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = equipment.apiUsed,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrispWhite.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }

                Divider(color = SlateBorder)

                // Muscle Groups
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccessibilityNew, contentDescription = null, tint = VibrantOrange, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Target Muscles",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = CrispWhite
                        )
                    }
                    Text(
                        text = equipment.targetMuscles,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextLightSecondary
                    )
                }

                // Goal Alignment Section
                if (equipment.goalAlignment.isNotBlank()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = RoyalBlue.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(14.dp),
                        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(RoyalBlue, RoyalBlue)))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = VibrantOrange, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Goal Alignment",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = CrispWhite
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = equipment.goalAlignment,
                                style = MaterialTheme.typography.bodySmall,
                                color = CrispWhite.copy(alpha = 0.95f)
                            )
                        }
                    }
                }

                // Step-by-Step Instructions
                if (equipment.instructions.isNotBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FormatListNumbered, contentDescription = null, tint = VibrantOrange, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "How To Use & Setup",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CrispWhite
                            )
                        }
                        Text(
                            text = equipment.instructions,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextLightSecondary
                        )
                    }
                }

                // Recommended Exercises
                if (equipment.exercises.isNotBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Recommended Exercises",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CrispWhite
                            )
                        }
                        Text(
                            text = equipment.exercises,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextLightSecondary
                        )
                    }
                }

                // Safety Tips
                if (equipment.safetyTips.isNotBlank()) {
                    Surface(
                        color = SlateDarkCard,
                        shape = RoundedCornerShape(12.dp),
                        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(SlateBorder, SlateBorder)))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = VibrantOrange, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Safety: ${equipment.safetyTips}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextLightSecondary
                            )
                        }
                    }
                }
            }
        },
        containerColor = SlateDarkBackground,
        shape = RoundedCornerShape(28.dp)
    )
}

// Helper extension function
private fun List<Float>.indexOfMax(): Int {
    if (isEmpty()) return -1
    var maxIdx = 0
    var maxVal = this[0]
    for (i in 1 until size) {
        if (this[i] > maxVal) {
            maxVal = this[i]
            maxIdx = i
        }
    }
    return maxIdx
}

