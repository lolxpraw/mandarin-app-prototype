package com.example.data.seed

import com.example.data.model.DeckAccent

internal object Hsk2CoursePart1 {

    val decks: List<CourseDeckSeed> = listOf(
        CourseDeckSeed(
            title = "HSK 2 • Bài 01: 九月去北京旅游最好",
            description = "Bàn về mùa du lịch, thể thao và dùng 要 / 最 / 为什么 trong giao tiếp.",
            category = "HSK 2",
            accentKey = DeckAccent.CINNABAR.key,
            cards = listOf(
                CourseCardSeed("旅游", "lǚyóu", "Du lịch", "九月去北京旅游最好。", "Tháng 9 đi du lịch Bắc Kinh là tốt nhất."),
                CourseCardSeed("觉得", "juéde", "Cảm thấy / Cho rằng", "我觉得九月的天气最舒服。", "Tôi cảm thấy thời tiết tháng 9 dễ chịu nhất."),
                CourseCardSeed("最", "zuì", "Nhất (so sánh nhất)", "我最喜欢踢足球。", "Tôi thích đá bóng nhất."),
                CourseCardSeed("为什么", "wèishénme", "Tại sao", "为什么九月去北京最好？", "Tại sao tháng 9 đi Bắc Kinh lại tốt nhất?"),
                CourseCardSeed("运动", "yùndòng", "Vận động / Thể thao", "你喜欢什么运动？", "Bạn thích môn thể thao nào?"),
                CourseCardSeed("踢足球", "tī zúqiú", "Đá bóng", "下午我们一起去踢足球吧。", "Buổi chiều chúng ta cùng đi đá bóng nhé."),
                CourseCardSeed("一起", "yìqǐ", "Cùng nhau", "我们一起学习汉语。", "Chúng ta cùng nhau học tiếng Hán."),
                CourseCardSeed("要", "yào", "Muốn / Sẽ / Cần", "我要买一把新椅子。", "Tôi muốn mua một chiếc ghế mới."),
                CourseCardSeed("新", "xīn", "Mới", "这是一本新书。", "Đây là một cuốn sách mới."),
                CourseCardSeed("它", "tā", "Nó (động vật, đồ vật)", "这只小猫很可爱，我很喜欢它。", "Chú mèo con này rất dễ thương, tôi rất thích nó."),
                CourseCardSeed("眼睛", "yǎnjing", "Đôi mắt", "它的眼睛又大又亮。", "Đôi mắt của nó vừa to vừa sáng.")
            )
        ),
        CourseDeckSeed(
            title = "HSK 2 • Bài 02: 我每天六点起床",
            description = "Thói quen sinh hoạt mỗi ngày với 每, tập thể dục và hỏi thăm sức khỏe.",
            category = "HSK 2",
            accentKey = DeckAccent.OCHRE.key,
            cards = listOf(
                CourseCardSeed("生病", "shēngbìng", "Bị ốm / Sinh bệnh", "大卫昨天生病了。", "David hôm qua bị ốm rồi."),
                CourseCardSeed("每", "měi", "Mỗi", "我每天六点起床。", "Mỗi ngày tôi thức dậy lúc 6 giờ."),
                CourseCardSeed("早上", "zǎoshang", "Buổi sáng sớm", "早上我喜欢去公园跑步。", "Buổi sáng tôi thích ra công viên chạy bộ."),
                CourseCardSeed("跑步", "pǎobù", "Chạy bộ", "他每天早上跑步半小时。", "Anh ấy chạy bộ nửa tiếng mỗi sáng."),
                CourseCardSeed("起床", "qǐchuáng", "Thức dậy / Rời giường", "你每天几点起床？", "Mỗi ngày bạn dậy lúc mấy giờ?"),
                CourseCardSeed("药", "yào", "Thuốc", "医生让我每天吃药。", "Bác sĩ bảo tôi uống thuốc mỗi ngày."),
                CourseCardSeed("身体", "shēntǐ", "Cơ thể / Sức khỏe", "现在你的身体怎么样？", "Bây giờ sức khỏe của bạn thế nào?"),
                CourseCardSeed("出院", "chūyuàn", "Xuất viện", "他星期一就可以出院了。", "Thứ Hai anh ấy có thể xuất viện rồi."),
                CourseCardSeed("高", "gāo", "Cao", "大卫很高，有一米八。", "David rất cao, cao 1 mét 8."),
                CourseCardSeed("知道", "zhīdào", "Biết", "你知道他的电话号码吗？", "Bạn có biết số điện thoại của anh ấy không?"),
                CourseCardSeed("休息", "xiūxi", "Nghỉ ngơi", "工作太累了，休息一下吧。", "Làm việc mệt quá, nghỉ ngơi một chút đi."),
                CourseCardSeed("忙", "máng", "Bận rộn", "张老师最近非常忙。", "Thầy Trương dạo này rất bận."),
                CourseCardSeed("时间", "shíjiān", "Thời gian", "你明天有时间吗？", "Ngày mai bạn có thời gian không?")
            )
        ),
        CourseDeckSeed(
            title = "HSK 2 • Bài 03: 左边那个红色的是我的",
            description = "Cụm chữ 的, màu sắc, vị trí trái/phải và tặng quà với 送.",
            category = "HSK 2",
            accentKey = DeckAccent.JADE.key,
            cards = listOf(
                CourseCardSeed("手表", "shǒubiǎo", "Đồng hồ đeo tay", "这块手表三千多块钱。", "Chiếc đồng hồ này hơn ba nghìn tệ."),
                CourseCardSeed("千", "qiān", "Nghìn (1.000)", "这台电脑五千块。", "Chiếc máy tính này năm nghìn tệ."),
                CourseCardSeed("报纸", "bàozhǐ", "Báo giấy", "爸爸每天早上看报纸。", "Bố đọc báo mỗi buổi sáng."),
                CourseCardSeed("送", "sòng", "Tặng / Tiễn / Giao", "这是朋友送我的生日礼物。", "Đây là quà sinh nhật bạn tặng tôi."),
                CourseCardSeed("一下", "yíxià", "Một chút / Một lát", "请等一下，我马上来。", "Xin đợi một lát, tôi đến ngay."),
                CourseCardSeed("牛奶", "niúnǎi", "Sữa bò", "早上我喝一杯牛奶。", "Buổi sáng tôi uống một cốc sữa."),
                CourseCardSeed("房间", "fángjiān", "Căn phòng", "我的房间很干净。", "Phòng của tôi rất sạch sẽ."),
                CourseCardSeed("丈夫", "zhàngfu", "Chồng", "我丈夫在银行工作。", "Chồng tôi làm việc ở ngân hàng."),
                CourseCardSeed("旁边", "pángbiān", "Bên cạnh", "房间旁边是洗手间。", "Bên cạnh căn phòng là nhà vệ sinh."),
                CourseCardSeed("真", "zhēn", "Thật là", "你今天真漂亮！", "Hôm nay bạn thật xinh đẹp!"),
                CourseCardSeed("颜色", "yánsè", "Màu sắc", "你最喜欢什么颜色？", "Bạn thích màu gì nhất?"),
                CourseCardSeed("左边", "zuǒbiān", "Bên trái", "左边那个红色的是我的。", "Cái màu đỏ bên trái là của tôi."),
                CourseCardSeed("红", "hóng", "Màu đỏ", "我喜欢红色的杯子。", "Tôi thích chiếc cốc màu đỏ.")
            )
        ),
        CourseDeckSeed(
            title = "HSK 2 • Bài 04: 这个工作是他帮我介绍的",
            description = "Chúc mừng sinh nhật, nhấn mạnh 是...的 với 帮 và 介绍.",
            category = "HSK 2",
            accentKey = DeckAccent.INDIGO.key,
            cards = listOf(
                CourseCardSeed("生日", "shēngrì", "Sinh nhật", "明天是我的生日。", "Ngày mai là sinh nhật tôi."),
                CourseCardSeed("快乐", "kuàilè", "Vui vẻ / Hạnh phúc", "祝你生日快乐！", "Chúc bạn sinh nhật vui vẻ!"),
                CourseCardSeed("给", "gěi", "Cho / Tặng", "这本书是妈妈给我的。", "Cuốn sách này là mẹ cho tôi."),
                CourseCardSeed("接", "jiē", "Đón / Nghe (điện thoại)", "我去机场接朋友。", "Tôi ra sân bay đón bạn."),
                CourseCardSeed("晚上", "wǎnshang", "Buổi tối", "晚上我们一起吃饭吧。", "Buổi tối chúng ta cùng ăn cơm nhé."),
                CourseCardSeed("非常", "fēicháng", "Vô cùng / Rất", "我非常喜欢这个工作。", "Tôi vô cùng thích công việc này."),
                CourseCardSeed("开始", "kāishǐ", "Bắt đầu", "八点开始上课。", "Tám giờ bắt đầu vào học."),
                CourseCardSeed("已经", "yǐjīng", "Đã", "我在这里工作已经两年了。", "Tôi làm việc ở đây đã hai năm rồi."),
                CourseCardSeed("长", "cháng", "Dài", "我学习汉语的时间不长。", "Thời gian tôi học tiếng Hán chưa dài."),
                CourseCardSeed("两", "liǎng", "Hai (đi với lượng từ)", "我买了两本书。", "Tôi đã mua hai cuốn sách.", "Dùng 两 thay cho 二 trước lượng từ."),
                CourseCardSeed("帮", "bāng", "Giúp đỡ", "谢谢你帮我学中文。", "Cảm ơn bạn đã giúp tôi học tiếng Trung."),
                CourseCardSeed("介绍", "jièshào", "Giới thiệu", "这个工作是朋友帮我介绍的。", "Công việc này là bạn giới thiệu giúp tôi.")
            )
        ),
        CourseDeckSeed(
            title = "HSK 2 • Bài 05: 就买这件吧",
            description = "Phó từ 就, trợ từ ngữ khí 吧, mua sắm quần áo và đánh giá chất lượng.",
            category = "HSK 2",
            accentKey = DeckAccent.PLUM.key,
            cards = listOf(
                CourseCardSeed("外面", "wàimiàn", "Bên ngoài", "外面天气很冷，多穿点衣服。", "Ngoài trời rất lạnh, mặc thêm quần áo nhé."),
                CourseCardSeed("准备", "zhǔnbèi", "Chuẩn bị", "我准备在家做饭。", "Tôi định nấu cơm ở nhà."),
                CourseCardSeed("就", "jiù", "Liền / Cứ / Thì", "这件衣服不错，就买这件吧。", "Chiếc áo này khá ổn, cứ mua chiếc này đi."),
                CourseCardSeed("鱼", "yú", "Cá", "妈妈做的鱼非常好吃。", "Món cá mẹ nấu rất ngon."),
                CourseCardSeed("吧", "ba", "Nhé / Đi / Chứ (trợ từ gợi ý)", "我们回家吧！", "Chúng ta về nhà thôi!"),
                CourseCardSeed("件", "jiàn", "Chiếc / Cái (áo, sự việc)", "我想试一下这件衣服。", "Tôi muốn thử chiếc áo này một chút."),
                CourseCardSeed("还", "hái", "Còn / Vẫn / Khá", "这件衣服还可以。", "Chiếc áo này cũng khá được."),
                CourseCardSeed("可以", "kěyǐ", "Có thể / Được", "我可以进来看看吗？", "Tôi có thể vào xem được không?"),
                CourseCardSeed("不错", "búcuò", "Khá tốt / Không tồi", "你的汉语说得真不错！", "Bạn nói tiếng Hán thật khá!"),
                CourseCardSeed("考试", "kǎoshì", "Thi cử / Kỳ thi", "下星期我们有汉语考试。", "Tuần sau chúng tôi có kỳ thi tiếng Hán."),
                CourseCardSeed("意思", "yìsi", "Ý nghĩa / Thú vị", "这个电影非常有意思。", "Bộ phim này rất thú vị."),
                CourseCardSeed("咖啡", "kāfēi", "Cà phê", "喝完咖啡以后别忘了休息。", "Uống xong cà phê đừng quên nghỉ ngơi."),
                CourseCardSeed("对", "duì", "Đối với / Đúng", "每天跑步对身体很好。", "Chạy bộ mỗi ngày rất tốt cho sức khỏe."),
                CourseCardSeed("以后", "yǐhòu", "Sau khi / Sau này", "以后我每天少喝一点咖啡。", "Sau này mỗi ngày tôi uống ít cà phê lại.")
            )
        ),
        CourseDeckSeed(
            title = "HSK 2 • Bài 06: 你怎么不吃了",
            description = "Hỏi nguyên nhân với 怎么, cặp liên từ 因为...所以... và sở thích thể thao.",
            category = "HSK 2",
            accentKey = DeckAccent.CINNABAR.key,
            cards = listOf(
                CourseCardSeed("门", "mén", "Cửa / Cổng", "门外有谁在等你？", "Ngoài cửa có ai đang đợi bạn thế?"),
                CourseCardSeed("外", "wài", "Bên ngoài", "教室外面有很多学生。", "Bên ngoài lớp học có rất nhiều học sinh."),
                CourseCardSeed("自行车", "zìxíngchē", "Xe đạp", "我每天骑自行车去学校。", "Mỗi ngày tôi đạp xe đến trường."),
                CourseCardSeed("羊肉", "yángròu", "Thịt cừu", "这家饭店的羊肉很好吃。", "Thịt cừu của nhà hàng này rất ngon."),
                CourseCardSeed("面条", "miàntiáo", "Mì sợi", "中午我想吃一碗面条。", "Buổi trưa tôi muốn ăn một bát mì."),
                CourseCardSeed("打篮球", "dǎ lánqiú", "Chơi bóng rổ", "周末我常和朋友打篮球。", "Cuối tuần tôi hay chơi bóng rổ với bạn."),
                CourseCardSeed("因为", "yīnwèi", "Bởi vì", "因为下雨了，所以我没去跑步。", "Vì trời mưa nên tôi không đi chạy bộ."),
                CourseCardSeed("所以", "suǒyǐ", "Cho nên / Vì vậy", "他每天练习，所以汉语很好。", "Anh ấy luyện mỗi ngày nên tiếng Hán rất giỏi."),
                CourseCardSeed("游泳", "yóuyǒng", "Bơi lội", "夏天我经常去游泳。", "Mùa hè tôi thường xuyên đi bơi."),
                CourseCardSeed("经常", "jīngcháng", "Thường xuyên", "我经常看中文电影。", "Tôi thường xuyên xem phim Trung Quốc."),
                CourseCardSeed("公斤", "gōngjīn", "Ki-lô-gam (kg)", "我买了两公斤苹果。", "Tôi đã mua hai cân táo."),
                CourseCardSeed("姐姐", "jiějie", "Chị gái", "我姐姐今年二十八岁。", "Chị gái tôi năm nay 28 tuổi.")
            )
        ),
        CourseDeckSeed(
            title = "HSK 2 • Bài 07: 你家离公司远吗",
            description = "Diễn đạt khoảng cách với 离, phương tiện công cộng và thời lượng di chuyển.",
            category = "HSK 2",
            accentKey = DeckAccent.OCHRE.key,
            cards = listOf(
                CourseCardSeed("教室", "jiàoshì", "Phòng học / Lớp học", "学生们都在教室里学习。", "Các học sinh đều đang học trong lớp."),
                CourseCardSeed("机场", "jīchǎng", "Sân bay", "从这里去机场要一个小时。", "Từ đây ra sân bay mất một tiếng."),
                CourseCardSeed("路", "lù", "Đường / Tuyến xe", "去机场的路上车很多。", "Trên đường ra sân bay có rất nhiều xe."),
                CourseCardSeed("离", "lí", "Cách (khoảng cách/thời gian)", "我家离公司很远。", "Nhà tôi cách công ty rất xa."),
                CourseCardSeed("公司", "gōngsī", "Công ty", "他每天八点到公司。", "Anh ấy đến công ty lúc 8 giờ mỗi ngày."),
                CourseCardSeed("远", "yuǎn", "Xa", "火车站离这里不远。", "Ga tàu hỏa cách đây không xa."),
                CourseCardSeed("公共汽车", "gōnggòng qìchē", "Xe buýt", "我每天坐公共汽车上班。", "Mỗi ngày tôi đi xe buýt đi làm."),
                CourseCardSeed("小时", "xiǎoshí", "Tiếng đồng hồ / Giờ", "我每天学习汉语两个小时。", "Mỗi ngày tôi học tiếng Hán hai tiếng."),
                CourseCardSeed("慢", "màn", "Chậm", "请说慢一点，我听不懂。", "Xin nói chậm một chút, tôi nghe không hiểu."),
                CourseCardSeed("快", "kuài", "Nhanh / Sắp", "坐出租车很快，二十分钟就到了。", "Đi taxi rất nhanh, 20 phút là tới."),
                CourseCardSeed("走", "zǒu", "Đi bộ / Rời đi", "我每天走路去学校。", "Mỗi ngày tôi đi bộ đến trường."),
                CourseCardSeed("到", "dào", "Đến / Tới", "你什么时候到北京？", "Khi nào bạn đến Bắc Kinh?")
            )
        ),
        CourseDeckSeed(
            title = "HSK 2 • Bài 08: 让我想想再告诉你",
            description = "Câu kiêm ngữ với 让, lặp lại động từ và giao tiếp mua sắm/dịch vụ.",
            category = "HSK 2",
            accentKey = DeckAccent.JADE.key,
            cards = listOf(
                CourseCardSeed("再", "zài", "Lại / Rồi hãy (tương lai)", "让我想想再告诉你。", "Để tôi suy nghĩ thêm rồi báo cho bạn."),
                CourseCardSeed("让", "ràng", "Bảo / Để / Khiến", "老师让我们多读课文。", "Thầy bảo chúng tôi đọc bài khóa nhiều hơn."),
                CourseCardSeed("告诉", "gàosu", "Nói cho biết / Báo cho", "请告诉我你的地址。", "Hãy cho tôi biết địa chỉ của bạn."),
                CourseCardSeed("等", "děng", "Đợi / Chờ", "请在这里等我五分钟。", "Xin đợi tôi ở đây 5 phút."),
                CourseCardSeed("找", "zhǎo", "Tìm kiếm", "你在找什么东西？", "Bạn đang tìm đồ gì vậy?"),
                CourseCardSeed("事情", "shìqing", "Sự việc / Công việc", "今天下午我有点事情。", "Chiều nay tôi có chút việc."),
                CourseCardSeed("服务员", "fúwùyuán", "Nhân viên phục vụ", "服务员，请给我一杯热茶。", "Phục vụ ơi, cho tôi một ly trà nóng."),
                CourseCardSeed("白", "bái", "Màu trắng", "我喜欢那件白色的衣服。", "Tôi thích chiếc áo màu trắng kia."),
                CourseCardSeed("黑", "hēi", "Màu đen", "黑色的手机很漂亮。", "Chiếc điện thoại màu đen rất đẹp."),
                CourseCardSeed("贵", "guì", "Đắt", "这件衣服太贵了。", "Chiếc áo này đắt quá rồi."),
                CourseCardSeed("希望", "xīwàng", "Hy vọng", "我希望明年去中国旅游。", "Tôi hy vọng năm sau được đi du lịch Trung Quốc."),
                CourseCardSeed("问题", "wèntí", "Câu hỏi / Vấn đề", "你还有什么问题吗？", "Bạn còn câu hỏi nào nữa không?"),
                CourseCardSeed("欢迎", "huānyíng", "Hoan nghênh / Chào mừng", "欢迎你再来我们公司！", "Chào mừng bạn quay lại công ty chúng tôi!")
            )
        )
    )

