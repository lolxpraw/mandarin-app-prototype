package com.example.domain

import kotlin.math.abs
import kotlin.math.hypot

data class NormalizedPoint(
    val x: Float,
    val y: Float
)

data class StrokeGuideSegment(
    val points: List<NormalizedPoint>,
    val label: String = ""
)

sealed interface CharacterWritingGuide {
    val character: String
    val stepCount: Int

    /**
     * Exact ordered stroke polylines in normalized [0f..1f] coordinates inside the writing square.
     */
    data class ExactStrokes(
        override val character: String,
        val strokes: List<StrokeGuideSegment>
    ) : CharacterWritingGuide {
        override val stepCount: Int = strokes.size
    }

    /**
     * Universal progressive calligraphy zone decomposition for any CJK character
     * outside the curated stroke catalog, ordered top-to-bottom / left-to-right.
     */
    data class ProgressiveZones(
        override val character: String,
        val zones: List<NormalizedZone>
    ) : CharacterWritingGuide {
        override val stepCount: Int = zones.size
    }
}

data class NormalizedZone(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val hintStart: NormalizedPoint,
    val hintEnd: NormalizedPoint,
    val label: String
)

object StrokeGuideCatalog {

    private fun pt(x: Float, y: Float) = NormalizedPoint(x, y)

    private fun seg(label: String, vararg coords: Pair<Float, Float>): StrokeGuideSegment =
        StrokeGuideSegment(points = coords.map { NormalizedPoint(it.first, it.second) }, label = label)

