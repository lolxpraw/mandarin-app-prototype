package com.example.data.seed

import com.example.data.model.DeckAccent

internal object Hsk1CoursePart2 {

    val decks: List<CourseDeckSeed> = listOf(
        CourseDeckSeed(
            title = "HSK 1 • Bài 09: 你儿子在哪儿工作",
            description = "Hỏi vị trí với 在, nơi làm việc và các nghề nghiệp/thành viên gia đình.",
            category = "HSK 1",
            accentKey = DeckAccent.INDIGO.key,
            cards = listOf(
                CourseCardSeed("小", "xiǎo", "Nhỏ / Bé", "小猫在哪儿？", "Con mèo nhỏ ở đâu?"),
                CourseCardSeed("猫", "māo", "Con mèo", "小猫在椅子下面。", "Con mèo ở dưới gầm ghế."),
                CourseCardSeed("在", "zài", "Ở / Đang", "我在医院工作。", "Tôi làm việc ở bệnh viện."),
                CourseCardSeed("狗", "gǒu", "Con chó", "小狗在椅子下面睡觉。", "Con chó nhỏ đang ngủ dưới ghế."),
                CourseCardSeed("椅子", "yǐzi", "Cái ghế", "请坐这把椅子。", "Mời ngồi chiếc ghế này."),
                CourseCardSeed("下", "xià", "Dưới / Xuống", "书在椅子下面。", "Quyển sách ở dưới ghế."),
                CourseCardSeed("哪儿", "nǎr", "Ở đâu", "你儿子在哪儿工作？", "Con trai bạn làm việc ở đâu?"),
                CourseCardSeed("工作", "gōngzuò", "Làm việc / Công việc", "我爸爸在医院工作。", "Bố tôi làm việc tại bệnh viện."),
                CourseCardSeed("儿子", "érzi", "Con trai", "我儿子是一名医生。", "Con trai tôi là một bác sĩ."),
                CourseCardSeed("医院", "yīyuàn", "Bệnh viện", "医院在学校前面。", "Bệnh viện ở phía trước trường học."),
                CourseCardSeed("医生", "yīshēng", "Bác sĩ", "王医生非常忙。", "Bác sĩ Vương rất bận."),
                CourseCardSeed("爸爸", "bàba", "Bố / Ba", "爸爸在家看报纸。", "Bố đang đọc báo ở nhà.")
            )
        ),
        CourseDeckSeed(
            title = "HSK 1 • Bài 10: 我能坐这儿吗",
            description = "Diễn đạt vị trí đồ vật với 上/里/前面/后面 và xin phép với 能.",
            category = "HSK 1",
            accentKey = DeckAccent.PLUM.key,
            cards = listOf(
                CourseCardSeed("桌子", "zhuōzi", "Cái bàn", "桌子上有一个电脑。", "Trên bàn có một chiếc máy tính."),
                CourseCardSeed("上", "shàng", "Trên / Lên", "杯子在桌子上。", "Cái cốc ở trên bàn."),
                CourseCardSeed("电脑", "diànnǎo", "Máy tính", "我用电脑写汉字。", "Tôi dùng máy tính để viết chữ Hán."),
                CourseCardSeed("和", "hé", "Và", "桌子上有一台电脑和一本书。", "Trên bàn có một máy tính và một quyển sách."),
                CourseCardSeed("里", "lǐ", "Bên trong", "杯子里有茶。", "Trong cốc có trà."),
                CourseCardSeed("前面", "qiánmiàn", "Phía trước", "前面那个人叫王方。", "Người phía trước kia tên là Vương Phương."),
                CourseCardSeed("后面", "hòumiàn", "Phía sau", "后面那个人是我的同学。", "Người phía sau là bạn học của tôi."),
                CourseCardSeed("没", "méi", "Không / Chưa (phủ định 有)", "这儿没有人。", "Ở đây không có ai cả."),
                CourseCardSeed("能", "néng", "Có thể", "请问，我能坐这儿吗？", "Xin hỏi tôi có thể ngồi đây không?"),
                CourseCardSeed("坐", "zuò", "Ngồi / Đi (phương tiện)", "请坐！", "Mời ngồi!")
            )
        ),
        CourseDeckSeed(
            title = "HSK 1 • Bài 11: 现在几点",
            description = "Xem giờ, hỏi thời gian sinh hoạt hằng ngày và hẹn xem phim.",
            category = "HSK 1",
            accentKey = DeckAccent.CINNABAR.key,
            cards = listOf(
                CourseCardSeed("现在", "xiànzài", "Bây giờ", "现在几点？", "Bây giờ mấy giờ rồi?"),
                CourseCardSeed("点", "diǎn", "Giờ", "现在十点十分。", "Bây giờ là 10 giờ 10 phút."),
                CourseCardSeed("分钟", "fēnzhōng", "Phút", "请等我十分钟。", "Xin đợi tôi 10 phút."),
                CourseCardSeed("中午", "zhōngwǔ", "Buổi trưa", "中午十二点我们吃饭。", "12 giờ trưa chúng tôi ăn cơm."),
                CourseCardSeed("时候", "shíhou", "Lúc / Khi", "你什么时候回家？", "Khi nào bạn về nhà?"),
                CourseCardSeed("回", "huí", "Trở về / Quay lại", "下午五点我回家。", "5 giờ chiều tôi về nhà."),
                CourseCardSeed("我们", "wǒmen", "Chúng tôi / Chúng ta", "我们什么时候去看电影？", "Khi nào chúng ta đi xem phim?"),
                CourseCardSeed("电影", "diànyǐng", "Phim điện ảnh", "下午六点三十分看电影。", "6 giờ 30 chiều xem phim."),
                CourseCardSeed("住", "zhù", "Sống / Ở", "爸爸在北京住三天。", "Bố ở Bắc Kinh ba ngày."),
                CourseCardSeed("北京", "Běijīng", "Bắc Kinh", "星期五前他能回北京。", "Trước thứ Sáu ông ấy có thể về Bắc Kinh.")
            )
        ),
        CourseDeckSeed(
            title = "HSK 1 • Bài 12: 明天天气怎么样",
            description = "Hỏi đáp thời tiết với 怎么样, cấu trúc 太...了 và hỏi thăm sức khỏe.",
            category = "HSK 1",
            accentKey = DeckAccent.OCHRE.key,
            cards = listOf(
                CourseCardSeed("天气", "tiānqì", "Thời tiết", "昨天北京的天气怎么样？", "Hôm qua thời tiết Bắc Kinh thế nào?"),
                CourseCardSeed("怎么样", "zěnmeyàng", "Thế nào / Ra sao", "明天天气怎么样？", "Ngày mai thời tiết thế nào?"),
                CourseCardSeed("太", "tài", "Quá / Lắm", "太热了！", "Nóng quá rồi!", "Thường đi cùng 了 ở cuối câu."),
                CourseCardSeed("热", "rè", "Nóng", "昨天太热了。", "Hôm qua nóng quá."),
                CourseCardSeed("冷", "lěng", "Lạnh", "今天不太冷。", "Hôm nay không lạnh lắm."),
                CourseCardSeed("下雨", "xiàyǔ", "Trời mưa", "今天会下雨吗？", "Hôm nay trời có mưa không?"),
                CourseCardSeed("小姐", "xiǎojiě", "Cô / Tiểu thư", "王小姐今天会来吗？", "Cô Vương hôm nay có đến không?"),
                CourseCardSeed("来", "lái", "Đến / Tới", "天气太冷了，她不会来。", "Trời lạnh quá, cô ấy sẽ không đến."),
                CourseCardSeed("爱", "ài", "Yêu / Thích", "她很爱吃水果。", "Cô ấy rất thích ăn trái cây."),
                CourseCardSeed("水果", "shuǐguǒ", "Hoa quả / Trái cây", "多吃水果对身体好。", "Ăn nhiều trái cây tốt cho sức khỏe."),
                CourseCardSeed("水", "shuǐ", "Nước", "请多喝水。", "Hãy uống nhiều nước nhé.")
            )
        ),
        CourseDeckSeed(
            title = "HSK 1 • Bài 13: 他在学做中国菜呢",
            description = "Thì hiện tại tiếp diễn 在...呢, gọi điện thoại và hoạt động hằng ngày.",
            category = "HSK 1",
            accentKey = DeckAccent.JADE.key,
            cards = listOf(
                CourseCardSeed("喂", "wèi", "Alô (khi nghe điện thoại)", "喂，你在做什么呢？", "Alô, bạn đang làm gì thế?"),
                CourseCardSeed("学习", "xuéxí", "Học tập", "他在学习汉语呢。", "Anh ấy đang học tiếng Hán."),
                CourseCardSeed("上午", "shàngwǔ", "Buổi sáng", "上午你在做什么？", "Buổi sáng bạn làm gì?"),
                CourseCardSeed("睡觉", "shuìjiào", "Ngủ", "我在睡觉呢。", "Tôi đang ngủ."),
                CourseCardSeed("电视", "diànshì", "Ti vi", "大卫在看电视呢。", "David đang xem ti vi."),
                CourseCardSeed("喜欢", "xǐhuan", "Thích", "他非常喜欢看电视。", "Anh ấy rất thích xem ti vi."),
                CourseCardSeed("打电话", "dǎ diànhuà", "Gọi điện thoại", "你给李老师打电话了吗？", "Bạn đã gọi điện cho cô Lý chưa?"),
                CourseCardSeed("电话", "diànhuà", "Điện thoại", "我的电话号码是82304155。", "Số điện thoại của tôi là 82304155."),
                CourseCardSeed("听", "tīng", "Nghe", "我每天听汉语录音。", "Mỗi ngày tôi nghe ghi âm tiếng Hán."),
                CourseCardSeed("说话", "shuōhuà", "Nói chuyện", "他们正在教室里说话。", "Họ đang nói chuyện trong lớp.")
            )
        ),
        CourseDeckSeed(
            title = "HSK 1 • Bài 14: 她买了不少衣服",
            description = "Kể việc đã xảy ra với 了, mua sắm quần áo và nhận xét vẻ đẹp.",
            category = "HSK 1",
            accentKey = DeckAccent.INDIGO.key,
            cards = listOf(
                CourseCardSeed("东西", "dōngxi", "Đồ vật / Thứ", "昨天上午你去买东西了吗？", "Sáng hôm qua bạn có đi mua đồ không?"),
                CourseCardSeed("苹果", "píngguǒ", "Quả táo", "我买了一点儿苹果。", "Tôi đã mua một ít táo."),
                CourseCardSeed("看见", "kànjiàn", "Nhìn thấy", "你看见张先生了吗？", "Bạn có nhìn thấy ông Trương không?"),
                CourseCardSeed("先生", "xiānsheng", "Ông / Ngài / Chồng", "张先生去学开车了。", "Ông Trương đi học lái xe rồi."),
                CourseCardSeed("开", "kāi", "Mở / Lái (xe)", "他开车去医院了。", "Anh ấy lái xe đến bệnh viện rồi."),
                CourseCardSeed("衣服", "yīfu", "Quần áo", "王方买了不少衣服。", "Vương Phương đã mua không ít quần áo."),
                CourseCardSeed("漂亮", "piàoliang", "Xinh đẹp", "这些衣服都很漂亮。", "Những bộ quần áo này đều rất đẹp."),
                CourseCardSeed("少", "shǎo", "Ít", "今天商店里的人很少。", "Hôm nay trong cửa hàng có rất ít người."),
                CourseCardSeed("看见", "kànjiàn", "Trông thấy", "我看见他在门外。", "Tôi thấy anh ấy ngoài cửa.")
            ).distinctBy { it.hanzi }
        ),
        CourseDeckSeed(
            title = "HSK 1 • Bài 15: 我是坐飞机来的",
            description = "Cấu trúc nhấn mạnh 是...的, phương tiện giao thông và gặp gỡ ở nhà hàng.",
            category = "HSK 1",
            accentKey = DeckAccent.PLUM.key,
            cards = listOf(
                CourseCardSeed("认识", "rènshi", "Quen biết", "你们是怎么认识的？", "Các bạn quen nhau bằng cách nào?"),
                CourseCardSeed("年", "nián", "Năm", "我们是2011年认识的。", "Chúng tôi quen nhau năm 2011."),
                CourseCardSeed("饭店", "fàndiàn", "Nhà hàng / Khách sạn", "我是在饭店认识他的。", "Tôi quen anh ấy ở khách sạn."),
                CourseCardSeed("出租车", "chūzūchē", "Xe taxi", "我们是坐出租车来的。", "Chúng tôi đi taxi đến."),
                CourseCardSeed("高兴", "gāoxìng", "Vui vẻ / Hào hứng", "很高兴认识你！", "Rất vui được làm quen với bạn!"),
                CourseCardSeed("飞机", "fēijī", "Máy bay", "李老师是坐飞机来北京的。", "Cô Lý đi máy bay đến Bắc Kinh."),
                CourseCardSeed("火车站", "huǒchēzhàn", "Ga tàu hỏa", "我去火车站接朋友。", "Tôi ra ga tàu hỏa đón bạn.")
            )
        )
    )

