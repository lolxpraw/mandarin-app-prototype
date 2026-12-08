package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.TtsUiState
import com.example.data.model.DeckAccent
import com.example.data.model.Flashcard
import com.example.data.model.VocabDeck
import com.example.data.seed.HskCourseCatalog
import com.example.domain.SrsEngine
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EditorialDivider
import com.example.ui.components.EditorialKicker
import com.example.ui.components.EditorialListItem
import com.example.ui.components.EmptyNotebookState
import com.example.ui.components.PracticeWriteIconButton
import com.example.ui.components.SealStampBadge
import com.example.ui.components.SpeakButton
import com.example.ui.components.TagPill
import com.example.ui.theme.HanziFontFamily
import com.example.ui.theme.accentColorForKey

@Composable
fun DecksScreen(
    decks: List<VocabDeck>,
    cards: List<Flashcard>,
    selectedDeckId: String?,
    ttsState: TtsUiState,
    onSelectDeck: (String?) -> Unit,
    onSpeak: (String, String) -> Unit,
    onStopSpeak: () -> Unit,
    onStartSrs: (String) -> Unit,
    onStartQuiz: (String) -> Unit,
    onPracticeWriting: (Flashcard) -> Unit,
    onCreateDeck: (title: String, desc: String, category: String, accentKey: String) -> Unit,
    onUpdateDeck: (deckId: String, title: String, desc: String, category: String, accentKey: String) -> Unit,
    onToggleDeckCompleted: (VocabDeck) -> Unit,
    onDeleteDeck: (VocabDeck) -> Unit,
    onCreateCard: (deckId: String, hanzi: String, pinyin: String, meaning: String, exHanzi: String, exMeaning: String, notes: String) -> Unit,
    onUpdateCard: (cardId: String, deckId: String, hanzi: String, pinyin: String, meaning: String, exHanzi: String, exMeaning: String, notes: String) -> Unit,
    onDeleteCard: (Flashcard) -> Unit,
    onSeedStarterKit: () -> Unit,
    showCreateDeckExternally: Boolean,
    onDismissExternalCreateDeck: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingDeck by remember { mutableStateOf<VocabDeck?>(null) }
    var showDeckDialog by remember { mutableStateOf(false) }
    var deletingDeck by remember { mutableStateOf<VocabDeck?>(null) }

    var editingCard by remember { mutableStateOf<Flashcard?>(null) }
    var showCardDialog by remember { mutableStateOf(false) }
    var deletingCard by remember { mutableStateOf<Flashcard?>(null) }

    val selectedDeck = remember(decks, selectedDeckId) {
        decks.firstOrNull { it.id == selectedDeckId }
    }

    if (selectedDeck != null) {
        BackHandler {
            onStopSpeak()
            onSelectDeck(null)
        }
        DeckDetailView(
            deck = selectedDeck,
            allDecks = decks,
            cards = cards.filter { it.deckId == selectedDeck.id },
            ttsState = ttsState,
            onBack = {
                onStopSpeak()
                onSelectDeck(null)
            },
            onSpeak = onSpeak,
            onStopSpeak = onStopSpeak,
            onStartSrs = { onStartSrs(selectedDeck.id) },
            onStartQuiz = { onStartQuiz(selectedDeck.id) },
            onPracticeWriting = onPracticeWriting,
            onToggleDeckCompleted = { onToggleDeckCompleted(selectedDeck) },
            onEditDeck = {
                editingDeck = selectedDeck
                showDeckDialog = true
            },
            onDeleteDeck = { deletingDeck = selectedDeck },
            onAddCard = {
                editingCard = null
                showCardDialog = true
            },
            onEditCard = { card ->
                editingCard = card
                showCardDialog = true
            },
            onDeleteCard = { deletingCard = it },
            modifier = modifier
        )
    } else {
        DeckListView(
            decks = decks,
            cards = cards,
            onOpenDeck = { onSelectDeck(it) },
            onToggleDeckCompleted = onToggleDeckCompleted,
            onCreateDeckClick = {
                editingDeck = null
                showDeckDialog = true
            },
            onEditDeck = { deck ->
                editingDeck = deck
                showDeckDialog = true
            },
            onDeleteDeck = { deletingDeck = it },
            onSeedStarterKit = onSeedStarterKit,
            modifier = modifier
        )
    }

    if (showDeckDialog || showCreateDeckExternally) {
        DeckEditorDialog(
            initial = editingDeck,
            onDismiss = {
                showDeckDialog = false
                editingDeck = null
                onDismissExternalCreateDeck()
            },
            onSave = { title, desc, category, accentKey ->
                val target = editingDeck
                if (target == null) {
                    onCreateDeck(title, desc, category, accentKey)
                } else {
                    onUpdateDeck(target.id, title, desc, category, accentKey)
                }
                showDeckDialog = false
                editingDeck = null
                onDismissExternalCreateDeck()
            }
        )
    }

    if (showCardDialog && selectedDeck != null) {
        FlashcardEditorDialog(
            initial = editingCard,
            defaultDeckId = selectedDeck.id,
            allDecks = decks,
            onDismiss = {
                showCardDialog = false
                editingCard = null
            },
            onSave = { deckId, hanzi, pinyin, meaning, exHanzi, exMeaning, notes ->
                val target = editingCard
                if (target == null) {
                    onCreateCard(deckId, hanzi, pinyin, meaning, exHanzi, exMeaning, notes)
                } else {
                    onUpdateCard(target.id, deckId, hanzi, pinyin, meaning, exHanzi, exMeaning, notes)
                }
                showCardDialog = false
                editingCard = null
            }
        )
    }

    deletingDeck?.let { deck ->
        val deckCards = cards.filter { it.deckId == deck.id }
        ConfirmDeleteDialog(
            title = "Xóa bộ từ vựng?",
            message = "Bộ \"${deck.title}\" cùng ${deckCards.size} thẻ bên trong sẽ bị xóa vĩnh viễn khỏi thiết bị.",
            onConfirm = {
                onDeleteDeck(deck)
                if (selectedDeckId == deck.id) onSelectDeck(null)
                deletingDeck = null
            },
            onDismiss = { deletingDeck = null }
        )
    }

    deletingCard?.let { card ->
        ConfirmDeleteDialog(
            title = "Xóa thẻ từ?",
            message = "Xóa thẻ \"${card.hanzi} — ${card.meaning}\" khỏi bộ từ này?",
            onConfirm = {
                onDeleteCard(card)
                deletingCard = null
            },
            onDismiss = { deletingCard = null }
        )
    }
}

