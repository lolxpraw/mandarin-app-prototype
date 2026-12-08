package com.example.data.model

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class ThemeMode(val key: String, val label: String) {
    SYSTEM("system", "Hệ thống"),
    LIGHT("light", "Sáng"),
    DARK("dark", "Tối");

    companion object {
        fun fromKey(raw: String): ThemeMode =
            entries.firstOrNull { it.key == raw } ?: SYSTEM
    }
}

enum class DeckAccent(val key: String, val label: String) {
    CINNABAR("cinnabar", "Đỏ chu sa"),
    JADE("jade", "Ngọc trúc"),
    OCHRE("ochre", "Vàng đồng"),
    INDIGO("indigo", "Chàm mực"),
    PLUM("plum", "Tím mận");

    companion object {
        fun fromKey(raw: String): DeckAccent =
            entries.firstOrNull { it.key == raw } ?: CINNABAR
    }
}

data class UserProfile(
    val id: String = "local_user",
    val displayName: String = "Người học tiếng Trung",
    val dailyGoal: Int = 20,
    val ttsRate: Double = 0.9,
    val autoSpeakOnFlip: Boolean = true,
    val showPinyinOnFront: Boolean = false,
    val themeMode: String = ThemeMode.SYSTEM.key,
    val streakDays: Int = 0,
    val lastStudyDate: String = "",
    val writtenTotalCount: Int = 0,
    val bestMatchScore: Int = 0,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

data class VocabDeck(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "Chung",
    val accentKey: String = DeckAccent.CINNABAR.key,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long = 0L,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

data class Flashcard(
    val id: String = "",
    val deckId: String = "",
    val hanzi: String = "",
    val pinyin: String = "",
    val meaning: String = "",
    val exampleHanzi: String = "",
    val exampleMeaning: String = "",
    val notes: String = "",
    val srsRepetitions: Int = 0,
    val srsIntervalDays: Int = 0,
    val srsEaseFactor: Double = 2.5,
    val nextReviewAtMillis: Long = 0L,
    val lastReviewedAtMillis: Long = 0L,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
) {
    fun isDue(nowMillis: Long = System.currentTimeMillis()): Boolean =
        nextReviewAtMillis <= nowMillis
}

data class TopicLesson(
    val id: String = "",
    val title: String = "",
    val topic: String = "Giao tiếp",
    val level: String = "HSK 1",
    val summary: String = "",
    val isCompleted: Boolean = false,
    val completedAtMillis: Long = 0L,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

data class LessonSentence(
    val id: String = "",
    val lessonId: String = "",
    val orderIndex: Int = 0,
    val speaker: String = "",
    val hanzi: String = "",
    val pinyin: String = "",
    val meaning: String = "",
    val note: String = "",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)
