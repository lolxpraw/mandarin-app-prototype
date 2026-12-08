package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.FlashcardEntity
import com.example.data.local.JsonBackupCodec
import com.example.data.local.LessonSentenceEntity
import com.example.data.local.StudyBackupPayload
import com.example.data.local.StudyDatabase
import com.example.data.local.TopicLessonEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.VocabDeckEntity
import com.example.data.model.DeckAccent
import com.example.data.model.Flashcard
import com.example.data.model.LessonSentence
import com.example.data.model.ThemeMode
import com.example.data.model.TopicLesson
import com.example.data.model.UserProfile
import com.example.data.model.VocabDeck
import com.example.data.seed.HskCourseCatalog
import com.example.data.seed.HskCourseScope
import com.example.domain.SrsUpdateResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

class StudyRepository(
    private val database: StudyDatabase
) {
    private val dao = database.studyDao()

    // --- Real-time Observations ---

    fun observeProfile(): Flow<UserProfile?> =
        dao.observeProfile().map { it?.toModel() }

    fun observeDecks(): Flow<List<VocabDeck>> =
        dao.observeDecks().map { list ->
            list.map { it.toModel() }.sortedWith(deckComparator)
        }

    fun observeCards(): Flow<List<Flashcard>> =
        dao.observeCards().map { list -> list.map { it.toModel() } }

    fun observeLessons(): Flow<List<TopicLesson>> =
        dao.observeLessons().map { list ->
            list.map { it.toModel() }.sortedWith(lessonComparator)
        }

    fun observeSentences(): Flow<List<LessonSentence>> =
        dao.observeSentences().map { list -> list.map { it.toModel() } }

    // --- Profile & Preferences ---

    suspend fun ensureLocalProfile(): Result<Unit> = runCatchingSafe {
        if (dao.getProfileOnce() == null) {
            val now = System.currentTimeMillis()
            dao.upsertProfile(
                UserProfileEntity(
                    id = UserProfileEntity.LOCAL_USER_ID,
                    displayName = "Người tự học",
                    dailyGoal = 20,
                    ttsRate = 0.9,
                    autoSpeakOnFlip = true,
                    showPinyinOnFront = false,
                    themeMode = ThemeMode.SYSTEM.key,
                    streakDays = 0,
                    lastStudyDate = "",
                    writtenTotalCount = 0,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            )
        }
    }

    suspend fun updatePreferences(
        displayName: String,
        dailyGoal: Int,
        ttsRate: Double,
        autoSpeakOnFlip: Boolean,
        showPinyinOnFront: Boolean,
        themeMode: ThemeMode
    ): Result<Unit> = runCatchingSafe {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(
            current.copy(
                displayName = displayName.trim().ifEmpty { "Người tự học" }.take(100),
                dailyGoal = dailyGoal.coerceIn(1, 500),
                ttsRate = ttsRate.coerceIn(0.5, 1.5),
                autoSpeakOnFlip = autoSpeakOnFlip,
                showPinyinOnFront = showPinyinOnFront,
                themeMode = themeMode.key,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateThemeMode(themeMode: ThemeMode): Result<Unit> = runCatchingSafe {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        dao.upsertProfile(
            current.copy(
                themeMode = themeMode.key,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordStudyActivity(incrementWritten: Boolean = false): Result<Unit> = runCatchingSafe {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val today = fmt.format(Date())
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val yesterday = fmt.format(cal.time)

        val newStreak = when (current.lastStudyDate) {
            today -> current.streakDays.coerceAtLeast(1)
            yesterday -> current.streakDays + 1
            else -> 1
        }
        val newWritten = if (incrementWritten) current.writtenTotalCount + 1 else current.writtenTotalCount

        dao.upsertProfile(
            current.copy(
                streakDays = newStreak.coerceIn(0, 100000),
                lastStudyDate = today,
                writtenTotalCount = newWritten,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordMatchGameScore(score: Int): Result<Boolean> = runCatchingSafe {
        val current = dao.getProfileOnce() ?: UserProfileEntity()
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val today = fmt.format(Date())
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val yesterday = fmt.format(cal.time)

        val newStreak = when (current.lastStudyDate) {
            today -> current.streakDays.coerceAtLeast(1)
            yesterday -> current.streakDays + 1
            else -> 1
        }
        val cleanScore = score.coerceAtLeast(0)
        val isNewBest = cleanScore > current.bestMatchScore
        dao.upsertProfile(
            current.copy(
                streakDays = newStreak.coerceIn(0, 100000),
                lastStudyDate = today,
                bestMatchScore = maxOf(current.bestMatchScore, cleanScore),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        isNewBest
    }

    // --- Vocabulary Decks CRUD ---

    suspend fun createDeck(
        title: String,
        description: String,
        category: String,
        accentKey: String
    ): Result<String> = runCatchingSafe {
        val cleanTitle = title.trim().take(80)
        require(cleanTitle.isNotEmpty()) { "Tên bộ từ vựng không được để trống." }
        val now = System.currentTimeMillis()
        val id = UUID.randomUUID().toString()
        dao.insertDeck(
            VocabDeckEntity(
                id = id,
                title = cleanTitle,
                description = description.trim().take(300),
                category = category.trim().ifEmpty { "Chung" }.take(40),
                accentKey = DeckAccent.fromKey(accentKey).key,
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )
        id
    }

    suspend fun updateDeck(
        deckId: String,
        title: String,
        description: String,
        category: String,
        accentKey: String
    ): Result<Unit> = runCatchingSafe {
        require(deckId.isNotBlank()) { "Mã bộ từ không hợp lệ." }
        val cleanTitle = title.trim().take(80)
        require(cleanTitle.isNotEmpty()) { "Tên bộ từ vựng không được để trống." }
        dao.updateDeck(
            deckId = deckId,
            title = cleanTitle,
            description = description.trim().take(300),
            category = category.trim().ifEmpty { "Chung" }.take(40),
            accentKey = DeckAccent.fromKey(accentKey).key,
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun setDeckCompleted(deckId: String, isCompleted: Boolean): Result<Unit> = runCatchingSafe {
        require(deckId.isNotBlank()) { "Mã bộ từ không hợp lệ." }
        val now = System.currentTimeMillis()
        dao.updateDeckCompleted(
            deckId = deckId,
            isCompleted = isCompleted,
            completedAt = if (isCompleted) now else 0L,
            updatedAt = now
        )
    }

    suspend fun deleteDeck(deckId: String): Result<Unit> = runCatchingSafe {
        require(deckId.isNotBlank()) { "Mã bộ từ không hợp lệ." }
        dao.deleteDeckById(deckId)
    }

    // --- Flashcards CRUD & SRS ---

    suspend fun createCard(
        deckId: String,
        hanzi: String,
        pinyin: String,
        meaning: String,
        exampleHanzi: String,
        exampleMeaning: String,
        notes: String
    ): Result<String> = runCatchingSafe {
        require(deckId.isNotBlank()) { "Vui lòng chọn bộ từ vựng." }
        val cleanHanzi = hanzi.trim().take(120)
        val cleanMeaning = meaning.trim().take(300)
        require(cleanHanzi.isNotEmpty()) { "Chữ Hán không được để trống." }
        require(cleanMeaning.isNotEmpty()) { "Nghĩa tiếng Việt không được để trống." }

        val now = System.currentTimeMillis()
        val id = UUID.randomUUID().toString()
        dao.insertCard(
            FlashcardEntity(
                id = id,
                deckId = deckId,
                hanzi = cleanHanzi,
                pinyin = pinyin.trim().take(200),
                meaning = cleanMeaning,
                exampleHanzi = exampleHanzi.trim().take(300),
                exampleMeaning = exampleMeaning.trim().take(300),
                notes = notes.trim().take(500),
                srsRepetitions = 0,
                srsIntervalDays = 0,
                srsEaseFactor = 2.5,
                nextReviewAtMillis = now,
                lastReviewedAtMillis = 0L,
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )
        id
    }

    suspend fun updateCard(
        cardId: String,
        deckId: String,
        hanzi: String,
        pinyin: String,
        meaning: String,
        exampleHanzi: String,
        exampleMeaning: String,
        notes: String
    ): Result<Unit> = runCatchingSafe {
        require(cardId.isNotBlank() && deckId.isNotBlank()) { "Thông tin thẻ không hợp lệ." }
        val cleanHanzi = hanzi.trim().take(120)
        val cleanMeaning = meaning.trim().take(300)
        require(cleanHanzi.isNotEmpty()) { "Chữ Hán không được để trống." }
        require(cleanMeaning.isNotEmpty()) { "Nghĩa tiếng Việt không được để trống." }

        dao.updateCard(
            cardId = cardId,
            deckId = deckId,
            hanzi = cleanHanzi,
            pinyin = pinyin.trim().take(200),
            meaning = cleanMeaning,
            exampleHanzi = exampleHanzi.trim().take(300),
            exampleMeaning = exampleMeaning.trim().take(300),
            notes = notes.trim().take(500),
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun applySrsReview(cardId: String, srsResult: SrsUpdateResult): Result<Unit> = runCatchingSafe {
        require(cardId.isNotBlank()) { "Mã thẻ không hợp lệ." }
        dao.updateCardSrs(
            cardId = cardId,
            repetitions = srsResult.repetitions.coerceIn(0, 10000),
            intervalDays = srsResult.intervalDays.coerceIn(0, 36500),
            easeFactor = srsResult.easeFactor.coerceIn(1.3, 5.0),
            nextReviewAtMillis = srsResult.nextReviewAtMillis.coerceAtLeast(0L),
            reviewedAt = System.currentTimeMillis()
        )
    }

    suspend fun deleteCard(cardId: String): Result<Unit> = runCatchingSafe {
        require(cardId.isNotBlank()) { "Mã thẻ không hợp lệ." }
        dao.deleteCardById(cardId)
    }

    // --- Topic Lessons & Sentences CRUD ---

    suspend fun createLesson(
        title: String,
        topic: String,
        level: String,
        summary: String
    ): Result<String> = runCatchingSafe {
        val cleanTitle = title.trim().take(100)
        require(cleanTitle.isNotEmpty()) { "Tiêu đề bài học không được để trống." }
        val now = System.currentTimeMillis()
        val id = UUID.randomUUID().toString()
        dao.insertLesson(
            TopicLessonEntity(
                id = id,
                title = cleanTitle,
                topic = topic.trim().ifEmpty { "Giao tiếp" }.take(50),
                level = level.trim().ifEmpty { "HSK 1" }.take(30),
                summary = summary.trim().take(400),
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )
        id
    }

    suspend fun updateLesson(
        lessonId: String,
        title: String,
        topic: String,
        level: String,
        summary: String
    ): Result<Unit> = runCatchingSafe {
        require(lessonId.isNotBlank()) { "Mã bài học không hợp lệ." }
        val cleanTitle = title.trim().take(100)
        require(cleanTitle.isNotEmpty()) { "Tiêu đề bài học không được để trống." }
        dao.updateLesson(
            lessonId = lessonId,
            title = cleanTitle,
            topic = topic.trim().ifEmpty { "Giao tiếp" }.take(50),
            level = level.trim().ifEmpty { "HSK 1" }.take(30),
            summary = summary.trim().take(400),
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun setLessonCompleted(lessonId: String, isCompleted: Boolean): Result<Unit> = runCatchingSafe {
        require(lessonId.isNotBlank()) { "Mã bài học không hợp lệ." }
        val now = System.currentTimeMillis()
        dao.updateLessonCompleted(
            lessonId = lessonId,
            isCompleted = isCompleted,
            completedAt = if (isCompleted) now else 0L,
            updatedAt = now
        )
    }

    suspend fun deleteLesson(lessonId: String): Result<Unit> = runCatchingSafe {
        require(lessonId.isNotBlank()) { "Mã bài học không hợp lệ." }
        dao.deleteLessonById(lessonId)
    }

    suspend fun createSentence(
        lessonId: String,
        orderIndex: Int,
        speaker: String,
        hanzi: String,
        pinyin: String,
        meaning: String,
        note: String
    ): Result<String> = runCatchingSafe {
        require(lessonId.isNotBlank()) { "Mã bài học không hợp lệ." }
        val cleanHanzi = hanzi.trim().take(300)
        val cleanMeaning = meaning.trim().take(400)
        require(cleanHanzi.isNotEmpty()) { "Câu tiếng Trung không được để trống." }
        require(cleanMeaning.isNotEmpty()) { "Nghĩa tiếng Việt không được để trống." }

        val now = System.currentTimeMillis()
        val id = UUID.randomUUID().toString()
        dao.insertSentence(
            LessonSentenceEntity(
                id = id,
                lessonId = lessonId,
                orderIndex = orderIndex.coerceIn(0, 10000),
                speaker = speaker.trim().take(40),
                hanzi = cleanHanzi,
                pinyin = pinyin.trim().take(400),
                meaning = cleanMeaning,
                note = note.trim().take(400),
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )
        id
    }

    suspend fun updateSentence(
        sentenceId: String,
        orderIndex: Int,
        speaker: String,
        hanzi: String,
        pinyin: String,
        meaning: String,
        note: String
    ): Result<Unit> = runCatchingSafe {
        require(sentenceId.isNotBlank()) { "Mã mẫu câu không hợp lệ." }
        val cleanHanzi = hanzi.trim().take(300)
        val cleanMeaning = meaning.trim().take(400)
        require(cleanHanzi.isNotEmpty()) { "Câu tiếng Trung không được để trống." }
        require(cleanMeaning.isNotEmpty()) { "Nghĩa tiếng Việt không được để trống." }

        dao.updateSentence(
            sentenceId = sentenceId,
            orderIndex = orderIndex.coerceIn(0, 10000),
            speaker = speaker.trim().take(40),
            hanzi = cleanHanzi,
            pinyin = pinyin.trim().take(400),
            meaning = cleanMeaning,
            note = note.trim().take(400),
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun swapSentenceOrder(
        firstId: String,
        firstNewOrder: Int,
        secondId: String,
        secondNewOrder: Int
    ): Result<Unit> = runCatchingSafe {
        val now = System.currentTimeMillis()
        database.withTransaction {
            dao.updateSentenceOrder(firstId, firstNewOrder.coerceIn(0, 10000), now)
            dao.updateSentenceOrder(secondId, secondNewOrder.coerceIn(0, 10000), now)
        }
    }

    suspend fun deleteSentence(sentenceId: String): Result<Unit> = runCatchingSafe {
        require(sentenceId.isNotBlank()) { "Mã mẫu câu không hợp lệ." }
        dao.deleteSentenceById(sentenceId)
    }

    // --- Jiang Liping HSK 1 & 2 Standard Course Importer (Instant Room Transaction) ---

    data class CourseImportSummary(
        val scope: HskCourseScope,
        val decksAdded: Int,
        val cardsAdded: Int,
        val lessonsAdded: Int,
        val sentencesAdded: Int
    )

    suspend fun seedHskCourse(scope: HskCourseScope): Result<CourseImportSummary> = runCatchingSafe {
        val now = System.currentTimeMillis()
        val targetDecks = HskCourseCatalog.decksFor(scope)
        val targetLessons = HskCourseCatalog.lessonsFor(scope)

        database.withTransaction {
            val existingDeckIdsByTitle = dao.getDecksOnce().associate { it.title to it.id }.toMutableMap()
            val existingCardKeys = dao.getCardsOnce().map { "${it.deckId}|${it.hanzi.trim()}" }.toMutableSet()
            val existingLessonIdsByTitle = dao.getLessonsOnce().associate { it.title to it.id }.toMutableMap()
            val existingSentenceKeys = dao.getSentencesOnce().map { "${it.lessonId}|${it.hanzi.trim()}" }.toMutableSet()

            val newDecks = mutableListOf<VocabDeckEntity>()
            val newCards = mutableListOf<FlashcardEntity>()
            val newLessons = mutableListOf<TopicLessonEntity>()
            val newSentences = mutableListOf<LessonSentenceEntity>()

            targetDecks.forEach { deckSeed ->
                val deckId = existingDeckIdsByTitle[deckSeed.title] ?: UUID.randomUUID().toString().also { createdId ->
                    existingDeckIdsByTitle[deckSeed.title] = createdId
                    newDecks.add(
                        VocabDeckEntity(
                            id = createdId,
                            title = deckSeed.title.take(80),
                            description = deckSeed.description.take(300),
                            category = deckSeed.category.take(40),
                            accentKey = deckSeed.accentKey,
                            createdAtMillis = now,
                            updatedAtMillis = now
                        )
                    )
                }

                deckSeed.cards.forEach { card ->
                    val dedupeKey = "$deckId|${card.hanzi.trim()}"
                    if (existingCardKeys.add(dedupeKey)) {
                        newCards.add(
                            FlashcardEntity(
                                id = UUID.randomUUID().toString(),
                                deckId = deckId,
                                hanzi = card.hanzi.take(120),
                                pinyin = card.pinyin.take(200),
                                meaning = card.meaning.take(300),
                                exampleHanzi = card.exampleHanzi.take(300),
                                exampleMeaning = card.exampleMeaning.take(300),
                                notes = card.notes.take(500),
                                srsRepetitions = 0,
                                srsIntervalDays = 0,
                                srsEaseFactor = 2.5,
                                nextReviewAtMillis = now,
                                lastReviewedAtMillis = 0L,
                                createdAtMillis = now,
                                updatedAtMillis = now
                            )
                        )
                    }
                }
            }

            targetLessons.forEach { lessonSeed ->
                val lessonId = existingLessonIdsByTitle[lessonSeed.title] ?: UUID.randomUUID().toString().also { createdId ->
                    existingLessonIdsByTitle[lessonSeed.title] = createdId
                    newLessons.add(
                        TopicLessonEntity(
                            id = createdId,
                            title = lessonSeed.title.take(100),
                            topic = lessonSeed.topic.take(50),
                            level = lessonSeed.level.take(30),
                            summary = lessonSeed.summary.take(400),
                            createdAtMillis = now,
                            updatedAtMillis = now
                        )
                    )
                }

                lessonSeed.sentences.forEachIndexed { index, s ->
                    val dedupeKey = "$lessonId|${s.hanzi.trim()}"
                    if (existingSentenceKeys.add(dedupeKey)) {
                        newSentences.add(
                            LessonSentenceEntity(
                                id = UUID.randomUUID().toString(),
                                lessonId = lessonId,
                                orderIndex = index,
                                speaker = s.speaker.take(40),
                                hanzi = s.hanzi.take(300),
                                pinyin = s.pinyin.take(400),
                                meaning = s.meaning.take(400),
                                note = s.note.take(400),
                                createdAtMillis = now,
                                updatedAtMillis = now
                            )
                        )
                    }
                }
            }

            if (newDecks.isNotEmpty()) dao.insertDecks(newDecks)
            if (newCards.isNotEmpty()) dao.insertCards(newCards)
            if (newLessons.isNotEmpty()) dao.insertLessons(newLessons)
            if (newSentences.isNotEmpty()) dao.insertSentences(newSentences)

            CourseImportSummary(
                scope = scope,
                decksAdded = newDecks.size,
                cardsAdded = newCards.size,
                lessonsAdded = newLessons.size,
                sentencesAdded = newSentences.size
            )
        }
    }

    // --- JSON Backup Export & Restore ---

    data class BackupRestoreSummary(
        val decksAdded: Int,
        val cardsAdded: Int,
        val lessonsAdded: Int,
        val sentencesAdded: Int
    )

    suspend fun exportBackupJson(): Result<String> = runCatchingSafe {
        val payload = StudyBackupPayload(
            profile = dao.getProfileOnce(),
            decks = dao.getDecksOnce(),
            cards = dao.getCardsOnce(),
            lessons = dao.getLessonsOnce(),
            sentences = dao.getSentencesOnce()
        )
        JsonBackupCodec.encode(payload)
    }

    suspend fun importBackupJson(rawJson: String): Result<BackupRestoreSummary> = runCatchingSafe {
        val payload = JsonBackupCodec.decode(rawJson)

        database.withTransaction {
            val existingDecksByTitle = dao.getDecksOnce().associate { it.title to it.id }.toMutableMap()
            val existingCardKeys = dao.getCardsOnce().map { "${it.deckId}|${it.hanzi.trim()}" }.toMutableSet()
            val existingLessonsByTitle = dao.getLessonsOnce().associate { it.title to it.id }.toMutableMap()
            val existingSentenceKeys = dao.getSentencesOnce().map { "${it.lessonId}|${it.hanzi.trim()}" }.toMutableSet()

            val deckIdRemap = mutableMapOf<String, String>()
            val decksToInsert = mutableListOf<VocabDeckEntity>()

            payload.decks.forEach { d ->
                val existingId = existingDecksByTitle[d.title]
                if (existingId != null) {
                    deckIdRemap[d.id] = existingId
                } else {
                    val freshId = d.id.ifBlank { UUID.randomUUID().toString() }
                    existingDecksByTitle[d.title] = freshId
                    deckIdRemap[d.id] = freshId
                    decksToInsert.add(d.copy(id = freshId))
                }
            }

            val cardsToInsert = mutableListOf<FlashcardEntity>()
            payload.cards.forEach { c ->
                val resolvedDeckId = deckIdRemap[c.deckId] ?: return@forEach
                val key = "$resolvedDeckId|${c.hanzi.trim()}"
                if (existingCardKeys.add(key)) {
                    cardsToInsert.add(
                        c.copy(
                            id = UUID.randomUUID().toString(),
                            deckId = resolvedDeckId
                        )
                    )
                }
            }

            val lessonIdRemap = mutableMapOf<String, String>()
            val lessonsToInsert = mutableListOf<TopicLessonEntity>()
            payload.lessons.forEach { l ->
                val existingId = existingLessonsByTitle[l.title]
                if (existingId != null) {
                    lessonIdRemap[l.id] = existingId
                } else {
                    val freshId = l.id.ifBlank { UUID.randomUUID().toString() }
                    existingLessonsByTitle[l.title] = freshId
                    lessonIdRemap[l.id] = freshId
                    lessonsToInsert.add(l.copy(id = freshId))
                }
            }

            val sentencesToInsert = mutableListOf<LessonSentenceEntity>()
            payload.sentences.forEach { s ->
                val resolvedLessonId = lessonIdRemap[s.lessonId] ?: return@forEach
                val key = "$resolvedLessonId|${s.hanzi.trim()}"
                if (existingSentenceKeys.add(key)) {
                    sentencesToInsert.add(
                        s.copy(
                            id = UUID.randomUUID().toString(),
                            lessonId = resolvedLessonId
                        )
                    )
                }
            }

            if (decksToInsert.isNotEmpty()) dao.insertDecks(decksToInsert)
            if (cardsToInsert.isNotEmpty()) dao.insertCards(cardsToInsert)
            if (lessonsToInsert.isNotEmpty()) dao.insertLessons(lessonsToInsert)
            if (sentencesToInsert.isNotEmpty()) dao.insertSentences(sentencesToInsert)

            payload.profile?.let { importedProfile ->
                val current = dao.getProfileOnce() ?: importedProfile
                dao.upsertProfile(
                    current.copy(
                        dailyGoal = importedProfile.dailyGoal,
                        ttsRate = importedProfile.ttsRate,
                        autoSpeakOnFlip = importedProfile.autoSpeakOnFlip,
                        showPinyinOnFront = importedProfile.showPinyinOnFront,
                        streakDays = maxOf(current.streakDays, importedProfile.streakDays),
                        writtenTotalCount = maxOf(current.writtenTotalCount, importedProfile.writtenTotalCount),
                        bestMatchScore = maxOf(current.bestMatchScore, importedProfile.bestMatchScore),
                        updatedAtMillis = System.currentTimeMillis()
                    )
                )
            }

            BackupRestoreSummary(
                decksAdded = decksToInsert.size,
                cardsAdded = cardsToInsert.size,
                lessonsAdded = lessonsToInsert.size,
                sentencesAdded = sentencesToInsert.size
            )
        }
    }

    private suspend inline fun <T> runCatchingSafe(block: suspend () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        private val courseLessonRegex = Regex("""^HSK\s+(\d+)\s*•\s*Bài\s+(\d+)""")

        private fun courseSortOrder(title: String): Int? {
            val match = courseLessonRegex.find(title.trim()) ?: return null
            val level = match.groupValues[1].toIntOrNull() ?: return null
            val lesson = match.groupValues[2].toIntOrNull() ?: return null
            return level * 100 + lesson
        }

        internal val deckComparator = Comparator<VocabDeck> { a, b ->
            if (a.isCompleted != b.isCompleted) {
                return@Comparator if (a.isCompleted) 1 else -1
            }
            val orderA = courseSortOrder(a.title)
            val orderB = courseSortOrder(b.title)
            when {
                orderA != null && orderB != null -> orderA.compareTo(orderB)
                orderA == null && orderB != null -> -1
                orderA != null && orderB == null -> 1
                else -> b.updatedAtMillis.compareTo(a.updatedAtMillis)
            }
        }

        internal val lessonComparator = Comparator<TopicLesson> { a, b ->
            if (a.isCompleted != b.isCompleted) {
                return@Comparator if (a.isCompleted) 1 else -1
            }
            val orderA = courseSortOrder(a.title)
            val orderB = courseSortOrder(b.title)
            when {
                orderA != null && orderB != null -> orderA.compareTo(orderB)
                orderA == null && orderB != null -> -1
                orderA != null && orderB == null -> 1
                else -> b.updatedAtMillis.compareTo(a.updatedAtMillis)
            }
        }
    }
}
