package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.TtsUiState
import com.example.data.model.LessonSentence
import com.example.data.model.TopicLesson
import com.example.data.model.VocabDeck
import com.example.data.seed.HskCourseCatalog
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EditorialDivider
import com.example.ui.components.EditorialListItem
import com.example.ui.components.EmptyNotebookState
import com.example.ui.components.PracticeWriteIconButton
import com.example.ui.components.SealStampBadge
import com.example.ui.components.SpeakButton
import com.example.ui.components.TagPill
import com.example.ui.components.XuanPaperCard
import com.example.ui.theme.HanziFontFamily

@Composable
fun LessonsScreen(
    lessons: List<TopicLesson>,
    sentences: List<LessonSentence>,
    decks: List<VocabDeck>,
    selectedLessonId: String?,
    ttsState: TtsUiState,
    defaultTtsRate: Float,
    onSelectLesson: (String?) -> Unit,
    onSpeak: (text: String, key: String, rate: Float) -> Unit,
    onPlayLessonSequence: (items: List<Pair<String, String>>, rate: Float) -> Unit,
    onStopSpeak: () -> Unit,
    onPracticeWritingText: (String) -> Unit,
    onCreateLesson: (title: String, topic: String, level: String, summary: String) -> Unit,
    onUpdateLesson: (lessonId: String, title: String, topic: String, level: String, summary: String) -> Unit,
    onToggleLessonCompleted: (TopicLesson) -> Unit,
    onAutoCompleteLesson: (String) -> Unit,
    onDeleteLesson: (TopicLesson) -> Unit,
    onCreateSentence: (lessonId: String, orderIndex: Int, speaker: String, hanzi: String, pinyin: String, meaning: String, note: String) -> Unit,
    onUpdateSentence: (sentenceId: String, orderIndex: Int, speaker: String, hanzi: String, pinyin: String, meaning: String, note: String) -> Unit,
    onMoveSentence: (List<LessonSentence>, Int, Int) -> Unit,
    onDeleteSentence: (LessonSentence) -> Unit,
    onSaveSentenceAsCard: (deckId: String, hanzi: String, pinyin: String, meaning: String, note: String) -> Unit,
    onSeedStarterKit: () -> Unit,
    showCreateLessonExternally: Boolean,
    onDismissExternalCreateLesson: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingLesson by remember { mutableStateOf<TopicLesson?>(null) }
    var showLessonDialog by remember { mutableStateOf(false) }
    var deletingLesson by remember { mutableStateOf<TopicLesson?>(null) }

    var editingSentence by remember { mutableStateOf<LessonSentence?>(null) }
    var showSentenceDialog by remember { mutableStateOf(false) }
    var deletingSentence by remember { mutableStateOf<LessonSentence?>(null) }
    var promotingSentence by remember { mutableStateOf<LessonSentence?>(null) }

    val selectedLesson = remember(lessons, selectedLessonId) {
        lessons.firstOrNull { it.id == selectedLessonId }
    }

    if (selectedLesson != null) {
        val lessonSentences = remember(sentences, selectedLesson.id) {
            sentences.filter { it.lessonId == selectedLesson.id }
                .sortedBy { it.orderIndex }
        }
        BackHandler {
            onStopSpeak()
            onSelectLesson(null)
        }
        LessonDetailView(
            lesson = selectedLesson,
            sentences = lessonSentences,
            hasDecks = decks.isNotEmpty(),
            ttsState = ttsState,
            defaultTtsRate = defaultTtsRate,
            onBack = {
                onStopSpeak()
                onSelectLesson(null)
            },
            onSpeak = onSpeak,
            onPlayLessonSequence = onPlayLessonSequence,
            onStopSpeak = onStopSpeak,
            onPracticeWritingText = onPracticeWritingText,
            onToggleLessonCompleted = { onToggleLessonCompleted(selectedLesson) },
            onAutoCompleteLesson = { onAutoCompleteLesson(selectedLesson.id) },
            onEditLesson = {
                editingLesson = selectedLesson
                showLessonDialog = true
            },
            onDeleteLesson = { deletingLesson = selectedLesson },
            onAddSentence = {
                editingSentence = null
                showSentenceDialog = true
            },
            onEditSentence = {
                editingSentence = it
                showSentenceDialog = true
            },
            onMoveSentence = { index, delta -> onMoveSentence(lessonSentences, index, delta) },
            onDeleteSentence = { deletingSentence = it },
            onPromoteToCard = { promotingSentence = it },
            modifier = modifier
        )
    } else {
        LessonListView(
            lessons = lessons,
            sentences = sentences,
            onOpenLesson = { onSelectLesson(it) },
            onToggleLessonCompleted = onToggleLessonCompleted,
            onCreateLessonClick = {
                editingLesson = null
                showLessonDialog = true
            },
            onEditLesson = {
                editingLesson = it
                showLessonDialog = true
            },
            onDeleteLesson = { deletingLesson = it },
            onSeedStarterKit = onSeedStarterKit,
            modifier = modifier
        )
    }

    if (showLessonDialog || showCreateLessonExternally) {
        LessonEditorDialog(
            initial = editingLesson,
            onDismiss = {
                showLessonDialog = false
                editingLesson = null
                onDismissExternalCreateLesson()
            },
            onSave = { title, topic, level, summary ->
                val target = editingLesson
                if (target == null) {
                    onCreateLesson(title, topic, level, summary)
                } else {
                    onUpdateLesson(target.id, title, topic, level, summary)
                }
                showLessonDialog = false
                editingLesson = null
                onDismissExternalCreateLesson()
            }
        )
    }

    if (showSentenceDialog && selectedLesson != null) {
        val currentSentences = sentences.filter { it.lessonId == selectedLesson.id }
        val nextOrder = (currentSentences.maxOfOrNull { it.orderIndex } ?: -1) + 1
        SentenceEditorDialog(
            initial = editingSentence,
            onDismiss = {
                showSentenceDialog = false
                editingSentence = null
            },
            onSave = { speaker, hanzi, pinyin, meaning, note ->
                val target = editingSentence
                if (target == null) {
                    onCreateSentence(selectedLesson.id, nextOrder, speaker, hanzi, pinyin, meaning, note)
                } else {
                    onUpdateSentence(target.id, target.orderIndex, speaker, hanzi, pinyin, meaning, note)
                }
                showSentenceDialog = false
                editingSentence = null
            }
        )
    }

    deletingLesson?.let { lesson ->
        val itemsInLesson = sentences.filter { it.lessonId == lesson.id }
        ConfirmDeleteDialog(
            title = "Xóa bài học?",
            message = "Bài học \"${lesson.title}\" cùng ${itemsInLesson.size} mẫu câu bên trong sẽ bị xóa vĩnh viễn khỏi thiết bị.",
            onConfirm = {
                onDeleteLesson(lesson)
                if (selectedLessonId == lesson.id) onSelectLesson(null)
                deletingLesson = null
            },
            onDismiss = { deletingLesson = null }
        )
    }

    deletingSentence?.let { sentence ->
        ConfirmDeleteDialog(
            title = "Xóa mẫu câu?",
            message = "Xóa câu \"${sentence.hanzi}\" khỏi bài học này?",
            onConfirm = {
                onDeleteSentence(sentence)
                deletingSentence = null
            },
            onDismiss = { deletingSentence = null }
        )
    }

    promotingSentence?.let { sentence ->
        SaveSentenceToDeckDialog(
            sentence = sentence,
            decks = decks,
            onDismiss = { promotingSentence = null },
            onConfirm = { deckId ->
                onSaveSentenceAsCard(deckId, sentence.hanzi, sentence.pinyin, sentence.meaning, sentence.note)
                promotingSentence = null
            }
        )
    }
}

