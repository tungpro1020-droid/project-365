package com.project365.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.project365.app.data.AppState
import com.project365.app.data.BodyLogEntry
import com.project365.app.ui.theme.*
import com.project365.app.util.OfflineFeedback
import java.time.LocalDate
import java.util.UUID

@Composable
fun BodyLogScreen(
    state: AppState,
    onAddLog: (BodyLogEntry) -> Unit,
    onDeleteLog: (String) -> Unit
) {
    val context = LocalContext.current
    val sorted = state.bodyLogs.sortedBy { it.date }
    val first = sorted.firstOrNull()
    val latest = sorted.lastOrNull()

    val weightDelta = if (first != null && latest != null) latest.weightKg - first.weightKg else 0f
    val firstHeight = sorted.firstOrNull { it.heightCm != null }?.heightCm
    val latestHeight = sorted.lastOrNull { it.heightCm != null }?.heightCm
    val heightDelta = if (firstHeight != null && latestHeight != null) latestHeight - firstHeight else 0f

    val latestShoulders = sorted.lastOrNull { it.shouldersCm != null }?.shouldersCm
    val latestWaist = sorted.lastOrNull { it.waistCm != null }?.waistCm
    val vTaperRatio = if (latestShoulders != null && latestWaist != null && latestWaist > 0f) {
        latestShoulders / latestWaist
    } else null

    var dateText by remember { mutableStateOf(LocalDate.now().toString()) }
    var weightText by remember { mutableStateOf("") }
    var heightText by remember { mutableStateOf("") }
    var shouldersText by remember { mutableStateOf("") }
    var waistText by remember { mutableStateOf("") }
    var notesText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Delta summary cards
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DeltaCard(
                    modifier = Modifier.weight(1f),
                    title = "Thay đổi cân",
                    value = String.format("%+.1f kg", weightDelta),
                    color = FireOrange
                )
                DeltaCard(
                    modifier = Modifier.weight(1f),
                    title = "Chiều cao",
                    value = String.format("%+.1f cm", heightDelta),
                    color = SkyBlue
                )
                DeltaCard(
                    modifier = Modifier.weight(1f),
                    title = "Tỉ lệ V-Taper",
                    value = vTaperRatio?.let { String.format("%.2f", it) } ?: "—",
                    color = AmberGlow
                )
            }
        }

        // Check-in form
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardDark)
                    .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Ghi nhận chỉ số mới", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text("Ngày (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = { Text("Cân nặng (kg)*") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = { heightText = it },
                        label = { Text("Chiều cao (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = shouldersText,
                        onValueChange = { shouldersText = it },
                        label = { Text("Vai (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = waistText,
                        onValueChange = { waistText = it },
                        label = { Text("Eo (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text("Ghi chú") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        val w = weightText.replace(",", ".").toFloatOrNull()
                        if (w != null && w > 20f && w < 200f) {
                            OfflineFeedback.hapticTap(context)
                            onAddLog(
                                BodyLogEntry(
                                    id = UUID.randomUUID().toString(),
                                    date = dateText.ifBlank { LocalDate.now().toString() },
                                    weightKg = w,
                                    heightCm = heightText.replace(",", ".").toFloatOrNull(),
                                    shouldersCm = shouldersText.replace(",", ".").toFloatOrNull(),
                                    waistCm = waistText.replace(",", ".").toFloatOrNull(),
                                    notes = notesText.trim()
                                )
                            )
                            weightText = ""
                            heightText = ""
                            shouldersText = ""
                            waistText = ""
                            notesText = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = FireOrange)
                ) {
                    Text("Lưu check-in", color = BgDark, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Text("Lịch sử (${sorted.size} mốc)", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }

        items(sorted.reversed(), key = { it.id }) { entry ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardDark)
                    .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(entry.date, color = TextSecondary, fontSize = 11.sp)
                    Text(
                        buildString {
                            append(String.format("%.1f kg", entry.weightKg))
                            entry.heightCm?.let { append(" • ${String.format("%.1f", it)} cm") }
                            if (entry.shouldersCm != null && entry.waistCm != null && entry.waistCm > 0f) {
                                append(" • V: ${String.format("%.2f", entry.shouldersCm / entry.waistCm)}")
                            }
                        },
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    if (entry.notes.isNotBlank()) {
                        Text(entry.notes, color = TextMuted, fontSize = 12.sp)
                    }
                }
                if (state.bodyLogs.size > 1) {
                    IconButton(onClick = { onDeleteLog(entry.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Xóa", tint = DangerRed, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DeltaCard(
    modifier: Modifier,
    title: String,
    value: String,
    color: androidx.compose.ui.graphics.Color
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(CardDark)
            .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(title, color = TextSecondary, fontSize = 11.sp)
        Text(value, color = color, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
    }
}
