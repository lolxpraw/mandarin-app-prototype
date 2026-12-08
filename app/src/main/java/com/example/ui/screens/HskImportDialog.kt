package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.VocabDeck
import com.example.data.seed.HskCourseCatalog
import com.example.data.seed.HskCourseScope
import com.example.ui.components.TagPill

@Composable
fun HskImportDialog(
    decks: List<VocabDeck>,
    isBusy: Boolean,
    importProgressText: String?,
    onSelectScope: (HskCourseScope) -> Unit,
    onDismiss: () -> Unit
) {
    val existingTitles = remember(decks) { decks.map { it.title }.toSet() }
    val hsk1ImportedCount = remember(existingTitles) {
        HskCourseCatalog.hsk1Decks.count { it.title in existingTitles }
    }
    val hsk2ImportedCount = remember(existingTitles) {
        HskCourseCatalog.hsk2Decks.count { it.title in existingTitles }
    }
    val hsk1Total = HskCourseCatalog.hsk1Decks.size
    val hsk2Total = HskCourseCatalog.hsk2Decks.size
    val hsk1Complete = hsk1ImportedCount >= hsk1Total
    val hsk2Complete = hsk2ImportedCount >= hsk2Total

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Giáo trình chuẩn HSK 1 & 2",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Theo sách HSK Standard Course — Khương Lệ Bình",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CourseBookStatusCard(
                    title = "HSK 1 Standard Course",
                    detail = "$hsk1Total bài học • ${HskCourseCatalog.hsk1WordCount} từ vựng & hội thoại",
                    importedCount = hsk1ImportedCount,
                    totalCount = hsk1Total,
                    isComplete = hsk1Complete
                )

                CourseBookStatusCard(
                    title = "HSK 2 Standard Course",
                    detail = "$hsk2Total bài học • ${HskCourseCatalog.hsk2WordCount} từ vựng & hội thoại",
                    importedCount = hsk2ImportedCount,
                    totalCount = hsk2Total,
                    isComplete = hsk2Complete
                )

                if (isBusy && !importProgressText.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = importProgressText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onSelectScope(HskCourseScope.BOTH)
                                onDismiss()
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("import_scope_both")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Nạp cả hai cuốn (30 bài)",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onSelectScope(HskCourseScope.HSK1)
                                    onDismiss()
                                },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("import_scope_hsk1")
                            ) {
                                Text(
                                    text = "Nạp HSK 1",
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    onSelectScope(HskCourseScope.HSK2)
                                    onDismiss()
                                },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("import_scope_hsk2")
                            ) {
                                Text(
                                    text = "Nạp HSK 2",
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Hệ thống tự động bỏ qua bài và thẻ đã tồn tại nên không bao giờ tạo trùng lặp. Bạn có thể tự do chỉnh sửa hoặc xóa sau khi nạp.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isBusy
            ) {
                Text("Đóng")
            }
        }
    )
}

@Composable
private fun CourseBookStatusCard(
    title: String,
    detail: String,
    importedCount: Int,
    totalCount: Int,
    isComplete: Boolean
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (isComplete) Icons.Filled.CheckCircle else Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = null,
                tint = if (isComplete) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TagPill(
                text = if (isComplete) "Đủ $totalCount bài" else "$importedCount/$totalCount bài",
                containerColor = if (isComplete) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                contentColor = if (isComplete) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )
        }
    }
}
