package com.example.data.seed

import com.example.data.model.DeckAccent

internal object Hsk2CoursePart2 {

    val decks: List<CourseDeckSeed> = listOf(
        CourseDeckSeed(
            title = "HSK 2 • Bài 09: 题太多，我没做完",
            description = "Bổ ngữ kết quả (做完, 听懂, 看见) và giới từ 从 biểu thị mốc khởi đầu.",
            category = "HSK 2",
            accentKey = DeckAccent.INDIGO.key,
            cards = listOf(
                CourseCardSeed("错", "cuò", "Sai / Lỗi", "这道题我做错了。", "Câu bài tập này tôi làm sai rồi."),
                CourseCardSeed("从", "cóng", "Từ (thời gian/địa điểm)", "从北京到上海坐飞机要两小时。", "Từ Bắc Kinh đến Thượng Hải đi máy bay mất 2 tiếng."),
                CourseCardSeed("跳舞", "tiàowǔ", "Nhảy múa / Khiêu vũ", "她从七岁开始学跳舞。", "Cô ấy bắt đầu học múa từ năm 7 tuổi."),
                CourseCardSeed("第一", "dì-yī", "Thứ nhất / Đầu tiên", "这是我第一次来中国。", "Đây là lần đầu tiên tôi đến Trung Quốc."),
                CourseCardSeed("题", "tí", "Câu hỏi / Đề bài", "今天的考试题太多了。", "Đề thi hôm nay nhiều câu quá."),
                CourseCardSeed("完", "wán", "Xong / Hết (bổ ngữ kết quả)", "题太多，我没做完。", "Đề nhiều quá, tôi làm chưa xong."),
                CourseCardSeed("懂", "dǒng", "Hiểu (bổ ngữ kết quả)", "老师说的话我都听懂了。", "Lời thầy nói tôi đều nghe hiểu rồi."),
                CourseCardSeed("上班", "shàngbān", "Đi làm", "我每天早上八点半上班。", "Mỗi sáng tôi đi làm lúc 8 giờ 30."),
                CourseCardSeed("卖", "mài", "Bán", "商店里卖很多新鲜水果。", "Cửa hàng bán rất nhiều trái cây tươi."),
                CourseCardSeed("鸡蛋", "jīdàn", "Trứng gà", "早上我吃了两个鸡蛋。", "Buổi sáng tôi ăn hai quả trứng gà."),
                CourseCardSeed("西瓜", "xīguā", "Dưa hấu", "夏天的西瓜又大又甜。", "Dưa hấu mùa hè vừa to vừa ngọt."),
                CourseCardSeed("正在", "zhèngzài", "Đang (hành động tiếp diễn)", "妈妈正在厨房做饭呢。", "Mẹ đang nấu cơm trong bếp.")
            )
        ),
        CourseDeckSeed(
            title = "HSK 2 • Bài 10: 别找了，手机在桌子上呢",
            description = "Câu cầu khiến khuyên ngăn với 别 / 不要 và đồ dùng học tập, sinh hoạt.",
            category = "HSK 2",
            accentKey = DeckAccent.PLUM.key,
            cards = listOf(
                CourseCardSeed("课", "kè", "Bài học / Tiết học", "明天上午我们有汉语课。", "Sáng mai chúng tôi có tiết tiếng Hán."),
                CourseCardSeed("帮助", "bāngzhù", "Giúp đỡ / Sự giúp đỡ", "谢谢大家对我的帮助。", "Cảm ơn sự giúp đỡ của mọi người dành cho tôi."),
                CourseCardSeed("别", "bié", "Đừng (câu cầu khiến)", "别找了，手机在桌子上呢！", "Đừng tìm nữa, điện thoại ở trên bàn kìa!"),
                CourseCardSeed("哥哥", "gēge", "Anh trai", "我哥哥在大学学习中文。", "Anh trai tôi học tiếng Trung ở đại học."),
                CourseCardSeed("手机", "shǒujī", "Điện thoại di động", "吃饭的时候别看手机。", "Lúc ăn cơm đừng xem điện thoại."),
                CourseCardSeed("洗", "xǐ", "Rửa / Giặt", "吃饭前请先洗手。", "Trước khi ăn cơm nhớ rửa tay trước."),
                CourseCardSeed("正在", "zhèngzài", "Đang diễn ra", "弟弟正在洗水果呢。", "Em trai đang rửa trái cây."),
                CourseCardSeed("雪", "xuě", "Tuyết", "北京的冬天经常下雪。", "Mùa đông Bắc Kinh thường xuyên có tuyết rơi."),
                CourseCardSeed("度", "dù", "Độ (nhiệt độ)", "今天零下五度，非常冷。", "Hôm nay âm 5 độ, rất lạnh."),
                CourseCardSeed("进", "jìn", "Vào / Bước vào", "外面冷，快进房间吧。", "Ngoài trời lạnh, mau vào phòng đi."),
                CourseCardSeed("弟弟", "dìdi", "Em trai", "我弟弟很喜欢打篮球。", "Em trai tôi rất thích chơi bóng rổ.")
            ).distinctBy { it.hanzi }
        ),
        CourseDeckSeed(
            title = "HSK 2 • Bài 11: 他比我大三岁",
            description = "Câu so sánh hơn với 比, dự đoán với 可能 và miêu tả người xung quanh.",
            category = "HSK 2",
            accentKey = DeckAccent.CINNABAR.key,
            cards = listOf(
                CourseCardSeed("唱歌", "chànggē", "Ca hát", "王方唱歌比我好听多了。", "Vương Phương hát hay hơn tôi nhiều."),
                CourseCardSeed("男", "nán", "Nam / Đàn ông", "那个男孩子是我的弟弟。", "Cậu bé trai kia là em trai tôi."),
                CourseCardSeed("女", "nǚ", "Nữ / Phụ nữ", "右边那个女老师姓李。", "Cô giáo bên phải họ Lý."),
                CourseCardSeed("孩子", "háizi", "Trẻ em / Con cái", "孩子们在公园里玩得很开心。", "Lũ trẻ chơi rất vui trong công viên."),
                CourseCardSeed("右边", "yòubiān", "Bên phải", "右边那家商店的衣服很便宜。", "Quần áo cửa hàng bên phải rất rẻ."),
                CourseCardSeed("比", "bǐ", "So với (câu so sánh)", "他比我大三岁。", "Anh ấy lớn hơn tôi ba tuổi."),
                CourseCardSeed("便宜", "piányi", "Rẻ", "这里的西瓜比那里便宜。", "Dưa hấu ở đây rẻ hơn ở kia."),
                CourseCardSeed("可能", "kěnéng", "Có thể / Có lẽ", "明天可能会下雪。", "Ngày mai có lẽ sẽ có tuyết rơi."),
                CourseCardSeed("去年", "qùnián", "Năm ngoái", "我去年去过一次上海。", "Năm ngoái tôi từng đi Thượng Hải một lần."),
                CourseCardSeed("姓", "xìng", "Họ (tên họ)", "请问您贵姓？— 我姓张。", "Xin hỏi quý danh ngài? — Tôi họ Trương."),
                CourseCardSeed("妹妹", "mèimei", "Em gái", "妹妹比姐姐矮一点儿。", "Em gái thấp hơn chị gái một chút."),
                CourseCardSeed("大家", "dàjiā", "Mọi người", "大家好！很高兴见到大家。", "Chào mọi người! Rất vui được gặp mọi người.")
            )
        ),
        CourseDeckSeed(
            title = "HSK 2 • Bài 12: 你穿得太少了",
            description = "Bổ ngữ trạng thái với 得, thời tiết mùa đông và nhận xét hành động.",
            category = "HSK 2",
            accentKey = DeckAccent.OCHRE.key,
            cards = listOf(
                CourseCardSeed("得", "de", "Trợ từ bổ ngữ trạng thái", "你穿得太少了！", "Bạn mặc ít quá rồi!"),
                CourseCardSeed("穿", "chuān", "Mặc / Đi (giày)", "今天很冷，多穿一件衣服吧。", "Hôm nay lạnh lắm, mặc thêm một chiếc áo đi."),
                CourseCardSeed("妻子", "qīzi", "Vợ", "我妻子做饭做得非常好。", "Vợ tôi nấu ăn rất ngon."),
                CourseCardSeed("近", "jìn", "Gần", "我家离地铁站很近。", "Nhà tôi rất gần ga tàu điện ngầm."),
                CourseCardSeed("阴", "yīn", "Âm u / Nhiều mây", "今天是阴天，可能要下雨。", "Hôm nay trời âm u, có thể sắp mưa."),
                CourseCardSeed("晴", "qíng", "Nắng đẹp / Quang đãng", "明天是晴天，我们去公园吧。", "Mai trời nắng đẹp, chúng ta ra công viên nhé."),
                CourseCardSeed("刮风", "guāfēng", "Gió thổi", "外面刮风了，快关窗户吧。", "Ngoài trời nổi gió rồi, mau đóng cửa sổ đi."),
                CourseCardSeed("下雪", "xiàxuě", "Tuyết rơi", "今年冬天还没下雪呢。", "Mùa đông năm nay vẫn chưa có tuyết rơi."),
                CourseCardSeed("早", "zǎo", "Sớm", "他每天起得很早。", "Anh ấy dậy rất sớm mỗi ngày."),
                CourseCardSeed("晚", "wǎn", "Muộn / Tối", "昨晚我睡得很晚。", "Tối qua tôi ngủ rất muộn.")
            )
        ),
        CourseDeckSeed(
            title = "HSK 2 • Bài 13: 门开着呢",
            description = "Trợ từ động thái 着 miêu tả trạng thái duy trì và hỏi chỉ đường phố.",
            category = "HSK 2",
            accentKey = DeckAccent.JADE.key,
            cards = listOf(
                CourseCardSeed("着", "zhe", "Đang (trạng thái kéo dài)", "门开着呢，请进吧。", "Cửa đang mở đấy, mời vào đi."),
                CourseCardSeed("手", "shǒu", "Bàn tay", "她手里拿着一本汉语书。", "Trên tay cô ấy đang cầm một cuốn sách tiếng Hán."),
                CourseCardSeed("拿", "ná", "Cầm / Lấy", "请帮我拿一下杯子。", "Làm ơn cầm giúp tôi cái cốc một chút."),
                CourseCardSeed("铅笔", "qiānbǐ", "Bút chì", "桌子上放着两支铅笔。", "Trên bàn đang đặt hai cây bút chì."),
                CourseCardSeed("班", "bān", "Lớp học / Ca làm", "我们班有二十个学生。", "Lớp chúng tôi có 20 học sinh."),
                CourseCardSeed("笑", "xiào", "Cười", "那个笑着说话的女孩是我妹妹。", "Cô gái đang vừa cười vừa nói chuyện là em gái tôi."),
                CourseCardSeed("宾馆", "bīnguǎn", "Khách sạn", "请问，最近的宾馆怎么走？", "Xin hỏi khách sạn gần nhất đi đường nào?"),
                CourseCardSeed("一直", "yìzhí", "Đi thẳng / Luôn luôn", "往前一直走就是火车站。", "Cứ đi thẳng về phía trước là tới ga tàu."),
                CourseCardSeed("往", "wǎng", "Hướng về / Về phía", "到路口再往右走。", "Tới ngã tư rồi rẽ sang bên phải."),
                CourseCardSeed("路口", "lùkǒu", "Ngã ba / Ngã tư / Giao lộ", "前面路口左转就到了。", "Đến ngã tư phía trước rẽ trái là tới."),
                CourseCardSeed("站", "zhàn", "Trạm / Ga / Đứng", "坐两站公共汽车就到公司了。", "Đi hai bến xe buýt là tới công ty rồi.")
            )
        ),
        CourseDeckSeed(
            title = "HSK 2 • Bài 14: 你看过那个电影吗",
            description = "Trợ từ trải nghiệm 过, số lần với 次 và kể kỷ niệm xem phim/du lịch.",
            category = "HSK 2",
            accentKey = DeckAccent.INDIGO.key,
            cards = listOf(
                CourseCardSeed("过", "guo", "Từng / Đã từng (trải nghiệm)", "你看过那个电影吗？", "Bạn đã từng xem bộ phim đó chưa?"),
                CourseCardSeed("次", "cì", "Lần (động lượng từ)", "我去过两次北京。", "Tôi từng đi Bắc Kinh hai lần."),
                CourseCardSeed("玩", "wán", "Chơi / Du ngoạn", "周末我们去公园玩吧。", "Cuối tuần chúng ta đi công viên chơi nhé."),
                CourseCardSeed("虽然", "suīrán", "Tuy rằng / Mặc dù", "虽然很累，但是我很高兴。", "Tuy rất mệt nhưng tôi rất vui."),
                CourseCardSeed("但是", "dànshì", "Nhưng mà", "我想去旅游，但是没时间。", "Tôi muốn đi du lịch nhưng không có thời gian."),
                CourseCardSeed("故事", "gùshi", "Câu chuyện", "爷爷讲的故事很有意思。", "Câu chuyện ông kể rất thú vị."),
                CourseCardSeed("音乐", "yīnyuè", "Âm nhạc", "我喜欢一边听音乐一边看书。", "Tôi thích vừa nghe nhạc vừa đọc sách."),
                CourseCardSeed("旅游", "lǚyóu", "Đi du lịch", "你去过哪些城市旅游？", "Bạn từng đi du lịch những thành phố nào?"),
                CourseCardSeed("票", "piào", "Vé (tàu, phim, máy bay)", "我买好了两张电影票。", "Tôi đã mua xong hai tấm vé xem phim."),
                CourseCardSeed("火车", "huǒchē", "Tàu hỏa", "坐火车去上海很方便。", "Đi tàu hỏa tới Thượng Hải rất tiện.")
            ).distinctBy { it.hanzi }
        ),
        CourseDeckSeed(
            title = "HSK 2 • Bài 15: 新年就要到了",
            description = "Diễn tả sự việc sắp xảy ra với 就要...了 / 快要...了 và kế hoạch năm mới.",
            category = "HSK 2",
            accentKey = DeckAccent.PLUM.key,
            cards = listOf(
                CourseCardSeed("新年", "xīnnián", "Năm mới", "新年就要到了，祝大家快乐！", "Năm mới sắp đến rồi, chúc mọi người vui vẻ!"),
                CourseCardSeed("快要", "kuàiyào", "Sắp sửa", "天快要下雨了，快回家吧。", "Trời sắp mưa rồi, mau về nhà thôi."),
                CourseCardSeed("就要", "jiùyào", "Sắp (có mốc thời gian cụ thể)", "下个月我就要去中国留学了。", "Tháng sau tôi sắp sang Trung Quốc du học rồi."),
                CourseCardSeed("更", "gèng", "Hơn / Càng", "今天比昨天更冷。", "Hôm nay còn lạnh hơn hôm qua."),
                CourseCardSeed("饺子", "jiǎozi", "Sủi cảo / Bánh chẻo", "过年的时候大家一起包饺子。", "Lúc đón năm mới mọi người cùng gói bánh chẻo."),
                CourseCardSeed("礼物", "lǐwù", "Món quà", "我给妈妈准备了一份新年礼物。", "Tôi chuẩn bị một món quà năm mới cho mẹ."),
                CourseCardSeed("打算", "dǎsuan", "Dự định", "今年新年你有什么打算？", "Năm mới năm nay bạn có dự định gì?"),
                CourseCardSeed("应该", "yīnggāi", "Nên / Phải", "学习外语应该每天练习。", "Học ngoại ngữ nên luyện tập mỗi ngày."),
                CourseCardSeed("明白", "míngbai", "Hiểu rõ", "你的意思我完全明白了。", "Ý của bạn tôi hoàn toàn hiểu rõ rồi."),
                CourseCardSeed("完", "wán", "Hoàn thành", "这本书我已经看完了。", "Cuốn sách này tôi đã đọc xong rồi.")
            ).distinctBy { it.hanzi }
        )
    )

