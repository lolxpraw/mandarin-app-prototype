package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.ThemeMode
import com.example.data.model.UserProfile
import com.example.ui.components.EditorialDivider
import com.example.ui.components.EditorialKicker

@Composable
fun SettingsDialog(
    profile: UserProfile?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSavePreferences: (
        displayName: String,
        dailyGoal: Int,
        ttsRate: Double,
        autoSpeakOnFlip: Boolean,
        showPinyinOnFront: Boolean,
        themeMode: ThemeMode
    ) -> Unit,
    onImportHskCourse: () -> Unit,
    onExportBackupJson: () -> Unit,
    onImportBackupJson: () -> Unit
) {
    var displayName by remember(profile) { mutableStateOf(profile?.displayName ?: "Người học tiếng Trung") }
    var dailyGoal by remember(profile) { mutableIntStateOf(profile?.dailyGoal ?: 20) }
    var ttsRate by remember(profile) { mutableDoubleStateOf(profile?.ttsRate ?: 0.9) }
    var autoSpeak by remember(profile) { mutableStateOf(profile?.autoSpeakOnFlip ?: true) }
    var showPinyinFront by remember(profile) { mutableStateOf(profile?.showPinyinOnFront ?: false) }
    var themeMode by remember(profile) { mutableStateOf(ThemeMode.fromKey(profile?.themeMode ?: ThemeMode.SYSTEM.key)) }

    val rateOptions = listOf(0.7 to "0.7x", 0.85 to "0.85x", 1.0 to "1.0x", 1.15 to "1.15x")
    val goalOptions = listOf(10, 20, 30, 50)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                EditorialKicker(text = "CÀI ĐẶT & SAO LƯU OFFLINE")
                Text("Sổ Hán Ngữ", style = MaterialTheme.typography.headlineSmall)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { if (it.length <= 50) displayName = it },
                    label = { Text("Tên hiển thị") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_display_name_input")
                )

                Text("Giao diện sáng / tối", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = themeMode == mode,
                            onClick = { themeMode = mode },
                            label = { Text(mode.label, maxLines = 1) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_mode_${mode.key}")
                        )
                    }
                }

                Text("Tốc độ đọc tiếng Trung (TTS)", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rateOptions.forEach { (rate, label) ->
                        FilterChip(
                            selected = kotlin.math.abs(ttsRate - rate) < 0.06,
                            onClick = { ttsRate = rate },
                            label = { Text(label, maxLines = 1) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Text("Mục tiêu lượt ôn mỗi ngày", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    goalOptions.forEach { goal ->
                        FilterChip(
                            selected = dailyGoal == goal,
                            onClick = { dailyGoal = goal },
                            label = { Text("$goal") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Tự động đọc khi lật thẻ", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Phát âm chữ Hán ngay khi xem đáp án SRS",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = autoSpeak, onCheckedChange = { autoSpeak = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hiện Pinyin ở mặt trước", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Hữu ích khi mới làm quen chữ Hán",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = showPinyinFront, onCheckedChange = { showPinyinFront = it })
                }

                EditorialDivider()

                Text("Giáo trình & Dữ liệu trên máy", style = MaterialTheme.typography.labelLarge)
                Text(
                    text = "Mọi bộ từ, bài học và tiến độ SRS được lưu trực tiếp trong thiết bị (không cần mạng hay tài khoản). Bạn có thể xuất file JSON để sao lưu hoặc chuyển sang máy mới.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onImportHskCourse()
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_import_hsk_button")
                ) {
                    Text("Nạp giáo trình HSK 1 & 2 (Khương Lệ Bình)")
                }

                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onExportBackupJson()
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("export_backup_button")
                ) {
                    Icon(Icons.Filled.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Xuất file sao lưu (.json)")
                }

                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onImportBackupJson()
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("import_backup_button")
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Khôi phục từ file (.json)")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSavePreferences(
                        displayName.trim().ifEmpty { "Người học tiếng Trung" },
                        dailyGoal,
                        ttsRate,
                        autoSpeak,
                        showPinyinFront,
                        themeMode
                    )
                    onDismiss()
                },
                modifier = Modifier.testTag("save_settings_button")
            ) {
                Text("Lưu cài đặt")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Đóng") }
        }
    )
}
