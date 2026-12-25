package com.project365.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.project365.app.data.AppState
import com.project365.app.data.HabitCategory
import com.project365.app.ui.theme.*
import com.project365.app.util.OfflineFeedback
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun HabitsScreen(
    state: AppState,
    onToggleHabit: (date: String, habitId: String) -> Unit,
    onAddHabit: (label: String, category: HabitCategory) -> Unit,
    onDeleteHabit: (habitId: String) -> Unit
) {
    val context = LocalContext.current
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showAddDialog by remember { mutableStateOf(false) }

    val dateStr = selectedDate.toString()
    val doneSet = state.habitLogs[dateStr] ?: emptySet()
    val total = state.habits.size.coerceAtLeast(1)
    val fmt = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Date selector
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardDark)
                    .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { selectedDate = selectedDate.minusDays(1) }) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Ngày trước", tint = TextPrimary)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        if (selectedDate == LocalDate.now()) "Hôm nay (${selectedDate.format(fmt)})" else selectedDate.format(fmt),
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text("${doneSet.count { id -> state.habits.any { it.id == id } }} / $total hoàn thành", color = Emerald, fontSize = 12.sp)
                }
                IconButton(
                    onClick = { if (selectedDate < LocalDate.now()) selectedDate = selectedDate.plusDays(1) },
                    enabled = selectedDate < LocalDate.now()
                ) {
                    Icon(
                        Icons.Default.ChevronRight,
                        contentDescription = "Ngày sau",
                        tint = if (selectedDate < LocalDate.now()) TextPrimary else TextMuted
                    )
                }
            }
        }

        // 30-Day Fire Heatmap
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardDark)
                    .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Bản đồ lửa 30 ngày", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                val days = (29 downTo 0).map { LocalDate.now().minusDays(it.toLong()) }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    days.chunked(10).forEach { rowDays ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            rowDays.forEach { d ->
                                val dDone = state.habitLogs[d.toString()]?.size ?: 0
                                val ratio = dDone.toFloat() / total
                                val tileColor = when {
                                    ratio >= 1f -> Emerald
                                    ratio >= 0.75f -> FireOrange
                                    ratio >= 0.4f -> AmberGlow.copy(alpha = 0.7f)
                                    ratio > 0f -> FireOrange.copy(alpha = 0.35f)
                                    else -> SurfaceMuted
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(tileColor)
                                        .border(
                                            width = if (d == selectedDate) 2.dp else 0.dp,
                                            color = if (d == selectedDate) Color.White else Color.Transparent,
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .clickable {
                                            OfflineFeedback.hapticTap(context)
                                            selectedDate = d
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "${d.dayOfMonth}",
                                        color = if (ratio > 0.4f) BgDark else TextMuted,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3 Categories
        HabitCategory.entries.forEach { category ->
            val itemsInCat = state.habits.filter { it.category == category }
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
                    Text(category.title, color = AmberGlow, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    itemsInCat.forEach { habit ->
                        val checked = habit.id in doneSet
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    OfflineFeedback.hapticTap(context)
                                    onToggleHabit(dateStr, habit.id)
                                }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    OfflineFeedback.hapticTap(context)
                                    onToggleHabit(dateStr, habit.id)
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Emerald, uncheckedColor = TextMuted)
                            )
                            Text(
                                habit.label,
                                color = if (checked) TextMuted else TextPrimary,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                            if (habit.isCustom) {
                                IconButton(onClick = { onDeleteHabit(habit.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Xóa", tint = DangerRed, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add custom habit button
        item {
            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = FireOrange)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = BgDark)
                Spacer(Modifier.width(6.dp))
                Text("Thêm thói quen mới", color = BgDark, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showAddDialog) {
        var label by remember { mutableStateOf("") }
        var selectedCat by remember { mutableStateOf(HabitCategory.NUTRITION) }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = CardDark,
            title = { Text("Thêm thói quen", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it },
                        label = { Text("Tên thói quen") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    HabitCategory.entries.forEach { cat ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedCat = cat }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selectedCat == cat, onClick = { selectedCat = cat })
                            Text(cat.title, color = TextPrimary, fontSize = 13.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (label.isNotBlank()) {
                            onAddHabit(label.trim(), selectedCat)
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FireOrange)
                ) {
                    Text("Lưu", color = BgDark)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Hủy", color = TextSecondary) }
            }
        )
    }
}