@Composable
private fun DeckListView(
    decks: List<VocabDeck>,
    cards: List<Flashcard>,
    onOpenDeck: (String) -> Unit,
    onToggleDeckCompleted: (VocabDeck) -> Unit,
    onCreateDeckClick: () -> Unit,
    onEditDeck: (VocabDeck) -> Unit,
    onDeleteDeck: (VocabDeck) -> Unit,
    onSeedStarterKit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf("Tất cả") }
    val categories = remember(decks) {
        listOf("Tất cả") + decks.map { it.category }.distinct().sorted()
    }
    val filteredDecks = remember(decks, selectedCategory) {
        if (selectedCategory == "Tất cả") decks else decks.filter { it.category == selectedCategory }
    }
    val activeDecks = remember(filteredDecks) { filteredDecks.filter { !it.isCompleted } }
    val completedDecks = remember(filteredDecks) { filteredDecks.filter { it.isCompleted } }
    val cardsByDeck = remember(cards) { cards.groupBy { it.deckId } }
    val now = remember(cards) { System.currentTimeMillis() }
    val existingTitles = remember(decks) { decks.map { it.title }.toSet() }
    val hasFullCourse = remember(existingTitles) {
        HskCourseCatalog.hsk1Decks.all { it.title in existingTitles } &&
            HskCourseCatalog.hsk2Decks.all { it.title in existingTitles }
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
                    Text("Bộ từ vựng", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "${decks.size} bộ • ${cards.size} thẻ • ${decks.count { it.isCompleted }} đã xong",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onCreateDeckClick,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("create_deck_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tạo bộ", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                }
            }
        }

        if (categories.size > 2) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        val selected = selectedCategory == cat
                        Surface(
                            onClick = { selectedCategory = cat },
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
                                    text = cat,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        if (filteredDecks.isEmpty()) {
            item {
                EmptyNotebookState(
                    title = "Chưa có bộ từ vựng nào",
                    subtitle = "Tạo bộ từ theo giáo trình riêng hoặc nạp trọn bộ 30 bài HSK 1 & 2 theo sách Khương Lệ Bình (tự do sửa/xóa).",
                    primaryActionLabel = if (decks.isEmpty()) "Nạp giáo trình HSK 1 & 2" else "Tạo bộ từ mới",
                    onPrimaryAction = if (decks.isEmpty()) onSeedStarterKit else onCreateDeckClick,
                    secondaryActionLabel = if (decks.isEmpty()) "Tự tạo bộ từ trống" else null,
                    onSecondaryAction = if (decks.isEmpty()) onCreateDeckClick else null
                )
            }
        } else {
            if (!hasFullCourse) {
                item {
                    OutlinedButton(
                        onClick = onSeedStarterKit,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .testTag("decks_import_hsk_button")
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

            if (activeDecks.isNotEmpty()) {
                item { EditorialDivider() }
                itemsIndexed(activeDecks, key = { _, d -> d.id }) { index, deck ->
                    DeckListRow(
                        deck = deck,
                        deckCards = cardsByDeck[deck.id].orEmpty(),
                        nowMillis = now,
                        showBottomDivider = index < activeDecks.lastIndex,
                        onOpen = { onOpenDeck(deck.id) },
                        onToggleCompleted = { onToggleDeckCompleted(deck) },
                        onEdit = { onEditDeck(deck) },
                        onDelete = { onDeleteDeck(deck) }
                    )
                }
            }

            if (completedDecks.isNotEmpty()) {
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
                            text = "ĐÃ HOÀN THÀNH (${completedDecks.size})",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        EditorialDivider(modifier = Modifier.weight(1f))
                    }
                }
                itemsIndexed(completedDecks, key = { _, d -> "done_${d.id}" }) { index, deck ->
                    DeckListRow(
                        deck = deck,
                        deckCards = cardsByDeck[deck.id].orEmpty(),
                        nowMillis = now,
                        showBottomDivider = index < completedDecks.lastIndex,
                        onOpen = { onOpenDeck(deck.id) },
                        onToggleCompleted = { onToggleDeckCompleted(deck) },
                        onEdit = { onEditDeck(deck) },
                        onDelete = { onDeleteDeck(deck) }
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(40.dp)) }
    }
}

@Composable
private fun DeckListRow(
    deck: VocabDeck,
    deckCards: List<Flashcard>,
    nowMillis: Long,
    showBottomDivider: Boolean,
    onOpen: () -> Unit,
    onToggleCompleted: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val dueCount = deckCards.count { it.isDue(nowMillis) }
    val accent = if (deck.isCompleted) MaterialTheme.colorScheme.secondary else accentColorForKey(deck.accentKey)

    EditorialListItem(
        onClick = onOpen,
        showBottomDivider = showBottomDivider,
        contentPadding = PaddingValues(vertical = 10.dp),
        modifier = Modifier.testTag("deck_card_${deck.id}")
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
                    .testTag("toggle_deck_done_${deck.id}")
            ) {
                Icon(
                    imageVector = if (deck.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = if (deck.isCompleted) "Bỏ đánh dấu đã học" else "Đánh dấu đã học xong",
                    tint = if (deck.isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(22.dp)
                )
            }
            SealStampBadge(
                character = deckCards.firstOrNull()?.hanzi?.take(1) ?: deck.title.take(1),
                accentColor = accent,
                size = 38.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = deck.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (deck.isCompleted) {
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
                    TagPill(text = deck.category)
                    TagPill(
                        text = "${deckCards.size} thẻ",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    if (deck.isCompleted) {
                        TagPill(
                            text = "Đã xong",
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.secondary
                        )
                    } else if (dueCount > 0) {
                        TagPill(
                            text = "$dueCount cần ôn",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary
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
                        imageVector = Icons.Filled.Edit,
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
                        imageVector = Icons.Filled.DeleteOutline,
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
private fun DeckDetailView(
    deck: VocabDeck,
    allDecks: List<VocabDeck>,
    cards: List<Flashcard>,
    ttsState: TtsUiState,
    onBack: () -> Unit,
    onSpeak: (String, String) -> Unit,
    onStopSpeak: () -> Unit,
    onStartSrs: () -> Unit,
    onStartQuiz: () -> Unit,
    onPracticeWriting: (Flashcard) -> Unit,
    onToggleDeckCompleted: () -> Unit,
    onEditDeck: () -> Unit,
    onDeleteDeck: () -> Unit,
    onAddCard: () -> Unit,
    onEditCard: (Flashcard) -> Unit,
    onDeleteCard: (Flashcard) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredCards = remember(cards, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) cards
        else cards.filter {
            it.hanzi.lowercase().contains(q) ||
                it.pinyin.lowercase().contains(q) ||
                it.meaning.lowercase().contains(q)
        }
    }
    val accent = accentColorForKey(deck.accentKey)
    val dueCount = remember(cards) { cards.count { it.isDue() } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(42.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = deck.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${deck.category} • ${cards.size} thẻ • $dueCount đến hạn",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onToggleDeckCompleted,
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("deck_detail_complete_tick")
                ) {
                    Icon(
                        imageVector = if (deck.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = if (deck.isCompleted) "Bỏ đánh dấu đã học" else "Đánh dấu đã học xong",
                        tint = if (deck.isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onEditDeck, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.cd_edit), modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onDeleteDeck, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = stringResource(R.string.cd_delete), modifier = Modifier.size(20.dp))
                }
            }
        }

        if (deck.description.isNotBlank()) {
            item {
                Text(
                    text = deck.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Compact single-row 3-action bar (fits neatly without label truncation)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onAddCard,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("add_card_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Thêm thẻ",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onStartSrs,
                    enabled = cards.isNotEmpty(),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("deck_start_srs_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Ôn SRS",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onStartQuiz,
                    enabled = cards.size >= 2 || (cards.isNotEmpty() && allDecks.size > 1),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag("deck_start_quiz_button")
                ) {
                    Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Quiz",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Search input
        if (cards.isNotEmpty()) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Tìm Hán tự, Pinyin hoặc nghĩa...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Xóa tìm kiếm")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (filteredCards.isEmpty()) {
            item {
                EmptyNotebookState(
                    title = if (cards.isEmpty()) "Bộ từ này chưa có thẻ nào" else "Không tìm thấy thẻ phù hợp",
                    subtitle = if (cards.isEmpty()) "Nhấn \"Thêm thẻ từ mới\" để tự nhập Hán tự, Pinyin, nghĩa tiếng Việt và câu ví dụ riêng." else "Thử tìm với từ khóa khác.",
                    primaryActionLabel = "Thêm thẻ từ mới",
                    onPrimaryAction = onAddCard
                )
            }
        } else {
            item { EditorialDivider() }

            itemsIndexed(filteredCards, key = { _, c -> c.id }) { index, card ->
                val isPlaying = ttsState.activeKey == "card_${card.id}"
                val nowMillis = System.currentTimeMillis()
                val statusText = when {
                    card.srsRepetitions == 0 -> "Thẻ mới"
                    card.isDue(nowMillis) -> "Cần ôn"
                    card.srsIntervalDays == 0 -> {
                        val hoursLeft = ((card.nextReviewAtMillis - nowMillis)
                            .coerceAtLeast(SrsEngine.HOUR_MILLIS) + SrsEngine.HOUR_MILLIS - 1) / SrsEngine.HOUR_MILLIS
                        "Ôn sau $hoursLeft giờ"
                    }
                    else -> "Ôn sau ${card.srsIntervalDays} ngày"
                }

                EditorialListItem(
                    showBottomDivider = index < filteredCards.lastIndex,
                    modifier = Modifier.testTag("flashcard_row_${card.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            SpeakButton(
                                isPlaying = isPlaying,
                                onClick = {
                                    if (isPlaying) onStopSpeak()
                                    else onSpeak(card.hanzi, "card_${card.id}")
                                }
                            )
                            PracticeWriteIconButton(
                                onClick = {
                                    onStopSpeak()
                                    onPracticeWriting(card)
                                },
                                modifier = Modifier.testTag("write_card_${card.id}")
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = card.hanzi,
                                fontFamily = HanziFontFamily,
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (card.pinyin.isNotBlank()) {
                                Text(
                                    text = card.pinyin,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = accent
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = card.meaning,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )

                            // Editorial example quote with left accent hairline (no card-inside-card)
                            if (card.exampleHanzi.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Min)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(2.5.dp)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(accent.copy(alpha = 0.55f))
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = card.exampleHanzi,
                                            fontFamily = HanziFontFamily,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        if (card.exampleMeaning.isNotBlank()) {
                                            Text(
                                                text = card.exampleMeaning,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            if (card.notes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Ghi chú: ${card.notes}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            TagPill(
                                text = statusText,
                                containerColor = if (card.isDue(nowMillis)) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = if (card.isDue(nowMillis)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                            )
                        }

                        Column {
                            IconButton(
                                onClick = { onEditCard(card) },
                                modifier = Modifier.size(42.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Edit,
                                    contentDescription = stringResource(R.string.cd_edit),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            IconButton(
                                onClick = { onDeleteCard(card) },
                                modifier = Modifier.size(42.dp)
                            ) {
                                Icon(
                                    Icons.Filled.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_delete),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(60.dp)) }
    }
}

@Composable
fun DeckEditorDialog(
    initial: VocabDeck?,
    onDismiss: () -> Unit,
    onSave: (title: String, desc: String, category: String, accentKey: String) -> Unit
) {
    var title by remember(initial) { mutableStateOf(initial?.title ?: "") }
    var description by remember(initial) { mutableStateOf(initial?.description ?: "") }
    var category by remember(initial) { mutableStateOf(initial?.category ?: "HSK 1") }
    var accentKey by remember(initial) { mutableStateOf(initial?.accentKey ?: DeckAccent.CINNABAR.key) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val quickCategories = listOf("HSK 1", "HSK 2", "HSK 3", "Giao tiếp", "Công việc", "Du lịch")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "Tạo bộ từ vựng mới" else "Chỉnh sửa bộ từ",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        if (it.length <= 80) title = it
                        errorText = null
                    },
                    label = { Text("Tên bộ từ *") },
                    placeholder = { Text("Ví dụ: HSK 1 - Chủ đề ăn uống") },
                    singleLine = true,
                    isError = errorText != null,
                    supportingText = errorText?.let { msg -> { Text(msg) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("deck_title_input")
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { if (it.length <= 40) category = it },
                    label = { Text("Nhóm / Giáo trình") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickCategories.forEach { preset ->
                        FilterChip(
                            selected = category == preset,
                            onClick = { category = preset },
                            label = { Text(preset) }
                        )
                    }
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { if (it.length <= 300) description = it },
                    label = { Text("Mô tả ngắn (tùy chọn)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Màu dấu triện phân loại", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DeckAccent.entries.forEach { accent ->
                        val color = accentColorForKey(accent.key)
                        val selected = accentKey == accent.key
                        Surface(
                            shape = CircleShape,
                            color = color,
                            border = if (selected) BorderStroke(3.dp, MaterialTheme.colorScheme.onSurface) else null,
                            modifier = Modifier
                                .size(34.dp)
                                .clickable { accentKey = accent.key }
                        ) {}
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().isEmpty()) {
                        errorText = "Vui lòng nhập tên bộ từ."
                    } else {
                        onSave(title.trim(), description.trim(), category.trim().ifEmpty { "Chung" }, accentKey)
                    }
                },
                modifier = Modifier.testTag("save_deck_button")
            ) {
                Text(if (initial == null) "Tạo bộ từ" else "Lưu thay đổi")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        }
    )
}

@Composable
fun FlashcardEditorDialog(
    initial: Flashcard?,
    defaultDeckId: String,
    allDecks: List<VocabDeck>,
    onDismiss: () -> Unit,
    onSave: (
        deckId: String,
        hanzi: String,
        pinyin: String,
        meaning: String,
        exampleHanzi: String,
        exampleMeaning: String,
        notes: String
    ) -> Unit
) {
    var selectedDeckId by remember(initial, defaultDeckId) { mutableStateOf(initial?.deckId ?: defaultDeckId) }
    var hanzi by remember(initial) { mutableStateOf(initial?.hanzi ?: "") }
    var pinyin by remember(initial) { mutableStateOf(initial?.pinyin ?: "") }
    var meaning by remember(initial) { mutableStateOf(initial?.meaning ?: "") }
    var exampleHanzi by remember(initial) { mutableStateOf(initial?.exampleHanzi ?: "") }
    var exampleMeaning by remember(initial) { mutableStateOf(initial?.exampleMeaning ?: "") }
    var notes by remember(initial) { mutableStateOf(initial?.notes ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "Thêm thẻ Flashcard" else "Chỉnh sửa thẻ",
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
                if (allDecks.size > 1) {
                    Text("Thuộc bộ từ:", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allDecks.forEach { d ->
                            FilterChip(
                                selected = selectedDeckId == d.id,
                                onClick = { selectedDeckId = d.id },
                                label = { Text(d.title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = hanzi,
                    onValueChange = {
                        if (it.length <= 120) hanzi = it
                        errorText = null
                    },
                    label = { Text("Chữ Hán (Hanzi) *") },
                    placeholder = { Text("Ví dụ: 谢谢") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_hanzi_input")
                )
                OutlinedTextField(
                    value = pinyin,
                    onValueChange = { if (it.length <= 200) pinyin = it },
                    label = { Text("Phiên âm Pinyin") },
                    placeholder = { Text("Ví dụ: xièxie") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_pinyin_input")
                )
                OutlinedTextField(
                    value = meaning,
                    onValueChange = {
                        if (it.length <= 300) meaning = it
                        errorText = null
                    },
                    label = { Text("Nghĩa tiếng Việt *") },
                    placeholder = { Text("Ví dụ: Cảm ơn") },
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_meaning_input")
                )
                OutlinedTextField(
                    value = exampleHanzi,
                    onValueChange = { if (it.length <= 300) exampleHanzi = it },
                    label = { Text("Câu ví dụ tiếng Trung (tùy chọn)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = exampleMeaning,
                    onValueChange = { if (it.length <= 300) exampleMeaning = it },
                    label = { Text("Dịch câu ví dụ (tùy chọn)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { if (it.length <= 500) notes = it },
                    label = { Text("Ghi chú / mẹo nhớ (tùy chọn)") },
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
                        hanzi.trim().isEmpty() -> errorText = "Vui lòng nhập chữ Hán."
                        meaning.trim().isEmpty() -> errorText = "Vui lòng nhập nghĩa tiếng Việt."
                        else -> onSave(
                            selectedDeckId,
                            hanzi.trim(),
                            pinyin.trim(),
                            meaning.trim(),
                            exampleHanzi.trim(),
                            exampleMeaning.trim(),
                            notes.trim()
                        )
                    }
                },
                modifier = Modifier.testTag("save_card_button")
            ) {
                Text(if (initial == null) "Thêm thẻ" else "Lưu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        }
    )
}