    private val exactGuides: Map<String, List<StrokeGuideSegment>> = mapOf(
        "一" to listOf(
            seg("Ngang", 0.18f to 0.50f, 0.82f to 0.50f)
        ),
        "二" to listOf(
            seg("Ngang trên", 0.28f to 0.34f, 0.72f to 0.34f),
            seg("Ngang dưới", 0.16f to 0.68f, 0.84f to 0.68f)
        ),
        "三" to listOf(
            seg("Ngang trên", 0.28f to 0.26f, 0.72f to 0.26f),
            seg("Ngang giữa", 0.24f to 0.50f, 0.76f to 0.50f),
            seg("Ngang dưới", 0.16f to 0.75f, 0.84f to 0.75f)
        ),
        "十" to listOf(
            seg("Ngang", 0.18f to 0.45f, 0.82f to 0.45f),
            seg("Sổ thẳng", 0.50f to 0.16f, 0.50f to 0.86f)
        ),
        "人" to listOf(
            seg("Phẩy trái", 0.52f to 0.18f, 0.38f to 0.54f, 0.18f to 0.84f),
            seg("Mác phải", 0.45f to 0.42f, 0.62f to 0.66f, 0.84f to 0.84f)
        ),
        "八" to listOf(
            seg("Phẩy trái", 0.40f to 0.34f, 0.30f to 0.60f, 0.18f to 0.80f),
            seg("Mác phải", 0.54f to 0.24f, 0.66f to 0.58f, 0.84f to 0.80f)
        ),
        "大" to listOf(
            seg("Ngang", 0.20f to 0.42f, 0.80f to 0.42f),
            seg("Phẩy dài", 0.50f to 0.16f, 0.44f to 0.54f, 0.18f to 0.84f),
            seg("Mác phải", 0.50f to 0.46f, 0.66f to 0.68f, 0.84f to 0.84f)
        ),
        "太" to listOf(
            seg("Ngang", 0.20f to 0.40f, 0.80f to 0.40f),
            seg("Phẩy dài", 0.50f to 0.16f, 0.44f to 0.52f, 0.18f to 0.82f),
            seg("Mác phải", 0.50f to 0.44f, 0.66f to 0.66f, 0.84f to 0.82f),
            seg("Chấm", 0.44f to 0.68f, 0.54f to 0.78f)
        ),
        "天" to listOf(
            seg("Ngang trên", 0.26f to 0.26f, 0.74f to 0.26f),
            seg("Ngang dưới", 0.18f to 0.48f, 0.82f to 0.48f),
            seg("Phẩy dài", 0.50f to 0.26f, 0.44f to 0.56f, 0.18f to 0.84f),
            seg("Mác phải", 0.50f to 0.50f, 0.66f to 0.70f, 0.84f to 0.84f)
        ),
        "口" to listOf(
            seg("Sổ trái", 0.26f to 0.28f, 0.28f to 0.74f),
            seg("Ngang gập", 0.26f to 0.28f, 0.74f to 0.28f, 0.72f to 0.74f),
            seg("Ngang đóng đáy", 0.28f to 0.74f, 0.72f to 0.74f)
        ),
        "日" to listOf(
            seg("Sổ trái", 0.28f to 0.20f, 0.28f to 0.82f),
            seg("Ngang gập", 0.28f to 0.20f, 0.72f to 0.20f, 0.72f to 0.82f),
            seg("Ngang giữa", 0.28f to 0.50f, 0.72f to 0.50f),
            seg("Ngang đáy", 0.28f to 0.82f, 0.72f to 0.82f)
        ),
        "月" to listOf(
            seg("Phẩy đứng trái", 0.32f to 0.18f, 0.32f to 0.56f, 0.22f to 0.84f),
            seg("Ngang gập móc", 0.32f to 0.18f, 0.70f to 0.18f, 0.70f to 0.84f, 0.60f to 0.78f),
            seg("Ngang giữa 1", 0.32f to 0.42f, 0.70f to 0.42f),
            seg("Ngang giữa 2", 0.30f to 0.60f, 0.70f to 0.60f)
        ),
        "上" to listOf(
            seg("Sổ thẳng", 0.48f to 0.18f, 0.48f to 0.78f),
            seg("Ngang ngắn", 0.48f to 0.46f, 0.74f to 0.46f),
            seg("Ngang đáy", 0.18f to 0.78f, 0.82f to 0.78f)
        ),
        "下" to listOf(
            seg("Ngang trên", 0.18f to 0.24f, 0.82f to 0.24f),
            seg("Sổ thẳng", 0.50f to 0.24f, 0.50f to 0.84f),
            seg("Chấm phải", 0.52f to 0.44f, 0.72f to 0.58f)
        ),
        "小" to listOf(
            seg("Sổ móc giữa", 0.50f to 0.18f, 0.50f to 0.82f, 0.40f to 0.74f),
            seg("Phẩy trái", 0.32f to 0.40f, 0.20f to 0.66f),
            seg("Chấm phải", 0.68f to 0.40f, 0.82f to 0.66f)
        ),
        "山" to listOf(
            seg("Sổ giữa", 0.50f to 0.20f, 0.50f to 0.78f),
            seg("Sổ gập ngang", 0.24f to 0.42f, 0.24f to 0.78f, 0.78f to 0.78f),
            seg("Sổ phải", 0.78f to 0.38f, 0.78f to 0.82f)
        ),
        "木" to listOf(
            seg("Ngang", 0.20f to 0.40f, 0.80f to 0.40f),
            seg("Sổ thẳng", 0.50f to 0.16f, 0.50f to 0.86f),
            seg("Phẩy trái", 0.50f to 0.40f, 0.34f to 0.64f, 0.18f to 0.80f),
            seg("Mác phải", 0.50f to 0.40f, 0.66f to 0.64f, 0.84f to 0.80f)
        ),
        "本" to listOf(
            seg("Ngang trên", 0.20f to 0.36f, 0.80f to 0.36f),
            seg("Sổ thẳng", 0.50f to 0.16f, 0.50f to 0.86f),
            seg("Phẩy trái", 0.50f to 0.36f, 0.34f to 0.60f, 0.18f to 0.76f),
            seg("Mác phải", 0.50f to 0.36f, 0.66f to 0.60f, 0.84f to 0.76f),
            seg("Ngang ngắn dưới", 0.32f to 0.70f, 0.68f to 0.70f)
        ),
        "水" to listOf(
            seg("Sổ móc giữa", 0.50f to 0.16f, 0.50f to 0.84f, 0.40f to 0.76f),
            seg("Ngang phẩy trái", 0.18f to 0.44f, 0.38f to 0.44f, 0.20f to 0.74f),
            seg("Phẩy ngắn phải", 0.78f to 0.30f, 0.54f to 0.50f),
            seg("Mác phải", 0.52f to 0.48f, 0.68f to 0.68f, 0.84f to 0.80f)
        ),
        "火" to listOf(
            seg("Chấm trái", 0.24f to 0.38f, 0.30f to 0.52f),
            seg("Phẩy ngắn phải", 0.76f to 0.34f, 0.62f to 0.50f),
            seg("Phẩy giữa", 0.50f to 0.18f, 0.44f to 0.56f, 0.20f to 0.84f),
            seg("Mác phải", 0.48f to 0.50f, 0.66f to 0.70f, 0.84f to 0.84f)
        ),
        "中" to listOf(
            seg("Sổ trái", 0.24f to 0.34f, 0.26f to 0.62f),
            seg("Ngang gập", 0.24f to 0.34f, 0.76f to 0.34f, 0.74f to 0.62f),
            seg("Ngang đáy khẩu", 0.26f to 0.60f, 0.74f to 0.60f),
            seg("Sổ dài giữa", 0.50f to 0.14f, 0.50f to 0.88f)
        ),
        "不" to listOf(
            seg("Ngang trên", 0.18f to 0.24f, 0.82f to 0.24f),
            seg("Phẩy trái", 0.54f to 0.24f, 0.38f to 0.52f, 0.18f to 0.74f),
            seg("Sổ thẳng", 0.50f to 0.38f, 0.50f to 0.86f),
            seg("Chấm dài phải", 0.56f to 0.46f, 0.80f to 0.70f)
        ),
        "个" to listOf(
            seg("Phẩy trái", 0.50f to 0.16f, 0.34f to 0.42f, 0.16f to 0.60f),
            seg("Mác phải", 0.50f to 0.18f, 0.68f to 0.42f, 0.84f to 0.58f),
            seg("Sổ thẳng", 0.50f to 0.42f, 0.50f to 0.86f)
        ),
        "了" to listOf(
            seg("Ngang gập", 0.24f to 0.24f, 0.74f to 0.24f, 0.50f to 0.46f),
            seg("Sổ móc", 0.50f to 0.44f, 0.50f to 0.84f, 0.38f to 0.76f)
        ),
        "子" to listOf(
            seg("Ngang gập", 0.26f to 0.22f, 0.72f to 0.22f, 0.50f to 0.42f),
            seg("Sổ móc", 0.50f to 0.42f, 0.50f to 0.84f, 0.38f to 0.76f),
            seg("Ngang dài", 0.16f to 0.54f, 0.84f to 0.54f)
        ),
        "女" to listOf(
            seg("Phẩy chấm", 0.46f to 0.18f, 0.32f to 0.58f, 0.76f to 0.80f),
            seg("Phẩy phải", 0.66f to 0.36f, 0.54f to 0.64f, 0.24f to 0.84f),
            seg("Ngang", 0.16f to 0.42f, 0.84f to 0.42f)
        ),
        "好" to listOf(
            seg("Bộ Nữ: Phẩy chấm", 0.34f to 0.18f, 0.22f to 0.56f, 0.44f to 0.76f),
            seg("Bộ Nữ: Phẩy", 0.44f to 0.38f, 0.36f to 0.64f, 0.18f to 0.84f),
            seg("Bộ Nữ: Hất ngang", 0.14f to 0.46f, 0.46f to 0.42f),
            seg("Bộ Tử: Ngang gập", 0.52f to 0.24f, 0.80f to 0.24f, 0.66f to 0.44f),
            seg("Bộ Tử: Sổ móc", 0.66f to 0.44f, 0.66f to 0.84f, 0.56f to 0.76f),
            seg("Bộ Tử: Ngang", 0.48f to 0.54f, 0.86f to 0.54f)
        ),
        "你" to listOf(
            seg("Nhân đứng: Phẩy", 0.34f to 0.18f, 0.24f to 0.42f, 0.14f to 0.58f),
            seg("Nhân đứng: Sổ", 0.26f to 0.40f, 0.26f to 0.86f),
            seg("Phẩy trên phải", 0.56f to 0.18f, 0.42f to 0.42f),
            seg("Ngang móc", 0.48f to 0.34f, 0.82f to 0.34f, 0.74f to 0.46f),
            seg("Sổ móc giữa", 0.62f to 0.36f, 0.62f to 0.84f, 0.52f to 0.76f),
            seg("Phẩy trái dưới", 0.48f to 0.54f, 0.38f to 0.76f),
            seg("Chấm phải dưới", 0.74f to 0.54f, 0.84f to 0.76f)
        ),
        "我" to listOf(
            seg("Phẩy ngắn trên", 0.44f to 0.20f, 0.20f to 0.30f),
            seg("Ngang dài", 0.16f to 0.46f, 0.84f to 0.42f),
            seg("Sổ móc trái", 0.34f to 0.26f, 0.34f to 0.84f, 0.24f to 0.76f),
            seg("Hất trái", 0.16f to 0.66f, 0.46f to 0.54f),
            seg("Nghiêng móc", 0.54f to 0.16f, 0.64f to 0.58f, 0.82f to 0.84f, 0.84f to 0.72f),
            seg("Phẩy cắt", 0.76f to 0.52f, 0.50f to 0.78f),
            seg("Chấm trên phải", 0.68f to 0.22f, 0.78f to 0.32f)
        ),
        "他" to listOf(
            seg("Nhân đứng: Phẩy", 0.34f to 0.18f, 0.22f to 0.42f, 0.14f to 0.58f),
            seg("Nhân đứng: Sổ", 0.26f to 0.40f, 0.26f to 0.86f),
            seg("Ngang gập móc", 0.38f to 0.46f, 0.82f to 0.36f, 0.78f to 0.68f, 0.70f to 0.62f),
            seg("Sổ giữa", 0.60f to 0.18f, 0.60f to 0.68f),
            seg("Sổ cong móc", 0.46f to 0.28f, 0.46f to 0.78f, 0.82f to 0.78f, 0.84f to 0.68f)
        ),
        "们" to listOf(
            seg("Nhân đứng: Phẩy", 0.32f to 0.18f, 0.22f to 0.42f, 0.14f to 0.58f),
            seg("Nhân đứng: Sổ", 0.24f to 0.40f, 0.24f to 0.86f),
            seg("Môn: Chấm", 0.46f to 0.20f, 0.52f to 0.30f),
            seg("Môn: Sổ trái", 0.44f to 0.34f, 0.44f to 0.84f),
            seg("Môn: Ngang gập móc", 0.56f to 0.26f, 0.82f to 0.26f, 0.82f to 0.84f, 0.72f to 0.76f)
        ),
        "在" to listOf(
            seg("Ngang trên", 0.18f to 0.30f, 0.82f to 0.30f),
            seg("Phẩy dài", 0.50f to 0.16f, 0.34f to 0.48f, 0.16f to 0.68f),
            seg("Sổ trái", 0.30f to 0.48f, 0.30f to 0.84f),
            seg("Thổ: Ngang", 0.42f to 0.56f, 0.76f to 0.56f),
            seg("Thổ: Sổ", 0.58f to 0.40f, 0.58f to 0.82f),
            seg("Thổ: Ngang đáy", 0.38f to 0.82f, 0.84f to 0.82f)
        ),
        "有" to listOf(
            seg("Ngang", 0.18f to 0.28f, 0.82f to 0.28f),
            seg("Phẩy dài", 0.48f to 0.16f, 0.32f to 0.44f, 0.16f to 0.64f),
            seg("Nguyệt: Sổ trái", 0.38f to 0.44f, 0.38f to 0.86f),
            seg("Nguyệt: Ngang gập móc", 0.38f to 0.44f, 0.74f to 0.44f, 0.74f to 0.86f, 0.64f to 0.78f),
            seg("Nguyệt: Ngang 1", 0.38f to 0.58f, 0.74f to 0.58f),
            seg("Nguyệt: Ngang 2", 0.38f to 0.72f, 0.74f to 0.72f)
        ),
        "国" to listOf(
            seg("Khung ngoài: Sổ trái", 0.20f to 0.18f, 0.20f to 0.84f),
            seg("Khung ngoài: Ngang gập", 0.20f to 0.18f, 0.80f to 0.18f, 0.80f to 0.84f),
            seg("Ngọc: Ngang 1", 0.32f to 0.34f, 0.68f to 0.34f),
            seg("Ngọc: Ngang 2", 0.34f to 0.50f, 0.66f to 0.50f),
            seg("Ngọc: Sổ giữa", 0.50f to 0.34f, 0.50f to 0.68f),
            seg("Ngọc: Ngang 3", 0.30f to 0.68f, 0.70f to 0.68f),
            seg("Ngọc: Chấm", 0.60f to 0.56f, 0.66f to 0.64f),
            seg("Đóng đáy khung", 0.20f to 0.84f, 0.80f to 0.84f)
        ),
        "学" to listOf(
            seg("Chấm trái", 0.28f to 0.16f, 0.34f to 0.26f),
            seg("Chấm giữa", 0.48f to 0.14f, 0.52f to 0.24f),
            seg("Phẩy phải", 0.72f to 0.16f, 0.64f to 0.28f),
            seg("Mái trái", 0.20f to 0.32f, 0.18f to 0.44f),
            seg("Mái ngang móc", 0.20f to 0.32f, 0.82f to 0.32f, 0.76f to 0.42f),
            seg("Tử: Ngang gập", 0.34f to 0.46f, 0.66f to 0.46f, 0.50f to 0.58f),
            seg("Tử: Sổ móc", 0.50f to 0.58f, 0.50f to 0.86f, 0.40f to 0.78f),
            seg("Tử: Ngang dài", 0.18f to 0.66f, 0.82f to 0.66f)
        ),
        "生" to listOf(
            seg("Phẩy ngắn", 0.34f to 0.22f, 0.22f to 0.44f),
            seg("Ngang 1", 0.28f to 0.36f, 0.76f to 0.36f),
            seg("Ngang 2", 0.28f to 0.56f, 0.74f to 0.56f),
            seg("Sổ giữa", 0.50f to 0.16f, 0.50f to 0.80f),
            seg("Ngang đáy", 0.18f to 0.80f, 0.84f to 0.80f)
        ),
        "见" to listOf(
            seg("Sổ trái", 0.30f to 0.20f, 0.30f to 0.58f),
            seg("Ngang gập", 0.30f to 0.20f, 0.70f to 0.20f, 0.70f to 0.58f),
            seg("Phẩy chân trái", 0.48f to 0.36f, 0.40f to 0.68f, 0.20f to 0.84f),
            seg("Sổ cong móc", 0.56f to 0.50f, 0.56f to 0.82f, 0.82f to 0.82f, 0.84f to 0.72f)
        ),
        "去" to listOf(
            seg("Ngang trên", 0.28f to 0.32f, 0.72f to 0.32f),
            seg("Sổ giữa", 0.50f to 0.16f, 0.50f to 0.50f),
            seg("Ngang dài", 0.18f to 0.50f, 0.82f to 0.50f),
            seg("Phẩy gập ngang", 0.48f to 0.50f, 0.26f to 0.78f, 0.74f to 0.74f),
            seg("Chấm phải", 0.66f to 0.62f, 0.80f to 0.82f)
        ),
        "来" to listOf(
            seg("Ngang trên", 0.26f to 0.28f, 0.74f to 0.28f),
            seg("Chấm trái", 0.30f to 0.36f, 0.36f to 0.46f),
            seg("Phẩy phải", 0.70f to 0.34f, 0.62f to 0.46f),
            seg("Ngang dài", 0.18f to 0.52f, 0.82f to 0.52f),
            seg("Sổ giữa", 0.50f to 0.16f, 0.50f to 0.86f),
            seg("Phẩy trái", 0.50f to 0.52f, 0.34f to 0.70f, 0.18f to 0.82f),
            seg("Mác phải", 0.50f to 0.52f, 0.66f to 0.70f, 0.84f to 0.82f)
        ),
        "书" to listOf(
            seg("Ngang gập", 0.26f to 0.26f, 0.68f to 0.26f, 0.66f to 0.42f),
            seg("Ngang gập móc", 0.18f to 0.44f, 0.78f to 0.44f, 0.74f to 0.76f, 0.64f to 0.70f),
            seg("Sổ thẳng", 0.48f to 0.16f, 0.48f to 0.86f),
            seg("Chấm", 0.62f to 0.20f, 0.74f to 0.28f)
        ),
        "字" to listOf(
            seg("Chấm nóc", 0.48f to 0.16f, 0.52f to 0.24f),
            seg("Mái trái", 0.22f to 0.28f, 0.20f to 0.40f),
            seg("Mái ngang móc", 0.22f to 0.28f, 0.80f to 0.28f, 0.74f to 0.38f),
            seg("Tử: Ngang gập", 0.34f to 0.44f, 0.66f to 0.44f, 0.50f to 0.56f),
            seg("Tử: Sổ móc", 0.50f to 0.56f, 0.50f to 0.86f, 0.40f to 0.78f),
            seg("Tử: Ngang dài", 0.18f to 0.64f, 0.82f to 0.64f)
        ),
        "汉" to listOf(
            seg("Ba chấm thủy 1", 0.22f to 0.22f, 0.30f to 0.28f),
            seg("Ba chấm thủy 2", 0.18f to 0.44f, 0.26f to 0.50f),
            seg("Ba chấm thủy: Hất", 0.20f to 0.78f, 0.30f to 0.60f),
            seg("Hựu: Ngang phẩy", 0.42f to 0.28f, 0.76f to 0.28f, 0.58f to 0.62f, 0.36f to 0.82f),
            seg("Hựu: Mác dài", 0.46f to 0.40f, 0.64f to 0.68f, 0.84f to 0.82f)
        ),
        "永" to listOf(
            seg("Chấm đỉnh (Trắc)", 0.46f to 0.14f, 0.54f to 0.24f),
            seg("Ngang gập sổ móc", 0.34f to 0.34f, 0.52f to 0.32f, 0.52f to 0.84f, 0.40f to 0.76f),
            seg("Ngang phẩy trái", 0.20f to 0.52f, 0.38f to 0.50f, 0.20f to 0.78f),
            seg("Phẩy ngắn phải", 0.76f to 0.36f, 0.54f to 0.52f),
            seg("Mác dài phải", 0.52f to 0.50f, 0.68f to 0.70f, 0.84f to 0.82f)
        ),
        "四" to listOf(
            seg("Sổ trái", 0.20f to 0.24f, 0.24f to 0.78f),
            seg("Ngang gập", 0.20f to 0.24f, 0.80f to 0.24f, 0.76f to 0.78f),
            seg("Phẩy trong", 0.42f to 0.24f, 0.38f to 0.54f, 0.30f to 0.64f),
            seg("Sổ cong trong", 0.58f to 0.24f, 0.58f to 0.58f, 0.72f to 0.58f),
            seg("Ngang đóng đáy", 0.24f to 0.78f, 0.76f to 0.78f)
        ),
        "五" to listOf(
            seg("Ngang trên", 0.24f to 0.22f, 0.76f to 0.22f),
            seg("Sổ hơi nghiêng", 0.48f to 0.22f, 0.40f to 0.80f),
            seg("Ngang gập giữa", 0.26f to 0.50f, 0.70f to 0.50f, 0.66f to 0.80f),
            seg("Ngang đáy", 0.16f to 0.80f, 0.84f to 0.80f)
        ),
        "六" to listOf(
            seg("Chấm đỉnh", 0.48f to 0.18f, 0.52f to 0.28f),
            seg("Ngang dài", 0.18f to 0.42f, 0.82f to 0.42f),
            seg("Phẩy trái", 0.40f to 0.56f, 0.22f to 0.80f),
            seg("Chấm phải", 0.60f to 0.56f, 0.80f to 0.80f)
        ),
        "七" to listOf(
            seg("Ngang hơi xiên", 0.18f to 0.46f, 0.82f to 0.38f),
            seg("Sổ cong móc", 0.46f to 0.18f, 0.46f to 0.78f, 0.80f to 0.78f, 0.82f to 0.66f)
        ),
        "九" to listOf(
            seg("Phẩy dài", 0.46f to 0.16f, 0.38f to 0.56f, 0.18f to 0.82f),
            seg("Ngang gập cong móc", 0.22f to 0.40f, 0.66f to 0.38f, 0.62f to 0.78f, 0.82f to 0.78f, 0.84f to 0.68f)
        )
    )

