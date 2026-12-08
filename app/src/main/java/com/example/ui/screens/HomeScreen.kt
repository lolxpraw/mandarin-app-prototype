package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Flashcard
import com.example.data.model.LessonSentence
import com.example.data.model.TopicLesson
import com.example.data.model.UserProfile
import com.example.data.model.VocabDeck
import com.example.data.seed.HskCourseCatalog
import com.example.ui.components.EditorialDivider
import com.example.ui.components.EditorialKicker
import com.example.ui.components.EditorialListItem
import com.example.ui.components.EmptyNotebookState
import com.example.ui.components.SealStampBadge
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.TagPill
import com.example.ui.components.XuanPaperCard
import com.example.ui.theme.HanziFontFamily
import com.example.ui.theme.accentColorForKey

@Composable
fun HomeScreen(
    profile: UserProfile?,
    decks: List<VocabDeck>,
    cards: List<Flashcard>,
    lessons: List<TopicLesson>,
    sentences: List<LessonSentence>,
    reviewedTodayCount: Int,
    writtenTodayCount: Int,
    isBusy: Boolean,
    importProgressText: String?,
    onStartSrs: (String?) -> Unit,
    onStartQuiz: (String?) -> Unit,
    onStartMatch: (String?) -> Unit,
    onOpenWriting: () -> Unit,
    onOpenDeck: (String) -> Unit,
    onOpenLesson: (String) -> Unit,
    onNavigateToDecks: () -> Unit,
    onNavigateToLessons: () -> Unit,
    onCreateDeckClick: () -> Unit,
    onCreateLessonClick: () -> Unit,
    onSeedStarterKit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val now = remember(cards) { System.currentTimeMillis() }
    val dueCards = remember(cards, now) { cards.filter { it.isDue(now) } }
    val dailyGoal = (profile?.dailyGoal ?: 20).coerceAtLeast(1)
    val goalProgress = (reviewedTodayCount.toFloat() / dailyGoal.toFloat()).coerceIn(0f, 1f)
    val streakDays = profile?.streakDays ?: 0
    val greetingName = profile?.displayName?.takeIf { it.isNotBlank() } ?: "bạn"

    val cardsByDeck = remember(cards) { cards.groupBy { it.deckId } }
    val sentencesByLesson = remember(sentences) { sentences.groupBy { it.lessonId } }
    val existingDeckTitles = remember(decks) { decks.map { it.title }.toSet() }
    val hsk1Imported = remember(existingDeckTitles) {
        HskCourseCatalog.hsk1Decks.count { it.title in existingDeckTitles }
    }
    val hsk2Imported = remember(existingDeckTitles) {
        HskCourseCatalog.hsk2Decks.count { it.title in existingDeckTitles }
    }
    val hasFullHskCourse = hsk1Imported >= HskCourseCatalog.hsk1Decks.size &&
        hsk2Imported >= HskCourseCatalog.hsk2Decks.size

    val recentDecks = remember(decks) { decks.take(4) }
    val recentLessons = remember(lessons) { lessons.take(4) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Editorial Masthead & Streak Seal
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    EditorialKicker(text = "SỔ TAY TỰ HỌC • OFFLINE")
                    Text(
                        text = "Chào $greetingName,",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "$streakDays ngày",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }

        // Focal Cinnabar Editorial Hero Surface
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.88f)
                                )
                            )
                        )
                        .padding(22.dp)
                ) {
                    Text(
                        text = "學",
                        fontFamily = HanziFontFamily,
                        fontSize = 96.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.11f),
                        modifier = Modifier.align(Alignment.TopEnd)
                    )

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "ÔN TẬP NGẮT QUÃNG • SRS",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.86f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "${dueCards.size}",
                                style = MaterialTheme.typography.displayLarge.copy(fontSize = 46.sp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Text(
                                text = if (dueCards.isEmpty()) "thẻ đến hạn • Hoàn hảo!" else "thẻ chờ ôn hôm nay",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Mục tiêu: $reviewedTodayCount / $dailyGoal lượt",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f)
                            )
                            Text(
                                text = "Tổng ${cards.size} thẻ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { goalProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(99.dp)),
                            color = MaterialTheme.colorScheme.onPrimary,
                            trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.24f)
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onStartSrs(null) },
                                enabled = cards.isNotEmpty(),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .testTag("home_start_srs_button")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ôn SRS", style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false)
                            }
                            OutlinedButton(
                                onClick = { onStartQuiz(null) },
                                enabled = cards.size >= 2,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.65f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .testTag("home_start_quiz_button")
                            ) {
                                Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Trắc nghiệm", style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        }

        // Hairline Editorial Metric Strip
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                EditorialDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    EditorialMetricItem(label = "Bộ từ", value = "${decks.size}", modifier = Modifier.weight(1f))
                    EditorialMetricItem(label = "Bài học", value = "${lessons.size}", modifier = Modifier.weight(1f))
                    EditorialMetricItem(label = "Viết hôm nay", value = "$writtenTodayCount", modifier = Modifier.weight(1f))
                    EditorialMetricItem(label = "Kỷ lục 1p", value = "${profile?.bestMatchScore ?: 0}", modifier = Modifier.weight(1f))
                }
                EditorialDivider()
            }
        }

        // Compact 2x2 Quick Studio Grid (Luyện viết, Nối chữ 1 phút, Bộ từ mới, Bài mới)
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickStudioButton(
                        label = "Luyện viết nét",
                        icon = Icons.Filled.Draw,
                        isHighlighted = true,
                        onClick = onOpenWriting,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_quick_writing")
                    )
                    QuickStudioButton(
                        label = "Nối chữ 1 phút",
                        icon = Icons.Filled.Timer,
                        isHighlighted = true,
                        onClick = { onStartMatch(null) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_quick_match")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickStudioButton(
                        label = "Bộ từ mới",
                        icon = Icons.Filled.Add,
                        isHighlighted = false,
                        onClick = onCreateDeckClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_quick_add_deck")
                    )
                    QuickStudioButton(
                        label = "Bài học mới",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        isHighlighted = false,
                        onClick = onCreateLessonClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_quick_add_lesson")
                    )
                }
            }
        }

        // Jiang Liping HSK 1 & 2 Standard Course Import Banner
        if (decks.isEmpty() && lessons.isEmpty()) {
            item {
                if (isBusy) {
                    XuanPaperCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = importProgressText ?: "Đang nạp giáo trình chuẩn HSK 1 & 2...",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                } else {
                    EmptyNotebookState(
                        title = "Cuốn sổ tiếng Trung sẵn sàng",
                        subtitle = "Lưu hoàn toàn trên máy, không cần tài khoản. Nạp ngay 30 bài HSK 1 & 2 của Khương Lệ Bình hoặc tự tạo bộ từ riêng.",
                        primaryActionLabel = "Nạp giáo trình HSK 1 & 2",
                        onPrimaryAction = onSeedStarterKit,
                        secondaryActionLabel = "Tự tạo bộ từ trống",
                        onSecondaryAction = onCreateDeckClick
                    )
                }
            }
        } else if (!hasFullHskCourse) {
            item {
                XuanPaperCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                    borderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Giáo trình chuẩn HSK 1 & 2",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isBusy && !importProgressText.isNullOrBlank()) {
                                    importProgressText
                                } else {
                                    "HSK 1 ($hsk1Imported/15) • HSK 2 ($hsk2Imported/15)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = onSeedStarterKit,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("home_import_hsk_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text("Chọn nạp", maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        }

        // Recent Decks — Borderless Editorial Hairline List
        if (recentDecks.isNotEmpty()) {
            item {
                SectionHeaderRow(
                    kicker = "TỪ VỰNG",
                    title = "Bộ từ gần đây",
                    actionLabel = "Tất cả",
                    onAction = onNavigateToDecks
                )
            }
            itemsIndexed(recentDecks, key = { _, d -> "home_deck_${d.id}" }) { index, deck ->
                val deckCards = cardsByDeck[deck.id].orEmpty()
                val deckDue = deckCards.count { it.isDue(now) }
                val accent = accentColorForKey(deck.accentKey)

                EditorialListItem(
                    onClick = { onOpenDeck(deck.id) },
                    showBottomDivider = index < recentDecks.lastIndex
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SealStampBadge(
                            character = deckCards.firstOrNull()?.hanzi?.take(1) ?: deck.title.take(1),
                            accentColor = accent
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = deck.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "${deck.category} • ${deckCards.size} thẻ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (deck.isCompleted) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Đã hoàn thành",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                        } else if (deckDue > 0) {
                            TagPill(
                                text = "$deckDue cần ôn",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            TagPill(
                                text = "Đã ôn",
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }

        // Recent Lessons — Borderless Editorial Hairline List
        if (recentLessons.isNotEmpty()) {
            item {
                SectionHeaderRow(
                    kicker = "HỘI THOẠI",
                    title = "Bài học & Mẫu câu",
                    actionLabel = "Tất cả",
                    onAction = onNavigateToLessons
                )
            }
            itemsIndexed(recentLessons, key = { _, l -> "home_lesson_${l.id}" }) { index, lesson ->
                val count = sentencesByLesson[lesson.id]?.size ?: 0
                EditorialListItem(
                    onClick = { onOpenLesson(lesson.id) },
                    showBottomDivider = index < recentLessons.lastIndex
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SealStampBadge(
                            character = "话",
                            accentColor = MaterialTheme.colorScheme.secondary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lesson.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "${lesson.level} • ${lesson.topic} • $count câu",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (lesson.isCompleted) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Đã hoàn thành",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(56.dp)) }
    }
}

@Composable
private fun EditorialMetricItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun QuickStudioButton(
    label: String,
    icon: ImageVector,
    isHighlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (isHighlighted) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            0.8.dp,
            if (isHighlighted) MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier.height(42.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isHighlighted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (isHighlighted) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
