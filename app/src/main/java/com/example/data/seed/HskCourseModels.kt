package com.example.data.seed

enum class HskCourseScope(val label: String, val subtitle: String) {
    HSK1(
        label = "HSK 1 Standard Course",
        subtitle = "15 bài học (Bài 01 → Bài 15) • Từ vựng & Hội thoại"
    ),
    HSK2(
        label = "HSK 2 Standard Course",
        subtitle = "15 bài học (Bài 01 → Bài 15) • Từ vựng & Hội thoại"
    ),
    BOTH(
        label = "Trọn bộ HSK 1 & HSK 2",
        subtitle = "Đầy đủ 30 bài học theo giáo trình chuẩn Khương Lệ Bình"
    )
}

data class CourseCardSeed(
    val hanzi: String,
    val pinyin: String,
    val meaning: String,
    val exampleHanzi: String,
    val exampleMeaning: String,
    val notes: String = ""
)

data class CourseDeckSeed(
    val title: String,
    val description: String,
    val category: String,
    val accentKey: String,
    val cards: List<CourseCardSeed>
)

data class CourseSentenceSeed(
    val speaker: String,
    val hanzi: String,
    val pinyin: String,
    val meaning: String,
    val note: String
)

data class CourseLessonSeed(
    val title: String,
    val topic: String,
    val level: String,
    val summary: String,
    val sentences: List<CourseSentenceSeed>
)

object HskCourseCatalog {
    val hsk1Decks: List<CourseDeckSeed> by lazy {
        Hsk1CoursePart1.decks + Hsk1CoursePart2.decks
    }

    val hsk1Lessons: List<CourseLessonSeed> by lazy {
        Hsk1CoursePart1.lessons + Hsk1CoursePart2.lessons
    }

    val hsk2Decks: List<CourseDeckSeed> by lazy {
        Hsk2CoursePart1.decks + Hsk2CoursePart2.decks
    }

    val hsk2Lessons: List<CourseLessonSeed> by lazy {
        Hsk2CoursePart1.lessons + Hsk2CoursePart2.lessons
    }

    val hsk1WordCount: Int by lazy { hsk1Decks.sumOf { it.cards.size } }
    val hsk2WordCount: Int by lazy { hsk2Decks.sumOf { it.cards.size } }
    val totalWordCount: Int by lazy { hsk1WordCount + hsk2WordCount }

    fun decksFor(scope: HskCourseScope): List<CourseDeckSeed> = when (scope) {
        HskCourseScope.HSK1 -> hsk1Decks
        HskCourseScope.HSK2 -> hsk2Decks
        HskCourseScope.BOTH -> hsk1Decks + hsk2Decks
    }

    fun lessonsFor(scope: HskCourseScope): List<CourseLessonSeed> = when (scope) {
        HskCourseScope.HSK1 -> hsk1Lessons
        HskCourseScope.HSK2 -> hsk2Lessons
        HskCourseScope.BOTH -> hsk1Lessons + hsk2Lessons
    }
}