    fun guideFor(character: String): CharacterWritingGuide {
        val ch = character.trim().take(1).ifEmpty { "永" }
        val exact = exactGuides[ch]
        if (exact != null) {
            return CharacterWritingGuide.ExactStrokes(character = ch, strokes = exact)
        }
        return buildProgressiveZoneGuide(ch)
    }

    /**
     * Builds a smooth 4-stage progressive guide following classical Chinese writing flow:
     * Top-Left -> Top-Right -> Bottom-Left -> Bottom-Right (先上后下, 先左后右).
     */
    private fun buildProgressiveZoneGuide(ch: String): CharacterWritingGuide.ProgressiveZones {
        val zones = listOf(
            NormalizedZone(
                left = 0.0f, top = 0.0f, right = 0.54f, bottom = 0.52f,
                hintStart = pt(0.22f, 0.22f), hintEnd = pt(0.46f, 0.44f),
                label = "Phần 1 • Trên trái"
            ),
            NormalizedZone(
                left = 0.46f, top = 0.0f, right = 1.0f, bottom = 0.52f,
                hintStart = pt(0.54f, 0.22f), hintEnd = pt(0.78f, 0.44f),
                label = "Phần 2 • Trên phải"
            ),
            NormalizedZone(
                left = 0.0f, top = 0.48f, right = 0.54f, bottom = 1.0f,
                hintStart = pt(0.22f, 0.56f), hintEnd = pt(0.46f, 0.78f),
                label = "Phần 3 • Dưới trái"
            ),
            NormalizedZone(
                left = 0.46f, top = 0.48f, right = 1.0f, bottom = 1.0f,
                hintStart = pt(0.54f, 0.56f), hintEnd = pt(0.78f, 0.78f),
                label = "Phần 4 • Dưới phải"
            )
        )
        return CharacterWritingGuide.ProgressiveZones(character = ch, zones = zones)
    }

