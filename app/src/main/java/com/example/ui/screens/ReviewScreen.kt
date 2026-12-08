package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.TtsUiState
import com.example.data.model.Flashcard
import com.example.data.model.UserProfile
import com.example.data.model.VocabDeck
import com.example.domain.QuizGenerator
import com.example.domain.QuizMode
import com.example.domain.QuizQuestion
import com.example.domain.SrsEngine
import com.example.domain.SrsQuality
import com.example.ui.components.EditorialDivider
import com.example.ui.components.EmptyNotebookState
import com.example.ui.components.PracticeWriteIconButton
import com.example.ui.components.SpeakButton
import com.example.ui.components.TagPill
import com.example.ui.components.XuanPaperCard
import com.example.ui.theme.HanziFontFamily
import com.example.ui.theme.easyActionAccentColor

enum class ReviewMode { SRS, QUIZ, MATCH }

@Composable
fun ReviewScreen(
    decks: List<VocabDeck>,
    cards: List<Flashcard>,
    profile: UserProfile?,
    ttsState: TtsUiState,
    initialMode: ReviewMode,
    initialDeckId: String?,
    onSpeak: (text: String, key: String, rate: Float) -> Unit,
    onStopSpeak: () -> Unit,
    onSubmitSrs: (Flashcard, SrsQuality) -> Unit,
    onPracticeWriting: (Flashcard) -> Unit,
    onQuizCompleted: () -> Unit,
    onAutoCompleteDeck: (String) -> Unit,
    onMatchScoreRecorded: (Int) -> Unit,
    onNavigateToDecks: () -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by remember(initialMode) { mutableStateOf(initialMode) }
    var selectedDeckId by remember(initialDeckId) { mutableStateOf(initialDeckId) }
    var quizMode by remember { mutableStateOf(QuizMode.HANZI_TO_MEANING) }
    var showDeckMenu by remember { mutableStateOf(false) }
    var showQuizModeMenu by remember { mutableStateOf(false) }

    val defaultRate = (profile?.ttsRate ?: 0.9).toFloat()
    var slowMode by remember(defaultRate) { mutableStateOf(defaultRate < 0.8f) }
    val activeRate = if (slowMode) 0.7f else defaultRate.coerceAtLeast(0.9f)

    val scopedCards = remember(cards, selectedDeckId) {
        if (selectedDeckId == null) cards else cards.filter { it.deckId == selectedDeckId }
    }
    val selectedDeckTitle = remember(decks, selectedDeckId, cards.size) {
        val deck = decks.firstOrNull { it.id == selectedDeckId }
        if (deck == null) "Tất cả bộ từ (${cards.size})"
        else "${deck.title} (${cards.count { it.deckId == deck.id }})"
    }

    // Zero-scroll 1-screen study room
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Compact Row 1 (36dp): 3-Mode Pill Switcher + Speed Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    CompactModeTab(
                        label = "SRS",
                        selected = mode == ReviewMode.SRS,
                        onClick = {
                            onStopSpeak()
                            mode = ReviewMode.SRS
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("review_mode_srs")
                    )
                    CompactModeTab(
                        label = "Trắc nghiệm",
                        selected = mode == ReviewMode.QUIZ,
                        onClick = {
                            onStopSpeak()
                            mode = ReviewMode.QUIZ
                        },
                        modifier = Modifier
                            .weight(1.25f)
                            .testTag("review_mode_quiz")
                    )
                    CompactModeTab(
                        label = "Nối 1p",
                        selected = mode == ReviewMode.MATCH,
                        onClick = {
                            onStopSpeak()
                            mode = ReviewMode.MATCH
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("review_mode_match")
                    )
                }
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
                modifier = Modifier
                    .height(36.dp)
                    .testTag("review_speed_toggle")
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (slowMode) "0.7x" else "1.0x",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (slowMode) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Compact Row 2 (34dp): Deck Scope Dropdown + Quiz Type Dropdown (when in Quiz mode)
        if (decks.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    Surface(
                        onClick = { showDeckMenu = true },
                        shape = RoundedCornerShape(9.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .testTag("review_deck_picker")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = selectedDeckTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Filled.ArrowDropDown,
                                contentDescription = "Chọn bộ từ",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showDeckMenu,
                        onDismissRequest = { showDeckMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Tất cả bộ từ (${cards.size} thẻ)") },
                            onClick = {
                                onStopSpeak()
                                selectedDeckId = null
                                showDeckMenu = false
                            }
                        )
                        decks.forEach { deck ->
                            val count = cards.count { it.deckId == deck.id }
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (deck.isCompleted) "✓ ${deck.title} ($count)" else "${deck.title} ($count)",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                onClick = {
                                    onStopSpeak()
                                    selectedDeckId = deck.id
                                    showDeckMenu = false
                                }
                            )
                        }
                    }
                }

                if (mode == ReviewMode.QUIZ) {
                    Box {
                        Surface(
                            onClick = { showQuizModeMenu = true },
                            shape = RoundedCornerShape(9.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .height(34.dp)
                                .testTag("quiz_type_picker")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = quizMode.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = Icons.Filled.ArrowDropDown,
                                    contentDescription = "Dạng câu hỏi",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showQuizModeMenu,
                            onDismissRequest = { showQuizModeMenu = false }
                        ) {
                            QuizMode.entries.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item.title) },
                                    onClick = {
                                        onStopSpeak()
                                        quizMode = item
                                        showQuizModeMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (scopedCards.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                EmptyNotebookState(
                    title = "Chưa có thẻ từ để ôn tập",
                    subtitle = "Hãy thêm thẻ từ vào bộ từ vựng của bạn trước khi bắt đầu phiên ôn tập SRS, trắc nghiệm hoặc nối chữ 1 phút.",
                    primaryActionLabel = "Đi tới kho từ vựng",
                    onPrimaryAction = onNavigateToDecks
                )
            }
        } else {
            when (mode) {
                ReviewMode.SRS -> SrsStudySession(
                    scopedCards = scopedCards,
                    selectedDeckId = selectedDeckId,
                    scopeKey = selectedDeckId ?: "all",
                    autoSpeakOnFlip = profile?.autoSpeakOnFlip ?: true,
                    showPinyinOnFront = profile?.showPinyinOnFront ?: false,
                    ttsState = ttsState,
                    activeRate = activeRate,
                    onSpeak = onSpeak,
                    onStopSpeak = onStopSpeak,
                    onSubmitSrs = onSubmitSrs,
                    onPracticeWriting = onPracticeWriting,
                    onAutoCompleteDeck = onAutoCompleteDeck,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )

                ReviewMode.QUIZ -> QuizStudySession(
                    scopedCards = scopedCards,
                    allCards = cards,
                    scopeKey = selectedDeckId ?: "all",
                    quizMode = quizMode,
                    ttsState = ttsState,
                    activeRate = activeRate,
                    onSpeak = onSpeak,
                    onStopSpeak = onStopSpeak,
                    onQuizCompleted = onQuizCompleted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )

                ReviewMode.MATCH -> TimedMatchGame(
                    scopedCards = scopedCards,
                    allCards = cards,
                    bestScore = profile?.bestMatchScore ?: 0,
                    activeRate = activeRate,
                    onSpeak = onSpeak,
                    onGameFinished = onMatchScoreRecorded,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CompactModeTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
        border = if (selected) BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant) else null,
        modifier = modifier.fillMaxSize()
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SrsStudySession(
    scopedCards: List<Flashcard>,
    selectedDeckId: String?,
    scopeKey: String,
    autoSpeakOnFlip: Boolean,
    showPinyinOnFront: Boolean,
    ttsState: TtsUiState,
    activeRate: Float,
    onSpeak: (String, String, Float) -> Unit,
    onStopSpeak: () -> Unit,
    onSubmitSrs: (Flashcard, SrsQuality) -> Unit,
    onPracticeWriting: (Flashcard) -> Unit,
    onAutoCompleteDeck: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var practiceAllMode by remember(scopeKey) { mutableStateOf(false) }
    var sessionSeed by remember(scopeKey) { mutableIntStateOf(0) }
    var isFlipped by remember(scopeKey, sessionSeed) { mutableStateOf(false) }
    var completedCount by remember(scopeKey, sessionSeed) { mutableIntStateOf(0) }
    var totalSessionCards by remember(scopeKey, sessionSeed) { mutableIntStateOf(0) }
    var autoCompletedDeckKey by remember(scopeKey, sessionSeed) { mutableStateOf<String?>(null) }

    val queue = remember(scopeKey, sessionSeed, practiceAllMode) {
        val now = System.currentTimeMillis()
        val initial = if (practiceAllMode) {
            scopedCards.shuffled()
        } else {
            scopedCards.filter { it.isDue(now) }.sortedBy { it.nextReviewAtMillis }
        }
        totalSessionCards = initial.size
        mutableStateListOf<Flashcard>().apply { addAll(initial) }
    }

    val currentCard = queue.firstOrNull()

    LaunchedEffect(currentCard?.id, isFlipped) {
        if (currentCard != null && isFlipped && autoSpeakOnFlip) {
            onSpeak(currentCard.hanzi, "srs_${currentCard.id}", activeRate)
        }
    }

    // Auto-mark deck as completed when finishing all cards in a specific deck
    LaunchedEffect(selectedDeckId, completedCount, queue.size) {
        if (selectedDeckId != null &&
            completedCount > 0 &&
            queue.isEmpty() &&
            autoCompletedDeckKey != selectedDeckId
        ) {
            autoCompletedDeckKey = selectedDeckId
            onAutoCompleteDeck(selectedDeckId)
        }
    }

    if (currentCard == null) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            XuanPaperCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(22.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = if (completedCount > 0) "Hoàn thành phiên ôn tập!" else "Không còn thẻ đến hạn hôm nay",
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (completedCount > 0) {
                            if (selectedDeckId != null) {
                                "Bạn đã hoàn thành $completedCount lượt đánh giá. Bộ từ này đã được đánh dấu xong và đẩy xuống cuối danh sách."
                            } else {
                                "Bạn đã hoàn thành $completedCount lượt đánh giá. Lịch ôn SRS mới đã được lưu trực tiếp trên máy."
                            }
                        } else {
                            "Tất cả ${scopedCards.size} thẻ trong phạm vi này đều đã ôn đúng lịch. Bạn có thể luyện tập tự do thêm ngay."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = {
                            practiceAllMode = true
                            completedCount = 0
                            sessionSeed += 1
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("srs_practice_early_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Luyện tập tự do tất cả (${scopedCards.size} thẻ)")
                    }
                }
            }
        }
        return
    }

    val progress = if (totalSessionCards > 0) {
        (completedCount.toFloat() / totalSessionCards.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Slim Progress Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (practiceAllMode) "Luyện tập tự do" else "Thẻ đến hạn SRS",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Còn ${queue.size} thẻ",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(99.dp))
        )

        // Flexible 3D Flip Flashcard — auto-fits remaining viewport height
        val rotation by animateFloatAsState(
            targetValue = if (isFlipped) 180f else 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "flashcard_flip"
        )
        val isBackVisible = rotation > 90f
        val isPlaying = ttsState.activeKey == "srs_${currentCard.id}"

        Surface(
            onClick = { isFlipped = !isFlipped },
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                1.1.dp,
                if (isBackVisible) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                else MaterialTheme.colorScheme.outline
            ),
            shadowElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 12f * density
                }
                .testTag("srs_flashcard_surface")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
                    .graphicsLayer {
                        if (isBackVisible) rotationY = 180f
                    }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TagPill(
                        text = if (isBackVisible) "ĐÁP ÁN" else "CHẠM ĐỂ LẬT",
                        containerColor = if (isBackVisible) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (isBackVisible) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PracticeWriteIconButton(
                            onClick = {
                                onStopSpeak()
                                onPracticeWriting(currentCard)
                            },
                            modifier = Modifier.testTag("srs_practice_write_button")
                        )
                        SpeakButton(
                            isPlaying = isPlaying,
                            onClick = {
                                if (isPlaying) onStopSpeak()
                                else onSpeak(currentCard.hanzi, "srs_${currentCard.id}", activeRate)
                            }
                        )
                    }
                }

                if (!isBackVisible) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = currentCard.hanzi,
                            fontFamily = HanziFontFamily,
                            fontSize = if (currentCard.hanzi.length <= 4) 52.sp else 34.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        if (showPinyinOnFront && currentCard.pinyin.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = currentCard.pinyin,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Text(
                        text = "Chạm vào thẻ để xem Pinyin & nghĩa tiếng Việt",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth()
                            .padding(top = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = currentCard.hanzi,
                            fontFamily = HanziFontFamily,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (currentCard.pinyin.isNotBlank()) {
                            Text(
                                text = currentCard.pinyin,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        EditorialDivider(modifier = Modifier.padding(vertical = 2.dp))
                        Text(
                            text = currentCard.meaning,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (currentCard.exampleHanzi.isNotBlank()) {
                            Text(
                                text = currentCard.exampleHanzi,
                                fontFamily = HanziFontFamily,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (currentCard.exampleMeaning.isNotBlank()) {
                                Text(
                                    text = currentCard.exampleMeaning,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (currentCard.notes.isNotBlank()) {
                            Text(
                                text = currentCard.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Pinned Bottom Action Bar (fixed 58dp slot so card never jumps)
        val easyColor = easyActionAccentColor()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            contentAlignment = Alignment.Center
        ) {
            if (!isFlipped) {
                Button(
                    onClick = { isFlipped = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("srs_reveal_button")
                ) {
                    Text("Xem đáp án", style = MaterialTheme.typography.labelLarge)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SrsQuality.entries.forEach { quality ->
                        val intervalLabel = SrsEngine.previewIntervalLabel(currentCard, quality)
                        val btnColor = when (quality) {
                            SrsQuality.AGAIN -> MaterialTheme.colorScheme.primary
                            SrsQuality.HARD -> MaterialTheme.colorScheme.tertiary
                            SrsQuality.GOOD -> MaterialTheme.colorScheme.secondary
                            SrsQuality.EASY -> easyColor
                        }
                        Surface(
                            onClick = {
                                onStopSpeak()
                                val eval = SrsEngine.evaluate(currentCard, quality)
                                onSubmitSrs(currentCard, quality)
                                queue.removeAt(0)
                                if (eval.reinsertInSession) {
                                    queue.add(
                                        currentCard.copy(
                                            srsRepetitions = eval.repetitions,
                                            srsIntervalDays = eval.intervalDays,
                                            srsEaseFactor = eval.easeFactor,
                                            nextReviewAtMillis = eval.nextReviewAtMillis
                                        )
                                    )
                                } else {
                                    completedCount += 1
                                }
                                isFlipped = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = btnColor.copy(alpha = 0.13f),
                            border = BorderStroke(1.1.dp, btnColor.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .testTag("srs_rate_${quality.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = quality.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = btnColor,
                                    maxLines = 1
                                )
                                Text(
                                    text = intervalLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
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
private fun QuizStudySession(
    scopedCards: List<Flashcard>,
    allCards: List<Flashcard>,
    scopeKey: String,
    quizMode: QuizMode,
    ttsState: TtsUiState,
    activeRate: Float,
    onSpeak: (String, String, Float) -> Unit,
    onStopSpeak: () -> Unit,
    onQuizCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    var roundSeed by remember(scopeKey, quizMode) { mutableIntStateOf(0) }

    val questions: List<QuizQuestion> = remember(scopeKey, quizMode, roundSeed, scopedCards.size, allCards.size) {
        QuizGenerator.generate(
            targetCards = scopedCards,
            distractorPool = allCards,
            mode = quizMode,
            maxQuestions = 10
        )
    }

    var currentIndex by remember(scopeKey, quizMode, roundSeed) { mutableIntStateOf(0) }
    var selectedOptionId by remember(scopeKey, quizMode, roundSeed, currentIndex) { mutableStateOf<String?>(null) }
    var correctCount by remember(scopeKey, quizMode, roundSeed) { mutableIntStateOf(0) }
    var finished by remember(scopeKey, quizMode, roundSeed) { mutableStateOf(false) }

    if (questions.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            XuanPaperCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Cần ít nhất 2 thẻ từ khác nhau để tạo câu hỏi trắc nghiệm.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    if (finished) {
        val percent = ((correctCount * 100f) / questions.size).toInt()
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            XuanPaperCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(22.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(48.dp)
                    )
                    Text("Kết quả trắc nghiệm", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "$correctCount / ${questions.size} câu đúng ($percent%)",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = when {
                            percent >= 90 -> "Xuất sắc! Bạn đã nắm rất vững nhóm từ vựng này."
                            percent >= 65 -> "Khá tốt! Hãy ôn thêm vài lượt để ghi nhớ sâu hơn."
                            else -> "Cố lên! Thử chuyển sang Flashcard SRS để ghi nhớ kỹ từng từ."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = { roundSeed += 1 },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("quiz_restart_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Làm bài mới")
                    }
                }
            }
        }
        return
    }

    val currentQuestion = questions[currentIndex.coerceIn(questions.indices)]

    LaunchedEffect(currentQuestion.targetCard.id, quizMode, currentIndex, roundSeed) {
        if (currentQuestion.isAudioPrompt) {
            onSpeak(currentQuestion.targetCard.hanzi, "quiz_${currentQuestion.targetCard.id}", activeRate)
        }
    }

    // Zero-scroll single-viewport Quiz layout: prompt + all 4 weighted options + bottom bar
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Câu ${currentIndex + 1} / ${questions.size}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Đúng: $correctCount",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.secondary
            )
        }
        LinearProgressIndicator(
            progress = { (currentIndex + 1).toFloat() / questions.size.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(99.dp))
        )

        // Compact Prompt Surface (~25% of height so all 4 options always fit)
        XuanPaperCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
        ) {
            val isPlaying = ttsState.activeKey == "quiz_${currentQuestion.targetCard.id}"
            if (currentQuestion.isAudioPrompt) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = quizMode.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            if (isPlaying) onStopSpeak()
                            else onSpeak(currentQuestion.targetCard.hanzi, "quiz_${currentQuestion.targetCard.id}", activeRate)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(46.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Nghe phát âm tiếng Trung", style = MaterialTheme.typography.labelLarge)
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = quizMode.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = currentQuestion.promptPrimary,
                            fontFamily = if (quizMode == QuizMode.HANZI_TO_MEANING) HanziFontFamily else MaterialTheme.typography.titleLarge.fontFamily,
                            fontSize = if (quizMode == QuizMode.HANZI_TO_MEANING) 32.sp else 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (currentQuestion.promptSecondary.isNotBlank() && quizMode == QuizMode.HANZI_TO_MEANING) {
                            Text(
                                text = currentQuestion.promptSecondary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (quizMode == QuizMode.HANZI_TO_MEANING) {
                        Spacer(modifier = Modifier.width(8.dp))
                        SpeakButton(
                            isPlaying = isPlaying,
                            onClick = {
                                if (isPlaying) onStopSpeak()
                                else onSpeak(currentQuestion.targetCard.hanzi, "quiz_${currentQuestion.targetCard.id}", activeRate)
                            }
                        )
                    }
                }
            }
        }

        // All 4 Options equally weighted inside remaining vertical space — guaranteed zero scroll!
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            currentQuestion.options.forEach { option ->
                val answered = selectedOptionId != null
                val isCorrectOption = option.cardId == currentQuestion.correctCardId
                val isChosen = option.cardId == selectedOptionId

                val containerColor = when {
                    !answered -> MaterialTheme.colorScheme.surface
                    isCorrectOption -> MaterialTheme.colorScheme.secondaryContainer
                    isChosen -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                }
                val borderColor = when {
                    !answered -> MaterialTheme.colorScheme.outlineVariant
                    isCorrectOption -> MaterialTheme.colorScheme.secondary
                    isChosen -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.outlineVariant
                }

                Surface(
                    onClick = {
                        if (!answered) {
                            selectedOptionId = option.cardId
                            if (option.cardId == currentQuestion.correctCardId) {
                                correctCount += 1
                            }
                            if (quizMode != QuizMode.AUDIO_TO_HANZI) {
                                onSpeak(currentQuestion.targetCard.hanzi, "quiz_fb_${currentQuestion.targetCard.id}", activeRate)
                            }
                        }
                    },
                    enabled = !answered,
                    shape = RoundedCornerShape(14.dp),
                    color = containerColor,
                    border = BorderStroke(if (answered && (isCorrectOption || isChosen)) 1.4.dp else 0.9.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("quiz_option_${option.cardId}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = option.primaryText,
                                fontFamily = if (quizMode != QuizMode.HANZI_TO_MEANING) HanziFontFamily else MaterialTheme.typography.titleMedium.fontFamily,
                                fontSize = if (quizMode != QuizMode.HANZI_TO_MEANING) 20.sp else 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (answered && option.secondaryText.isNotBlank()) {
                                Text(
                                    text = option.secondaryText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (answered && isCorrectOption) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Đúng",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(22.dp)
                            )
                        } else if (answered && isChosen) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Sai",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }

        // Fixed-height bottom slot so answer cards never jump when an option is picked
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            contentAlignment = Alignment.Center
        ) {
            if (selectedOptionId != null) {
                Button(
                    onClick = {
                        onStopSpeak()
                        if (currentIndex < questions.lastIndex) {
                            currentIndex += 1
                        } else {
                            finished = true
                            onQuizCompleted()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("quiz_next_button")
                ) {
                    Text(
                        text = if (currentIndex < questions.lastIndex) "Câu tiếp theo" else "Xem kết quả",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            } else {
                Text(
                    text = "Chọn 1 đáp án đúng ở trên",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
