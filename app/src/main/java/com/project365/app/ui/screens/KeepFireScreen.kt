package com.project365.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Timer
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
import com.project365.app.ui.theme.*
import com.project365.app.util.OfflineFeedback
import kotlinx.coroutines.delay

@Composable
fun KeepFireScreen(
    state: AppState,
    onManifestoChange: (String) -> Unit,
    onTriggerConfetti: () -> Unit
) {
    val context = LocalContext.current
    val latestWeight = state.bodyLogs.maxByOrNull { it.date }?.weightKg ?: 50.0f
    var showAntiQuitDialog by remember { mutableStateOf(false) }

    // 2-minute ignition timer
    var secondsLeft by remember { mutableIntStateOf(120) }
    var running by remember { mutableStateOf(false) }

    LaunchedEffect(running, secondsLeft) {
        if (running && secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
            if (secondsLeft == 0) {
                running = false
                OfflineFeedback.timerDone(context)
                onTriggerConfetti()
            }
        }
    }

    val milestones = listOf(
        54.0f to "Mốc 1: 54 kg — Tạo thặng dư & khung cơ",
        59.0f to "Mốc 2: 59 kg — Mở rộng vai V-Taper",
        63.5f to "Mốc 3: 63.5 kg — Dày cơ & cân đối chân",
        65.0f to "Mốc 4: 65 kg — Hoàn thành mục tiêu thẩm mỹ!"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Transformation milestones
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Cột mốc chuyển hóa", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                milestones.forEach { (target, title) ->
                    val unlocked = latestWeight >= target
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (unlocked) Emerald.copy(alpha = 0.14f) else CardDark)
                            .border(1.dp, if (unlocked) Emerald else CardBorder, RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = if (unlocked) Emerald else TextMuted
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, color = if (unlocked) TextPrimary else TextSecondary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(
                                if (unlocked) "ĐÃ MỞ KHÓA" else "Còn thiếu ${String.format("%.1f", (target - latestWeight).coerceAtLeast(0f))} kg",
                                color = if (unlocked) Emerald else TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Manifesto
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
                Text("Lý do mình bắt đầu", color = AmberGlow, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                OutlinedTextField(
                    value = state.manifesto,
                    onValueChange = onManifestoChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 110.dp),
                    placeholder = { Text("Viết tuyên ngôn kỷ luật của bạn...", color = TextMuted) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FireOrange,
                        unfocusedBorderColor = CardBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            }
        }

        // 2-Minute Ignition Timer
        item {
            val mins = secondsLeft / 60
            val secs = secondsLeft % 60
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardDark)
                    .border(1.dp, FireOrange.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Timer, contentDescription = null, tint = FireOrange)
                    Text("Quy tắc 2 phút khởi động", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Text(
                    String.format("%02d:%02d", mins, secs),
                    color = if (secondsLeft == 0) Emerald else FireOrange,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            OfflineFeedback.hapticTap(context)
                            running = !running
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = if (running) AmberGlow else FireOrange)
                    ) {
                        Text(if (running) "Tạm dừng" else "Bắt đầu", color = BgDark, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = {
                        running = false
                        secondsLeft = 120
                    }) {
                        Text("Đặt lại", color = TextSecondary)
                    }
                }
            }
        }

        // Anti-Quit Button
        item {
            Button(
                onClick = {
                    OfflineFeedback.hapticTap(context)
                    showAntiQuitDialog = true
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = DangerRed.copy(alpha = 0.9f))
            ) {
                Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = TextPrimary)
                Spacer(Modifier.width(8.dp))
                Text("Hôm nay mình thấy lười", color = TextPrimary, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showAntiQuitDialog) {
        AlertDialog(
            onDismissRequest = { showAntiQuitDialog = false },
            containerColor = CardDark,
            title = { Text("Đừng để đứt chuỗi! 🔥", color = FireOrange, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Hôm nay mệt thì chỉ cần làm mức TỐI THIỂU để giữ lửa:", color = TextPrimary, fontSize = 13.sp)
                    Text("• 2 hiệp Pull-ups / Push-ups hoặc 5 phút đu xà", color = AmberGlow, fontSize = 13.sp)
                    Text("• Ăn đủ đạm và uống đủ nước", color = AmberGlow, fontSize = 13.sp)
                    Text("• Lên giường trước 22:30", color = AmberGlow, fontSize = 13.sp)
                    Text("• Không bao giờ bỏ lỡ 2 ngày liên tiếp.", color = Emerald, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAntiQuitDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = FireOrange)
                ) {
                    Text("Ok, làm 2 phút thôi!", color = BgDark, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
