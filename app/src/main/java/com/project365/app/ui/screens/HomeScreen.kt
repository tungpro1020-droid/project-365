package com.project365.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.project365.app.data.AppState
import com.project365.app.data.DefaultData
import com.project365.app.ui.theme.*
import com.project365.app.util.OfflineFeedback
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    state: AppState,
    onToggleHabit: (date: String, habitId: String) -> Unit,
    onNextQuote: () -> Unit
) {
    val context = LocalContext.current
    val today = LocalDate.now()
    val todayStr = today.toString()
    val startDate = runCatching { LocalDate.parse(state.settings.startDate) }.getOrDefault(today)
    val dayNumber = (ChronoUnit.DAYS.between(startDate, today) + 1).coerceIn(1, 365).toInt()
    val daysLeft = (365 - dayNumber).coerceAtLeast(0)

    val sortedLogs = state.bodyLogs.sortedBy { it.date }
    val latestLog = sortedLogs.lastOrNull() ?: DefaultData.baselineBodyLog()
    val currentWeight = latestLog.weightKg
    val currentHeight = sortedLogs.lastOrNull { it.heightCm != null }?.heightCm ?: 165.0f
    val phase = DefaultData.currentPhase(currentWeight)

    val todayDoneSet = state.habitLogs[todayStr] ?: emptySet()
    val totalHabits = state.habits.size.coerceAtLeast(1)
    val todayDoneCount = state.habits.count { it.id in todayDoneSet }
    val todayPct = (todayDoneCount * 100f / totalHabits).roundToInt()

    // Fire streak: consecutive days with >=75% habits completed
    val streak = run {
        var count = 0
        var d = today
        for (i in 0 until 365) {
            val done = state.habitLogs[d.toString()]?.size ?: 0
            if (done * 100f / totalHabits >= 75f) {
                count++
                d = d.minusDays(1)
            } else if (i == 0) {
                // Allow today to still be in progress
                d = d.minusDays(1)
            } else {
                break
            }
        }
        count
    }

    val heightInchesTotal = currentHeight / 2.54f
    val feet = (heightInchesTotal / 12f).toInt()
    val inches = (heightInchesTotal % 12f).roundToInt()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero 365-Day Countdown Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF1F1612), CardDark)
                        )
                    )
                    .border(1.dp, FireOrange.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = FireOrange, modifier = Modifier.size(20.dp))
                            Text("PROJECT 365", color = FireOrange, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.sp)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(FireOrange.copy(alpha = 0.16f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(phase.label, color = AmberGlow, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text("Còn lại", color = TextSecondary, fontSize = 12.sp)
                            Text("$daysLeft ngày", color = TextPrimary, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Ngày $dayNumber / 365", color = AmberGlow, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("${state.totalWorkoutsCompleted} buổi tập hoàn thành", color = TextSecondary, fontSize = 12.sp)
                        }
                    }

                    LinearProgressIndicator(
                        progress = { dayNumber / 365f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = FireOrange,
                        trackColor = SurfaceMuted
                    )
                    Text(phase.description, color = TextSecondary, fontSize = 12.sp)
                }
            }
        }

        // 4 KPI Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard(
                        modifier = Modifier.weight(1f),
                        title = "Cân nặng",
                        value = String.format("%.1f kg", currentWeight),
                        subtitle = "/ ${String.format("%.0f", state.settings.goalWeightKg)} kg",
                        progress = ((currentWeight - 50f) / (state.settings.goalWeightKg - 50f).coerceAtLeast(1f)).coerceIn(0f, 1f),
                        accent = FireOrange
                    )
                    KpiCard(
                        modifier = Modifier.weight(1f),
                        title = "Chiều cao",
                        value = String.format("%.1f cm", currentHeight),
                        subtitle = "$feet'$inches\" / ${String.format("%.0f", state.settings.goalHeightCm)} cm",
                        progress = ((currentHeight - 160f) / (state.settings.goalHeightCm - 160f).coerceAtLeast(1f)).coerceIn(0f, 1f),
                        accent = SkyBlue
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard(
                        modifier = Modifier.weight(1f),
                        title = "Chuỗi giữ lửa",
                        value = "$streak ngày",
                        subtitle = "≥ 75% thói quen",
                        progress = (streak / 30f).coerceIn(0f, 1f),
                        accent = AmberGlow
                    )
                    KpiCard(
                        modifier = Modifier.weight(1f),
                        title = "Hôm nay",
                        value = "$todayPct%",
                        subtitle = "$todayDoneCount / $totalHabits mục",
                        progress = todayPct / 100f,
                        accent = Emerald
                    )
                }
            }
        }

        // Lean Bulk Chart
        item {
            LeanBulkChartCard(
                logs = sortedLogs,
                goalWeight = state.settings.goalWeightKg
            )
        }

        // Quick Checklist
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardDark)
                    .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Checklist nhanh hôm nay", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                state.habits.take(5).forEach { habit ->
                    val checked = habit.id in todayDoneSet
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                OfflineFeedback.hapticTap(context)
                                onToggleHabit(todayStr, habit.id)
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = {
                                OfflineFeedback.hapticTap(context)
                                onToggleHabit(todayStr, habit.id)
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = Emerald,
                                uncheckedColor = TextMuted
                            )
                        )
                        Text(
                            text = habit.label,
                            color = if (checked) TextMuted else TextPrimary,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Daily Ignition Quote
        item {
            val quote = DefaultData.quotes[state.quoteIndex % DefaultData.quotes.size]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardDark)
                    .border(1.dp, AmberGlow.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("TRÍCH DẪN HÔM NAY", color = AmberGlow, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("“$quote”", color = TextPrimary, fontSize = 13.sp, lineHeight = 19.sp)
                }
                IconButton(onClick = {
                    OfflineFeedback.hapticTap(context)
                    onNextQuote()
                }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Đổi câu", tint = AmberGlow)
                }
            }
        }
    }
}

