package com.example

import com.example.data.model.TopicLesson
import com.example.data.model.VocabDeck
import com.example.data.repository.StudyRepository
import com.example.domain.CharacterWritingGuide
import com.example.domain.NormalizedPoint
import com.example.domain.StrokeGuideCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StrokeGuideAndSortingTest {

    @Test
    fun curatedCharactersReturnExactStrokesAndOtherCharactersReturnProgressiveZones() {
        val haoGuide = StrokeGuideCatalog.guideFor("好")
        assertTrue(haoGuide is CharacterWritingGuide.ExactStrokes)
        assertEquals(6, haoGuide.stepCount)

        val complexGuide = StrokeGuideCatalog.guideFor("赢")
        assertTrue(complexGuide is CharacterWritingGuide.ProgressiveZones)
        assertEquals(4, complexGuide.stepCount)
    }

    @Test
    fun exactStrokeMatcherAcceptsAccurateTraceAndRejectsTinyTap() {
        val yiGuide = StrokeGuideCatalog.guideFor("一") as CharacterWritingGuide.ExactStrokes
        val stroke = yiGuide.strokes.first()

        val goodTrace = listOf(
            NormalizedPoint(0.20f, 0.52f),
            NormalizedPoint(0.50f, 0.50f),
            NormalizedPoint(0.80f, 0.49f)
        )
        assertTrue(StrokeGuideCatalog.matchesExactStroke(goodTrace, stroke))

        val tinyTap = listOf(
            NormalizedPoint(0.50f, 0.50f),
            NormalizedPoint(0.51f, 0.50f)
        )
        assertFalse(StrokeGuideCatalog.matchesExactStroke(tinyTap, stroke))
    }

    @Test
    fun completedDecksAndLessonsSinkStrictlyToBottomWhilePreservingCourseOrder() {
        val decks = listOf(
            VocabDeck(id = "d1", title = "HSK 1 • Bài 01: Xin chào", isCompleted = true, completedAtMillis = 200L),
            VocabDeck(id = "d3", title = "HSK 1 • Bài 03: Tên bạn là gì?", isCompleted = false),
            VocabDeck(id = "d2", title = "HSK 1 • Bài 02: Cảm ơn", isCompleted = false),
            VocabDeck(id = "d4", title = "HSK 2 • Bài 01: Tháng 9 đi Bắc Kinh", isCompleted = true, completedAtMillis = 100L)
        ).sortedWith(StudyRepository.deckComparator)

        assertEquals(listOf("d2", "d3", "d1", "d4"), decks.map { it.id })

        val lessons = listOf(
            TopicLesson(id = "l1", title = "HSK 1 • Bài 01: Xin chào", isCompleted = true, completedAtMillis = 200L),
            TopicLesson(id = "l3", title = "HSK 1 • Bài 03: Tên bạn là gì?", isCompleted = false),
            TopicLesson(id = "l2", title = "HSK 1 • Bài 02: Cảm ơn", isCompleted = false)
        ).sortedWith(StudyRepository.lessonComparator)

        assertEquals(listOf("l2", "l3", "l1"), lessons.map { it.id })
    }
}
