package com.project365.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.project365.app.data.AppSettings
import com.project365.app.ui.theme.*

@Composable
fun SettingsDialog(
    settings: AppSettings,
    exportJsonProvider: () -> String,
    onSaveSettings: (AppSettings) -> Unit,
    onImportJson: (String) -> Boolean,
    onResetAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var startDate by remember { mutableStateOf(settings.startDate) }
    var goalWeight by remember { mutableStateOf(settings.goalWeightKg.toString()) }
    var goalHeight by remember { mutableStateOf(settings.goalHeightCm.toString()) }
    var jsonText by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var confirmReset by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = { Text("Cài đặt & Sao lưu Offline", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = startDate,
                    onValueChange = { startDate = it },
                    label = { Text("Ngày bắt đầu (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = goalWeight,
                        onValueChange = { goalWeight = it },
                        label = { Text("Mục tiêu cân (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = goalHeight,
                        onValueChange = { goalHeight = it },
                        label = { Text("Mục tiêu cao (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Button(
                    onClick = {
                        onSaveSettings(
                            AppSettings(
                                startDate = startDate.ifBlank { settings.startDate },
                                goalWeightKg = goalWeight.replace(",", ".").toFloatOrNull() ?: settings.goalWeightKg,
                                goalHeightCm = goalHeight.replace(",", ".").toFloatOrNull() ?: settings.goalHeightCm
                            )
                        )
                        statusMessage = "Đã lưu cài đặt."
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = FireOrange)
                ) {
                    Text("Lưu mục tiêu", color = BgDark, fontWeight = FontWeight.Bold)
                }

                HorizontalDivider(color = CardBorder)

                Text("Sao lưu JSON cục bộ", color = AmberGlow, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val exported = exportJsonProvider()
                            jsonText = exported
                            clipboard.setText(AnnotatedString(exported))
                            statusMessage = "Đã xuất & copy JSON vào clipboard."
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Xuất JSON", fontSize = 12.sp, color = TextPrimary)
                    }
                    OutlinedButton(
                        onClick = {
                            val ok = onImportJson(jsonText)
                            statusMessage = if (ok) "Nhập dữ liệu thành công!" else "JSON không hợp lệ."
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Nhập JSON", fontSize = 12.sp, color = TextPrimary)
                    }
                }
                OutlinedTextField(
                    value = jsonText,
                    onValueChange = { jsonText = it },
                    label = { Text("Dán bản sao lưu JSON tại đây") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 72.dp, max = 120.dp)
                )

                statusMessage?.let {
                    Text(it, color = Emerald, fontSize = 12.sp)
                }

                HorizontalDivider(color = CardBorder)

                if (!confirmReset) {
                    OutlinedButton(
                        onClick = { confirmReset = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Xóa toàn bộ dữ liệu", color = DangerRed, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = {
                            onResetAll()
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                    ) {
                        Text("Xác nhận reset về mặc định", color = TextPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng", color = AmberGlow)
            }
        }
    )
}
