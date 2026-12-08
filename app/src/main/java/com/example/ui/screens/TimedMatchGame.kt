package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Flashcard
import com.example.ui.components.TagPill
import com.example.ui.components.XuanPaperCard
import com.example.ui.theme.HanziFontFamily
import kotlinx.coroutines.delay

private enum class MatchPhase { READY, PLAYING, FINISHED }

private data class MatchBoard(
    val leftCards: List<Flashcard>,
    val rightCards: List<Flashcard>
)

private fun buildMatchBoard(pool: List<Flashcard>, count: Int = 5): MatchBoard {
    val distinctByHanzi = pool.distinctBy { it.hanzi.trim() }
    val selected = distinctByHanzi.shuffled().take(count.coerceAtMost(distinctByHanzi.size))
    return MatchBoard(
        leftCards = selected.shuffled(),
        rightCards = selected.shuffled()
    )
}

@Composable
fun TimedMatchGame(
    scopedCards: List<Flashcard>,
    allCards: List<Flashcard>,
    bestScore: Int,
    activeRate: Float,
    onSpeak: (text: String, key: String, rate: Float) -> Unit,
    onGameFinished: (score: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val effectivePool = remember(scopedCards, allCards) {
        val primary = scopedCards.distinctBy { it.hanzi.trim() }
        if (primary.size >= 4) primary else allCards.distinctBy { it.hanzi.trim() }
    }

    var phase by remember { mutableStateOf(MatchPhase.READY) }
    var remainingSeconds by remember { mutableIntStateOf(60) }
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var maxCombo by remember { mutableIntStateOf(0) }
    var matchedPairsTotal by remember { mutableIntStateOf(0) }
    var attemptsTotal by remember { mutableIntStateOf(0) }
    var showPinyin by remember { mutableStateOf(true) }

    var board by remember(effectivePool) { mutableStateOf(buildMatchBoard(effectivePool)) }
    var matchedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedLeftId by remember { mutableStateOf<String?>(null) }
    var selectedRightId by remember { mutableStateOf<String?>(null) }
    var wrongPair by remember { mutableStateOf<Pair<String, String>?>(null) }

    fun startNewRound() {
        remainingSeconds = 60
        score = 0
        combo = 0
        maxCombo = 0
        matchedPairsTotal = 0
        attemptsTotal = 0
        matchedIds = emptySet()
        selectedLeftId = null
        selectedRightId = null
        wrongPair = null
        board = buildMatchBoard(effectivePool)
        phase = MatchPhase.PLAYING
    }

    // 60-second countdown clock
    LaunchedEffect(phase) {
        if (phase != MatchPhase.PLAYING) return@LaunchedEffect
        while (remainingSeconds > 0 && phase == MatchPhase.PLAYING) {
            delay(1000L)
            remainingSeconds -= 1
        }
        if (phase == MatchPhase.PLAYING) {
            phase = MatchPhase.FINISHED
            onGameFinished(score)
        }
    }

    // Brief error flash reset
    LaunchedEffect(wrongPair) {
        if (wrongPair != null) {
            delay(360L)
            wrongPair = null
            selectedLeftId = null
            selectedRightId = null
        }
    }

    // Auto-refill board when all pairs on current board are cleared
    LaunchedEffect(matchedIds, board, phase) {
        if (phase == MatchPhase.PLAYING &&
            board.leftCards.isNotEmpty() &&
            matchedIds.size >= board.leftCards.size
        ) {
            delay(260L)
            matchedIds = emptySet()
            selectedLeftId = null
            selectedRightId = null
            board = buildMatchBoard(effectivePool)
        }
    }

    fun evaluateSelection(leftId: String?, rightId: String?) {
        if (leftId == null || rightId == null) return
        attemptsTotal += 1
        if (leftId == rightId) {
            val matchedCard = board.leftCards.firstOrNull { it.id == leftId }
            combo += 1
            if (combo > maxCombo) maxCombo = combo
            val bonus = ((combo - 1) * 2).coerceAtMost(10)
            score += 10 + bonus
            matchedPairsTotal += 1
            matchedIds = matchedIds + leftId
            selectedLeftId = null
            selectedRightId = null
            matchedCard?.let {
                onSpeak(it.hanzi, "match_${it.id}", activeRate)
            }
        } else {
            combo = 0
            wrongPair = leftId to rightId
        }
    }

    if (effectivePool.size < 2) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            XuanPaperCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Cần ít nhất 2 thẻ từ khác nhau để chơi minigame nối chữ 1 phút.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    when (phase) {
        MatchPhase.READY -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                XuanPaperCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Timer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "Nối chữ siêu tốc • 1 phút",
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Chạm ghép nhanh Chữ Hán (trái) với Nghĩa tiếng Việt (phải) trong 60 giây. Ghép liên tiếp đúng để nhân điểm combo!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TagPill(
                                text = "Kỷ lục: $bestScore điểm",
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Surface(
                                onClick = { showPinyin = !showPinyin },
                                shape = RoundedCornerShape(8.dp),
                                color = if (showPinyin) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    1.dp,
                                    if (showPinyin) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier.testTag("match_ready_pinyin_toggle")
                            ) {
                                Text(
                                    text = if (showPinyin) "Pinyin: Bật" else "Pinyin: Tắt",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (showPinyin) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = { startNewRound() },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("match_start_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Bắt đầu 60 giây", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        MatchPhase.FINISHED -> {
            val accuracy = if (attemptsTotal > 0) ((matchedPairsTotal * 100f) / attemptsTotal).toInt() else 0
            val displayedBest = maxOf(bestScore, score)
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                XuanPaperCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(46.dp)
                        )
                        Text(
                            text = "Hết giờ • Tổng kết 1 phút",
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "$score điểm",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            MatchStatBadge("Đã nối", "$matchedPairsTotal cặp")
                            MatchStatBadge("Chính xác", "$accuracy%")
                            MatchStatBadge("Combo max", "x$maxCombo")
                            MatchStatBadge("Kỷ lục", "$displayedBest")
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = { startNewRound() },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("match_restart_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Chơi lại 1 phút", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        MatchPhase.PLAYING -> {
            val isUrgent = remainingSeconds <= 10
            val timerColor = if (isUrgent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
            val formattedTime = String.format("00:%02d", remainingSeconds.coerceAtLeast(0))

            Column(
                modifier = modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Compact HUD Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Timer,
                            contentDescription = null,
                            tint = timerColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = timerColor,
                            modifier = Modifier.testTag("match_timer_text")
                        )
                        TagPill(
                            text = "$score đ",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                        if (combo >= 2) {
                            TagPill(
                                text = "Combo x$combo",
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }

                    Surface(
                        onClick = { showPinyin = !showPinyin },
                        shape = RoundedCornerShape(8.dp),
                        color = if (showPinyin) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.testTag("match_pinyin_toggle")
                    ) {
                        Text(
                            text = if (showPinyin) "Pinyin ✓" else "Pinyin",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (showPinyin) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { (remainingSeconds / 60f).coerceIn(0f, 1f) },
                    color = timerColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(99.dp))
                )

                // Zero-scroll 2-column 5-pair grid filling the entire remaining viewport
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val rowCount = board.leftCards.size
                    for (idx in 0 until rowCount) {
                        val leftCard = board.leftCards[idx]
                        val rightCard = board.rightCards[idx]
                        val leftMatched = leftCard.id in matchedIds
                        val rightMatched = rightCard.id in matchedIds
                        val leftSelected = selectedLeftId == leftCard.id
                        val rightSelected = selectedRightId == rightCard.id
                        val leftWrong = wrongPair?.first == leftCard.id
                        val rightWrong = wrongPair?.second == rightCard.id

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MatchTile(
                                primaryText = leftCard.hanzi,
                                secondaryText = if (showPinyin) leftCard.pinyin else "",
                                isHanzi = true,
                                isMatched = leftMatched,
                                isSelected = leftSelected,
                                isWrong = leftWrong,
                                onClick = {
                                    if (leftMatched || wrongPair != null) return@MatchTile
                                    val nextLeft = if (selectedLeftId == leftCard.id) null else leftCard.id
                                    selectedLeftId = nextLeft
                                    if (nextLeft != null && selectedRightId != null) {
                                        evaluateSelection(nextLeft, selectedRightId)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("match_left_$idx")
                            )

                            MatchTile(
                                primaryText = rightCard.meaning,
                                secondaryText = "",
                                isHanzi = false,
                                isMatched = rightMatched,
                                isSelected = rightSelected,
                                isWrong = rightWrong,
                                onClick = {
                                    if (rightMatched || wrongPair != null) return@MatchTile
                                    val nextRight = if (selectedRightId == rightCard.id) null else rightCard.id
                                    selectedRightId = nextRight
                                    if (selectedLeftId != null && nextRight != null) {
                                        evaluateSelection(selectedLeftId, nextRight)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("match_right_$idx")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchTile(
    primaryText: String,
    secondaryText: String,
    isHanzi: Boolean,
    isMatched: Boolean,
    isSelected: Boolean,
    isWrong: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val targetBg = when {
        isMatched -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
        isWrong -> MaterialTheme.colorScheme.primaryContainer
        isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
        else -> MaterialTheme.colorScheme.surface
    }
    val targetBorder = when {
        isMatched -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
        isWrong -> MaterialTheme.colorScheme.primary
        isSelected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    val bgColor by animateColorAsState(targetValue = targetBg, label = "match_tile_bg")
    val borderColor by animateColorAsState(targetValue = targetBorder, label = "match_tile_border")

    Surface(
        onClick = onClick,
        enabled = !isMatched,
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(if (isSelected || isWrong) 1.6.dp else 0.9.dp, borderColor),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isMatched) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Đã ghép đúng",
                    tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f),
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = primaryText,
                        fontFamily = if (isHanzi) HanziFontFamily else null,
                        fontSize = if (isHanzi) {
                            if (primaryText.length <= 3) 22.sp else 17.sp
                        } else {
                            14.sp
                        },
                        lineHeight = if (isHanzi) 26.sp else 18.sp,
                        fontWeight = if (isHanzi) FontWeight.Bold else FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = if (isHanzi) 1 else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (secondaryText.isNotBlank()) {
                        Text(
                            text = secondaryText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchStatBadge(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
