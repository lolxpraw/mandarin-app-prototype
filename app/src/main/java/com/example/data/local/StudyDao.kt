package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {

    // --- Profile ---

    @Query("SELECT * FROM user_profile WHERE id = :id LIMIT 1")
    fun observeProfile(id: String = UserProfileEntity.LOCAL_USER_ID): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = :id LIMIT 1")
    suspend fun getProfileOnce(id: String = UserProfileEntity.LOCAL_USER_ID): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    // --- Decks ---

    @Query("SELECT * FROM vocab_decks")
    fun observeDecks(): Flow<List<VocabDeckEntity>>

    @Query("SELECT * FROM vocab_decks")
    suspend fun getDecksOnce(): List<VocabDeckEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeck(deck: VocabDeckEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDecks(decks: List<VocabDeckEntity>)

    @Query("UPDATE vocab_decks SET title = :title, description = :description, category = :category, accentKey = :accentKey, updatedAtMillis = :updatedAt WHERE id = :deckId")
    suspend fun updateDeck(
        deckId: String,
        title: String,
        description: String,
        category: String,
        accentKey: String,
        updatedAt: Long
    )

    @Query("UPDATE vocab_decks SET isCompleted = :isCompleted, completedAtMillis = :completedAt, updatedAtMillis = :updatedAt WHERE id = :deckId")
    suspend fun updateDeckCompleted(
        deckId: String,
        isCompleted: Boolean,
        completedAt: Long,
        updatedAt: Long
    )

    @Query("DELETE FROM vocab_decks WHERE id = :deckId")
    suspend fun deleteDeckById(deckId: String)

    // --- Flashcards ---

    @Query("SELECT * FROM flashcards ORDER BY createdAtMillis DESC")
    fun observeCards(): Flow<List<FlashcardEntity>>

    @Query("SELECT * FROM flashcards")
    suspend fun getCardsOnce(): List<FlashcardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: FlashcardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCards(cards: List<FlashcardEntity>)

    @Query(
        "UPDATE flashcards SET deckId = :deckId, hanzi = :hanzi, pinyin = :pinyin, meaning = :meaning, " +
            "exampleHanzi = :exampleHanzi, exampleMeaning = :exampleMeaning, notes = :notes, updatedAtMillis = :updatedAt WHERE id = :cardId"
    )
    suspend fun updateCard(
        cardId: String,
        deckId: String,
        hanzi: String,
        pinyin: String,
        meaning: String,
        exampleHanzi: String,
        exampleMeaning: String,
        notes: String,
        updatedAt: Long
    )

    @Query(
        "UPDATE flashcards SET srsRepetitions = :repetitions, srsIntervalDays = :intervalDays, " +
            "srsEaseFactor = :easeFactor, nextReviewAtMillis = :nextReviewAtMillis, " +
            "lastReviewedAtMillis = :reviewedAt, updatedAtMillis = :reviewedAt WHERE id = :cardId"
    )
    suspend fun updateCardSrs(
        cardId: String,
        repetitions: Int,
        intervalDays: Int,
        easeFactor: Double,
        nextReviewAtMillis: Long,
        reviewedAt: Long
    )

    @Query("DELETE FROM flashcards WHERE id = :cardId")
    suspend fun deleteCardById(cardId: String)

    // --- Lessons ---

    @Query("SELECT * FROM topic_lessons")
    fun observeLessons(): Flow<List<TopicLessonEntity>>

    @Query("SELECT * FROM topic_lessons")
    suspend fun getLessonsOnce(): List<TopicLessonEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLesson(lesson: TopicLessonEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(lessons: List<TopicLessonEntity>)

    @Query("UPDATE topic_lessons SET title = :title, topic = :topic, level = :level, summary = :summary, updatedAtMillis = :updatedAt WHERE id = :lessonId")
    suspend fun updateLesson(
        lessonId: String,
        title: String,
        topic: String,
        level: String,
        summary: String,
        updatedAt: Long
    )

    @Query("UPDATE topic_lessons SET isCompleted = :isCompleted, completedAtMillis = :completedAt, updatedAtMillis = :updatedAt WHERE id = :lessonId")
    suspend fun updateLessonCompleted(
        lessonId: String,
        isCompleted: Boolean,
        completedAt: Long,
        updatedAt: Long
    )

    @Query("DELETE FROM topic_lessons WHERE id = :lessonId")
    suspend fun deleteLessonById(lessonId: String)

    // --- Sentences ---

    @Query("SELECT * FROM lesson_sentences ORDER BY orderIndex ASC, createdAtMillis ASC")
    fun observeSentences(): Flow<List<LessonSentenceEntity>>

    @Query("SELECT * FROM lesson_sentences")
    suspend fun getSentencesOnce(): List<LessonSentenceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSentence(sentence: LessonSentenceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSentences(sentences: List<LessonSentenceEntity>)

    @Query(
        "UPDATE lesson_sentences SET orderIndex = :orderIndex, speaker = :speaker, hanzi = :hanzi, " +
            "pinyin = :pinyin, meaning = :meaning, note = :note, updatedAtMillis = :updatedAt WHERE id = :sentenceId"
    )
    suspend fun updateSentence(
        sentenceId: String,
        orderIndex: Int,
        speaker: String,
        hanzi: String,
        pinyin: String,
        meaning: String,
        note: String,
        updatedAt: Long
    )

    @Query("UPDATE lesson_sentences SET orderIndex = :orderIndex, updatedAtMillis = :updatedAt WHERE id = :sentenceId")
    suspend fun updateSentenceOrder(sentenceId: String, orderIndex: Int, updatedAt: Long)

    @Query("DELETE FROM lesson_sentences WHERE id = :sentenceId")
    suspend fun deleteSentenceById(sentenceId: String)

    @Update
    suspend fun updateProfile(profile: UserProfileEntity)
}