    /**
     * Evaluates whether a user-drawn stroke reasonably follows the target stroke guide
     * (forgiving tolerance so writing feels responsive and encouraging on phone touchscreens).
     */
    fun matchesExactStroke(
        userPoints: List<NormalizedPoint>,
        target: StrokeGuideSegment
    ): Boolean {
        if (userPoints.isEmpty() || target.points.size < 2) return false
        val targetStart = target.points.first()
        val targetEnd = target.points.last()
        val targetSpan = hypot(targetEnd.x - targetStart.x, targetEnd.y - targetStart.y)

        val userStart = userPoints.first()
        val userEnd = userPoints.last()
        val userSpan = hypot(userEnd.x - userStart.x, userEnd.y - userStart.y)

        // Short dot strokes (chấm) accept a tap/short stroke near the target center
        if (targetSpan < 0.16f) {
            val midX = (targetStart.x + targetEnd.x) / 2f
            val midY = (targetStart.y + targetEnd.y) / 2f
            val minDist = userPoints.minOf { hypot(it.x - midX, it.y - midY) }
            return minDist <= 0.28f
        }

        // Reject accidental tiny taps for longer strokes
        if (userSpan < (targetSpan * 0.28f).coerceAtLeast(0.06f)) return false

        val startDist = hypot(userStart.x - targetStart.x, userStart.y - targetStart.y)
        val endDist = hypot(userEnd.x - targetEnd.x, userEnd.y - targetEnd.y)

        // Allow generous touch tolerance (0.30 normalized radius) and also check polyline coverage
        if (startDist <= 0.30f && endDist <= 0.32f) return true

        // Fallback check: average distance of user points to target vertices
        val hitsTargetStart = userPoints.any { hypot(it.x - targetStart.x, it.y - targetStart.y) <= 0.26f }
        val hitsTargetEnd = userPoints.any { hypot(it.x - targetEnd.x, it.y - targetEnd.y) <= 0.28f }
        return hitsTargetStart && hitsTargetEnd
    }

    /**
     * Checks if the user drew a meaningful stroke inside or across the active progressive zone.
     */
    fun matchesProgressiveZone(
        userPoints: List<NormalizedPoint>,
        zone: NormalizedZone
    ): Boolean {
        if (userPoints.isEmpty()) return false
        val pad = 0.14f
        val insideCount = userPoints.count { p ->
            p.x in (zone.left - pad)..(zone.right + pad) &&
                p.y in (zone.top - pad)..(zone.bottom + pad)
        }
        val first = userPoints.first()
        val last = userPoints.last()
        val travel = hypot(last.x - first.x, last.y - first.y)
        val hasIntent = travel >= 0.04f || abs(last.x - first.x) + abs(last.y - first.y) >= 0.04f || userPoints.size >= 3
        return hasIntent && insideCount >= 1
    }
}
