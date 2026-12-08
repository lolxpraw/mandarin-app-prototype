package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.TtsUiState
import com.example.data.model.Flashcard
import com.example.data.model.VocabDeck
import com.example.domain.CharacterWritingGuide
import com.example.domain.NormalizedPoint
import com.example.domain.StrokeGuideCatalog
import com.example.domain.StrokeGuideSegment
import com.example.ui.components.SpeakButton
import com.example.ui.components.XuanPaperCard
import com.example.ui.theme.CinnabarDarkPrimary
import com.example.ui.theme.CinnabarPrimary
import com.example.ui.theme.HanziFontFamily
import com.example.ui.theme.JadeDarkSecondary
import com.example.ui.theme.JadeSecondary
import com.example.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.delay
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private enum class WritingMode(val label: String) {
    GUIDED("Theo nét"),
    RECALL("Tự viết")
}

private enum class GridStyle(val label: String) {
    MI_ZI_GE("米"),
    TIAN_ZI_GE("田"),
    BLANK("Trống")
}

private enum class InkPreset(val label: String) {
    SUMI("Mực tàu"),
    CINNABAR("Đỏ chu sa"),
    JADE("Ngọc bích")
}

private data class StrokeSample(
    val point: Offset,
    val widthFactor: Float
)

private data class CalligraphyStroke(
    val samples: List<StrokeSample>,
    val color: Color,
    val baseWidthDp: Float
)

private data class WritingPracticeItem(
    val id: String,
    val hanzi: String,
    val pinyin: String,
    val meaning: String
)

private val FallbackPracticeItems = listOf(
    WritingPracticeItem("starter_1", "你好", "nǐ hǎo", "Xin chào"),
    WritingPracticeItem("starter_2", "学习", "xué xí", "Học tập"),
    WritingPracticeItem("starter_3", "中国", "Zhōngguó", "Trung Quốc"),
    WritingPracticeItem("starter_4", "汉字", "Hànzì", "Chữ Hán"),
    WritingPracticeItem("starter_5", "谢谢", "xièxie", "Cảm ơn")
)

private fun extractPracticeCharacters(text: String): List<String> {
    val cjk = text.filter { ch ->
        val code = ch.code
        (code in 0x4E00..0x9FFF) || (code in 0x3400..0x4DBF)
    }.map { it.toString() }
    if (cjk.isNotEmpty()) return cjk
    val fallback = text.trim().filterNot { it.isWhitespace() }.map { it.toString() }
    return fallback.ifEmpty { listOf("永") }
}

