package com.example

import com.example.data.model.Flashcard
import com.example.domain.SrsEngine
import com.example.domain.SrsQuality
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SrsEngineTest {

    private val now = 1_700_000_000_000L

    @Test
    fun newCard_hasDistinctRequestedIntervals() {
        val card = Flashcard(
            id = "c1",
            hanzi = "你好",
            pinyin = "nǐ hǎo",
            meaning = "Xin chào",
            srsRepetitions = 0,
            srsIntervalDays = 0,
            srsEaseFactor = 2.5
        )

        val again = SrsEngine.evaluate(card, SrsQuality.AGAIN, now)
        val hard = SrsEngine.evaluate(card, SrsQuality.HARD, now)
        val good = SrsEngine.evaluate(card, SrsQuality.GOOD, now)
        val easy = SrsEngine.evaluate(card, SrsQuality.EASY, now)

        assertEquals("Ôn lại", SrsEngine.previewIntervalLabel(card, SrsQuality.AGAIN, now))
        assertEquals("12 giờ", SrsEngine.previewIntervalLabel(card, SrsQuality.HARD, now))
        assertEquals("1 ngày", SrsEngine.previewIntervalLabel(card, SrsQuality.GOOD, now))
        assertEquals("4 ngày", SrsEngine.previewIntervalLabel(card, SrsQuality.EASY, now))

        assertTrue(again.reinsertInSession)
        assertEquals(12L * SrsEngine.HOUR_MILLIS, hard.intervalMillis)
        assertEquals(SrsEngine.DAY_MILLIS, good.intervalMillis)
        assertEquals(4L * SrsEngine.DAY_MILLIS, easy.intervalMillis)
        assertTrue(again.intervalMillis < hard.intervalMillis)
        assertTrue(hard.intervalMillis < good.intervalMillis)
        assertTrue(good.intervalMillis < easy.intervalMillis)
    }

    @Test
    fun reviewedCards_alwaysStrictlyAscendingAcrossStates() {
        val states = listOf(
            Flashcard(srsRepetitions = 1, srsIntervalDays = 0, srsEaseFactor = 2.35),
            Flashcard(srsRepetitions = 1, srsIntervalDays = 1, srsEaseFactor = 2.5),
            Flashcard(srsRepetitions = 2, srsIntervalDays = 4, srsEaseFactor = 1.3),
            Flashcard(srsRepetitions = 3, srsIntervalDays = 6, srsEaseFactor = 2.5),
            Flashcard(srsRepetitions = 5, srsIntervalDays = 30, srsEaseFactor = 2.65),
            Flashcard(srsRepetitions = 10, srsIntervalDays = 36500, srsEaseFactor = 5.0)
        )

        states.forEach { card ->
            val again = SrsEngine.evaluate(card, SrsQuality.AGAIN, now)
            val hard = SrsEngine.evaluate(card, SrsQuality.HARD, now)
            val good = SrsEngine.evaluate(card, SrsQuality.GOOD, now)
            val easy = SrsEngine.evaluate(card, SrsQuality.EASY, now)

            assertTrue("Expected AGAIN < HARD for $card", again.intervalMillis < hard.intervalMillis)
            assertTrue("Expected HARD < GOOD for $card", hard.intervalMillis < good.intervalMillis)
            assertTrue("Expected GOOD < EASY for $card", good.intervalMillis < easy.intervalMillis)
            assertTrue("Expected EASY <= 36500 days", easy.intervalDays <= 36500)
        }
    }
}