@Composable
private fun LessonListView(
    lessons: List<TopicLesson>,
    sentences: List<LessonSentence>,
    onOpenLesson: (String) -> Unit,
    onToggleLessonCompleted: (TopicLesson) -> Unit,
    onCreateLessonClick: () -> Unit,
    onEditLesson: (TopicLesson) -> Unit,
    onDeleteLesson: (TopicLesson) -> Unit,
    onSeedStarterKit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf("Tất cả") }
    val filters = remember(lessons) {
        val levels = lessons.map { it.level }.distinct().sorted()
        val topics = lessons.map { it.topic }.distinct().sorted()
        (listOf("Tất cả") + levels + topics).distinct()
    }
    val filteredLessons = remember(lessons, selectedFilter) {
        if (selectedFilter == "Tất cả") {
            lessons
        } else {
            lessons.filter { it.level == selectedFilter || it.topic == selectedFilter }
        }
    }
    val activeLessons = remember(filteredLessons) { filteredLessons.filter { !it.isCompleted } }
    val completedLessons = remember(filteredLessons) { filteredLessons.filter { it.isCompleted } }
    val sentencesByLesson = remember(sentences) { sentences.groupBy { it.lessonId } }
    val existingLessonTitles = remember(lessons) { lessons.map { it.title }.toSet() }
    val hasFullCourseLessons = remember(existingLessonTitles) {
        HskCourseCatalog.hsk1Lessons.all { it.title in existingLessonTitles } &&
            HskCourseCatalog.hsk2Lessons.all { it.title in existingLessonTitles }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text("Bài học & Hội thoại", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "${lessons.size} bài • ${sentences.size} câu • ${lessons.count { it.isCompleted }} đã xong",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onCreateLessonClick,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("create_lesson_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tạo bài", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                }
            }
        }

        if (filters.size > 2) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    filters.forEach { label ->
                        val selected = selectedFilter == label
                        Surface(
                            onClick = { selectedFilter = label },
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                0.8.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        if (filteredLessons.isEmpty()) {
            item {
                EmptyNotebookState(
                    title = "Chưa có bài học nào",
                    subtitle = "Tự biên soạn bài hội thoại theo chủ đề bạn quan tâm hoặc nạp trọn bộ 30 bài HSK 1 & 2 theo sách Khương Lệ Bình.",
                    primaryActionLabel = if (lessons.isEmpty()) "Nạp giáo trình HSK 1 & 2" else "Tạo bài học mới",
                    onPrimaryAction = if (lessons.isEmpty()) onSeedStarterKit else onCreateLessonClick,
                    secondaryActionLabel = if (lessons.isEmpty()) "Tự tạo bài học trống" else null,
                    onSecondaryAction = if (lessons.isEmpty()) onCreateLessonClick else null
                )
            }
        } else {
            if (!hasFullCourseLessons) {
                item {
                    OutlinedButton(
                        onClick = onSeedStarterKit,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .testTag("lessons_import_hsk_button")
                    ) {
                        Text(
                            text = "Nạp giáo trình chuẩn HSK 1 & 2 (30 bài)",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (activeLessons.isNotEmpty()) {
                item { EditorialDivider() }
                itemsIndexed(activeLessons, key = { _, l -> l.id }) { index, lesson ->
                    LessonListRow(
                        lesson = lesson,
                        sentenceCount = sentencesByLesson[lesson.id]?.size ?: 0,
                        showBottomDivider = index < activeLessons.lastIndex,
                        onOpen = { onOpenLesson(lesson.id) },
                        onToggleCompleted = { onToggleLessonCompleted(lesson) },
                        onEdit = { onEditLesson(lesson) },
                        onDelete = { onDeleteLesson(lesson) }
                    )
                }
            }

            if (completedLessons.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "ĐÃ HOÀN THÀNH (${completedLessons.size})",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        EditorialDivider(modifier = Modifier.weight(1f))
                    }
                }
                itemsIndexed(completedLessons, key = { _, l -> "done_${l.id}" }) { index, lesson ->
                    LessonListRow(
                        lesson = lesson,
                        sentenceCount = sentencesByLesson[lesson.id]?.size ?: 0,
                        showBottomDivider = index < completedLessons.lastIndex,
                        onOpen = { onOpenLesson(lesson.id) },
                        onToggleCompleted = { onToggleLessonCompleted(lesson) },
                        onEdit = { onEditLesson(lesson) },
                        onDelete = { onDeleteLesson(lesson) }
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(40.dp)) }
    }
}

@Composable
private fun LessonListRow(
    lesson: TopicLesson,
    sentenceCount: Int,
    showBottomDivider: Boolean,
    onOpen: () -> Unit,
    onToggleCompleted: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    EditorialListItem(
        onClick = onOpen,
        showBottomDivider = showBottomDivider,
        contentPadding = PaddingValues(vertical = 10.dp),
        modifier = Modifier.testTag("lesson_card_${lesson.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(
                onClick = onToggleCompleted,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("toggle_lesson_done_${lesson.id}")
            ) {
                Icon(
                    imageVector = if (lesson.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = if (lesson.isCompleted) "Bỏ đánh dấu đã học" else "Đánh dấu đã học xong",
                    tint = if (lesson.isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(22.dp)
                )
            }
            SealStampBadge(
                character = "课",
                accentColor = MaterialTheme.colorScheme.secondary,
                size = 38.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (lesson.isCompleted) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onBackground
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TagPill(
                        text = lesson.level,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    TagPill(text = "$sentenceCount câu")
                    if (lesson.isCompleted) {
                        TagPill(
                            text = "Đã xong",
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
            Row {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Filled.Edit,
                        contentDescription = stringResource(R.string.cd_edit),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Filled.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonDetailView(
    lesson: TopicLesson,
    sentences: List<LessonSentence>,
    hasDecks: Boolean,
    ttsState: TtsUiState,
    defaultTtsRate: Float,
    onBack: () -> Unit,
    onSpeak: (text: String, key: String, rate: Float) -> Unit,
    onPlayLessonSequence: (items: List<Pair<String, String>>, rate: Float) -> Unit,
    onStopSpeak: () -> Unit,
    onPracticeWritingText: (String) -> Unit,
    onToggleLessonCompleted: () -> Unit,
    onAutoCompleteLesson: () -> Unit,
    onEditLesson: () -> Unit,
    onDeleteLesson: () -> Unit,
    onAddSentence: () -> Unit,
    onEditSentence: (LessonSentence) -> Unit,
    onMoveSentence: (Int, Int) -> Unit,
    onDeleteSentence: (LessonSentence) -> Unit,
    onPromoteToCard: (LessonSentence) -> Unit,
    modifier: Modifier = Modifier
) {
    var slowMode by remember { mutableStateOf(defaultTtsRate < 0.8f) }
    val activeRate = if (slowMode) 0.7f else defaultTtsRate.coerceAtLeast(0.9f)
    var focusReaderMode by remember(lesson.id) { mutableStateOf(true) }
    var focusedIndex by remember(lesson.id) { mutableIntStateOf(0) }
    var showOverflowMenu by remember { mutableStateOf(false) }

    val safeIndex = if (sentences.isEmpty()) 0 else focusedIndex.coerceIn(0, sentences.lastIndex)

    // Keep Focus Reader synced with sequential TTS playback
    LaunchedEffect(ttsState.activeKey, sentences) {
        val activeKey = ttsState.activeKey ?: return@LaunchedEffect
        val idx = sentences.indexOfFirst { "sent_${it.id}" == activeKey }
        if (idx >= 0) {
            focusedIndex = idx
        }
    }

    // Single-screen outer container — zero scrolling in Focus Mode
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Compact Top Bar (42dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${lesson.level} • ${lesson.topic} • ${sentences.size} câu",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onToggleLessonCompleted,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("lesson_detail_complete_tick")
            ) {
                Icon(
                    imageVector = if (lesson.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = if (lesson.isCompleted) "Bỏ đánh dấu đã học" else "Đánh dấu đã học xong",
                    tint = if (lesson.isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
            IconButton(
                onClick = { focusReaderMode = !focusReaderMode },
                modifier = Modifier
                    .size(40.dp)
                    .testTag("lesson_view_mode_toggle")
            ) {
                Icon(
                    imageVector = if (focusReaderMode) Icons.AutoMirrored.Filled.FormatListBulleted else Icons.Filled.Style,
                    contentDescription = if (focusReaderMode) "Xem dạng danh sách" else "Xem gọn 1 khung hình",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onAddSentence,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("add_sentence_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Thêm mẫu câu",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            Box {
                IconButton(
                    onClick = { showOverflowMenu = true },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = "Tùy chọn bài học",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                DropdownMenu(
                    expanded = showOverflowMenu,
                    onDismissRequest = { showOverflowMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Sửa thông tin bài học") },
                        onClick = {
                            showOverflowMenu = false
                            onEditLesson()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Xóa bài học") },
                        onClick = {
                            showOverflowMenu = false
                            onDeleteLesson()
                        }
                    )
                }
            }
        }

        // Compact Audio Control Strip (36dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    if (ttsState.isPlayingSequence) {
                        onStopSpeak()
                    } else {
                        onPlayLessonSequence(
                            sentences.map { "sent_${it.id}" to it.hanzi },
                            activeRate
                        )
                    }
                },
                enabled = sentences.isNotEmpty(),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (ttsState.isPlayingSequence) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .testTag("play_full_lesson_button")
            ) {
                Icon(
                    imageVector = if (ttsState.isPlayingSequence) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (ttsState.isPlayingSequence) "Dừng đọc" else "Đọc toàn bài",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Surface(
                onClick = { slowMode = !slowMode },
                shape = RoundedCornerShape(10.dp),
                color = if (slowMode) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(
                    0.8.dp,
                    if (slowMode) MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                    else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.height(36.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 10.dp)
                ) {
                    Text(
                        text = if (slowMode) "0.7x" else "1.0x",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (slowMode) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (sentences.isNotEmpty()) {
                TagPill(
                    text = "Câu ${safeIndex + 1}/${sentences.size}",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (sentences.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                EmptyNotebookState(
                    title = "Bài học này chưa có mẫu câu",
                    subtitle = "Hãy thêm các câu hội thoại hoặc cấu trúc mẫu kèm Pinyin, nghĩa tiếng Việt và ghi chú để luyện nghe phát âm.",
                    primaryActionLabel = "Thêm mẫu câu đầu tiên",
                    onPrimaryAction = onAddSentence
                )
            }
        } else if (focusReaderMode) {
            // 1-Screen Zero-Scroll Focus Sentence Reader
            val sentence = sentences[safeIndex]
            val sentenceKey = "sent_${sentence.id}"
            val isPlaying = ttsState.activeKey == sentenceKey
            val isLastSentence = safeIndex == sentences.lastIndex

            LinearProgressIndicator(
                progress = { (safeIndex + 1).toFloat() / sentences.size.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(99.dp))
            )

            XuanPaperCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("lesson_focus_card"),
                borderColor = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                contentPadding = PaddingValues(18.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Top card header: Speaker tag + audio/write actions
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (sentence.speaker.isNotBlank()) {
                            TagPill(
                                text = sentence.speaker,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        } else {
                            TagPill(text = "Câu ${safeIndex + 1}")
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PracticeWriteIconButton(
                                onClick = {
                                    onStopSpeak()
                                    onPracticeWritingText(sentence.hanzi)
                                },
                                modifier = Modifier.testTag("write_sentence_${sentence.id}")
                            )
                            SpeakButton(
                                isPlaying = isPlaying,
                                onClick = {
                                    if (isPlaying) onStopSpeak()
                                    else onSpeak(sentence.hanzi, sentenceKey, activeRate)
                                }
                            )
                        }
                    }

                    // Center focal content
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth()
                            .padding(vertical = 44.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = sentence.hanzi,
                            fontFamily = HanziFontFamily,
                            fontSize = if (sentence.hanzi.length <= 10) 28.sp else 22.sp,
                            lineHeight = if (sentence.hanzi.length <= 10) 36.sp else 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (sentence.pinyin.isNotBlank()) {
                            Text(
                                text = sentence.pinyin,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        EditorialDivider(modifier = Modifier.padding(horizontal = 24.dp, vertical = 2.dp))
                        Text(
                            text = sentence.meaning,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (sentence.note.isNotBlank()) {
                            Text(
                                text = "Ghi chú: ${sentence.note}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary,
                                textAlign = TextAlign.Center,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Bottom card inline utility row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (hasDecks) {
                            TextButton(
                                onClick = { onPromoteToCard(sentence) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.testTag("save_sentence_as_card_${sentence.id}")
                            ) {
                                Icon(
                                    Icons.Filled.BookmarkAdd,
                                    contentDescription = stringResource(R.string.cd_save_flashcard),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Lưu thẻ", style = MaterialTheme.typography.labelMedium)
                            }
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }
                        Row {
                            IconButton(
                                onClick = { onEditSentence(sentence) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Edit,
                                    contentDescription = stringResource(R.string.cd_edit),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    onDeleteSentence(sentence)
                                    if (focusedIndex > 0 && focusedIndex >= sentences.lastIndex) {
                                        focusedIndex -= 1
                                    }
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Filled.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_delete),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Navigation Bar (46dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        onStopSpeak()
                        if (safeIndex > 0) focusedIndex = safeIndex - 1
                    },
                    enabled = safeIndex > 0,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("lesson_prev_sentence")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Câu trước", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }

                if (isLastSentence) {
                    Button(
                        onClick = {
                            onStopSpeak()
                            onAutoCompleteLesson()
                            onBack()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(44.dp)
                            .testTag("lesson_finish_button")
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (lesson.isCompleted) "Đã xong" else "Hoàn thành bài",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                } else {
                    Button(
                        onClick = {
                            onStopSpeak()
                            focusedIndex = (safeIndex + 1).coerceAtMost(sentences.lastIndex)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(44.dp)
                            .testTag("lesson_next_sentence")
                    ) {
                        Text("Câu tiếp theo", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(17.dp))
                    }
                }
            }
        } else {
            // Optional Full List View (toggleable from top bar)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { EditorialDivider() }

                itemsIndexed(sentences, key = { _, item -> item.id }) { index, sentence ->
                    val sentenceKey = "sent_${sentence.id}"
                    val isPlaying = ttsState.activeKey == sentenceKey
                    val highlightBg = if (isPlaying) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                    } else {
                        Color.Transparent
                    }

                    EditorialListItem(
                        showBottomDivider = index < sentences.lastIndex,
                        contentPadding = PaddingValues(vertical = 10.dp, horizontal = if (isPlaying) 8.dp else 0.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(highlightBg)
                            .testTag("sentence_card_${sentence.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                SpeakButton(
                                    isPlaying = isPlaying,
                                    onClick = {
                                        if (isPlaying) onStopSpeak()
                                        else onSpeak(sentence.hanzi, sentenceKey, activeRate)
                                    }
                                )
                                PracticeWriteIconButton(
                                    onClick = {
                                        onStopSpeak()
                                        onPracticeWritingText(sentence.hanzi)
                                    },
                                    modifier = Modifier.testTag("write_sentence_${sentence.id}")
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                if (sentence.speaker.isNotBlank()) {
                                    TagPill(
                                        text = sentence.speaker,
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                }
                                Text(
                                    text = sentence.hanzi,
                                    fontFamily = HanziFontFamily,
                                    fontSize = 19.sp,
                                    lineHeight = 26.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                if (sentence.pinyin.isNotBlank()) {
                                    Text(
                                        text = sentence.pinyin,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = sentence.meaning,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                if (sentence.note.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "Ghi chú: ${sentence.note}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (hasDecks) {
                                TextButton(
                                    onClick = { onPromoteToCard(sentence) },
                                    modifier = Modifier.testTag("save_sentence_as_card_${sentence.id}")
                                ) {
                                    Icon(
                                        Icons.Filled.BookmarkAdd,
                                        contentDescription = stringResource(R.string.cd_save_flashcard),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Lưu thẻ", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            IconButton(
                                onClick = { onMoveSentence(index, -1) },
                                enabled = index > 0,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Filled.ArrowUpward,
                                    contentDescription = stringResource(R.string.cd_move_up),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            IconButton(
                                onClick = { onMoveSentence(index, 1) },
                                enabled = index < sentences.lastIndex,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Filled.ArrowDownward,
                                    contentDescription = stringResource(R.string.cd_move_down),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            IconButton(
                                onClick = { onEditSentence(sentence) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Edit,
                                    contentDescription = stringResource(R.string.cd_edit),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            IconButton(
                                onClick = { onDeleteSentence(sentence) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Filled.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_delete),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LessonEditorDialog(
    initial: TopicLesson?,
    onDismiss: () -> Unit,
    onSave: (title: String, topic: String, level: String, summary: String) -> Unit
) {
    var title by remember(initial) { mutableStateOf(initial?.title ?: "") }
    var topic by remember(initial) { mutableStateOf(initial?.topic ?: "Giao tiếp") }
    var level by remember(initial) { mutableStateOf(initial?.level ?: "HSK 1") }
    var summary by remember(initial) { mutableStateOf(initial?.summary ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val topicPresets = listOf("Giao tiếp", "Ẩm thực", "Du lịch", "Mua sắm", "Công việc", "Đời sống")
    val levelPresets = listOf("HSK 1", "HSK 2", "HSK 3", "HSK 4", "Cơ bản", "Trung cấp")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "Tạo bài học mới" else "Chỉnh sửa bài học",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        if (it.length <= 100) title = it
                        errorText = null
                    },
                    label = { Text("Tiêu đề bài học *") },
                    placeholder = { Text("Ví dụ: Gọi món tại quán ăn") },
                    singleLine = true,
                    isError = errorText != null,
                    supportingText = errorText?.let { msg -> { Text(msg) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lesson_title_input")
                )
                OutlinedTextField(
                    value = topic,
                    onValueChange = { if (it.length <= 50) topic = it },
                    label = { Text("Chủ đề") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    topicPresets.forEach { preset ->
                        FilterChip(
                            selected = topic == preset,
                            onClick = { topic = preset },
                            label = { Text(preset) }
                        )
                    }
                }
                OutlinedTextField(
                    value = level,
                    onValueChange = { if (it.length <= 30) level = it },
                    label = { Text("Trình độ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    levelPresets.forEach { preset ->
                        FilterChip(
                            selected = level == preset,
                            onClick = { level = preset },
                            label = { Text(preset) }
                        )
                    }
                }
                OutlinedTextField(
                    value = summary,
                    onValueChange = { if (it.length <= 400) summary = it },
                    label = { Text("Tóm tắt / mục tiêu bài học (tùy chọn)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().isEmpty()) {
                        errorText = "Vui lòng nhập tiêu đề bài học."
                    } else {
                        onSave(
                            title.trim(),
                            topic.trim().ifEmpty { "Giao tiếp" },
                            level.trim().ifEmpty { "HSK 1" },
                            summary.trim()
                        )
                    }
                },
                modifier = Modifier.testTag("save_lesson_button")
            ) {
                Text(if (initial == null) "Tạo bài học" else "Lưu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        }
    )
}

@Composable
private fun SentenceEditorDialog(
    initial: LessonSentence?,
    onDismiss: () -> Unit,
    onSave: (speaker: String, hanzi: String, pinyin: String, meaning: String, note: String) -> Unit
) {
    var speaker by remember(initial) { mutableStateOf(initial?.speaker ?: "") }
    var hanzi by remember(initial) { mutableStateOf(initial?.hanzi ?: "") }
    var pinyin by remember(initial) { mutableStateOf(initial?.pinyin ?: "") }
    var meaning by remember(initial) { mutableStateOf(initial?.meaning ?: "") }
    var note by remember(initial) { mutableStateOf(initial?.note ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "Thêm mẫu câu" else "Chỉnh sửa mẫu câu",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = speaker,
                    onValueChange = { if (it.length <= 40) speaker = it },
                    label = { Text("Vai nói / nhãn mẫu câu (tùy chọn)") },
                    placeholder = { Text("Ví dụ: A, Khách, Mẫu 1") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = hanzi,
                    onValueChange = {
                        if (it.length <= 300) hanzi = it
                        errorText = null
                    },
                    label = { Text("Câu tiếng Trung *") },
                    placeholder = { Text("Ví dụ: 请问，这个多少钱？") },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sentence_hanzi_input")
                )
                OutlinedTextField(
                    value = pinyin,
                    onValueChange = { if (it.length <= 400) pinyin = it },
                    label = { Text("Phiên âm Pinyin") },
                    placeholder = { Text("Ví dụ: Qǐngwèn, zhège duōshao qián?") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = meaning,
                    onValueChange = {
                        if (it.length <= 400) meaning = it
                        errorText = null
                    },
                    label = { Text("Nghĩa tiếng Việt *") },
                    placeholder = { Text("Ví dụ: Xin hỏi cái này bao nhiêu tiền?") },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sentence_meaning_input")
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 400) note = it },
                    label = { Text("Ghi chú ngữ pháp (tùy chọn)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        hanzi.trim().isEmpty() -> errorText = "Vui lòng nhập câu tiếng Trung."
                        meaning.trim().isEmpty() -> errorText = "Vui lòng nhập nghĩa tiếng Việt."
                        else -> onSave(
                            speaker.trim(),
                            hanzi.trim(),
                            pinyin.trim(),
                            meaning.trim(),
                            note.trim()
                        )
                    }
                },
                modifier = Modifier.testTag("save_sentence_button")
            ) {
                Text(if (initial == null) "Thêm câu" else "Lưu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        }
    )
}

@Composable
private fun SaveSentenceToDeckDialog(
    sentence: LessonSentence,
    decks: List<VocabDeck>,
    onDismiss: () -> Unit,
    onConfirm: (deckId: String) -> Unit
) {
    var selectedDeckId by remember(decks) { mutableStateOf(decks.firstOrNull()?.id ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Lưu mẫu câu làm Flashcard", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "\"${sentence.hanzi}\" — ${sentence.meaning}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text("Chọn bộ từ để lưu thẻ:", style = MaterialTheme.typography.labelLarge)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    decks.forEach { deck ->
                        FilterChip(
                            selected = selectedDeckId == deck.id,
                            onClick = { selectedDeckId = deck.id },
                            label = { Text(deck.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (selectedDeckId.isNotBlank()) onConfirm(selectedDeckId) },
                enabled = selectedDeckId.isNotBlank()
            ) {
                Text("Lưu vào bộ từ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        }
    )
}
