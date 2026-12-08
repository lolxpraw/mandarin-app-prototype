package com.example.domain

import com.example.data.model.Flashcard

enum class QuizMode(val title: String, val subtitle: String) {
    HANZI_TO_MEANING("Hán tự → Nghĩa", "Nhìn chữ Hán, chọn nghĩa tiếng Việt"),
    MEANING_TO_HANZI("Nghĩa → Hán tự", "Đọc nghĩa Việt, chọn đúng chữ Hán"),
    AUDIO_TO_HANZI("Nghe → Hán tự", "Nghe phát âm tiếng Trung, chọn chữ Hán")
}

data class QuizOption(
    val cardId: String,
    val primaryText: String,
    val secondaryText: String
)

data class QuizQuestion(
    val targetCard: Flashcard,
    val promptPrimary: String,
    val promptSecondary: String,
    val isAudioPrompt: Boolean,
    val options: List<QuizOption>,
    val correctCardId: String
)

object QuizGenerator {
    fun generate(
        targetCards: List<Flashcard>,
        distractorPool: List<Flashcard>,
        mode: QuizMode,
        maxQuestions: Int = 10
    ): List<QuizQuestion> {
        val uniquePool = (targetCards + distractorPool).distinctBy { it.id }
        if (targetCards.isEmpty() || uniquePool.size < 2) return emptyList()

        val selectedTargets = targetCards.shuffled().take(maxQuestions)
        return selectedTargets.map { target ->
            val distractors = uniquePool
                .filter { it.id != target.id && it.hanzi != target.hanzi && it.meaning != target.meaning }
                .shuffled()
                .take(3)

            val allChoices = (listOf(target) + distractors).shuffled()

            val options = allChoices.map { card ->
                when (mode) {
                    QuizMode.HANZI_TO_MEANING -> QuizOption(
                        cardId = card.id,
                        primaryText = card.meaning,
                        secondaryText = ""
                    )
                    QuizMode.MEANING_TO_HANZI, QuizMode.AUDIO_TO_HANZI -> QuizOption(
                        cardId = card.id,
                        primaryText = card.hanzi,
                        secondaryText = card.pinyin
                    )
                }
            }

            when (mode) {
                QuizMode.HANZI_TO_MEANING -> QuizQuestion(
                    targetCard = target,
                    promptPrimary = target.hanzi,
                    promptSecondary = target.pinyin,
                    isAudioPrompt = false,
                    options = options,
                    correctCardId = target.id
                )
                QuizMode.MEANING_TO_HANZI -> QuizQuestion(
                    targetCard = target,
                    promptPrimary = target.meaning,
                    promptSecondary = target.notes,
                    isAudioPrompt = false,
                    options = options,
                    correctCardId = target.id
                )
                QuizMode.AUDIO_TO_HANZI -> QuizQuestion(
                    targetCard = target,
                    promptPrimary = "Chạm để nghe phát âm",
                    promptSecondary = "",
                    isAudioPrompt = true,
                    options = options,
                    correctCardId = target.id
                )
            }
        }
    }
}
