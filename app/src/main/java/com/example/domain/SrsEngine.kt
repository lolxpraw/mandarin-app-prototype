package com.example.domain

import com.example.data.model.Flashcard
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class SrsQuality(val label: String, val grade: Int) {
    AGAIN("Quên", 1),
    HARD("Khó", 3),
    GOOD("Tốt", 4),
    EASY("Dễ", 5)
}

data class SrsUpdateResult(
    val repetitions: Int,
    val intervalDays: Int,
    val intervalMillis: Long,
    val easeFactor: Double,
    val nextReviewAtMillis: Long,
    val reinsertInSession: Boolean
)

object SrsEngine {
    const val HOUR_MILLIS = 3_600_000L
    const val DAY_MILLIS = 86_400_000L
    private const val NEW_CARD_HARD_HOURS = 12L
    private const val MIN_EASE = 1.3
    private const val MAX_EASE = 5.0
    private const val MAX_INTERVAL_DAYS = 36500

    fun evaluate(
        card: Flashcard,
        quality: SrsQuality,
        nowMillis: Long = System.currentTimeMillis()
    ): SrsUpdateResult {
        val currentReps = card.srsRepetitions.coerceAtLeast(0)
        val currentInterval = card.srsIntervalDays.coerceAtLeast(0)
        val currentEase = card.srsEaseFactor.coerceIn(MIN_EASE, MAX_EASE)

        if (quality == SrsQuality.AGAIN) {
            val newEase = max(MIN_EASE, currentEase - 0.2)
            return SrsUpdateResult(
                repetitions = 0,
                intervalDays = 0,
                intervalMillis = 0L,
                easeFactor = roundEase(newEase),
                nextReviewAtMillis = nowMillis,
                reinsertInSession = true
            )
        }

        // New card: strictly distinct intervals — Khó = 12 giờ, Tốt = 1 ngày, Dễ = 4 ngày
        if (currentReps == 0) {
            return when (quality) {
                SrsQuality.HARD -> {
                    val millis = NEW_CARD_HARD_HOURS * HOUR_MILLIS
                    SrsUpdateResult(
                        repetitions = 1,
                        intervalDays = 0,
                        intervalMillis = millis,
                        easeFactor = roundEase(max(MIN_EASE, currentEase - 0.15)),
                        nextReviewAtMillis = nowMillis + millis,
                        reinsertInSession = false
                    )
                }
                SrsQuality.GOOD -> {
                    val millis = DAY_MILLIS
                    SrsUpdateResult(
                        repetitions = 1,
                        intervalDays = 1,
                        intervalMillis = millis,
                        easeFactor = roundEase(currentEase),
                        nextReviewAtMillis = nowMillis + millis,
                        reinsertInSession = false
                    )
                }
                SrsQuality.EASY -> {
                    val millis = 4L * DAY_MILLIS
                    SrsUpdateResult(
                        repetitions = 1,
                        intervalDays = 4,
                        intervalMillis = millis,
                        easeFactor = roundEase(min(MAX_EASE, currentEase + 0.15)),
                        nextReviewAtMillis = nowMillis + millis,
                        reinsertInSession = false
                    )
                }
                SrsQuality.AGAIN -> error("Handled above")
            }
        }

        // Reviewed card: always guarantee strict ascending intervals (HARD < GOOD < EASY)
        val hardDays = when (currentInterval) {
            0 -> 1
            1 -> 2
            else -> max(2, (currentInterval * 1.2).roundToInt()).coerceAtMost(MAX_INTERVAL_DAYS - 3)
        }
        val goodDays = when (currentInterval) {
            0 -> 3
            1 -> 6
            else -> max(hardDays + 1, (currentInterval * currentEase).roundToInt()).coerceAtMost(MAX_INTERVAL_DAYS - 2)
        }
        val easyEase = min(MAX_EASE, currentEase + 0.15)
        val easyDays = when (currentInterval) {
            0 -> 6
            1 -> 10
            else -> max(goodDays + 2, (currentInterval * easyEase * 1.3).roundToInt()).coerceAtMost(MAX_INTERVAL_DAYS)
        }

        return when (quality) {
            SrsQuality.HARD -> {
                val millis = hardDays.toLong() * DAY_MILLIS
                SrsUpdateResult(
                    repetitions = currentReps.coerceAtMost(10000),
                    intervalDays = hardDays,
                    intervalMillis = millis,
                    easeFactor = roundEase(max(MIN_EASE, currentEase - 0.15)),
                    nextReviewAtMillis = nowMillis + millis,
                    reinsertInSession = false
                )
            }
            SrsQuality.GOOD -> {
                val millis = goodDays.toLong() * DAY_MILLIS
                SrsUpdateResult(
                    repetitions = (currentReps + 1).coerceAtMost(10000),
                    intervalDays = goodDays,
                    intervalMillis = millis,
                    easeFactor = roundEase(currentEase),
                    nextReviewAtMillis = nowMillis + millis,
                    reinsertInSession = false
                )
            }
            SrsQuality.EASY -> {
                val millis = easyDays.toLong() * DAY_MILLIS
                SrsUpdateResult(
                    repetitions = (currentReps + 1).coerceAtMost(10000),
                    intervalDays = easyDays,
                    intervalMillis = millis,
                    easeFactor = roundEase(easyEase),
                    nextReviewAtMillis = nowMillis + millis,
                    reinsertInSession = false
                )
            }
            SrsQuality.AGAIN -> error("Handled above")
        }
    }

    fun previewIntervalLabel(
        card: Flashcard,
        quality: SrsQuality,
        nowMillis: Long = System.currentTimeMillis()
    ): String {
        val result = evaluate(card, quality, nowMillis)
        if (result.reinsertInSession || result.intervalMillis <= 0L) return "Ôn lại"
        if (result.intervalMillis < DAY_MILLIS) {
            val hours = max(1, (result.intervalMillis / HOUR_MILLIS).toInt())
            return "$hours giờ"
        }
        return when {
            result.intervalDays < 30 -> "${result.intervalDays} ngày"
            result.intervalDays < 365 -> "${result.intervalDays / 30} tháng"
            else -> "${result.intervalDays / 365} năm"
        }
    }

    private fun roundEase(value: Double): Double =
        ((value * 100.0).roundToInt() / 100.0).coerceIn(MIN_EASE, MAX_EASE)
}
