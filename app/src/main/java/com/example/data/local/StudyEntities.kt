package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.Flashcard
import com.example.data.model.LessonSentence
import com.example.data.model.ThemeMode
import com.example.data.model.TopicLesson
import com.example.data.model.UserProfile
import com.example.data.model.VocabDeck

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: String = LOCAL_USER_ID,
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
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    fun toModel(): UserProfile = UserProfile(
        id = id,
        displayName = displayName,
        dailyGoal = dailyGoal,
        ttsRate = ttsRate,
        autoSpeakOnFlip = autoSpeakOnFlip,
        showPinyinOnFront = showPinyinOnFront,
        themeMode = themeMode,
        streakDays = streakDays,
        lastStudyDate = lastStudyDate,
        writtenTotalCount = writtenTotalCount,
        bestMatchScore = bestMatchScore,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )

    companion object {
        const val LOCAL_USER_ID = "local_user"
    }
}

@Entity(tableName = "vocab_decks")
data class VocabDeckEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val accentKey: String,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long = 0L,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
) {
    fun toModel(): VocabDeck = VocabDeck(
        id = id,
        title = title,
        description = description,
        category = category,
        accentKey = accentKey,
        isCompleted = isCompleted,
        completedAtMillis = completedAtMillis,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )
}

@Entity(
    tableName = "flashcards",
    foreignKeys = [
        ForeignKey(
            entity = VocabDeckEntity::class,
            parentColumns = ["id"],
            childColumns = ["deckId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("deckId")]
)
data class FlashcardEntity(
    @PrimaryKey val id: String,
    val deckId: String,
    val hanzi: String,
    val pinyin: String,
    val meaning: String,
    val exampleHanzi: String,
    val exampleMeaning: String,
    val notes: String,
    val srsRepetitions: Int,
    val srsIntervalDays: Int,
    val srsEaseFactor: Double,
    val nextReviewAtMillis: Long,
    val lastReviewedAtMillis: Long,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
) {
    fun toModel(): Flashcard = Flashcard(
        id = id,
        deckId = deckId,
        hanzi = hanzi,
        pinyin = pinyin,
        meaning = meaning,
        exampleHanzi = exampleHanzi,
        exampleMeaning = exampleMeaning,
        notes = notes,
        srsRepetitions = srsRepetitions,
        srsIntervalDays = srsIntervalDays,
        srsEaseFactor = srsEaseFactor,
        nextReviewAtMillis = nextReviewAtMillis,
        lastReviewedAtMillis = lastReviewedAtMillis,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )
}

@Entity(tableName = "topic_lessons")
data class TopicLessonEntity(
    @PrimaryKey val id: String,
    val title: String,
    val topic: String,
    val level: String,
    val summary: String,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long = 0L,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
) {
    fun toModel(): TopicLesson = TopicLesson(
        id = id,
        title = title,
        topic = topic,
        level = level,
        summary = summary,
        isCompleted = isCompleted,
        completedAtMillis = completedAtMillis,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )
}

@Entity(
    tableName = "lesson_sentences",
    foreignKeys = [
        ForeignKey(
            entity = TopicLessonEntity::class,
            parentColumns = ["id"],
            childColumns = ["lessonId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("lessonId")]
)
data class LessonSentenceEntity(
    @PrimaryKey val id: String,
    val lessonId: String,
    val orderIndex: Int,
    val speaker: String,
    val hanzi: String,
    val pinyin: String,
    val meaning: String,
    val note: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
) {
    fun toModel(): LessonSentence = LessonSentence(
        id = id,
        lessonId = lessonId,
        orderIndex = orderIndex,
        speaker = speaker,
        hanzi = hanzi,
        pinyin = pinyin,
        meaning = meaning,
        note = note,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )
}