    val lessons: List<CourseLessonSeed> = listOf(
        CourseLessonSeed(
            title = "HSK 2 • Bài 09: 题太多，我没做完",
            topic = "Học tập",
            level = "HSK 2",
            summary = "Giáo trình chuẩn HSK 2 — Bổ ngữ kết quả (做完, 听懂, 买到) và giới từ 从.",
            sentences = listOf(
                CourseSentenceSeed("A", "今天的汉语考试怎么样？题都做完了吗？", "Jīntiān de Hànyǔ kǎoshì zěnmeyàng? Tí dōu zuòwán le ma?", "Bài thi tiếng Hán hôm nay thế nào? Đề làm xong hết chưa?", "Động từ + 完: làm xong việc gì."),
                CourseSentenceSeed("B", "题太多，我没做完，还有两道题做错了。", "Tí tài duō, wǒ méi zuòwán, hái yǒu liǎng dào tí zuòcuò le.", "Đề nhiều quá, tôi làm chưa xong, lại còn làm sai hai câu.", "Phủ định bổ ngữ kết quả dùng 没 + động từ + bổ ngữ."),
                CourseSentenceSeed("A", "老师讲的语法你都听懂了吗？", "Lǎoshī jiǎng de yǔfǎ nǐ dōu tīngdǒng le ma?", "Ngữ pháp thầy giảng bạn nghe hiểu hết chưa?", "听懂: nghe hiểu / 看懂: đọc hiểu."),
                CourseSentenceSeed("B", "我都听懂了。从明天开始，我每天多做一些练习题。", "Wǒ dōu tīngdǒng le. Cóng míngtiān kāishǐ, wǒ měitiān duō zuò yìxiē liànxítí.", "Tôi đều hiểu rồi. Bắt đầu từ ngày mai, mỗi ngày tôi sẽ làm thêm bài tập.", "从 + thời gian + 开始: bắt đầu từ...")
            )
        ),
        CourseLessonSeed(
            title = "HSK 2 • Bài 10: 别找了，手机在桌子上呢",
            topic = "Đời sống",
            level = "HSK 2",
            summary = "Giáo trình chuẩn HSK 2 — Câu cầu khiến ngăn cản với 别...了 và sinh hoạt gia đình.",
            sentences = listOf(
                CourseSentenceSeed("A", "你看见我的手机了吗？我找了半天都没找到。", "Nǐ kànjiàn wǒ de shǒujī le ma? Wǒ zhǎo le bàntiān dōu méi zhǎodào.", "Bạn có thấy điện thoại của tôi đâu không? Tìm mãi mà chẳng thấy.", "找到: tìm thấy (bổ ngữ kết quả)."),
                CourseSentenceSeed("B", "别找了，手机就在桌子上呢！", "Bié zhǎo le, shǒujī jiù zài zhuōzi shàng ne!", "Đừng tìm nữa, điện thoại ở ngay trên bàn kìa!", "别 + động từ + 了: đừng làm gì nữa."),
                CourseSentenceSeed("A", "哥哥，晚上别看太多手机，早点睡觉吧。", "Gēge, wǎnshang bié kàn tài duō shǒujī, zǎodiǎn shuìjiào ba.", "Anh ơi, buổi tối đừng xem điện thoại nhiều quá, ngủ sớm đi.", "别 + động từ: khuyên ngăn lịch sự."),
                CourseSentenceSeed("B", "好的，明天上午有汉语课，我洗完澡就休息。", "Hǎo de, míngtiān shàngwǔ yǒu Hànyǔ kè, wǒ xǐwán zǎo jiù xiūxi.", "Được rồi, sáng mai có tiết tiếng Hán, anh tắm xong là đi ngủ ngay.", "Động từ 1 + 完 + 就 + động từ 2.")
            )
        ),
        CourseLessonSeed(
            title = "HSK 2 • Bài 11: 他比我大三岁",
            topic = "Gia đình",
            level = "HSK 2",
            summary = "Giáo trình chuẩn HSK 2 — Câu so sánh chữ 比 và ước lượng sự chênh lệch cụ thể.",
            sentences = listOf(
                CourseSentenceSeed("A", "王方，你哥哥今年多大了？", "Wáng Fāng, nǐ gēge jīnnián duō dà le?", "Vương Phương, anh trai bạn năm nay bao nhiêu tuổi rồi?", "Hỏi tuổi người lớn dùng 多大."),
                CourseSentenceSeed("B", "他比我大三岁，今年二十五岁。", "Tā bǐ wǒ dà sān suì, jīnnián èrshíwǔ suì.", "Anh ấy lớn hơn tôi 3 tuổi, năm nay 25 tuổi.", "A 比 B + tính từ + số lượng chênh lệch."),
                CourseSentenceSeed("A", "今天的西瓜比昨天便宜吗？", "Jīntiān de xīguā bǐ zuótiān piányi ma?", "Dưa hấu hôm nay có rẻ hơn hôm qua không?", "Câu hỏi so sánh dùng 吗 ở cuối."),
                CourseSentenceSeed("B", "便宜一点儿。而且我觉得唱歌比跳舞更容易，可能因为我喜欢音乐。", "Piányi yìdiǎnr. Érqiě wǒ juéde chànggē bǐ tiàowǔ gèng róngyì, kěnéng yīnwèi wǒ xǐhuan yīnyuè.", "Rẻ hơn một chút. Vả lại tôi thấy hát dễ hơn múa, có lẽ vì tôi thích âm nhạc.", "Lưu ý KHÔNG dùng 很 trước tính từ trong câu chữ 比.")
            )
        ),
        CourseLessonSeed(
            title = "HSK 2 • Bài 12: 你穿得太少了",
            topic = "Thời tiết",
            level = "HSK 2",
            summary = "Giáo trình chuẩn HSK 2 — Bổ ngữ trạng thái Động từ + 得 + 很/太 + tính từ.",
            sentences = listOf(
                CourseSentenceSeed("A", "今天外面下雪了，你怎么穿得这么少？", "Jīntiān wàimiàn xiàxuě le, nǐ zěnme chuān de zhème shǎo?", "Hôm nay ngoài trời có tuyết rơi, sao bạn mặc ít thế?", "Động từ + 得 + mức độ + tính từ."),
                CourseSentenceSeed("B", "我以为今天是晴天，没想到刮风又下雪。", "Wǒ yǐwéi jīntiān shì qíngtiān, méi xiǎngdào guāfēng yòu xiàxuě.", "Tôi cứ tưởng hôm nay nắng đẹp, ai ngờ vừa gió vừa tuyết.", "晴天 (ngày nắng) >< 阴天 (ngày âm u)."),
                CourseSentenceSeed("A", "你汉语说得真好！每天起得很早学习吧？", "Nǐ Hànyǔ shuō de zhēn hǎo! Měitiān qǐ de hěn zǎo xuéxí ba?", "Bạn nói tiếng Hán giỏi thật! Chắc ngày nào cũng dậy rất sớm để học nhỉ?", "Khi động từ có tân ngữ (说汉语), phải lặp động từ: 说汉语说得很好 hoặc đảo tân ngữ lên trước."),
                CourseSentenceSeed("B", "我起得很早，晚上睡得也不晚，我家离学校很近。", "Wǒ qǐ de hěn zǎo, wǎnshang shuì de yě bù wǎn, wǒ jiā lí xuéxiào hěn jìn.", "Tôi dậy rất sớm, tối ngủ cũng không muộn, nhà tôi rất gần trường.", "Phủ định bổ ngữ trạng thái: Động từ + 得 + 不 + tính từ.")
            )
        ),
        CourseLessonSeed(
            title = "HSK 2 • Bài 13: 门开着呢",
            topic = "Chỉ đường",
            level = "HSK 2",
            summary = "Giáo trình chuẩn HSK 2 — Trợ từ 着 mô tả trạng thái và hỏi đường với 往 / 一直.",
            sentences = listOf(
                CourseSentenceSeed("A", "请问，张老师在办公室吗？", "Qǐngwèn, Zhāng lǎoshī zài bàngōngshì ma?", "Xin hỏi thầy Trương có ở văn phòng không ạ?", "Đặt câu hỏi lịch sự với 请问."),
                CourseSentenceSeed("B", "门开着呢，他手里拿着一本书正在看，请进吧。", "Mén kāizhe ne, tā shǒulǐ názhe yì běn shū zhèngzài kàn, qǐng jìn ba.", "Cửa đang mở đấy, trên tay thầy đang cầm sách đọc, mời vào đi.", "Động từ + 着 (+ 呢) biểu thị trạng thái đang duy trì."),
                CourseSentenceSeed("A", "请问，最近的宾馆怎么走？", "Qǐngwèn, zuì jìn de bīnguǎn zěnme zǒu?", "Xin hỏi khách sạn gần nhất đi như thế nào?", "Địa điểm + 怎么走？ = hỏi đường."),
                CourseSentenceSeed("B", "从这里往前一直走，到前面路口往右转就到了。", "Cóng zhèlǐ wǎng qián yìzhí zǒu, dào qiánmiàn lùkǒu wǎng yòu zhuǎn jiù dào le.", "Từ đây cứ đi thẳng về phía trước, tới ngã tư rẽ phải là tới.", "往 + phương hướng + động từ.")
            )
        ),
        CourseLessonSeed(
            title = "HSK 2 • Bài 14: 你看过那个电影吗",
            topic = "Giải trí",
            level = "HSK 2",
            summary = "Giáo trình chuẩn HSK 2 — Trợ từ 过 hỏi trải nghiệm quá khứ và cấu trúc 虽然...但是....",
            sentences = listOf(
                CourseSentenceSeed("A", "你看过那个中国电影吗？", "Nǐ kànguo nàge Zhōngguó diànyǐng ma?", "Bạn đã từng xem bộ phim Trung Quốc đó chưa?", "Động từ + 过 biểu thị từng có trải nghiệm trong quá khứ."),
                CourseSentenceSeed("B", "没看过，听说故事非常有意思，我们周末去看吧！", "Méi kànguo, tīngshuō gùshi fēicháng yǒu yìsi, wǒmen zhōumò qù kàn ba!", "Chưa xem bao giờ, nghe nói câu chuyện rất thú vị, cuối tuần đi xem nhé!", "Phủ định của 过 là 没 + động từ + 过 (giữ nguyên 过)."),
                CourseSentenceSeed("A", "你去过几次北京？", "Nǐ qùguo jǐ cì Běijīng?", "Bạn đã từng đi Bắc Kinh mấy lần rồi?", "Động từ + 过 + số + 次 + nơi chốn."),
                CourseSentenceSeed("B", "我去过两次。虽然坐火车有点累，但是玩得非常高兴。", "Wǒ qùguo liǎng cì. Suīrán zuò huǒchē yǒudiǎn lèi, dànshì wán de fēicháng gāoxìng.", "Tôi đi hai lần rồi. Tuy đi tàu hỏa hơi mệt nhưng chơi rất vui.", "虽然...但是...: Tuy rằng... nhưng...")
            )
        ),
        CourseLessonSeed(
            title = "HSK 2 • Bài 15: 新年就要到了",
            topic = "Lễ hội",
            level = "HSK 2",
            summary = "Giáo trình chuẩn HSK 2 — Cấu trúc sắp xảy ra 就要...了 / 快要...了 và kế hoạch năm mới.",
            sentences = listOf(
                CourseSentenceSeed("A", "新年就要到了，你有什么打算？", "Xīnnián jiùyào dào le, nǐ yǒu shénme dǎsuan?", "Năm mới sắp đến rồi, bạn có dự định gì không?", "就要...了 dùng được cả khi có hoặc không có thời gian cụ thể."),
                CourseSentenceSeed("B", "我打算坐飞机回家过年，和家人一起包饺子。", "Wǒ dǎsuan zuò fēijī huíjiā guònián, hé jiārén yìqǐ bāo jiǎozi.", "Tôi dự định đi máy bay về quê đón Tết, cùng gia đình gói sủi cảo.", "打算 + động từ: dự định làm gì."),
                CourseSentenceSeed("A", "你给爸爸妈妈准备新年礼物了吗？", "Nǐ gěi bàba māma zhǔnbèi xīnnián lǐwù le ma?", "Bạn đã chuẩn bị quà năm mới cho bố mẹ chưa?", "给 + ai + 准备...: chuẩn bị gì cho ai."),
                CourseSentenceSeed("B", "准备好了！新的一年，我希望大家的汉语越来越好！", "Zhǔnbèi hǎo le! Xīn de yì nián, wǒ xīwàng dàjiā de Hànyǔ yuèláiyuè hǎo!", "Chuẩn bị xong hết rồi! Năm mới, tôi hy vọng tiếng Hán của mọi người ngày càng giỏi!", "Động từ + 好: làm xong xuôi, sẵn sàng.")
            )
        )
    )
}
