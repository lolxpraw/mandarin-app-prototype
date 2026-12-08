package com.example.data.local

import com.example.data.model.DeckAccent
import com.example.data.model.ThemeMode
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class StudyBackupPayload(
    val profile: UserProfileEntity?,
    val decks: List<VocabDeckEntity>,
    val cards: List<FlashcardEntity>,
    val lessons: List<TopicLessonEntity>,
    val sentences: List<LessonSentenceEntity>
)

object JsonBackupCodec {
    private const val CURRENT_SCHEMA_VERSION = 1

    fun encode(payload: StudyBackupPayload): String {
        val root = JSONObject()
        root.put("app", "SoHanNgu")
        root.put("schemaVersion", CURRENT_SCHEMA_VERSION)
        root.put("exportedAtMillis", System.currentTimeMillis())

        payload.profile?.let { p ->
            root.put(
                "profile",
                JSONObject().apply {
                    put("displayName", p.displayName)
                    put("dailyGoal", p.dailyGoal)
                    put("ttsRate", p.ttsRate)
                    put("autoSpeakOnFlip", p.autoSpeakOnFlip)
                    put("showPinyinOnFront", p.showPinyinOnFront)
                    put("themeMode", p.themeMode)
                    put("streakDays", p.streakDays)
                    put("lastStudyDate", p.lastStudyDate)
                    put("writtenTotalCount", p.writtenTotalCount)
                    put("bestMatchScore", p.bestMatchScore)
                }
            )
        }

        val decksArray = JSONArray()
        payload.decks.forEach { d ->
            decksArray.put(
                JSONObject().apply {
                    put("id", d.id)
                    put("title", d.title)
                    put("description", d.description)
                    put("category", d.category)
                    put("accentKey", d.accentKey)
                    put("isCompleted", d.isCompleted)
                    put("completedAtMillis", d.completedAtMillis)
                    put("createdAtMillis", d.createdAtMillis)
                    put("updatedAtMillis", d.updatedAtMillis)
                }
            )
        }
        root.put("decks", decksArray)

        val cardsArray = JSONArray()
        payload.cards.forEach { c ->
            cardsArray.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("deckId", c.deckId)
                    put("hanzi", c.hanzi)
                    put("pinyin", c.pinyin)
                    put("meaning", c.meaning)
                    put("exampleHanzi", c.exampleHanzi)
                    put("exampleMeaning", c.exampleMeaning)
                    put("notes", c.notes)
                    put("srsRepetitions", c.srsRepetitions)
                    put("srsIntervalDays", c.srsIntervalDays)
                    put("srsEaseFactor", c.srsEaseFactor)
                    put("nextReviewAtMillis", c.nextReviewAtMillis)
                    put("lastReviewedAtMillis", c.lastReviewedAtMillis)
                    put("createdAtMillis", c.createdAtMillis)
                    put("updatedAtMillis", c.updatedAtMillis)
                }
            )
        }
        root.put("cards", cardsArray)

        val lessonsArray = JSONArray()
        payload.lessons.forEach { l ->
            lessonsArray.put(
                JSONObject().apply {
                    put("id", l.id)
                    put("title", l.title)
                    put("topic", l.topic)
                    put("level", l.level)
                    put("summary", l.summary)
                    put("isCompleted", l.isCompleted)
                    put("completedAtMillis", l.completedAtMillis)
                    put("createdAtMillis", l.createdAtMillis)
                    put("updatedAtMillis", l.updatedAtMillis)
                }
            )
        }
        root.put("lessons", lessonsArray)

        val sentencesArray = JSONArray()
        payload.sentences.forEach { s ->
            sentencesArray.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("lessonId", s.lessonId)
                    put("orderIndex", s.orderIndex)
                    put("speaker", s.speaker)
                    put("hanzi", s.hanzi)
                    put("pinyin", s.pinyin)
                    put("meaning", s.meaning)
                    put("note", s.note)
                    put("createdAtMillis", s.createdAtMillis)
                    put("updatedAtMillis", s.updatedAtMillis)
                }
            )
        }
        root.put("sentences", sentencesArray)

        return root.toString(2)
    }

    fun decode(rawJson: String): StudyBackupPayload {
        val now = System.currentTimeMillis()
        val root = JSONObject(rawJson)
        require(root.has("decks") || root.has("lessons")) {
            "File JSON không đúng định dạng sao lưu của Sổ Hán Ngữ."
        }

        val profileObj = root.optJSONObject("profile")
        val profile = profileObj?.let { p ->
            UserProfileEntity(
                id = UserProfileEntity.LOCAL_USER_ID,
                displayName = p.optString("displayName", "Người học tiếng Trung").trim().take(100),
                dailyGoal = p.optInt("dailyGoal", 20).coerceIn(1, 500),
                ttsRate = p.optDouble("ttsRate", 0.9).coerceIn(0.5, 1.5),
                autoSpeakOnFlip = p.optBoolean("autoSpeakOnFlip", true),
                showPinyinOnFront = p.optBoolean("showPinyinOnFront", false),
                themeMode = ThemeMode.fromKey(p.optString("themeMode", ThemeMode.SYSTEM.key)).key,
                streakDays = p.optInt("streakDays", 0).coerceAtLeast(0),
                lastStudyDate = p.optString("lastStudyDate", ""),
                writtenTotalCount = p.optInt("writtenTotalCount", 0).coerceAtLeast(0),
                bestMatchScore = p.optInt("bestMatchScore", 0).coerceAtLeast(0),
                createdAtMillis = now,
                updatedAtMillis = now
            )
        }

        val decks = mutableListOf<VocabDeckEntity>()
        val decksJson = root.optJSONArray("decks")
        if (decksJson != null) {
            for (i in 0 until decksJson.length()) {
                val obj = decksJson.optJSONObject(i) ?: continue
                val title = obj.optString("title", "").trim().take(80)
                if (title.isEmpty()) continue
                decks.add(
                    VocabDeckEntity(
                        id = obj.optString("id", "").ifBlank { UUID.randomUUID().toString() },
                        title = title,
                        description = obj.optString("description", "").trim().take(300),
                        category = obj.optString("category", "Chung").trim().ifEmpty { "Chung" }.take(40),
                        accentKey = DeckAccent.fromKey(obj.optString("accentKey", DeckAccent.CINNABAR.key)).key,
                        isCompleted = obj.optBoolean("isCompleted", false),
                        completedAtMillis = obj.optLong("completedAtMillis", 0L).coerceAtLeast(0L),
                        createdAtMillis = obj.optLong("createdAtMillis", now),
                        updatedAtMillis = obj.optLong("updatedAtMillis", now)
                    )
                )
            }
        }

        val cards = mutableListOf<FlashcardEntity>()
        val cardsJson = root.optJSONArray("cards")
        if (cardsJson != null) {
            for (i in 0 until cardsJson.length()) {
                val obj = cardsJson.optJSONObject(i) ?: continue
                val deckId = obj.optString("deckId", "").trim()
                val hanzi = obj.optString("hanzi", "").trim().take(120)
                val meaning = obj.optString("meaning", "").trim().take(300)
                if (deckId.isEmpty() || hanzi.isEmpty() || meaning.isEmpty()) continue
                cards.add(
                    FlashcardEntity(
                        id = obj.optString("id", "").ifBlank { UUID.randomUUID().toString() },
                        deckId = deckId,
                        hanzi = hanzi,
                        pinyin = obj.optString("pinyin", "").trim().take(200),
                        meaning = meaning,
                        exampleHanzi = obj.optString("exampleHanzi", "").trim().take(300),
                        exampleMeaning = obj.optString("exampleMeaning", "").trim().take(300),
                        notes = obj.optString("notes", "").trim().take(500),
                        srsRepetitions = obj.optInt("srsRepetitions", 0).coerceIn(0, 10000),
                        srsIntervalDays = obj.optInt("srsIntervalDays", 0).coerceIn(0, 36500),
                        srsEaseFactor = obj.optDouble("srsEaseFactor", 2.5).coerceIn(1.3, 5.0),
                        nextReviewAtMillis = obj.optLong("nextReviewAtMillis", now).coerceAtLeast(0L),
                        lastReviewedAtMillis = obj.optLong("lastReviewedAtMillis", 0L).coerceAtLeast(0L),
                        createdAtMillis = obj.optLong("createdAtMillis", now),
                        updatedAtMillis = obj.optLong("updatedAtMillis", now)
                    )
                )
            }
        }

        val lessons = mutableListOf<TopicLessonEntity>()
        val lessonsJson = root.optJSONArray("lessons")
        if (lessonsJson != null) {
            for (i in 0 until lessonsJson.length()) {
                val obj = lessonsJson.optJSONObject(i) ?: continue
                val title = obj.optString("title", "").trim().take(100)
                if (title.isEmpty()) continue
                lessons.add(
                    TopicLessonEntity(
                        id = obj.optString("id", "").ifBlank { UUID.randomUUID().toString() },
                        title = title,
                        topic = obj.optString("topic", "Giao tiếp").trim().ifEmpty { "Giao tiếp" }.take(50),
                        level = obj.optString("level", "HSK 1").trim().ifEmpty { "HSK 1" }.take(30),
                        summary = obj.optString("summary", "").trim().take(400),
                        isCompleted = obj.optBoolean("isCompleted", false),
                        completedAtMillis = obj.optLong("completedAtMillis", 0L).coerceAtLeast(0L),
                        createdAtMillis = obj.optLong("createdAtMillis", now),
                        updatedAtMillis = obj.optLong("updatedAtMillis", now)
                    )
                )
            }
        }

        val sentences = mutableListOf<LessonSentenceEntity>()
        val sentencesJson = root.optJSONArray("sentences")
        if (sentencesJson != null) {
            for (i in 0 until sentencesJson.length()) {
                val obj = sentencesJson.optJSONObject(i) ?: continue
                val lessonId = obj.optString("lessonId", "").trim()
                val hanzi = obj.optString("hanzi", "").trim().take(300)
                val meaning = obj.optString("meaning", "").trim().take(400)
                if (lessonId.isEmpty() || hanzi.isEmpty() || meaning.isEmpty()) continue
                sentences.add(
                    LessonSentenceEntity(
                        id = obj.optString("id", "").ifBlank { UUID.randomUUID().toString() },
                        lessonId = lessonId,
                        orderIndex = obj.optInt("orderIndex", i).coerceIn(0, 10000),
                        speaker = obj.optString("speaker", "").trim().take(40),
                        hanzi = hanzi,
                        pinyin = obj.optString("pinyin", "").trim().take(400),
                        meaning = meaning,
                        note = obj.optString("note", "").trim().take(400),
                        createdAtMillis = obj.optLong("createdAtMillis", now),
                        updatedAtMillis = obj.optLong("updatedAtMillis", now)
                    )
                )
            }
        }

        return StudyBackupPayload(
            profile = profile,
            decks = decks,
            cards = cards,
            lessons = lessons,
            sentences = sentences
        )
    }
}