    val lessons: List<CourseLessonSeed> = listOf(
        CourseLessonSeed(
            title = "HSK 2 • Bài 01: 九月去北京旅游最好",
            topic = "Du lịch",
            level = "HSK 2",
            summary = "Giáo trình chuẩn HSK 2 — Hỏi mùa du lịch thích hợp, dùng 要 và phó từ 最.",
            sentences = listOf(
                CourseSentenceSeed("A", "你要去北京旅游吗？觉得什么时候去最好？", "Nǐ yào qù Běijīng lǚyóu ma? Juéde shénme shíhou qù zuì hǎo?", "Bạn sắp đi du lịch Bắc Kinh à? Thấy đi lúc nào tốt nhất?", "要 + động từ biểu thị kế hoạch sắp làm."),
                CourseSentenceSeed("B", "九月去北京旅游最好。", "Jiǔ yuè qù Běijīng lǚyóu zuì hǎo.", "Tháng 9 đi du lịch Bắc Kinh là tốt nhất.", "最 + tính từ = nhất."),
                CourseSentenceSeed("A", "为什么？", "Wèishénme?", "Tại sao vậy?", "为什么 dùng để hỏi nguyên nhân."),
                CourseSentenceSeed("B", "九月的北京天气不冷也不热，非常适合运动和旅游。", "Jiǔ yuè de Běijīng tiānqì bù lěng yě bú rè, fēicháng shìhé yùndòng hé lǚyóu.", "Tháng 9 thời tiết Bắc Kinh không lạnh cũng không nóng, rất thích hợp vận động và du lịch.", "不...也不...: không... cũng không...")
            )
        ),
        CourseLessonSeed(
            title = "HSK 2 • Bài 02: 我每天六点起床",
            topic = "Sức khỏe",
            level = "HSK 2",
            summary = "Giáo trình chuẩn HSK 2 — Thói quen tập luyện buổi sáng với 每 và hỏi thăm sức khỏe.",
            sentences = listOf(
                CourseSentenceSeed("A", "你很少生病，是不是喜欢运动？", "Nǐ hěn shǎo shēngbìng, shì bu shì xǐhuan yùndòng?", "Bạn ít khi bị ốm, có phải thích thể thao không?", "是不是: có phải... không."),
                CourseSentenceSeed("B", "是啊，我每天早上六点起床，然后去跑步。", "Shì a, wǒ měitiān zǎoshang liù diǎn qǐchuáng, ránhòu qù pǎobù.", "Đúng vậy, sáng nào tôi cũng dậy lúc 6 giờ rồi đi chạy bộ.", "每 + lượng từ/danh từ thời gian."),
                CourseSentenceSeed("A", "吃药了吗？现在身体怎么样？", "Chī yào le ma? Xiànzài shēntǐ zěnmeyàng?", "Uống thuốc chưa? Bây giờ sức khỏe thế nào rồi?", "Hỏi thăm người ốm rất thông dụng."),
                CourseSentenceSeed("B", "好多了，医生说我多休息，星期一就能出院。", "Hǎo duō le, yīshēng shuō wǒ duō xiūxi, xīngqīyī jiù néng chūyuàn.", "Đỡ nhiều rồi, bác sĩ bảo tôi nghỉ ngơi nhiều, thứ Hai là xuất viện được.", "好多了: đỡ/khỏe hơn nhiều rồi.")
            )
        ),
        CourseLessonSeed(
            title = "HSK 2 • Bài 03: 左边那个红色的是我的",
            topic = "Đời sống",
            level = "HSK 2",
            summary = "Giáo trình chuẩn HSK 2 — Cụm chữ 的 lược danh từ và diễn tả vị trí, màu sắc.",
            sentences = listOf(
                CourseSentenceSeed("A", "这块手表是你的吗？", "Zhè kuài shǒubiǎo shì nǐ de ma?", "Chiếc đồng hồ này là của bạn à?", "块 là lượng từ dùng cho đồng hồ đeo tay."),
                CourseSentenceSeed("B", "不是我的，是我爸爸的。左边那个红色的是我的。", "Bú shì wǒ de, shì wǒ bàba de. Zuǒbiān nàge hóngsè de shì wǒ de.", "Không phải của tôi, của bố tôi. Cái màu đỏ bên trái là của tôi.", "Tính từ + 的 thay thế cho danh từ đã rõ nghĩa."),
                CourseSentenceSeed("A", "桌子上放着报纸和牛奶，这是谁的房间？", "Zhuōzi shàng fàngzhe bàozhǐ hé niúnǎi, zhè shì shéi de fángjiān?", "Trên bàn để báo và sữa, đây là phòng của ai thế?", "Sử dụng 旁边, 左边 để mô tả không gian."),
                CourseSentenceSeed("B", "这是我和我丈夫的房间，旁边那个小的房间是我女儿的。", "Zhè shì wǒ hé wǒ zhàngfu de fángjiān, pángbiān nàge xiǎo de fángjiān shì wǒ nǚ'ér de.", "Đây là phòng vợ chồng tôi, phòng nhỏ bên cạnh là của con gái tôi.", "旁边 nghĩa là bên cạnh.")
            )
        ),
        CourseLessonSeed(
            title = "HSK 2 • Bài 04: 这个工作是他帮我介绍的",
            topic = "Công việc",
            level = "HSK 2",
            summary = "Giáo trình chuẩn HSK 2 — Chúc sinh nhật và kể về công việc bằng cấu trúc 是...的.",
            sentences = listOf(
                CourseSentenceSeed("A", "生日快乐！这是送给你的礼物！", "Shēngrì kuàilè! Zhè shì sòng gěi nǐ de lǐwù!", "Chúc mừng sinh nhật! Đây là món quà tặng bạn!", "送给 + ai: tặng cho ai."),
                CourseSentenceSeed("B", "谢谢你！这本书非常漂亮，我很喜欢。", "Xièxie nǐ! Zhè běn shū fēicháng piàoliang, wǒ hěn xǐhuan.", "Cảm ơn bạn! Cuốn sách này đẹp quá, tôi rất thích.", "非常 đặt trước tính từ hoặc động từ tâm lý."),
                CourseSentenceSeed("A", "你非常喜欢现在的工作吗？是怎么找到的？", "Nǐ fēicháng xǐhuan xiànzài de gōngzuò ma? Shì zěnme zhǎodào de?", "Bạn rất thích công việc hiện tại à? Tìm bằng cách nào vậy?", "是...的 nhấn mạnh cách thức."),
                CourseSentenceSeed("B", "这个工作是王先生帮我介绍的，我已经在这里工作两年了。", "Zhège gōngzuò shì Wáng xiānsheng bāng wǒ jièshào de, wǒ yǐjīng zài zhèlǐ gōngzuò liǎng nián le.", "Công việc này là ông Vương giới thiệu giúp tôi, tôi làm ở đây đã 2 năm rồi.", "已经...了: đã... rồi.")
            )
        ),
        CourseLessonSeed(
            title = "HSK 2 • Bài 05: 就买这件吧",
            topic = "Mua sắm",
            level = "HSK 2",
            summary = "Giáo trình chuẩn HSK 2 — Quyết định nhanh với 就...吧 và nhận xét bằng 还 + tính từ.",
            sentences = listOf(
                CourseSentenceSeed("A", "晚上我们去外面吃饭吧？", "Wǎnshang wǒmen qù wàimiàn chīfàn ba?", "Tối nay chúng ta ra ngoài ăn cơm nhé?", "吧 cuối câu thể hiện lời đề nghị nhẹ nhàng."),
                CourseSentenceSeed("B", "外面太冷了，我准备在家做鱼，就在家吃吧。", "Wàimiàn tài lěng le, wǒ zhǔnbèi zài jiā zuò yú, jiù zài jiā chī ba.", "Ngoài trời lạnh quá, tôi định nấu cá ở nhà, cứ ăn ở nhà đi.", "就 biểu thị sự chốt quyết định."),
                CourseSentenceSeed("A", "你看这件衣服怎么样？", "Nǐ kàn zhè jiàn yīfu zěnmeyàng?", "Bạn xem chiếc áo này thế nào?", "件 là lượng từ của quần áo (phần trên)."),
                CourseSentenceSeed("B", "颜色还可以，价钱也不错，就买这件吧！", "Yánsè hái kěyǐ, jiàqián yě búcuò, jiù mǎi zhè jiàn ba!", "Màu sắc cũng ổn, giá cả cũng khá tốt, cứ mua chiếc này đi!", "还 + 可以/不错: cũng tạm ổn / khá được.")
            )
        ),
        CourseLessonSeed(
            title = "HSK 2 • Bài 06: 你怎么不吃了",
            topic = "Đời sống",
            level = "HSK 2",
            summary = "Giáo trình chuẩn HSK 2 — Hỏi lý do ngạc nhiên với 怎么 và giải thích bằng 因为...所以....",
            sentences = listOf(
                CourseSentenceSeed("A", "你怎么不吃了？羊肉不好吃吗？", "Nǐ zěnme bù chī le? Yángròu bù hǎochī ma?", "Sao bạn không ăn nữa thế? Thịt cừu không ngon à?", "怎么 đứng trước động từ phủ định hỏi lý do kèm ngạc nhiên."),
                CourseSentenceSeed("B", "不是，因为我吃得很饱了，所以不吃了。", "Bú shì, yīnwèi wǒ chī de hěn bǎo le, suǒyǐ bù chī le.", "Không phải, vì tôi ăn no lắm rồi nên không ăn nữa.", "因为...所以... = Bởi vì... cho nên..."),
                CourseSentenceSeed("A", "你经常游泳和打篮球吗？", "Nǐ jīngcháng yóuyǒng hé dǎ lánqiú ma?", "Bạn có thường xuyên đi bơi và chơi bóng rổ không?", "经常: thường xuyên."),
                CourseSentenceSeed("B", "是的，因为我每天运动，所以身体越来越好。", "Shì de, yīnwèi wǒ měitiān yùndòng, suǒyǐ shēntǐ yuèláiyuè hǎo.", "Đúng vậy, vì ngày nào tôi cũng tập thể thao nên sức khỏe ngày càng tốt.", "越来越 + tính từ: ngày càng...")
            )
        ),
        CourseLessonSeed(
            title = "HSK 2 • Bài 07: 你家离公司远吗",
            topic = "Giao thông",
            level = "HSK 2",
            summary = "Giáo trình chuẩn HSK 2 — Hỏi khoảng cách với A 离 B và thời gian di chuyển.",
            sentences = listOf(
                CourseSentenceSeed("A", "你家离公司远吗？", "Nǐ jiā lí gōngsī yuǎn ma?", "Nhà bạn cách công ty có xa không?", "Cấu trúc khoảng cách: A 离 B + 远/近."),
                CourseSentenceSeed("B", "很远，坐公共汽车要一个多小时呢！", "Hěn yuǎn, zuò gōnggòng qìchē yào yí gè duō xiǎoshí ne!", "Rất xa, đi xe buýt mất hơn một tiếng đấy!", "一个多小时: hơn một tiếng đồng hồ."),
                CourseSentenceSeed("A", "坐公共汽车太慢了，你为什么不坐出租车？", "Zuò gōnggòng qìchē tài màn le, nǐ wèishénme bú zuò chūzūchē?", "Đi xe buýt chậm quá, sao bạn không đi taxi?", "慢 (chậm) >< 快 (nhanh)."),
                CourseSentenceSeed("B", "有时候路上车太多，走路或者骑自行车更快。", "Yǒushíhou lùshang chē tài duō, zǒulù huòzhě qí zìxíngchē gèng kuài.", "Đôi khi trên đường đông xe quá, đi bộ hoặc đạp xe còn nhanh hơn.", "更 + tính từ: ...hơn nữa.")
            )
        ),
        CourseLessonSeed(
            title = "HSK 2 • Bài 08: 让我想想再告诉你",
            topic = "Giao tiếp",
            level = "HSK 2",
            summary = "Giáo trình chuẩn HSK 2 — Lặp lại động từ (想想, 看看) và phó từ 再.",
            sentences = listOf(
                CourseSentenceSeed("A", "我们再看看别的颜色吧，这件白的有点贵。", "Wǒmen zài kànkan biéde yánsè ba, zhè jiàn bái de yǒudiǎn guì.", "Chúng ta xem thêm màu khác nhé, chiếc trắng này hơi đắt.", "看看 (lặp lại động từ) làm ngữ khí nhẹ nhàng, thử xem một chút."),
                CourseSentenceSeed("B", "好的，服务员，请问有黑色的吗？", "Hǎo de, fúwùyuán, qǐngwèn yǒu hēisè de ma?", "Được, nhân viên ơi, xin hỏi có màu đen không ạ?", "黑色的 = chiếc màu đen."),
                CourseSentenceSeed("A", "你什么时候能帮我看看这个问题？", "Nǐ shénme shíhou néng bāng wǒ kànkan zhège wèntí?", "Khi nào bạn có thể giúp tôi xem vấn đề này?", "帮 + ai + làm gì."),
                CourseSentenceSeed("B", "我现在有点事情，让我想想再告诉你。", "Wǒ xiànzài yǒudiǎn shìqing, ràng wǒ xiǎngxiang zài gàosu nǐ.", "Bây giờ tôi đang có chút việc, để tôi nghĩ kỹ rồi báo bạn sau.", "让 + ai + làm gì: để / bảo ai làm gì.")
            )
        )
    )
}