    val lessons: List<CourseLessonSeed> = listOf(
        CourseLessonSeed(
            title = "HSK 1 • Bài 09: 你儿子在哪儿工作",
            topic = "Địa điểm",
            level = "HSK 1",
            summary = "Giáo trình chuẩn HSK 1 — Hỏi vị trí đồ vật, con vật và nơi làm việc bằng 在.",
            sentences = listOf(
                CourseSentenceSeed("A", "小猫在哪儿？", "Xiǎo māo zài nǎr?", "Con mèo nhỏ ở đâu?", "Chủ ngữ + 在 + phương vị/địa điểm."),
                CourseSentenceSeed("B", "小猫在那儿，小狗在椅子下面。", "Xiǎo māo zài nàr, xiǎo gǒu zài yǐzi xiàmiàn.", "Con mèo ở đằng kia, còn con chó ở dưới gầm ghế.", "下面 nghĩa là phía dưới."),
                CourseSentenceSeed("A", "你在哪儿工作？你儿子在哪儿工作？", "Nǐ zài nǎr gōngzuò? Nǐ érzi zài nǎr gōngzuò?", "Bạn làm việc ở đâu? Con trai bạn làm việc ở đâu?", "在 + địa điểm đứng TRƯỚC động từ."),
                CourseSentenceSeed("B", "我在学校工作，我儿子在医院工作，他是医生。", "Wǒ zài xuéxiào gōngzuò, wǒ érzi zài yīyuàn gōngzuò, tā shì yīshēng.", "Tôi làm việc ở trường học, con trai tôi làm ở bệnh viện, nó là bác sĩ.", "Giới thiệu đồng thời nơi làm việc và nghề nghiệp.")
            )
        ),
        CourseLessonSeed(
            title = "HSK 1 • Bài 10: 我能坐这儿吗",
            topic = "Vị trí",
            level = "HSK 1",
            summary = "Giáo trình chuẩn HSK 1 — Câu tồn tại với 有, từ chỉ phương vị và xin phép với 能.",
            sentences = listOf(
                CourseSentenceSeed("A", "桌子上有什么？", "Zhuōzi shàng yǒu shénme?", "Trên bàn có cái gì?", "Nơi chốn + 有 + vật: ở đâu có gì."),
                CourseSentenceSeed("B", "桌子上有一个电脑和一本书。杯子里有茶。", "Zhuōzi shàng yǒu yí gè diànnǎo hé yì běn shū. Bēizi lǐ yǒu chá.", "Trên bàn có một máy tính và một quyển sách. Trong cốc có trà.", "和 chỉ dùng để nối danh từ/cụm danh từ."),
                CourseSentenceSeed("A", "前面那个人叫什么名字？后面那个人呢？", "Qiánmiàn nàge rén jiào shénme míngzi? Hòumiàn nàge rén ne?", "Người phía trước kia tên là gì? Còn người phía sau?", "前面 (phía trước) / 后面 (phía sau)."),
                CourseSentenceSeed("B", "这儿没有人。请问，我能坐这儿吗？— 请坐！", "Zhèr méiyǒu rén. Qǐngwèn, wǒ néng zuò zhèr ma? — Qǐng zuò!", "Ở đây không có ai. Xin hỏi tôi ngồi đây được không? — Mời ngồi!", "能 + động từ dùng để xin phép lịch sự.")
            )
        ),
        CourseLessonSeed(
            title = "HSK 1 • Bài 11: 现在几点",
            topic = "Thời gian",
            level = "HSK 1",
            summary = "Giáo trình chuẩn HSK 1 — Nói giờ phút và lịch trình hằng ngày.",
            sentences = listOf(
                CourseSentenceSeed("A", "现在几点？", "Xiànzài jǐ diǎn?", "Bây giờ là mấy giờ?", "Dùng 几点 để hỏi giờ."),
                CourseSentenceSeed("B", "现在十点十分。中午几点吃饭？", "Xiànzài shí diǎn shí fēn. Zhōngwǔ jǐ diǎn chīfàn?", "Bây giờ 10 giờ 10 phút. Trưa mấy giờ ăn cơm?", "Số + 点 + số + 分."),
                CourseSentenceSeed("A", "十二点吃饭。你什么时候回家？", "Shí'èr diǎn chīfàn. Nǐ shénme shíhou huíjiā?", "12 giờ ăn cơm. Khi nào bạn về nhà?", "什么时候: khi nào / lúc nào."),
                CourseSentenceSeed("B", "下午五点回家。我们六点半去看电影吧！", "Xiàwǔ wǔ diǎn huíjiā. Wǒmen liù diǎn bàn qù kàn diànyǐng ba!", "5 giờ chiều về nhà. 6 giờ rưỡi chúng ta đi xem phim nhé!", "半 (rưỡi) = 30 phút.")
            )
        ),
        CourseLessonSeed(
            title = "HSK 1 • Bài 12: 明天天气怎么样",
            topic = "Thời tiết",
            level = "HSK 1",
            summary = "Giáo trình chuẩn HSK 1 — Hỏi thời tiết, diễn đạt mức độ với 太...了 và dự đoán với 会.",
            sentences = listOf(
                CourseSentenceSeed("A", "昨天北京的天气怎么样？", "Zuótiān Běijīng de tiānqì zěnmeyàng?", "Hôm qua thời tiết Bắc Kinh thế nào?", "怎么样 đặt cuối câu hỏi tình trạng."),
                CourseSentenceSeed("B", "太热了！明天呢？明天天气怎么样？", "Tài rè le! Míngtiān ne? Míngtiān tiānqì zěnmeyàng?", "Nóng quá! Còn ngày mai thời tiết thế nào?", "太 + tính từ + 了 biểu thị mức độ cao."),
                CourseSentenceSeed("A", "明天天气很好，不冷不热。今天会下雨吗？", "Míngtiān tiānqì hěn hǎo, bù lěng bú rè. Jīntiān huì xiàyǔ ma?", "Mai thời tiết đẹp, không lạnh không nóng. Hôm nay trời có mưa không?", "会 biểu thị khả năng sẽ xảy ra."),
                CourseSentenceSeed("B", "今天不会下雨。天冷了，请多喝热水，多吃水果。", "Jīntiān bú huì xiàyǔ. Tiān lěng le, qǐng duō hē rè shuǐ, duō chī shuǐguǒ.", "Hôm nay không mưa đâu. Trời lạnh rồi, nhớ uống nhiều nước ấm và ăn trái cây.", "多 + động từ: khuyên làm gì đó nhiều hơn.")
            )
        ),
        CourseLessonSeed(
            title = "HSK 1 • Bài 13: 他在学做中国菜呢",
            topic = "Đời sống",
            level = "HSK 1",
            summary = "Giáo trình chuẩn HSK 1 — Diễn tả hành động đang diễn ra với 在...呢 và gọi điện thoại.",
            sentences = listOf(
                CourseSentenceSeed("A", "喂，你在做什么呢？", "Wèi, nǐ zài zuò shénme ne?", "Alô, bạn đang làm gì thế?", "在 + động từ + 呢: đang làm gì đó."),
                CourseSentenceSeed("B", "我在看书呢。大卫也在看书吗？", "Wǒ zài kànshū ne. Dàwèi yě zài kànshū ma?", "Tôi đang đọc sách. David cũng đang đọc sách à?", "呢 làm câu nói tự nhiên và mềm mại hơn."),
                CourseSentenceSeed("A", "他没看书，他在学做中国菜呢。", "Tā méi kànshū, tā zài xué zuò Zhōngguó cài ne.", "Cậu ấy không đọc sách, cậu ấy đang học nấu món Trung Quốc.", "Phủ định đang làm gì dùng 没(在)."),
                CourseSentenceSeed("B", "昨天上午你在做什么？— 我在睡觉呢。你给我打电话了吗？", "Zuótiān shàngwǔ nǐ zài zuò shénme? — Wǒ zài shuìjiào ne. Nǐ gěi wǒ dǎ diànhuà le ma?", "Sáng hôm qua bạn làm gì? — Tôi đang ngủ. Bạn có gọi cho tôi à?", "给 + ai + 打电话: gọi điện cho ai.")
            )
        ),
        CourseLessonSeed(
            title = "HSK 1 • Bài 14: 她买了不少衣服",
            topic = "Mua sắm",
            level = "HSK 1",
            summary = "Giáo trình chuẩn HSK 1 — Dùng 了 biểu thị hoàn thành và kể chuyện mua sắm.",
            sentences = listOf(
                CourseSentenceSeed("A", "昨天上午你去哪儿了？", "Zuótiān shàngwǔ nǐ qù nǎr le?", "Sáng hôm qua bạn đã đi đâu?", "了 cuối câu xác nhận việc đã xảy ra."),
                CourseSentenceSeed("B", "我去商店买东西了，买了一点儿苹果。", "Wǒ qù shāngdiàn mǎi dōngxi le, mǎi le yìdiǎnr píngguǒ.", "Tôi đi cửa hàng mua đồ, mua một ít táo.", "Động từ + 了 + số lượng + danh từ."),
                CourseSentenceSeed("A", "你看见张先生了吗？", "Nǐ kànjiàn Zhāng xiānsheng le ma?", "Bạn có thấy ông Trương không?", "Phủ định dùng 没看见 (bỏ 了)."),
                CourseSentenceSeed("B", "看见了，他去学开车了。王方买了不少漂亮的衣服。", "Kànjiàn le, tā qù xué kāichē le. Wáng Fāng mǎi le bùshǎo piàoliang de yīfu.", "Thấy rồi, ông ấy đi học lái xe. Vương Phương mua không ít quần áo đẹp.", "不少 nghĩa là không ít / khá nhiều.")
            )
        ),
        CourseLessonSeed(
            title = "HSK 1 • Bài 15: 我是坐飞机来的",
            topic = "Du lịch",
            level = "HSK 1",
            summary = "Giáo trình chuẩn HSK 1 — Cấu trúc nhấn mạnh 是...的 hỏi thời gian, nơi chốn, phương tiện.",
            sentences = listOf(
                CourseSentenceSeed("A", "你和李小姐是什么时候认识的？", "Nǐ hé Lǐ xiǎojiě shì shénme shíhou rènshi de?", "Bạn và cô Lý quen nhau khi nào vậy?", "是...的 nhấn mạnh thời gian việc đã xảy ra."),
                CourseSentenceSeed("B", "我们是2011年9月认识的。", "Wǒmen shì èr líng yī yī nián jiǔ yuè rènshi de.", "Chúng tôi quen nhau tháng 9 năm 2011.", "Năm đọc từng chữ số một."),
                CourseSentenceSeed("A", "你们是在哪儿认识的？", "Nǐmen shì zài nǎr rènshi de?", "Hai người quen nhau ở đâu thế?", "是...的 nhấn mạnh địa điểm."),
                CourseSentenceSeed("B", "我们是在学校认识的。你是怎么来北京的？— 我是坐飞机来的。", "Wǒmen shì zài xuéxiào rènshi de. Nǐ shì zěnme lái Běijīng de? — Wǒ shì zuò fēijī lái de.", "Chúng tôi quen nhau ở trường. Bạn đến Bắc Kinh bằng gì? — Tôi đi máy bay đến.", "坐 + phương tiện + 来/去.")
            )
        )
    )
}
