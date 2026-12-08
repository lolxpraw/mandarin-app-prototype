package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.ChineseTtsManager
import com.example.data.local.StudyDatabase
import com.example.data.model.ThemeMode
import com.example.data.model.UiState
import com.example.data.repository.StudyRepository
import com.example.ui.screens.DecksScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HskImportDialog
import com.example.ui.screens.LessonsScreen
import com.example.ui.screens.ReviewMode
import com.example.ui.screens.ReviewScreen
import com.example.ui.screens.SettingsDialog
import com.example.ui.screens.WritingPracticeScreen
import com.example.ui.theme.HanziFontFamily
import com.example.ui.theme.SoHanNguTheme
import com.example.ui.viewmodel.StudyHubViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OfflineStudyApp()
        }
    }
}

private enum class AppTab(
    val routeId: String,
    val labelRes: Int,
    val filledIcon: ImageVector,
    val outlinedIcon: ImageVector
) {
    HOME("home", R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
    DECKS("decks", R.string.nav_decks, Icons.Filled.Style, Icons.Outlined.Style),
    LESSONS("lessons", R.string.nav_lessons, Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    WRITE("write", R.string.nav_write, Icons.Filled.Draw, Icons.Outlined.Draw),
    REVIEW("review", R.string.nav_review, Icons.Filled.School, Icons.Outlined.School)
}

@Composable
fun OfflineStudyApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val viewModel: StudyHubViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = StudyDatabase.getInstance(app)
                StudyHubViewModel(repository = StudyRepository(db))
            }
        }
    )

    val ttsManager = remember(context) { ChineseTtsManager(context) }
    val ttsState by ttsManager.state.collectAsStateWithLifecycle()
    DisposableEffect(ttsManager) {
        onDispose { ttsManager.shutdown() }
    }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val decksState by viewModel.decksState.collectAsStateWithLifecycle()
    val cardsState by viewModel.cardsState.collectAsStateWithLifecycle()
    val lessonsState by viewModel.lessonsState.collectAsStateWithLifecycle()
    val sentencesState by viewModel.sentencesState.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val importProgressText by viewModel.importProgressText.collectAsStateWithLifecycle()
    val reviewedTodayCount by viewModel.reviewedTodayCount.collectAsStateWithLifecycle()
    val writtenTodayCount by viewModel.writtenTodayCount.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val decks = (decksState as? UiState.Success)?.data.orEmpty()
    val cards = (cardsState as? UiState.Success)?.data.orEmpty()
    val lessons = (lessonsState as? UiState.Success)?.data.orEmpty()
    val sentences = (sentencesState as? UiState.Success)?.data.orEmpty()

    val systemDark = isSystemInDarkTheme()
    val isDarkTheme = when (ThemeMode.fromKey(profile?.themeMode ?: ThemeMode.SYSTEM.key)) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val defaultTtsRate = (profile?.ttsRate ?: 0.9).toFloat()
    LaunchedEffect(defaultTtsRate) {
        ttsManager.setRate(defaultTtsRate)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.snackbarMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Zero-permission Storage Access Framework launchers for JSON backup export & restore
    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val jsonResult = viewModel.buildBackupJson()
            jsonResult.onSuccess { json ->
                val writeOutcome = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(json.toByteArray(Charsets.UTF_8))
                            stream.flush()
                        } ?: error("Không thể mở file để lưu.")
                    }
                }
                writeOutcome.onSuccess {
                    viewModel.notifyMessage("Đã xuất file sao lưu JSON thành công!")
                }.onFailure { err ->
                    viewModel.notifyMessage(err.localizedMessage ?: "Không thể lưu file sao lưu.")
                }
            }.onFailure { err ->
                viewModel.notifyMessage(err.localizedMessage ?: "Không thể tạo dữ liệu sao lưu.")
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val readOutcome = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                        it.readText()
                    } ?: error("Không thể đọc file sao lưu đã chọn.")
                }
            }
            readOutcome.onSuccess { rawJson ->
                viewModel.restoreFromBackupJson(rawJson)
            }.onFailure { err ->
                viewModel.notifyMessage(err.localizedMessage ?: "Không thể mở file sao lưu.")
            }
        }
    }

    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var selectedDeckId by remember { mutableStateOf<String?>(null) }
    var selectedLessonId by remember { mutableStateOf<String?>(null) }
    var reviewInitialMode by remember { mutableStateOf(ReviewMode.SRS) }
    var reviewInitialDeckId by remember { mutableStateOf<String?>(null) }
    var writingTargetCardId by remember { mutableStateOf<String?>(null) }
    var writingTargetHanzi by remember { mutableStateOf<String?>(null) }
    var writingRequestNonce by remember { mutableIntStateOf(0) }
    var showCreateDeckModal by remember { mutableStateOf(false) }
    var showCreateLessonModal by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showCourseImportDialog by remember { mutableStateOf(false) }

    fun jumpToWritingCard(cardId: String) {
        ttsManager.stop()
        writingTargetCardId = cardId
        writingTargetHanzi = null
        writingRequestNonce += 1
        currentTab = AppTab.WRITE
    }

    fun jumpToWritingHanzi(hanzi: String) {
        ttsManager.stop()
        writingTargetCardId = null
        writingTargetHanzi = hanzi
        writingRequestNonce += 1
        currentTab = AppTab.WRITE
    }

    val isLoadingInitial = decksState is UiState.Loading ||
        cardsState is UiState.Loading ||
        lessonsState is UiState.Loading ||
        sentencesState is UiState.Loading

    val firstError = listOf(profileState, decksState, cardsState, lessonsState, sentencesState)
        .filterIsInstance<UiState.Error>()
        .firstOrNull()

    SoHanNguTheme(darkTheme = isDarkTheme) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    ttsManager.stop()
                                    currentTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.filledIcon else tab.outlinedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("nav_rail_${tab.routeId}")
                            )
                        }
                    }
                }

                val isDetailViewport = (currentTab == AppTab.DECKS && selectedDeckId != null) ||
                    (currentTab == AppTab.LESSONS && selectedLessonId != null)

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        if (!isDetailViewport) {
                            Surface(
                                color = MaterialTheme.colorScheme.background,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .statusBarsPadding()
                                            .height(44.dp)
                                            .padding(horizontal = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(7.dp),
                                                color = MaterialTheme.colorScheme.primary,
                                                border = BorderStroke(
                                                    0.8.dp,
                                                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.25f)
                                                ),
                                                modifier = Modifier.size(26.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = "文",
                                                        fontFamily = HanziFontFamily,
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onPrimary
                                                    )
                                                }
                                            }
                                            Text(
                                                text = stringResource(R.string.app_name),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            IconButton(
                                                onClick = { viewModel.cycleThemeMode(isDarkTheme) },
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .testTag("toggle_theme_button")
                                            ) {
                                                Icon(
                                                    imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                                    contentDescription = stringResource(R.string.cd_toggle_theme),
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { showSettingsDialog = true },
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .testTag("open_settings_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Settings,
                                                    contentDescription = stringResource(R.string.cd_settings),
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                    HorizontalDivider(
                                        thickness = 0.6.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    },
                    bottomBar = {
                        if (!useNavRail) {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    HorizontalDivider(
                                        thickness = 0.6.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .navigationBarsPadding()
                                            .height(58.dp)
                                            .padding(horizontal = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AppTab.entries.forEach { tab ->
                                            val selected = currentTab == tab
                                            val tint = if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                            Surface(
                                                onClick = {
                                                    ttsManager.stop()
                                                    currentTab = tab
                                                },
                                                color = if (selected) {
                                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                                } else {
                                                    MaterialTheme.colorScheme.surface
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(horizontal = 2.dp, vertical = 4.dp)
                                                    .testTag("nav_bar_${tab.routeId}")
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 5.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (selected) tab.filledIcon else tab.outlinedIcon,
                                                        contentDescription = stringResource(tab.labelRes),
                                                        tint = tint,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                    Text(
                                                        text = stringResource(tab.labelRes),
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontSize = 10.sp,
                                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                        ),
                                                        color = tint,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 720.dp)
                                .align(Alignment.TopCenter)
                        ) {
                            if (ttsState.statusMessage != null) {
                                Surface(
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = ttsState.statusMessage!!,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }

                            if (isBusy && !importProgressText.isNullOrBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Text(
                                            text = importProgressText!!,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }

                            if (firstError != null) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "Lỗi dữ liệu: ${firstError.message}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            if (isLoadingInitial) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                        Text(
                                            text = "Đang mở Sổ Hán Ngữ...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                when (currentTab) {
                                    AppTab.HOME -> HomeScreen(
                                        profile = profile,
                                        decks = decks,
                                        cards = cards,
                                        lessons = lessons,
                                        sentences = sentences,
                                        reviewedTodayCount = reviewedTodayCount,
                                        writtenTodayCount = writtenTodayCount,
                                        isBusy = isBusy,
                                        importProgressText = importProgressText,
                                        onStartSrs = { deckId ->
                                            reviewInitialMode = ReviewMode.SRS
                                            reviewInitialDeckId = deckId
                                            currentTab = AppTab.REVIEW
                                        },
                                        onStartQuiz = { deckId ->
                                            reviewInitialMode = ReviewMode.QUIZ
                                            reviewInitialDeckId = deckId
                                            currentTab = AppTab.REVIEW
                                        },
                                        onStartMatch = { deckId ->
                                            reviewInitialMode = ReviewMode.MATCH
                                            reviewInitialDeckId = deckId
                                            currentTab = AppTab.REVIEW
                                        },
                                        onOpenWriting = {
                                            currentTab = AppTab.WRITE
                                        },
                                        onOpenDeck = { deckId ->
                                            selectedDeckId = deckId
                                            currentTab = AppTab.DECKS
                                        },
                                        onOpenLesson = { lessonId ->
                                            selectedLessonId = lessonId
                                            currentTab = AppTab.LESSONS
                                        },
                                        onNavigateToDecks = {
                                            selectedDeckId = null
                                            currentTab = AppTab.DECKS
                                        },
                                        onNavigateToLessons = {
                                            selectedLessonId = null
                                            currentTab = AppTab.LESSONS
                                        },
                                        onCreateDeckClick = {
                                            selectedDeckId = null
                                            currentTab = AppTab.DECKS
                                            showCreateDeckModal = true
                                        },
                                        onCreateLessonClick = {
                                            selectedLessonId = null
                                            currentTab = AppTab.LESSONS
                                            showCreateLessonModal = true
                                        },
                                        onSeedStarterKit = { showCourseImportDialog = true }
                                    )

                                    AppTab.DECKS -> DecksScreen(
                                        decks = decks,
                                        cards = cards,
                                        selectedDeckId = selectedDeckId,
                                        ttsState = ttsState,
                                        onSelectDeck = { selectedDeckId = it },
                                        onSpeak = { text, key -> ttsManager.speak(text, key, defaultTtsRate) },
                                        onStopSpeak = { ttsManager.stop() },
                                        onStartSrs = { deckId ->
                                            reviewInitialMode = ReviewMode.SRS
                                            reviewInitialDeckId = deckId
                                            currentTab = AppTab.REVIEW
                                        },
                                        onStartQuiz = { deckId ->
                                            reviewInitialMode = ReviewMode.QUIZ
                                            reviewInitialDeckId = deckId
                                            currentTab = AppTab.REVIEW
                                        },
                                        onPracticeWriting = { card -> jumpToWritingCard(card.id) },
                                        onCreateDeck = { title, desc, cat, accent ->
                                            viewModel.createDeck(title, desc, cat, accent)
                                        },
                                        onUpdateDeck = { id, title, desc, cat, accent ->
                                            viewModel.updateDeck(id, title, desc, cat, accent)
                                        },
                                        onToggleDeckCompleted = { deck -> viewModel.toggleDeckCompleted(deck) },
                                        onDeleteDeck = { deck -> viewModel.deleteDeck(deck) },
                                        onCreateCard = { deckId, hanzi, pinyin, meaning, exH, exM, notes ->
                                            viewModel.createCard(deckId, hanzi, pinyin, meaning, exH, exM, notes)
                                        },
                                        onUpdateCard = { cardId, deckId, hanzi, pinyin, meaning, exH, exM, notes ->
                                            viewModel.updateCard(cardId, deckId, hanzi, pinyin, meaning, exH, exM, notes)
                                        },
                                        onDeleteCard = { viewModel.deleteCard(it) },
                                        onSeedStarterKit = { showCourseImportDialog = true },
                                        showCreateDeckExternally = showCreateDeckModal,
                                        onDismissExternalCreateDeck = { showCreateDeckModal = false }
                                    )

                                    AppTab.LESSONS -> LessonsScreen(
                                        lessons = lessons,
                                        sentences = sentences,
                                        decks = decks,
                                        selectedLessonId = selectedLessonId,
                                        ttsState = ttsState,
                                        defaultTtsRate = defaultTtsRate,
                                        onSelectLesson = { selectedLessonId = it },
                                        onSpeak = { text, key, rate -> ttsManager.speak(text, key, rate) },
                                        onPlayLessonSequence = { items, rate -> ttsManager.playSequence(items, rate) },
                                        onStopSpeak = { ttsManager.stop() },
                                        onPracticeWritingText = { hanzi -> jumpToWritingHanzi(hanzi) },
                                        onCreateLesson = { title, topic, level, summary ->
                                            viewModel.createLesson(title, topic, level, summary)
                                        },
                                        onUpdateLesson = { id, title, topic, level, summary ->
                                            viewModel.updateLesson(id, title, topic, level, summary)
                                        },
                                        onToggleLessonCompleted = { lesson -> viewModel.toggleLessonCompleted(lesson) },
                                        onAutoCompleteLesson = { lessonId -> viewModel.markLessonCompleted(lessonId) },
                                        onDeleteLesson = { lesson -> viewModel.deleteLesson(lesson) },
                                        onCreateSentence = { lessonId, order, speaker, hanzi, pinyin, meaning, note ->
                                            viewModel.createSentence(lessonId, order, speaker, hanzi, pinyin, meaning, note)
                                        },
                                        onUpdateSentence = { id, order, speaker, hanzi, pinyin, meaning, note ->
                                            viewModel.updateSentence(id, order, speaker, hanzi, pinyin, meaning, note)
                                        },
                                        onMoveSentence = { list, index, delta ->
                                            viewModel.moveSentence(list, index, delta)
                                        },
                                        onDeleteSentence = { viewModel.deleteSentence(it) },
                                        onSaveSentenceAsCard = { deckId, hanzi, pinyin, meaning, note ->
                                            viewModel.createCard(
                                                deckId = deckId,
                                                hanzi = hanzi,
                                                pinyin = pinyin,
                                                meaning = meaning,
                                                exampleHanzi = "",
                                                exampleMeaning = "",
                                                notes = note
                                            )
                                        },
                                        onSeedStarterKit = { showCourseImportDialog = true },
                                        showCreateLessonExternally = showCreateLessonModal,
                                        onDismissExternalCreateLesson = { showCreateLessonModal = false }
                                    )

                                    AppTab.WRITE -> WritingPracticeScreen(
                                        decks = decks,
                                        cards = cards,
                                        ttsState = ttsState,
                                        defaultTtsRate = defaultTtsRate,
                                        writtenTodayCount = writtenTodayCount,
                                        initialCardId = writingTargetCardId,
                                        initialHanzi = writingTargetHanzi,
                                        targetRequestNonce = writingRequestNonce,
                                        onSpeak = { text, key, rate -> ttsManager.speak(text, key, rate) },
                                        onStopSpeak = { ttsManager.stop() },
                                        onCharacterCompleted = { ch -> viewModel.recordCharacterWritten(ch) },
                                        onOpenCourseImport = { showCourseImportDialog = true }
                                    )

                                    AppTab.REVIEW -> ReviewScreen(
                                        decks = decks,
                                        cards = cards,
                                        profile = profile,
                                        ttsState = ttsState,
                                        initialMode = reviewInitialMode,
                                        initialDeckId = reviewInitialDeckId,
                                        onSpeak = { text, key, rate -> ttsManager.speak(text, key, rate) },
                                        onStopSpeak = { ttsManager.stop() },
                                        onSubmitSrs = { card, quality -> viewModel.submitSrsReview(card, quality) },
                                        onPracticeWriting = { card -> jumpToWritingCard(card.id) },
                                        onQuizCompleted = { viewModel.recordQuizCompletion() },
                                        onAutoCompleteDeck = { deckId -> viewModel.markDeckCompleted(deckId) },
                                        onMatchScoreRecorded = { score -> viewModel.recordMatchGameScore(score) },
                                        onNavigateToDecks = {
                                            selectedDeckId = null
                                            currentTab = AppTab.DECKS
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (showSettingsDialog) {
                SettingsDialog(
                    profile = profile,
                    isBusy = isBusy,
                    onDismiss = { showSettingsDialog = false },
                    onSavePreferences = { name, goal, rate, autoSpeak, showPinyin, themeMode ->
                        viewModel.updatePreferences(name, goal, rate, autoSpeak, showPinyin, themeMode)
                    },
                    onImportHskCourse = { showCourseImportDialog = true },
                    onExportBackupJson = {
                        val dateStamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                        exportBackupLauncher.launch("so_han_ngu_backup_$dateStamp.json")
                    },
                    onImportBackupJson = {
                        importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                    }
                )
            }

            if (showCourseImportDialog) {
                HskImportDialog(
                    decks = decks,
                    isBusy = isBusy,
                    importProgressText = importProgressText,
                    onSelectScope = { scopeChoice -> viewModel.importHskCourse(scopeChoice) },
                    onDismiss = { showCourseImportDialog = false }
                )
            }
        }
    }
}
