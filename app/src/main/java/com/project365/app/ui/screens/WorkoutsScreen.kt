package com.project365.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.project365.app.data.AppState
import com.project365.app.data.DefaultData
import com.project365.app.ui.theme.*
import com.project365.app.util.OfflineFeedback
import kotlinx.coroutines.delay

@Composable
fun WorkoutsScreen(
    state: AppState,
    onToggleExercise: (String) -> Unit,
    onUpdateNote: (String, String) -> Unit,
    onClearDay: (List<String>) -> Unit,
    onCompleteWorkout: () -> Unit
) {
    val context = LocalContext.current
    var selectedDayIndex by remember { mutableIntStateOf(0) }
    val workoutDay = DefaultData.workouts[selectedDayIndex]

    // Rest timer state
    var timerSeconds by remember { mutableIntStateOf(90) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning, timerSeconds) {
        if (isRunning && timerSeconds > 0) {
            delay(1000L)
            timerSeconds--
            if (timerSeconds == 0) {
                isRunning = false
                OfflineFeedback.timerDone(context)
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Horizontal day selector
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DefaultData.workouts.forEachIndexed { idx, day ->
                    val selected = idx == selectedDayIndex
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) FireOrange else CardDark)
                            .border(1.dp, if (selected) FireOrange else CardBorder, RoundedCornerShape(50))
                            .clickable {
                                OfflineFeedback.hapticTap(context)
                                selectedDayIndex = idx
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            day.shortTitle,
                            color = if (selected) BgDark else TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Routine header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(workoutDay.fullTitle, color = TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(workoutDay.subtitle, color = TextSecondary, fontSize = 13.sp)
            }
        }

        // Knee safety card for height routine
        workoutDay.safetyNote?.let { note ->
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(AmberGlow.copy(alpha = 0.12f))
                        .border(1.dp, AmberGlow.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = AmberGlow)
                    Text(note, color = TextPrimary, fontSize = 12.sp, lineHeight = 17.sp)
                }
            }
        }

        // Built-in Rest Timer
        item {
            val mins = timerSeconds / 60
            val secs = timerSeconds % 60
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardDark)
                    .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(18.dp))
                        Text("Đồng hồ nghỉ", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Text(
                        String.format("%02d:%02d", mins, secs),
                        color = if (timerSeconds == 0) Emerald else SkyBlue,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(60 to "60s", 90 to "90s", 120 to "2p", 180 to "3p").forEach { (sec, label) ->
                        OutlinedButton(
                            onClick = {
                                OfflineFeedback.hapticTap(context)
                                isRunning = false
                                timerSeconds = sec
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            Text(label, fontSize = 12.sp, color = TextPrimary)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            OfflineFeedback.hapticTap(context)
                            isRunning = !isRunning
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = if (isRunning) AmberGlow else FireOrange)
                    ) {
                        Text(if (isRunning) "Tạm dừng" else "Bắt đầu", color = BgDark, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            OfflineFeedback.hapticTap(context)
                            isRunning = false
                            timerSeconds = 90
                        }
                    ) {
                        Text("Đặt lại", color = TextSecondary)
                    }
                }
            }
        }

        // Exercise items
        items(workoutDay.exercises, key = { it.id }) { ex ->
            val checked = state.workoutChecks[ex.id] == true
            val note = state.workoutNotes[ex.id] ?: ""
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardDark)
                    .border(1.dp, if (checked) Emerald.copy(alpha = 0.5f) else CardBorder, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = {
                            OfflineFeedback.hapticTap(context)
                            onToggleExercise(ex.id)
                        },
                        colors = CheckboxDefaults.colors(checkedColor = Emerald, uncheckedColor = TextMuted)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ex.name, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(
                            listOf(ex.prescription, ex.note).filter { it.isNotBlank() }.joinToString(" • "),
                            color = AmberGlow,
                            fontSize = 12.sp
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { onUpdateNote(ex.id, it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Ghi mức tạ / số rep...", color = TextMuted, fontSize = 12.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FireOrange,
                        unfocusedBorderColor = CardBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            }
        }

        // Action buttons
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        OfflineFeedback.hapticTap(context)
                        onClearDay(workoutDay.exercises.map { it.id })
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Bỏ chọn", color = TextSecondary)
                }
                Button(
                    onClick = {
                        OfflineFeedback.timerDone(context)
                        onCompleteWorkout()
                    },
                    modifier = Modifier.weight(1.6f),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BgDark, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Hoàn thành buổi tập", color = BgDark, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
