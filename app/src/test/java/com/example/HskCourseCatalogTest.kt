package com.example

import com.example.data.seed.HskCourseCatalog
import com.example.data.seed.HskCourseScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HskCourseCatalogTest {

    @Test
    fun catalogHasExact15Hsk1And15Hsk2LessonsAndDecks() {
        assertEquals(15, HskCourseCatalog.hsk1Decks.size)
        assertEquals(15, HskCourseCatalog.hsk1Lessons.size)
        assertEquals(15, HskCourseCatalog.hsk2Decks.size)
        assertEquals(15, HskCourseCatalog.hsk2Lessons.size)
        assertEquals(30, HskCourseCatalog.decksFor(HskCourseScope.BOTH).size)
        assertEquals(30, HskCourseCatalog.lessonsFor(HskCourseScope.BOTH).size)
        assertTrue("HSK 1 should have at least 140 words", HskCourseCatalog.hsk1WordCount >= 140)
        assertTrue("HSK 2 should have at least 140 words", HskCourseCatalog.hsk2WordCount >= 140)
    }

    @Test
    fun allCatalogFieldsRespectFirestoreSecurityRuleBounds() {
        val allDecks = HskCourseCatalog.decksFor(HskCourseScope.BOTH)
        assertEquals("Deck titles must be unique", allDecks.size, allDecks.map { it.title }.toSet().size)

        allDecks.forEach { deck ->
            assertTrue("Deck title <= 80: ${deck.title}", deck.title.isNotBlank() && deck.title.length <= 80)
            assertTrue("Deck desc <= 300: ${deck.title}", deck.description.length <= 300)
            assertTrue("Deck category <= 40: ${deck.title}", deck.category.isNotBlank() && deck.category.length <= 40)
            assertTrue("Deck must have cards: ${deck.title}", deck.cards.isNotEmpty())
            deck.cards.forEach { card ->
                assertTrue("Hanzi <= 120", card.hanzi.isNotBlank() && card.hanzi.length <= 120)
                assertTrue("Pinyin <= 200", card.pinyin.length <= 200)
                assertTrue("Meaning <= 300", card.meaning.isNotBlank() && card.meaning.length <= 300)
                assertTrue("ExHanzi <= 300", card.exampleHanzi.length <= 300)
                assertTrue("ExMeaning <= 300", card.exampleMeaning.length <= 300)
                assertTrue("Notes <= 500", card.notes.length <= 500)
            }
        }

        val allLessons = HskCourseCatalog.lessonsFor(HskCourseScope.BOTH)
        assertEquals("Lesson titles must be unique", allLessons.size, allLessons.map { it.title }.toSet().size)

        allLessons.forEach { lesson ->
            assertTrue("Lesson title <= 100: ${lesson.title}", lesson.title.isNotBlank() && lesson.title.length <= 100)
            assertTrue("Lesson topic <= 50", lesson.topic.isNotBlank() && lesson.topic.length <= 50)
            assertTrue("Lesson level <= 30", lesson.level.isNotBlank() && lesson.level.length <= 30)
            assertTrue("Lesson summary <= 400", lesson.summary.length <= 400)
            assertTrue("Lesson must have sentences: ${lesson.title}", lesson.sentences.isNotEmpty())
            lesson.sentences.forEach { s ->
                assertTrue("Speaker <= 40", s.speaker.length <= 40)
                assertTrue("Sentence hanzi <= 300", s.hanzi.isNotBlank() && s.hanzi.length <= 300)
                assertTrue("Sentence pinyin <= 400", s.pinyin.length <= 400)
                assertTrue("Sentence meaning <= 400", s.meaning.isNotBlank() && s.meaning.length <= 400)
                assertTrue("Sentence note <= 400", s.note.length <= 400)
            }
        }
    }
}