@Composable
fun WritingPracticeScreen(
    decks: List<VocabDeck>,
    cards: List<Flashcard>,
    ttsState: TtsUiState,
    defaultTtsRate: Float,
    writtenTodayCount: Int,
    initialCardId: String?,
    initialHanzi: String?,
    targetRequestNonce: Int,
    onSpeak: (String, String, Float) -> Unit,
    onStopSpeak: () -> Unit,
    onCharacterCompleted: (String) -> Unit,
    onOpenCourseImport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current

    var selectedDeckId by rememberSaveable { mutableStateOf<String?>(null) }
    var useCustomInput by rememberSaveable { mutableStateOf(false) }
    var customHanziInput by rememberSaveable { mutableStateOf("你好") }
    var showDeckDropdown by remember { mutableStateOf(false) }

    var mode by rememberSaveable { mutableStateOf(WritingMode.GUIDED) }
    var gridStyle by rememberSaveable { mutableStateOf(GridStyle.MI_ZI_GE) }
    var inkPreset by rememberSaveable { mutableStateOf(InkPreset.SUMI) }
    var showRecallHint by rememberSaveable { mutableStateOf(false) }

    var currentItemIndex by rememberSaveable { mutableIntStateOf(0) }
    var currentCharIndex by rememberSaveable { mutableIntStateOf(0) }

    // Freehand brush strokes (used in RECALL and as live drag ink in GUIDED)
    val freeStrokes = remember { mutableStateListOf<CalligraphyStroke>() }
    var activeStroke by remember { mutableStateOf<CalligraphyStroke?>(null) }

    // Progressive step-by-step guided writing state
    var completedStepCount by remember { mutableIntStateOf(0) }
    var demoPlaying by remember { mutableStateOf(false) }
    var demoProgress by remember { mutableFloatStateOf(0f) } // 0f .. stepCount.toFloat()
    var demoRunNonce by remember { mutableIntStateOf(0) }
    var feedbackHint by remember { mutableStateOf<String?>(null) }

    val practiceItems = remember(cards, selectedDeckId) {
        val filtered = if (selectedDeckId == null) cards else cards.filter { it.deckId == selectedDeckId }
        if (filtered.isNotEmpty()) {
            filtered.map { card ->
                WritingPracticeItem(
                    id = card.id,
                    hanzi = card.hanzi,
                    pinyin = card.pinyin,
                    meaning = card.meaning
                )
            }
        } else if (cards.isEmpty()) {
            FallbackPracticeItems
        } else {
            emptyList()
        }
    }

    LaunchedEffect(targetRequestNonce, initialCardId, initialHanzi, cards.size) {
        if (targetRequestNonce > 0) {
            freeStrokes.clear()
            activeStroke = null
            completedStepCount = 0
            showRecallHint = false
            feedbackHint = null
            currentCharIndex = 0
            if (initialCardId != null) {
                val targetCard = cards.firstOrNull { it.id == initialCardId }
                if (targetCard != null) {
                    useCustomInput = false
                    selectedDeckId = targetCard.deckId
                    val deckCards = cards.filter { it.deckId == targetCard.deckId }
                    val idx = deckCards.indexOfFirst { it.id == targetCard.id }
                    currentItemIndex = if (idx >= 0) idx else 0
                }
            } else if (!initialHanzi.isNullOrBlank()) {
                useCustomInput = true
                customHanziInput = initialHanzi
            }
        }
    }

    val safeItemIndex = if (practiceItems.isEmpty()) 0 else currentItemIndex.coerceIn(0, practiceItems.lastIndex)
    val currentItem = if (useCustomInput) {
        WritingPracticeItem(
            id = "custom_input",
            hanzi = customHanziInput.trim().ifEmpty { "永" },
            pinyin = "",
            meaning = "Chữ Hán tự nhập"
        )
    } else {
        practiceItems.getOrNull(safeItemIndex) ?: FallbackPracticeItems.first()
    }

    val characters = remember(currentItem.hanzi) { extractPracticeCharacters(currentItem.hanzi) }
    val safeCharIndex = currentCharIndex.coerceIn(0, characters.lastIndex)
    val activeCharacter = characters[safeCharIndex]
    val writingGuide = remember(activeCharacter) { StrokeGuideCatalog.guideFor(activeCharacter) }

    // Automatically run the slow stroke-by-stroke demo whenever activeCharacter changes in GUIDED mode
    LaunchedEffect(activeCharacter, mode, demoRunNonce) {
        if (mode == WritingMode.GUIDED) {
            demoPlaying = true
            demoProgress = 0f
            feedbackHint = null
            val steps = writingGuide.stepCount.coerceAtLeast(1)
            val framesPerStep = 26
            val frameDelayMs = 24L // ~620ms smooth slow reveal per stroke/segment
            for (step in 0 until steps) {
                for (f in 1..framesPerStep) {
                    if (!demoPlaying) return@LaunchedEffect
                    demoProgress = step + (f.toFloat() / framesPerStep.toFloat())
                    delay(frameDelayMs)
                }
                delay(140L) // gentle pause between strokes so learner observes sequence
            }
            delay(260L)
            demoPlaying = false
        } else {
            demoPlaying = false
            demoProgress = 0f
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "start_dot_pulse")
    val dotPulse by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val activeInkColor = when (inkPreset) {
        InkPreset.SUMI -> MaterialTheme.colorScheme.onSurface
        InkPreset.CINNABAR -> if (isDark) CinnabarDarkPrimary else CinnabarPrimary
        InkPreset.JADE -> if (isDark) JadeDarkSecondary else JadeSecondary
    }
    val guideAccentColor = if (isDark) CinnabarDarkPrimary else CinnabarPrimary
    val completedJadeColor = if (isDark) JadeDarkSecondary else JadeSecondary

    fun resetCharacterState(triggerDemo: Boolean = false) {
        freeStrokes.clear()
        activeStroke = null
        completedStepCount = 0
        feedbackHint = null
        showRecallHint = false
        if (triggerDemo) {
            demoRunNonce += 1
        } else {
            demoPlaying = false
        }
    }

    fun advanceToNextCharacterOrCard() {
        resetCharacterState(triggerDemo = false)
        if (safeCharIndex < characters.lastIndex) {
            currentCharIndex = safeCharIndex + 1
        } else if (!useCustomInput && practiceItems.size > 1) {
            currentItemIndex = (safeItemIndex + 1) % practiceItems.size
            currentCharIndex = 0
        }
    }

    val deckLabel = when {
        useCustomInput -> "Tự nhập"
        selectedDeckId == null -> if (cards.isEmpty()) "Chữ mẫu" else "Tất cả (${cards.size})"
        else -> decks.firstOrNull { it.id == selectedDeckId }?.title ?: "Bộ từ"
    }

    val isGuidedComplete = mode == WritingMode.GUIDED && completedStepCount >= writingGuide.stepCount
    val canFinishChar = if (mode == WritingMode.GUIDED) {
        completedStepCount > 0 || freeStrokes.isNotEmpty()
    } else {
        freeStrokes.isNotEmpty()
    }

    // Zero-scroll 1-screen layout
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Row 1: Ultra-compact top bar (Deck dropdown + Mode pill + Today count)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                Surface(
                    onClick = { showDeckDropdown = true },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .testTag("write_deck_dropdown")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = deckLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Filled.ArrowDropDown,
                            contentDescription = "Chọn nguồn chữ",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                DropdownMenu(
                    expanded = showDeckDropdown,
                    onDismissRequest = { showDeckDropdown = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(if (cards.isEmpty()) "Chữ mẫu cơ bản" else "Tất cả (${cards.size} từ)") },
                        onClick = {
                            useCustomInput = false
                            selectedDeckId = null
                            currentItemIndex = 0
                            currentCharIndex = 0
                            resetCharacterState(triggerDemo = true)
                            showDeckDropdown = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Tự nhập chữ Hán...") },
                        onClick = {
                            useCustomInput = true
                            currentCharIndex = 0
                            resetCharacterState(triggerDemo = true)
                            showDeckDropdown = false
                        }
                    )
                    if (cards.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("Nạp giáo trình HSK 1 & 2...") },
                            onClick = {
                                showDeckDropdown = false
                                onOpenCourseImport()
                            }
                        )
                    }
                    decks.forEach { deck ->
                        DropdownMenuItem(
                            text = { Text(deck.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            onClick = {
                                useCustomInput = false
                                selectedDeckId = deck.id
                                currentItemIndex = 0
                                currentCharIndex = 0
                                resetCharacterState(triggerDemo = true)
                                showDeckDropdown = false
                            }
                        )
                    }
                }
            }

            // Compact 2-mode pill toggle
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.height(38.dp)
            ) {
                Row(
                    modifier = Modifier.padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WritingMode.entries.forEach { item ->
                        val selected = mode == item
                        Surface(
                            onClick = {
                                mode = item
                                resetCharacterState(triggerDemo = item == WritingMode.GUIDED)
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("writing_mode_${item.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            ) {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.height(38.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = "${writtenTodayCount}字",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // Optional compact inline custom Hanzi box
        if (useCustomInput) {
            OutlinedTextField(
                value = customHanziInput,
                onValueChange = {
                    customHanziInput = it
                    currentCharIndex = 0
                    resetCharacterState(triggerDemo = false)
                },
                placeholder = { Text("Nhập chữ Hán (VD: 你好, 汉字...)", style = MaterialTheme.typography.bodySmall) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_hanzi_input")
            )
        }

        // Row 2: Compact word header + prev/next + audio + char pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (!useCustomInput && practiceItems.size > 1) {
                IconButton(
                    onClick = {
                        currentItemIndex = (safeItemIndex - 1 + practiceItems.size) % practiceItems.size
                        currentCharIndex = 0
                        resetCharacterState(triggerDemo = false)
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("write_prev_word")
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Từ trước")
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (mode == WritingMode.RECALL && !showRecallHint) "？" else currentItem.hanzi,
                        fontFamily = HanziFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1
                    )
                    if (currentItem.pinyin.isNotBlank()) {
                        Text(
                            text = currentItem.pinyin,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Text(
                    text = currentItem.meaning,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val speakKey = "write_${currentItem.id}_$activeCharacter"
            val isPlaying = ttsState.activeKey == speakKey
            SpeakButton(
                isPlaying = isPlaying,
                onClick = {
                    if (isPlaying) onStopSpeak()
                    else onSpeak(currentItem.hanzi, speakKey, defaultTtsRate)
                },
                modifier = Modifier
                    .size(40.dp)
                    .testTag("write_speak_button")
            )

            if (!useCustomInput && practiceItems.size > 1) {
                IconButton(
                    onClick = {
                        currentItemIndex = (safeItemIndex + 1) % practiceItems.size
                        currentCharIndex = 0
                        resetCharacterState(triggerDemo = false)
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("write_next_word")
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Từ tiếp theo")
                }
            }
        }

        // Row 3: Compact status / multi-character pills / recall peek button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Multi-char selector pills OR step instruction text
            if (characters.size > 1) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    characters.forEachIndexed { idx, ch ->
                        val isSelected = idx == safeCharIndex
                        val pillText = if (mode == WritingMode.RECALL && !showRecallHint) "${idx + 1}" else ch
                        Surface(
                            onClick = {
                                currentCharIndex = idx
                                resetCharacterState(triggerDemo = false)
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.testTag("write_char_pill_$idx")
                        ) {
                            Text(
                                text = pillText,
                                fontFamily = if (mode == WritingMode.RECALL && !showRecallHint) null else HanziFontFamily,
                                fontSize = if (mode == WritingMode.RECALL && !showRecallHint) 12.sp else 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Center/Right: Guided step counter or Recall peek toggle
            if (mode == WritingMode.GUIDED) {
                val statusLabel = when {
                    demoPlaying -> "Đang chạy nét mẫu (${demoProgress.toInt().coerceAtMost(writingGuide.stepCount - 1) + 1}/${writingGuide.stepCount})..."
                    isGuidedComplete -> "Hoàn thành đủ ${writingGuide.stepCount}/${writingGuide.stepCount} nét!"
                    feedbackHint != null -> feedbackHint!!
                    else -> {
                        val stepName = when (writingGuide) {
                            is CharacterWritingGuide.ExactStrokes ->
                                writingGuide.strokes.getOrNull(completedStepCount)?.label.orEmpty()
                            is CharacterWritingGuide.ProgressiveZones ->
                                writingGuide.zones.getOrNull(completedStepCount)?.label.orEmpty()
                        }
                        "Viết khúc ${completedStepCount + 1}/${writingGuide.stepCount}" +
                            if (stepName.isNotBlank()) " • $stepName" else ""
                    }
                }
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = when {
                        isGuidedComplete -> completedJadeColor
                        demoPlaying -> guideAccentColor
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                    textAlign = if (characters.size > 1) TextAlign.End else TextAlign.Center
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    onClick = { showRecallHint = !showRecallHint },
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.testTag("write_peek_hint_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (showRecallHint) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (showRecallHint) "Ẩn gợi ý" else "Xem gợi ý",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }

        // CENTER FLEXIBLE 1-SCREEN CALLIGRAPHY SQUARE (NEVER OVERFLOWS OR NEEDS SCROLL)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            val squareSize = minOf(maxWidth, maxHeight).coerceAtLeast(180.dp).coerceAtMost(380.dp)
            val density = LocalDensity.current
            val glyphFontSp = with(density) { (squareSize.toPx() * 0.64f).toSp() }

            XuanPaperCard(
                modifier = Modifier
                    .size(squareSize)
                    .testTag("writing_canvas_surface"),
                containerColor = MaterialTheme.colorScheme.surface,
                borderColor = if (isGuidedComplete) completedJadeColor else MaterialTheme.colorScheme.outline,
                contentPadding = PaddingValues(0.dp)
            ) {
                val gridOuterColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.42f else 0.34f)
                val gridInnerColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.24f else 0.20f)
                val ghostColor = MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark) 0.14f else 0.10f)
                val revealedInkColor = if (isGuidedComplete) completedJadeColor else activeInkColor

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    // 1. Base ultra-faint character silhouette (in GUIDED or RECALL peek)
                    if (mode == WritingMode.GUIDED || showRecallHint) {
                        Text(
                            text = activeCharacter,
                            fontFamily = HanziFontFamily,
                            fontSize = glyphFontSp,
                            fontWeight = FontWeight.Normal,
                            color = if (mode == WritingMode.RECALL) {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark) 0.24f else 0.18f)
                            } else {
                                ghostColor
                            },
                            textAlign = TextAlign.Center
                        )
                    }

                    // 2. For ProgressiveZones characters in GUIDED mode: progressively reveal glyph segments via clipRect!
                    if (mode == WritingMode.GUIDED && writingGuide is CharacterWritingGuide.ProgressiveZones) {
                        val activeZoneFloat = if (demoPlaying) demoProgress else completedStepCount.toFloat()
                        Text(
                            text = activeCharacter,
                            fontFamily = HanziFontFamily,
                            fontSize = glyphFontSp,
                            fontWeight = FontWeight.Normal,
                            color = if (demoPlaying) guideAccentColor.copy(alpha = 0.85f) else revealedInkColor,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .drawWithContent {
                                    writingGuide.zones.forEachIndexed { idx, zone ->
                                        val fillFraction = (activeZoneFloat - idx.toFloat()).coerceIn(0f, 1f)
                                        if (fillFraction > 0f) {
                                            val zLeft = zone.left * size.width
                                            val zTop = zone.top * size.height
                                            val zRight = zLeft + (zone.right - zone.left) * size.width * fillFraction
                                            val zBottom = zone.bottom * size.height
                                            clipRect(left = zLeft, top = zTop, right = zRight, bottom = zBottom) {
                                                this@drawWithContent.drawContent()
                                            }
                                        }
                                    }
                                }
                        )
                    }

                    // 3. Interactive Grid + Guided Stroke Paths + User Brush Canvas
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(activeCharacter, mode, writingGuide, activeInkColor) {
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    down.consume()

                                    // Touching canvas stops demo so learner can write immediately
                                    if (demoPlaying) demoPlaying = false
                                    feedbackHint = null

                                    val canvasW = size.width.toFloat().coerceAtLeast(1f)
                                    val canvasH = size.height.toFloat().coerceAtLeast(1f)
                                    val samples = mutableListOf(StrokeSample(down.position, 1.05f))
                                    val baseBrush = 13f
                                    activeStroke = CalligraphyStroke(samples.toList(), activeInkColor, baseBrush)

                                    var prevPoint = down.position
                                    var prevFactor = 1.05f

                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!change.pressed) {
                                            change.consume()
                                            break
                                        }
                                        change.consume()
                                        val pos = change.position
                                        val dist = hypot(pos.x - prevPoint.x, pos.y - prevPoint.y)
                                        if (dist >= 2.5f) {
                                            val targetFactor = when {
                                                dist < 7f -> 1.18f
                                                dist < 18f -> 1.0f
                                                dist < 32f -> 0.84f
                                                else -> 0.68f
                                            }
                                            val smoothed = prevFactor * 0.62f + targetFactor * 0.38f
                                            samples.add(StrokeSample(pos, smoothed))
                                            prevPoint = pos
                                            prevFactor = smoothed
                                            activeStroke = CalligraphyStroke(samples.toList(), activeInkColor, baseBrush)
                                        }
                                    }

                                    val finished = activeStroke
                                    activeStroke = null
                                    if (finished != null && finished.samples.isNotEmpty()) {
                                        if (mode == WritingMode.RECALL) {
                                            freeStrokes.add(finished)
                                        } else {
                                            val stepIdx = completedStepCount
                                            if (stepIdx < writingGuide.stepCount) {
                                                val normPts = finished.samples.map { s ->
                                                    NormalizedPoint(
                                                        x = (s.point.x / canvasW).coerceIn(0f, 1f),
                                                        y = (s.point.y / canvasH).coerceIn(0f, 1f)
                                                    )
                                                }
                                                val matched = when (writingGuide) {
                                                    is CharacterWritingGuide.ExactStrokes ->
                                                        StrokeGuideCatalog.matchesExactStroke(normPts, writingGuide.strokes[stepIdx])
                                                    is CharacterWritingGuide.ProgressiveZones ->
                                                        StrokeGuideCatalog.matchesProgressiveZone(normPts, writingGuide.zones[stepIdx])
                                                }
                                                if (matched) {
                                                    completedStepCount += 1
                                                    feedbackHint = null
                                                } else {
                                                    feedbackHint = "Thử kéo nét từ chấm đỏ (khúc ${stepIdx + 1})"
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                    ) {
                        val pad = 12.dp.toPx()
                        val left = pad
                        val top = pad
                        val right = size.width - pad
                        val bottom = size.height - pad
                        val midX = size.width / 2f
                        val midY = size.height / 2f
                        val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)

                        // Outer calligraphy square
                        drawLine(gridOuterColor, Offset(left, top), Offset(right, top), strokeWidth = 1.4.dp.toPx())
                        drawLine(gridOuterColor, Offset(right, top), Offset(right, bottom), strokeWidth = 1.4.dp.toPx())
                        drawLine(gridOuterColor, Offset(right, bottom), Offset(left, bottom), strokeWidth = 1.4.dp.toPx())
                        drawLine(gridOuterColor, Offset(left, bottom), Offset(left, top), strokeWidth = 1.4.dp.toPx())

                        when (gridStyle) {
                            GridStyle.MI_ZI_GE -> {
                                drawLine(gridInnerColor, Offset(midX, top), Offset(midX, bottom), strokeWidth = 1.dp.toPx(), pathEffect = dash)
                                drawLine(gridInnerColor, Offset(left, midY), Offset(right, midY), strokeWidth = 1.dp.toPx(), pathEffect = dash)
                                drawLine(gridInnerColor, Offset(left, top), Offset(right, bottom), strokeWidth = 0.85.dp.toPx(), pathEffect = dash)
                                drawLine(gridInnerColor, Offset(right, top), Offset(left, bottom), strokeWidth = 0.85.dp.toPx(), pathEffect = dash)
                            }
                            GridStyle.TIAN_ZI_GE -> {
                                drawLine(gridInnerColor, Offset(midX, top), Offset(midX, bottom), strokeWidth = 1.dp.toPx(), pathEffect = dash)
                                drawLine(gridInnerColor, Offset(left, midY), Offset(right, midY), strokeWidth = 1.dp.toPx(), pathEffect = dash)
                            }
                            GridStyle.BLANK -> Unit
                        }

                        // Guided overlay rendering
                        if (mode == WritingMode.GUIDED) {
                            when (writingGuide) {
                                is CharacterWritingGuide.ExactStrokes -> {
                                    val guideStrokePx = (size.width * 0.044f).coerceIn(10f, 22f)
                                    if (demoPlaying) {
                                        // Slowly draw each stroke in demo order
                                        writingGuide.strokes.forEachIndexed { idx, seg ->
                                            val frac = (demoProgress - idx.toFloat()).coerceIn(0f, 1f)
                                            if (frac > 0f) {
                                                val isActiveDemoStroke = frac < 1f
                                                val tip = drawPartialPolyline(
                                                    segment = seg,
                                                    fraction = frac,
                                                    color = if (isActiveDemoStroke) guideAccentColor else activeInkColor.copy(alpha = 0.78f),
                                                    strokeWidth = guideStrokePx
                                                )
                                                if (isActiveDemoStroke && tip != null) {
                                                    drawCircle(
                                                        color = guideAccentColor,
                                                        radius = guideStrokePx * 0.65f,
                                                        center = tip
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        // 1) Already completed strokes — revealed solidly
                                        for (i in 0 until completedStepCount.coerceAtMost(writingGuide.strokes.size)) {
                                            drawPartialPolyline(
                                                segment = writingGuide.strokes[i],
                                                fraction = 1f,
                                                color = revealedInkColor,
                                                strokeWidth = guideStrokePx
                                            )
                                        }
                                        // 2) Active target stroke guide + pulsing start dot + arrow
                                        if (completedStepCount < writingGuide.strokes.size) {
                                            val activeSeg = writingGuide.strokes[completedStepCount]
                                            drawPartialPolyline(
                                                segment = activeSeg,
                                                fraction = 1f,
                                                color = guideAccentColor.copy(alpha = 0.42f),
                                                strokeWidth = guideStrokePx * 0.85f,
                                                dashed = true
                                            )
                                            val startPt = activeSeg.points.first()
                                            val startOffset = Offset(startPt.x * size.width, startPt.y * size.height)
                                            drawCircle(
                                                color = guideAccentColor.copy(alpha = 0.28f),
                                                radius = 12.dp.toPx() * dotPulse,
                                                center = startOffset
                                            )
                                            drawCircle(
                                                color = guideAccentColor,
                                                radius = 6.dp.toPx(),
                                                center = startOffset
                                            )
                                            if (activeSeg.points.size >= 2) {
                                                val nextPt = activeSeg.points[1]
                                                val nextOffset = Offset(nextPt.x * size.width, nextPt.y * size.height)
                                                drawDirectionArrow(startOffset, nextOffset, guideAccentColor)
                                            }
                                        }
                                    }
                                }

                                is CharacterWritingGuide.ProgressiveZones -> {
                                    if (demoPlaying) {
                                        val activeIdx = demoProgress.toInt().coerceIn(0, writingGuide.zones.lastIndex)
                                        val frac = (demoProgress - activeIdx).coerceIn(0f, 1f)
                                        val z = writingGuide.zones[activeIdx]
                                        val cx = (z.hintStart.x + (z.hintEnd.x - z.hintStart.x) * frac) * size.width
                                        val cy = (z.hintStart.y + (z.hintEnd.y - z.hintStart.y) * frac) * size.height
                                        drawCircle(
                                            color = guideAccentColor,
                                            radius = 7.dp.toPx(),
                                            center = Offset(cx, cy)
                                        )
                                    } else if (completedStepCount < writingGuide.zones.size) {
                                        val z = writingGuide.zones[completedStepCount]
                                        val zLeft = z.left * size.width + 6.dp.toPx()
                                        val zTop = z.top * size.height + 6.dp.toPx()
                                        val zWidth = ((z.right - z.left) * size.width - 12.dp.toPx()).coerceAtLeast(10f)
                                        val zHeight = ((z.bottom - z.top) * size.height - 12.dp.toPx()).coerceAtLeast(10f)
                                        drawRect(
                                            color = guideAccentColor.copy(alpha = 0.08f),
                                            topLeft = Offset(zLeft, zTop),
                                            size = Size(zWidth, zHeight)
                                        )
                                        drawRect(
                                            color = guideAccentColor.copy(alpha = 0.45f),
                                            topLeft = Offset(zLeft, zTop),
                                            size = Size(zWidth, zHeight),
                                            style = Stroke(width = 1.4.dp.toPx(), pathEffect = dash)
                                        )
                                        val startOffset = Offset(z.hintStart.x * size.width, z.hintStart.y * size.height)
                                        drawCircle(
                                            color = guideAccentColor.copy(alpha = 0.25f),
                                            radius = 11.dp.toPx() * dotPulse,
                                            center = startOffset
                                        )
                                        drawCircle(
                                            color = guideAccentColor,
                                            radius = 5.5.dp.toPx(),
                                            center = startOffset
                                        )
                                    }
                                }
                            }
                        }

                        // Render live user brush stroke (and all saved freeStrokes in RECALL mode)
                        val userStrokes = if (mode == WritingMode.RECALL) {
                            if (activeStroke != null) freeStrokes + activeStroke!! else freeStrokes
                        } else {
                            listOfNotNull(activeStroke)
                        }

                        for (stroke in userStrokes) {
                            val basePx = with(density) { stroke.baseWidthDp.dp.toPx() }
                            val pts = stroke.samples
                            if (pts.size == 1) {
                                drawCircle(
                                    color = stroke.color,
                                    radius = (basePx * pts[0].widthFactor) / 2f,
                                    center = pts[0].point
                                )
                            } else {
                                for (i in 0 until pts.lastIndex) {
                                    val s = pts[i]
                                    val e = pts[i + 1]
                                    drawLine(
                                        color = stroke.color,
                                        start = s.point,
                                        end = e.point,
                                        strokeWidth = basePx * ((s.widthFactor + e.widthFactor) / 2f),
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // BOTTOM SINGLE COMPACT 48dp TOOLBAR (Zero scroll!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // Slow animated stroke demo replay
                IconButton(
                    onClick = {
                        mode = WritingMode.GUIDED
                        demoRunNonce += 1
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("write_demo_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Chạy nét mẫu",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                // Grid style quick cycler (米 -> 田 -> Trống)
                Surface(
                    onClick = {
                        val nextIdx = (gridStyle.ordinal + 1) % GridStyle.entries.size
                        gridStyle = GridStyle.entries[nextIdx]
                    },
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.height(36.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 9.dp)
                    ) {
                        Text(
                            text = gridStyle.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(2.dp))

                // Compact ink dot cycler
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(activeInkColor)
                        .clickable {
                            val nextIdx = (inkPreset.ordinal + 1) % InkPreset.entries.size
                            inkPreset = InkPreset.entries[nextIdx]
                        }
                        .testTag("write_ink_cycle")
                )

                // Undo
                IconButton(
                    onClick = {
                        if (mode == WritingMode.RECALL && freeStrokes.isNotEmpty()) {
                            freeStrokes.removeAt(freeStrokes.lastIndex)
                        } else if (mode == WritingMode.GUIDED && completedStepCount > 0) {
                            completedStepCount -= 1
                        }
                    },
                    enabled = (mode == WritingMode.RECALL && freeStrokes.isNotEmpty()) ||
                        (mode == WritingMode.GUIDED && completedStepCount > 0),
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("write_undo_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Hoàn tác", modifier = Modifier.size(20.dp))
                }

                // Clear
                IconButton(
                    onClick = { resetCharacterState(triggerDemo = false) },
                    enabled = freeStrokes.isNotEmpty() || completedStepCount > 0,
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("write_clear_button")
                ) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = "Xóa bảng viết", modifier = Modifier.size(20.dp))
                }
            }

            Button(
                onClick = {
                    onCharacterCompleted(activeCharacter)
                    advanceToNextCharacterOrCard()
                },
                enabled = canFinishChar,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier
                    .height(44.dp)
                    .testTag("write_complete_char_button")
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (safeCharIndex < characters.lastIndex) "Chữ sau" else "Xong",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

private fun DrawScope.drawPartialPolyline(
    segment: StrokeGuideSegment,
    fraction: Float,
    color: Color,
    strokeWidth: Float,
    dashed: Boolean = false
): Offset? {
    val pts = segment.points.map { Offset(it.x * size.width, it.y * size.height) }
    if (pts.isEmpty()) return null
    if (pts.size == 1) {
        drawCircle(color = color, radius = strokeWidth / 2f, center = pts[0])
        return pts[0]
    }

    val segLengths = FloatArray(pts.lastIndex) { i ->
        hypot(pts[i + 1].x - pts[i].x, pts[i + 1].y - pts[i].y)
    }
    val totalLength = segLengths.sum().coerceAtLeast(0.001f)
    var targetLength = totalLength * fraction.coerceIn(0f, 1f)

    val path = Path().apply { moveTo(pts[0].x, pts[0].y) }
    var tip = pts[0]

    for (i in 0 until pts.lastIndex) {
        val len = segLengths[i]
        if (targetLength >= len) {
            path.lineTo(pts[i + 1].x, pts[i + 1].y)
            tip = pts[i + 1]
            targetLength -= len
        } else if (len > 0f && targetLength > 0f) {
            val ratio = targetLength / len
            val nx = pts[i].x + (pts[i + 1].x - pts[i].x) * ratio
            val ny = pts[i].y + (pts[i + 1].y - pts[i].y) * ratio
            path.lineTo(nx, ny)
            tip = Offset(nx, ny)
            break
        } else {
            break
        }
    }

    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
            pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f) else null
        )
    )
    return tip
}

private fun DrawScope.drawDirectionArrow(
    start: Offset,
    next: Offset,
    color: Color
) {
    val dist = hypot(next.x - start.x, next.y - start.y)
    if (dist < 16f) return
    val angle = atan2(next.y - start.y, next.x - start.x)
    val tipDist = (dist * 0.45f).coerceIn(18f, 44f)
    val tip = Offset(start.x + cos(angle) * tipDist, start.y + sin(angle) * tipDist)
    val wingLen = 9.dp.toPx()
    val wingAngle = 0.55f
    val leftWing = Offset(
        tip.x - cos(angle - wingAngle) * wingLen,
        tip.y - sin(angle - wingAngle) * wingLen
    )
    val rightWing = Offset(
        tip.x - cos(angle + wingAngle) * wingLen,
        tip.y - sin(angle + wingAngle) * wingLen
    )
    drawLine(color, tip, leftWing, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
    drawLine(color, tip, rightWing, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
}
