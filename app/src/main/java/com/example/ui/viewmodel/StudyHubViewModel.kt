package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Flashcard
import com.example.data.model.LessonSentence
import com.example.data.model.ThemeMode
import com.example.data.model.TopicLesson
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.VocabDeck
import com.example.data.repository.StudyRepository
import com.example.data.seed.HskCourseScope
import com.example.domain.SrsEngine
import com.example.domain.SrsQuality
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudyHubViewModel(
    private val repository: StudyRepository
) : ViewModel() {

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _importProgressText = MutableStateFlow<String?>(null)
    val importProgressText: StateFlow<String?> = _importProgressText.asStateFlow()

    private val _reviewedTodayCount = MutableStateFlow(0)
    val reviewedTodayCount: StateFlow<Int> = _reviewedTodayCount.asStateFlow()

    private val _writtenTodayCount = MutableStateFlow(0)
    val writtenTodayCount: StateFlow<Int> = _writtenTodayCount.asStateFlow()

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile().toUiStateFlow("hồ sơ")

    val decksState: StateFlow<UiState<List<VocabDeck>>> =
        repository.observeDecks().toUiStateFlow("bộ từ vựng")

    val cardsState: StateFlow<UiState<List<Flashcard>>> =
        repository.observeCards().toUiStateFlow("thẻ từ")

    val lessonsState: StateFlow<UiState<List<TopicLesson>>> =
        repository.observeLessons().toUiStateFlow("bài học")

    val sentencesState: StateFlow<UiState<List<LessonSentence>>> =
        repository.observeSentences().toUiStateFlow("mẫu câu")

    init {
        viewModelScope.launch {
            repository.ensureLocalProfile()
        }
    }

    private fun <T> Flow<T>.toUiStateFlow(label: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing $label", error)
                emit(UiState.Error(error.localizedMessage ?: "Không thể tải dữ liệu $label."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private fun emitToast(message: String) {
        _snackbarMessages.tryEmit(message)
    }

    // --- Jiang Liping HSK 1 & 2 Standard Course Importer ---

    fun importHskCourse(scope: HskCourseScope) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            _importProgressText.value = "Đang nạp ${scope.label} vào máy..."
            val result = repository.seedHskCourse(scope)
            _isBusy.value = false
            _importProgressText.value = null
            result.onSuccess { summary ->
                if (summary.cardsAdded == 0 && summary.decksAdded == 0 && summary.lessonsAdded == 0 && summary.sentencesAdded == 0) {
                    emitToast("Máy của bạn đã có đầy đủ ${scope.label}.")
                } else {
                    emitToast(
                        "Đã nạp ${scope.label}: +${summary.decksAdded} bộ từ, +${summary.cardsAdded} thẻ, +${summary.lessonsAdded} bài hội thoại."
                    )
                }
            }.onFailure { err ->
                emitToast(err.localizedMessage ?: "Không thể nạp giáo trình ${scope.label}.")
            }
        }
    }

    // --- JSON Backup Export & Restore ---

    suspend fun buildBackupJson(): Result<String> = repository.exportBackupJson()

    fun restoreFromBackupJson(rawJson: String) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            _importProgressText.value = "Đang khôi phục dữ liệu từ file sao lưu..."
            val result = repository.importBackupJson(rawJson)
            _isBusy.value = false
            _importProgressText.value = null
            result.onSuccess { summary ->
                if (summary.decksAdded == 0 && summary.cardsAdded == 0 && summary.lessonsAdded == 0) {
                    emitToast("File sao lưu không có mục mới nào (toàn bộ dữ liệu đã tồn tại).")
                } else {
                    emitToast(
                        "Khôi phục thành công: +${summary.decksAdded} bộ từ, +${summary.cardsAdded} thẻ, +${summary.lessonsAdded} bài học."
                    )
                }
            }.onFailure { err ->
                emitToast(err.localizedMessage ?: "File sao lưu không hợp lệ hoặc bị lỗi.")
            }
        }
    }

    fun notifyMessage(message: String) {
        emitToast(message)
    }

    // --- Preferences & Theme ---

    fun updatePreferences(
        displayName: String,
        dailyGoal: Int,
        ttsRate: Double,
        autoSpeakOnFlip: Boolean,
        showPinyinOnFront: Boolean,
        themeMode: ThemeMode
    ) {
        viewModelScope.launch {
            repository.updatePreferences(
                displayName = displayName,
                dailyGoal = dailyGoal,
                ttsRate = ttsRate,
                autoSpeakOnFlip = autoSpeakOnFlip,
                showPinyinOnFront = showPinyinOnFront,
                themeMode = themeMode
            ).onSuccess {
                emitToast("Đã lưu cài đặt học tập.")
            }.onFailure { err ->
                emitToast(err.localizedMessage ?: "Lưu cài đặt thất bại.")
            }
        }
    }

    fun cycleThemeMode(currentIsDark: Boolean) {
        val next = if (currentIsDark) ThemeMode.LIGHT else ThemeMode.DARK
        viewModelScope.launch {
            repository.updateThemeMode(next)
        }
    }

    // --- Writing Practice ---

    fun recordCharacterWritten(character: String) {
        _writtenTodayCount.value += 1
        viewModelScope.launch {
            repository.recordStudyActivity(incrementWritten = true)
        }
        emitToast("Đã hoàn thành nét chữ \"$character\"!")
    }

    // --- Deck CRUD ---

    fun createDeck(
        title: String,
        description: String,
        category: String,
        accentKey: String,
        onCreated: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.createDeck(title, description, category, accentKey)
                .onSuccess { newId ->
                    emitToast("Đã tạo bộ từ \"$title\".")
                    onCreated(newId)
                }
                .onFailure { err ->
                    emitToast(err.localizedMessage ?: "Không thể tạo bộ từ.")
                }
        }
    }

    fun updateDeck(
        deckId: String,
        title: String,
        description: String,
        category: String,
        accentKey: String
    ) {
        viewModelScope.launch {
            repository.updateDeck(deckId, title, description, category, accentKey)
                .onSuccess { emitToast("Đã cập nhật bộ từ.") }
                .onFailure { err -> emitToast(err.localizedMessage ?: "Cập nhật bộ từ thất bại.") }
        }
    }

    fun toggleDeckCompleted(deck: VocabDeck) {
        val nextCompleted = !deck.isCompleted
        viewModelScope.launch {
            repository.setDeckCompleted(deck.id, nextCompleted)
                .onSuccess {
                    emitToast(
                        if (nextCompleted) "Đã đánh dấu hoàn thành \"${deck.title}\"."
                        else "Đã đưa \"${deck.title}\" về danh sách đang học."
                    )
                }
                .onFailure { err -> emitToast(err.localizedMessage ?: "Không thể cập nhật trạng thái bộ từ.") }
        }
    }

    fun markDeckCompleted(deckId: String) {
        val currentDecks = (decksState.value as? UiState.Success)?.data.orEmpty()
        val target = currentDecks.firstOrNull { it.id == deckId } ?: return
        if (target.isCompleted) return
        viewModelScope.launch {
            repository.setDeckCompleted(deckId, true)
                .onSuccess { emitToast("Đã hoàn thành bộ từ \"${target.title}\"!") }
        }
    }

    fun deleteDeck(deck: VocabDeck, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteDeck(deck.id)
                .onSuccess {
                    emitToast("Đã xóa bộ từ \"${deck.title}\".")
                    onDeleted()
                }
                .onFailure { err -> emitToast(err.localizedMessage ?: "Xóa bộ từ thất bại.") }
        }
    }

    // --- Flashcard CRUD & SRS ---

    fun createCard(
        deckId: String,
        hanzi: String,
        pinyin: String,
        meaning: String,
        exampleHanzi: String,
        exampleMeaning: String,
        notes: String
    ) {
        viewModelScope.launch {
            repository.createCard(
                deckId = deckId,
                hanzi = hanzi,
                pinyin = pinyin,
                meaning = meaning,
                exampleHanzi = exampleHanzi,
                exampleMeaning = exampleMeaning,
                notes = notes
            ).onSuccess {
                emitToast("Đã thêm thẻ \"$hanzi\".")
            }.onFailure { err ->
                emitToast(err.localizedMessage ?: "Thêm thẻ thất bại.")
            }
        }
    }

    fun updateCard(
        cardId: String,
        deckId: String,
        hanzi: String,
        pinyin: String,
        meaning: String,
        exampleHanzi: String,
        exampleMeaning: String,
        notes: String
    ) {
        viewModelScope.launch {
            repository.updateCard(
                cardId = cardId,
                deckId = deckId,
                hanzi = hanzi,
                pinyin = pinyin,
                meaning = meaning,
                exampleHanzi = exampleHanzi,
                exampleMeaning = exampleMeaning,
                notes = notes
            ).onSuccess {
                emitToast("Đã cập nhật thẻ từ.")
            }.onFailure { err ->
                emitToast(err.localizedMessage ?: "Cập nhật thẻ thất bại.")
            }
        }
    }

    fun deleteCard(card: Flashcard) {
        viewModelScope.launch {
            repository.deleteCard(card.id)
                .onSuccess { emitToast("Đã xóa thẻ \"${card.hanzi}\".") }
                .onFailure { err -> emitToast(err.localizedMessage ?: "Xóa thẻ thất bại.") }
        }
    }

    fun submitSrsReview(card: Flashcard, quality: SrsQuality) {
        val result = SrsEngine.evaluate(card, quality)
        viewModelScope.launch {
            repository.applySrsReview(card.id, result)
                .onSuccess {
                    _reviewedTodayCount.value += 1
                    repository.recordStudyActivity()
                }
                .onFailure { err ->
                    emitToast(err.localizedMessage ?: "Không thể lưu tiến độ ôn tập.")
                }
        }
    }

    fun recordQuizCompletion() {
        viewModelScope.launch {
            repository.recordStudyActivity()
        }
    }

    fun recordMatchGameScore(score: Int) {
        viewModelScope.launch {
            repository.recordMatchGameScore(score)
                .onSuccess { isNewBest ->
                    if (isNewBest && score > 0) {
                        emitToast("Kỷ lục mới Nối chữ 1 phút: $score điểm!")
                    }
                }
        }
    }

    // --- Lesson & Sentence CRUD ---

    fun createLesson(
        title: String,
        topic: String,
        level: String,
        summary: String,
        onCreated: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.createLesson(title, topic, level, summary)
                .onSuccess { id ->
                    emitToast("Đã tạo bài học \"$title\".")
                    onCreated(id)
                }
                .onFailure { err -> emitToast(err.localizedMessage ?: "Không thể tạo bài học.") }
        }
    }

    fun updateLesson(
        lessonId: String,
        title: String,
        topic: String,
        level: String,
        summary: String
    ) {
        viewModelScope.launch {
            repository.updateLesson(lessonId, title, topic, level, summary)
                .onSuccess { emitToast("Đã cập nhật bài học.") }
                .onFailure { err -> emitToast(err.localizedMessage ?: "Cập nhật bài học thất bại.") }
        }
    }

    fun toggleLessonCompleted(lesson: TopicLesson) {
        val nextCompleted = !lesson.isCompleted
        viewModelScope.launch {
            repository.setLessonCompleted(lesson.id, nextCompleted)
                .onSuccess {
                    emitToast(
                        if (nextCompleted) "Đã đánh dấu hoàn thành \"${lesson.title}\"."
                        else "Đã đưa \"${lesson.title}\" về danh sách đang học."
                    )
                }
                .onFailure { err -> emitToast(err.localizedMessage ?: "Không thể cập nhật trạng thái bài học.") }
        }
    }

    fun markLessonCompleted(lessonId: String) {
        val currentLessons = (lessonsState.value as? UiState.Success)?.data.orEmpty()
        val target = currentLessons.firstOrNull { it.id == lessonId } ?: return
        if (target.isCompleted) return
        viewModelScope.launch {
            repository.setLessonCompleted(lessonId, true)
                .onSuccess { emitToast("Đã hoàn thành bài học \"${target.title}\"!") }
        }
    }

    fun deleteLesson(lesson: TopicLesson, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteLesson(lesson.id)
                .onSuccess {
                    emitToast("Đã xóa bài học \"${lesson.title}\".")
                    onDeleted()
                }
                .onFailure { err -> emitToast(err.localizedMessage ?: "Xóa bài học thất bại.") }
        }
    }

    fun createSentence(
        lessonId: String,
        orderIndex: Int,
        speaker: String,
        hanzi: String,
        pinyin: String,
        meaning: String,
        note: String
    ) {
        viewModelScope.launch {
            repository.createSentence(
                lessonId = lessonId,
                orderIndex = orderIndex,
                speaker = speaker,
                hanzi = hanzi,
                pinyin = pinyin,
                meaning = meaning,
                note = note
            ).onSuccess {
                emitToast("Đã thêm mẫu câu mới.")
            }.onFailure { err ->
                emitToast(err.localizedMessage ?: "Thêm mẫu câu thất bại.")
            }
        }
    }

    fun updateSentence(
        sentenceId: String,
        orderIndex: Int,
        speaker: String,
        hanzi: String,
        pinyin: String,
        meaning: String,
        note: String
    ) {
        viewModelScope.launch {
            repository.updateSentence(
                sentenceId = sentenceId,
                orderIndex = orderIndex,
                speaker = speaker,
                hanzi = hanzi,
                pinyin = pinyin,
                meaning = meaning,
                note = note
            ).onSuccess {
                emitToast("Đã cập nhật mẫu câu.")
            }.onFailure { err ->
                emitToast(err.localizedMessage ?: "Cập nhật mẫu câu thất bại.")
            }
        }
    }

    fun moveSentence(sentences: List<LessonSentence>, index: Int, delta: Int) {
        val targetIndex = index + delta
        if (index !in sentences.indices || targetIndex !in sentences.indices) return
        val first = sentences[index]
        val second = sentences[targetIndex]
        viewModelScope.launch {
            repository.swapSentenceOrder(
                firstId = first.id,
                firstNewOrder = targetIndex,
                secondId = second.id,
                secondNewOrder = index
            ).onFailure { err ->
                emitToast(err.localizedMessage ?: "Đổi thứ tự câu thất bại.")
            }
        }
    }

    fun deleteSentence(sentence: LessonSentence) {
        viewModelScope.launch {
            repository.deleteSentence(sentence.id)
                .onSuccess { emitToast("Đã xóa mẫu câu.") }
                .onFailure { err -> emitToast(err.localizedMessage ?: "Xóa mẫu câu thất bại.") }
        }
    }

    companion object {
        private const val TAG = "StudyHubVM"
        private const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
