package com.example

import com.example.data.local.FlashcardEntity
import com.example.data.local.LessonSentenceEntity
import com.example.data.local.TopicLessonEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.VocabDeckEntity
import com.example.data.model.DeckAccent
import com.example.data.model.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Test

class OfflineModelMappingTest {

    @Test
    fun themeModeAndDeckAccentRoundTripAndFallbackSafely() {
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromKey("system"))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromKey("light"))
        assertEquals(ThemeMode.DARK, ThemeMode.fromKey("dark"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromKey("unknown_value"))

        assertEquals(DeckAccent.JADE, DeckAccent.fromKey("jade"))
        assertEquals(DeckAccent.CINNABAR, DeckAccent.fromKey("invalid"))
    }

    @Test
    fun roomEntitiesMapCleanlyToDomainModels() {
        val profile = UserProfileEntity(
            id = UserProfileEntity.LOCAL_USER_ID,
            displayName = "Minh Anh",
            dailyGoal = 25,
            ttsRate = 0.85,
            autoSpeakOnFlip = false,
            showPinyinOnFront = true,
            themeMode = ThemeMode.DARK.key,
            streakDays = 5,
            lastStudyDate = "2026-12-07",
            writtenTotalCount = 18,
            bestMatchScore = 140,
            createdAtMillis = 1000L,
            updatedAtMillis = 2000L
        ).toModel()

        assertEquals("Minh Anh", profile.displayName)
        assertEquals(25, profile.dailyGoal)
        assertEquals(ThemeMode.DARK.key, profile.themeMode)
        assertEquals(18, profile.writtenTotalCount)
        assertEquals(140, profile.bestMatchScore)

        val deck = VocabDeckEntity(
            id = "d1",
            title = "HSK 1 • Bài 01",
            description = "Xin chào",
            category = "HSK 1",
            accentKey = "jade",
            isCompleted = true,
            completedAtMillis = 5000L,
            createdAtMillis = 10L,
            updatedAtMillis = 20L
        ).toModel()
        assertEquals("HSK 1 • Bài 01", deck.title)
        assertEquals("jade", deck.accentKey)
        assertEquals(true, deck.isCompleted)
        assertEquals(5000L, deck.completedAtMillis)

        val card = FlashcardEntity(
            id = "c1",
            deckId = "d1",
            hanzi = "你好",
            pinyin = "nǐ hǎo",
            meaning = "Xin chào",
            exampleHanzi = "你好！",
            exampleMeaning = "Xin chào!",
            notes = "",
            srsRepetitions = 2,
            srsIntervalDays = 6,
            srsEaseFactor = 2.6,
            nextReviewAtMillis = 999L,
            lastReviewedAtMillis = 555L,
            createdAtMillis = 10L,
            updatedAtMillis = 20L
        ).toModel()
        assertEquals("你好", card.hanzi)
        assertEquals(6, card.srsIntervalDays)
        assertEquals(999L, card.nextReviewAtMillis)

        val lesson = TopicLessonEntity(
            id = "l1",
            title = "HSK 1 • Bài 01",
            topic = "Giao tiếp",
            level = "HSK 1",
            summary = "Chào hỏi",
            isCompleted = true,
            completedAtMillis = 8000L,
            createdAtMillis = 10L,
            updatedAtMillis = 20L
        ).toModel()
        assertEquals("HSK 1", lesson.level)
        assertEquals(true, lesson.isCompleted)
        assertEquals(8000L, lesson.completedAtMillis)

        val sentence = LessonSentenceEntity(
            id = "s1",
            lessonId = "l1",
            orderIndex = 0,
            speaker = "A",
            hanzi = "你好！",
            pinyin = "Nǐ hǎo!",
            meaning = "Xin chào!",
            note = "",
            createdAtMillis = 10L,
            updatedAtMillis = 20L
        ).toModel()
        assertEquals("你好！", sentence.hanzi)
    }
}