@Composable
private fun KpiCard(
    modifier: Modifier,
    title: String,
    value: String,
    subtitle: String,
    progress: Float,
    accent: Color
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CardDark)
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(title, color = TextSecondary, fontSize = 12.sp)
        Text(value, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = accent, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(50)),
            color = accent,
            trackColor = SurfaceMuted
        )
    }
}

@Composable
private fun LeanBulkChartCard(
    logs: List<com.project365.app.data.BodyLogEntry>,
    goalWeight: Float
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardDark)
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Biểu đồ Lean Bulk", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text("50 → ${String.format("%.0f", goalWeight)} kg", color = FireOrange, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            val minW = 48f
            val maxW = (goalWeight + 2f).coerceAtLeast(66f)
            fun yFor(w: Float): Float {
                val frac = (w - minW) / (maxW - minW)
                return size.height - (frac * size.height)
            }

            // Target steady line (50 -> goal)
            drawLine(
                color = AmberGlow.copy(alpha = 0.5f),
                start = Offset(0f, yFor(50f)),
                end = Offset(size.width, yFor(goalWeight)),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )

            // Actual logged weights
            if (logs.size == 1) {
                drawCircle(
                    color = FireOrange,
                    radius = 8f,
                    center = Offset(12f, yFor(logs[0].weightKg))
                )
            } else if (logs.size >= 2) {
                val path = Path()
                logs.forEachIndexed { idx, entry ->
                    val x = idx.toFloat() / (logs.size - 1) * size.width
                    val y = yFor(entry.weightKg)
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    drawCircle(color = FireOrange, radius = 6f, center = Offset(x, y))
                }
                drawPath(
                    path = path,
                    color = FireOrange,
                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("● Thực tế", color = FireOrange, fontSize = 11.sp)
            Text("— Mục tiêu chuẩn", color = AmberGlow, fontSize = 11.sp)
        }
    }
}
