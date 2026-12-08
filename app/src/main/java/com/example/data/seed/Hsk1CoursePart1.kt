package com.example.data.seed

import com.example.data.model.DeckAccent

internal object Hsk1CoursePart1 {

    val decks: List<CourseDeckSeed> = listOf(
        CourseDeckSeed(
            title = "HSK 1 • Bài 01: 你好",
            description = "Chào hỏi cơ bản, xưng hô lịch sự và cách nói xin lỗi, cảm thông.",
            category = "HSK 1",
            accentKey = DeckAccent.CINNABAR.key,
            cards = listOf(
                CourseCardSeed("你", "nǐ", "Bạn (ngôi thứ 2 số ít)", "你好！很高兴见到你。", "Xin chào! Rất vui được gặp bạn."),
                CourseCardSeed("好", "hǎo", "Tốt / Khỏe / Được", "你好！今天天气很好。", "Xin chào! Thời tiết hôm nay rất đẹp."),
                CourseCardSeed("您", "nín", "Ngài / Ông / Bà (kính ngữ)", "您好，请问您贵姓？", "Xin chào ngài, xin hỏi quý danh của ngài?"),
                CourseCardSeed("你们", "nǐmen", "Các bạn", "你们好！欢迎来北京。", "Chào các bạn! Chào mừng đến Bắc Kinh."),
                CourseCardSeed("对不起", "duìbuqǐ", "Xin lỗi", "对不起，我来晚了。", "Xin lỗi, tôi đến muộn rồi."),
                CourseCardSeed("没关系", "méi guānxi", "Không sao đâu", "没关系，别客气。", "Không sao đâu, đừng khách sáo."),
                CourseCardSeed("请", "qǐng", "Mời / Xin vui lòng", "请进，请坐！", "Mời vào, mời ngồi!"),
                CourseCardSeed("问", "wèn", "Hỏi", "请问，洗手间在哪儿？", "Xin hỏi nhà vệ sinh ở đâu?"),
                CourseCardSeed("你好", "nǐ hǎo", "Xin chào", "老师，您好！", "Thầy/Cô ơi, em chào thầy/cô!", "Hai thanh 3 đi liền nhau, chữ đầu đọc thành thanh 2 (ní hǎo).")
            )
        ),
        CourseDeckSeed(
            title = "HSK 1 • Bài 02: 谢谢你",
            description = "Cách nói cảm ơn, đáp lại lời cảm ơn và chào tạm biệt.",
            category = "HSK 1",
            accentKey = DeckAccent.OCHRE.key,
            cards = listOf(
                CourseCardSeed("谢谢", "xièxie", "Cảm ơn", "谢谢你的帮助！", "Cảm ơn sự giúp đỡ của bạn!"),
                CourseCardSeed("不", "bù", "Không", "我不喝茶，我喝水。", "Tôi không uống trà, tôi uống nước.", "Đọc thành bú khi đứng trước thanh 4."),
                CourseCardSeed("不客气", "bú kèqi", "Không có gì / Đừng khách sáo", "谢谢你！— 不客气。", "Cảm ơn bạn! — Không có gì."),
                CourseCardSeed("再见", "zàijiàn", "Tạm biệt", "老师再见，明天见！", "Chào tạm biệt thầy, hẹn ngày mai!"),
                CourseCardSeed("很", "hěn", "Rất", "我很好，谢谢。", "Tôi rất khỏe, cảm ơn."),
                CourseCardSeed("吗", "ma", "Không / À (trợ từ nghi vấn)", "你好吗？", "Bạn có khỏe không?"),
                CourseCardSeed("呢", "ne", "Còn... thì sao / Đang... đấy", "我很好，你呢？", "Tôi rất khỏe, còn bạn thì sao?"),
                CourseCardSeed("也", "yě", "Cũng", "我也很好。", "Tôi cũng rất khỏe."),
                CourseCardSeed("都", "dōu", "Đều", "我们都很好。", "Chúng tôi đều rất khỏe.")
            )
        ),
        CourseDeckSeed(
            title = "HSK 1 • Bài 03: 你叫什么名字",
            description = "Hỏi và giới thiệu họ tên, nghề nghiệp và quốc tịch.",
            category = "HSK 1",
            accentKey = DeckAccent.JADE.key,
            cards = listOf(
                CourseCardSeed("叫", "jiào", "Gọi / Tên là", "我叫李月。", "Tôi tên là Lý Nguyệt."),
                CourseCardSeed("什么", "shénme", "Cái gì", "你叫什么名字？", "Bạn tên là gì?"),
                CourseCardSeed("名字", "míngzi", "Tên", "你的名字很好听。", "Tên của bạn rất hay."),
                CourseCardSeed("我", "wǒ", "Tôi", "我是越南人。", "Tôi là người Việt Nam."),
                CourseCardSeed("是", "shì", "Là", "他是汉语老师。", "Anh ấy là giáo viên tiếng Hán."),
                CourseCardSeed("老师", "lǎoshī", "Giáo viên / Thầy cô", "王老师很亲切。", "Cô Vương rất thân thiện."),
                CourseCardSeed("学生", "xuésheng", "Học sinh / Sinh viên", "我是大学生。", "Tôi là sinh viên đại học."),
                CourseCardSeed("人", "rén", "Người", "她是中国人。", "Cô ấy là người Trung Quốc."),
                CourseCardSeed("中国", "Zhōngguó", "Trung Quốc", "我很喜欢中国文化。", "Tôi rất thích văn hóa Trung Quốc."),
                CourseCardSeed("美国", "Měiguó", "Nước Mỹ", "大卫是美国人。", "David là người Mỹ.")
            )
        ),
        CourseDeckSeed(
            title = "HSK 1 • Bài 04: 她是我的汉语老师",
            description = "Giới thiệu người khác, sở hữu với 的 và hỏi quốc tịch với 哪.",
            category = "HSK 1",
            accentKey = DeckAccent.INDIGO.key,
            cards = listOf(
                CourseCardSeed("她", "tā", "Cô ấy / Bà ấy", "她是我的汉语老师。", "Cô ấy là giáo viên tiếng Hán của tôi."),
                CourseCardSeed("谁", "shéi", "Ai", "那个人是谁？", "Người kia là ai?"),
                CourseCardSeed("的", "de", "Của (trợ từ định ngữ)", "这是我的书。", "Đây là sách của tôi."),
                CourseCardSeed("汉语", "Hànyǔ", "Tiếng Hán / Tiếng Trung", "我每天学习汉语。", "Mỗi ngày tôi học tiếng Hán."),
                CourseCardSeed("哪", "nǎ", "Nào", "你是哪国人？", "Bạn là người nước nào?"),
                CourseCardSeed("国", "guó", "Nước / Quốc gia", "中国是一个大国。", "Trung Quốc là một nước lớn."),
                CourseCardSeed("他", "tā", "Anh ấy / Ông ấy", "他是我的好朋友。", "Anh ấy là bạn thân của tôi."),
                CourseCardSeed("同学", "tóngxué", "Bạn học", "她不是我同学，是我朋友。", "Cô ấy không phải bạn học mà là bạn tôi."),
                CourseCardSeed("朋友", "péngyou", "Bạn bè", "我有很多中国朋友。", "Tôi có rất nhiều bạn Trung Quốc.")
            )
        ),
        CourseDeckSeed(
            title = "HSK 1 • Bài 05: 她女儿今年二十岁",
            description = "Hỏi tuổi, số thành viên gia đình và số đếm từ 0 đến 10.",
            category = "HSK 1",
            accentKey = DeckAccent.PLUM.key,
            cards = listOf(
                CourseCardSeed("家", "jiā", "Nhà / Gia đình", "你家有几口人？", "Nhà bạn có mấy người?"),
                CourseCardSeed("有", "yǒu", "Có", "我家有四口人。", "Nhà tôi có bốn người."),
                CourseCardSeed("女儿", "nǚ'ér", "Con gái", "她女儿今年二十岁。", "Con gái cô ấy năm nay 20 tuổi."),
                CourseCardSeed("几", "jǐ", "Mấy (thường dưới 10)", "你女儿几岁了？", "Con gái bạn mấy tuổi rồi?"),
                CourseCardSeed("岁", "suì", "Tuổi", "李老师今年五十岁。", "Cô Lý năm nay 50 tuổi."),
                CourseCardSeed("了", "le", "Rồi (trợ từ thay đổi/hoàn thành)", "她女儿今年四岁了。", "Con gái cô ấy năm nay 4 tuổi rồi."),
                CourseCardSeed("今年", "jīnnián", "Năm nay", "我今年二十二岁。", "Năm nay tôi 22 tuổi."),
                CourseCardSeed("多", "duō", "Nhiều / Bao nhiêu (hỏi tuổi)", "你今年多大了？", "Năm nay bạn bao nhiêu tuổi?"),
                CourseCardSeed("大", "dà", "To / Lớn / Tuổi tác", "张老师今年多大了？", "Thầy Trương năm nay bao nhiêu tuổi?"),
                CourseCardSeed("零", "líng", "Số không (0)", "二零二六年。", "Năm 2026."),
                CourseCardSeed("一", "yī", "Một (1)", "我有一个哥哥。", "Tôi có một anh trai."),
                CourseCardSeed("二", "èr", "Hai (2)", "今天二月二号。", "Hôm nay là ngày 2 tháng 2."),
                CourseCardSeed("三", "sān", "Ba (3)", "我家有三口人。", "Nhà tôi có ba người."),
                CourseCardSeed("四", "sì", "Bốn (4)", "我有四个苹果。", "Tôi có bốn quả táo."),
                CourseCardSeed("五", "wǔ", "Năm (5)", "他今年五岁。", "Cậu bé năm nay năm tuổi."),
                CourseCardSeed("六", "liù", "Sáu (6)", "六月天气很热。", "Tháng sáu trời rất nóng."),
                CourseCardSeed("七", "qī", "Bảy (7)", "我有七本汉语书。", "Tôi có bảy cuốn sách tiếng Hán."),
                CourseCardSeed("八", "bā", "Tám (8)", "八点上课。", "Tám giờ vào học."),
                CourseCardSeed("九", "jiǔ", "Chín (9)", "九月去北京最好。", "Tháng chín đi Bắc Kinh tốt nhất."),
                CourseCardSeed("十", "shí", "Mười (10)", "十块钱一个。", "Mười tệ một cái.")
            )
        ),
        CourseDeckSeed(
            title = "HSK 1 • Bài 06: 我会说汉语",
            description = "Nói về kỹ năng với 会, khen ngợi món ăn và hỏi cách đọc/viết với 怎么.",
            category = "HSK 1",
            accentKey = DeckAccent.CINNABAR.key,
            cards = listOf(
                CourseCardSeed("会", "huì", "Biết (kỹ năng học được)", "我会说汉语。", "Tôi biết nói tiếng Hán."),
                CourseCardSeed("说", "shuō", "Nói", "你会说英语吗？", "Bạn biết nói tiếng Anh không?"),
                CourseCardSeed("妈妈", "māma", "Mẹ / Má", "我妈妈做的菜很好吃。", "Món mẹ tôi nấu rất ngon."),
                CourseCardSeed("菜", "cài", "Món ăn / Rau", "中国菜很好吃。", "Món ăn Trung Quốc rất ngon."),
                CourseCardSeed("好吃", "hǎochī", "Ngon miệng", "这个菜真好吃！", "Món này ngon thật đấy!"),
                CourseCardSeed("做", "zuò", "Làm / Nấu", "你会做中国菜吗？", "Bạn biết nấu món Trung Quốc không?"),
                CourseCardSeed("写", "xiě", "Viết", "我会写这个汉字。", "Tôi biết viết chữ Hán này."),
                CourseCardSeed("字", "zì", "Chữ / Ký tự", "这个字怎么写？", "Chữ này viết thế nào?"),
                CourseCardSeed("怎么", "zěnme", "Như thế nào / Bằng cách nào", "这个词怎么读？", "Từ này đọc thế nào?"),
                CourseCardSeed("读", "dú", "Đọc (thành tiếng)", "请跟我一起读。", "Xin hãy đọc cùng tôi.")
            )
        ),
        CourseDeckSeed(
            title = "HSK 1 • Bài 07: 今天几号",
            description = "Hỏi ngày tháng, thứ trong tuần và kế hoạch đi học/đọc sách.",
            category = "HSK 1",
            accentKey = DeckAccent.OCHRE.key,
            cards = listOf(
                CourseCardSeed("今天", "jīntiān", "Hôm nay", "请问，今天几号？", "Xin hỏi hôm nay ngày mấy?"),
                CourseCardSeed("号", "hào", "Ngày (khẩu ngữ) / Số", "今天九月一号。", "Hôm nay là ngày 1 tháng 9."),
                CourseCardSeed("月", "yuè", "Tháng", "明天是十月二号。", "Ngày mai là ngày 2 tháng 10."),
                CourseCardSeed("日", "rì", "Ngày (văn viết)", "十月一日是国庆节。", "Ngày 1 tháng 10 là Quốc khánh."),
                CourseCardSeed("星期", "xīngqī", "Tuần / Thứ", "今天星期三。", "Hôm nay là thứ Tư."),
                CourseCardSeed("昨天", "zuótiān", "Hôm qua", "昨天是八月三十一号。", "Hôm qua là ngày 31 tháng 8."),
                CourseCardSeed("明天", "míngtiān", "Ngày mai", "明天星期四。", "Ngày mai là thứ Năm."),
                CourseCardSeed("去", "qù", "Đi", "明天我去学校看书。", "Ngày mai tôi đến trường đọc sách."),
                CourseCardSeed("学校", "xuéxiào", "Trường học", "学校里有很多学生。", "Trong trường có rất nhiều học sinh."),
                CourseCardSeed("看", "kàn", "Xem / Nhìn / Đọc", "我喜欢看中文书。", "Tôi thích đọc sách tiếng Trung."),
                CourseCardSeed("书", "shū", "Sách", "这是一本汉语书。", "Đây là một cuốn sách tiếng Hán.")
            )
        ),
        CourseDeckSeed(
            title = "HSK 1 • Bài 08: 我想喝茶",
            description = "Bày tỏ mong muốn với 想, gọi đồ ăn thức uống và hỏi giá tiền.",
            category = "HSK 1",
            accentKey = DeckAccent.JADE.key,
            cards = listOf(
                CourseCardSeed("想", "xiǎng", "Muốn / Nghĩ / Nhớ", "我想喝茶。", "Tôi muốn uống trà."),
                CourseCardSeed("喝", "hē", "Uống", "你想喝什么？", "Bạn muốn uống gì?"),
                CourseCardSeed("茶", "chá", "Trà", "我喜欢喝中国茶。", "Tôi thích uống trà Trung Quốc."),
                CourseCardSeed("吃", "chī", "Ăn", "中午你想吃什么？", "Trưa nay bạn muốn ăn gì?"),
                CourseCardSeed("米饭", "mǐfàn", "Cơm trắng", "我想吃米饭和中国菜。", "Tôi muốn ăn cơm và món Trung Quốc."),
                CourseCardSeed("下午", "xiàwǔ", "Buổi chiều", "下午我想去商店。", "Buổi chiều tôi muốn đi cửa hàng."),
                CourseCardSeed("商店", "shāngdiàn", "Cửa hàng", "商店里有很多杯子。", "Trong cửa hàng có rất nhiều cốc."),
                CourseCardSeed("买", "mǎi", "Mua", "我想买一个杯子。", "Tôi muốn mua một chiếc cốc."),
                CourseCardSeed("杯子", "bēizi", "Cốc / Ly", "这个杯子二十八块钱。", "Chiếc cốc này 28 tệ."),
                CourseCardSeed("这", "zhè", "Này / Đây", "这个杯子多少钱？", "Cái cốc này bao nhiêu tiền?"),
                CourseCardSeed("那", "nà", "Kia / Đó", "那个杯子十八块钱。", "Cái cốc kia 18 tệ."),
                CourseCardSeed("多少", "duōshao", "Bao nhiêu", "请问，这个多少钱？", "Xin hỏi cái này bao nhiêu tiền?"),
                CourseCardSeed("钱", "qián", "Tiền", "这个杯子不贵，很省钱。", "Cái cốc này không đắt."),
                CourseCardSeed("块", "kuài", "Đồng / Tệ (khẩu ngữ)", "这本词典五十块钱。", "Cuốn từ điển này 50 tệ.")
            )
        )
    )

    val lessons: List<CourseLessonSeed> = listOf(
        CourseLessonSeed(
            title = "HSK 1 • Bài 01: 你好",
            topic = "Giao tiếp",
            level = "HSK 1",
            summary = "Giáo trình chuẩn HSK 1 — Chào hỏi cơ bản, dùng kính ngữ 您 và xin lỗi lịch sự.",
            sentences = listOf(
                CourseSentenceSeed("A", "你好！", "Nǐ hǎo!", "Xin chào!", "Biến điệu thanh 3: nǐ hǎo đọc thành ní hǎo."),
                CourseSentenceSeed("B", "您好！你们好！", "Nín hǎo! Nǐmen hǎo!", "Chào ngài! Chào các bạn!", "Dùng 您 với người lớn tuổi hoặc cấp trên."),
                CourseSentenceSeed("A", "对不起！", "Duìbuqǐ!", "Xin lỗi!", "Dùng khi muốn xin lỗi một cách lịch sự."),
                CourseSentenceSeed("B", "没关系！", "Méi guānxi!", "Không sao đâu!", "Câu đáp lại tiêu chuẩn cho 对不起.")
            )
        ),
        CourseLessonSeed(
            title = "HSK 1 • Bài 02: 谢谢你",
            topic = "Giao tiếp",
            level = "HSK 1",
            summary = "Giáo trình chuẩn HSK 1 — Cảm ơn, đáp lại lời cảm ơn và tạm biệt.",
            sentences = listOf(
                CourseSentenceSeed("A", "谢谢你！", "Xièxie nǐ!", "Cảm ơn bạn!", "Chữ 谢 thứ hai đọc thanh nhẹ."),
                CourseSentenceSeed("B", "不客气！", "Bú kèqi!", "Đừng khách sáo!", "不 đứng trước thanh 4 客 đọc thành bú."),
                CourseSentenceSeed("A", "你今天好吗？", "Nǐ jīntiān hǎo ma?", "Hôm nay bạn khỏe không?", "Trợ từ 吗 đặt cuối câu tạo câu hỏi Có/Không."),
                CourseSentenceSeed("B", "我很好，谢谢。再见！", "Wǒ hěn hǎo, xièxie. Zàijiàn!", "Tôi rất khỏe, cảm ơn. Tạm biệt!", "再见 nghĩa là hẹn gặp lại / tạm biệt.")
            )
        ),
        CourseLessonSeed(
            title = "HSK 1 • Bài 03: 你叫什么名字",
            topic = "Giới thiệu",
            level = "HSK 1",
            summary = "Giáo trình chuẩn HSK 1 — Hỏi tên, nghề nghiệp và quốc tịch với 是.",
            sentences = listOf(
                CourseSentenceSeed("A", "你好！你叫什么名字？", "Nǐ hǎo! Nǐ jiào shénme míngzi?", "Xin chào! Bạn tên là gì?", "Đại từ nghi vấn 什么 đứng đúng vị trí tân ngữ."),
                CourseSentenceSeed("B", "我叫李月。你是老师吗？", "Wǒ jiào Lǐ Yuè. Nǐ shì lǎoshī ma?", "Tôi tên Lý Nguyệt. Bạn là giáo viên à?", "Câu chữ 是 khẳng định nghề nghiệp/danh tính."),
                CourseSentenceSeed("A", "我不是老师，我是学生。", "Wǒ bú shì lǎoshī, wǒ shì xuésheng.", "Tôi không phải giáo viên, tôi là học sinh.", "Phủ định câu chữ 是 dùng 不是."),
                CourseSentenceSeed("B", "你是中国人吗？— 我不是中国人，我是美国人。", "Nǐ shì Zhōngguórén ma? — Wǒ bú shì Zhōngguórén, wǒ shì Měiguórén.", "Bạn là người Trung Quốc à? — Không, tôi là người Mỹ.", "Tên nước + 人 = người nước đó.")
            )
        ),
        CourseLessonSeed(
            title = "HSK 1 • Bài 04: 她是我的汉语老师",
            topic = "Giới thiệu",
            level = "HSK 1",
            summary = "Giáo trình chuẩn HSK 1 — Giới thiệu thầy cô, bạn bè bằng 的 và hỏi 谁 / 哪.",
            sentences = listOf(
                CourseSentenceSeed("A", "她是谁？", "Tā shì shéi?", "Cô ấy là ai?", "谁 dùng để hỏi người."),
                CourseSentenceSeed("B", "她是我的汉语老师，她叫李月。", "Tā shì wǒ de Hànyǔ lǎoshī, tā jiào Lǐ Yuè.", "Cô ấy là giáo viên tiếng Hán của tôi, tên là Lý Nguyệt.", "Trợ từ 的 biểu thị quan hệ sở hữu."),
                CourseSentenceSeed("A", "你是哪国人？", "Nǐ shì nǎ guó rén?", "Bạn là người nước nào?", "哪 + lượng từ/danh từ = nào."),
                CourseSentenceSeed("B", "我是美国人，你呢？— 我是中国人。", "Wǒ shì Měiguórén, nǐ ne? — Wǒ shì Zhōngguórén.", "Tôi là người Mỹ, còn bạn? — Tôi là người Trung Quốc.", "你呢？ dùng để hỏi ngược lại câu vừa hỏi.")
            )
        ),
        CourseLessonSeed(
            title = "HSK 1 • Bài 05: 她女儿今年二十岁",
            topic = "Gia đình",
            level = "HSK 1",
            summary = "Giáo trình chuẩn HSK 1 — Hỏi tuổi bằng 几 và 多大, giới thiệu gia đình.",
            sentences = listOf(
                CourseSentenceSeed("A", "你家有几口人？", "Nǐ jiā yǒu jǐ kǒu rén?", "Nhà bạn có mấy người?", "Lượng từ 口 dùng riêng cho thành viên gia đình."),
                CourseSentenceSeed("B", "我家有三口人。", "Wǒ jiā yǒu sān kǒu rén.", "Nhà tôi có ba người.", "Động từ 有 nghĩa là có."),
                CourseSentenceSeed("A", "你女儿今年几岁了？", "Nǐ nǚ'ér jīnnián jǐ suì le?", "Con gái bạn năm nay mấy tuổi rồi?", "Dùng 几岁 để hỏi tuổi trẻ em dưới 10 tuổi."),
                CourseSentenceSeed("B", "她今年四岁了。李老师今年多大了？— 她今年五十岁了。", "Tā jīnnián sì suì le. Lǐ lǎoshī jīnnián duō dà le? — Tā jīnnián wǔshí suì le.", "Bé năm nay 4 tuổi. Cô Lý bao nhiêu tuổi? — Cô ấy 50 tuổi rồi.", "Dùng 多大 để hỏi tuổi người lớn.")
            )
        ),
        CourseLessonSeed(
            title = "HSK 1 • Bài 06: 我会说汉语",
            topic = "Kỹ năng",
            level = "HSK 1",
            summary = "Giáo trình chuẩn HSK 1 — Diễn đạt năng lực với 会 và hỏi cách làm với 怎么.",
            sentences = listOf(
                CourseSentenceSeed("A", "你会说汉语吗？", "Nǐ huì shuō Hànyǔ ma?", "Bạn biết nói tiếng Hán không?", "会 + động từ: biết kỹ năng qua học tập."),
                CourseSentenceSeed("B", "我会说汉语。我妈妈也会说汉语。", "Wǒ huì shuō Hànyǔ. Wǒ māma yě huì shuō Hànyǔ.", "Tôi biết nói tiếng Hán. Mẹ tôi cũng biết nói.", "Phó từ 也 đứng trước động từ năng nguyện 会."),
                CourseSentenceSeed("A", "中国菜好吃吗？你会做中国菜吗？", "Zhōngguó cài hǎochī ma? Nǐ huì zuò Zhōngguó cài ma?", "Món Trung Quốc có ngon không? Bạn biết nấu không?", "Câu vị ngữ tính từ: chủ ngữ + 很 + tính từ."),
                CourseSentenceSeed("B", "中国菜很好吃，我不会做。这个汉字怎么读？怎么写？", "Zhōngguó cài hěn hǎochī, wǒ bú huì zuò. Zhège Hànzì zěnme dú? Zěnme xiě?", "Món Trung Quốc rất ngon, tôi không biết nấu. Chữ Hán này đọc và viết thế nào?", "怎么 + động từ hỏi cách thức thực hiện.")
            )
        ),
        CourseLessonSeed(
            title = "HSK 1 • Bài 07: 今天几号",
            topic = "Thời gian",
            level = "HSK 1",
            summary = "Giáo trình chuẩn HSK 1 — Cách nói ngày tháng, thứ và câu liên động với 去.",
            sentences = listOf(
                CourseSentenceSeed("A", "请问，今天几号？", "Qǐngwèn, jīntiān jǐ hào?", "Xin hỏi hôm nay ngày mấy?", "Trong tiếng Trung nói tháng trước, ngày sau."),
                CourseSentenceSeed("B", "今天九月一号，今天星期三。", "Jīntiān jiǔ yuè yī hào, jīntiān xīngqīsān.", "Hôm nay là ngày 1 tháng 9, thứ Tư.", "Câu vị ngữ danh từ nói ngày tháng không cần 是."),
                CourseSentenceSeed("A", "昨天是八月三十一号，星期二。明天呢？", "Zuótiān shì bā yuè sānshíyī hào, xīngqī'èr. Míngtiān ne?", "Hôm qua là 31 tháng 8, thứ Ba. Còn ngày mai?", "星期一 đến 星期六 tương ứng thứ 2 đến thứ 7."),
                CourseSentenceSeed("B", "明天是九月二号，星期四。明天我去学校看书。", "Míngtiān shì jiǔ yuè èr hào, xīngqīsì. Míngtiān wǒ qù xuéxiào kànshū.", "Ngày mai là 2 tháng 9, thứ Năm. Mai tôi đến trường đọc sách.", "Câu liên động: 去 + nơi chốn + làm gì.")
            )
        ),
        CourseLessonSeed(
            title = "HSK 1 • Bài 08: 我想喝茶",
            topic = "Ẩm thực",
            level = "HSK 1",
            summary = "Giáo trình chuẩn HSK 1 — Gọi đồ uống, món ăn bằng 想 và mua sắm hỏi giá.",
            sentences = listOf(
                CourseSentenceSeed("A", "你想喝什么？", "Nǐ xiǎng hē shénme?", "Bạn muốn uống gì?", "想 + động từ biểu thị mong muốn."),
                CourseSentenceSeed("B", "我想喝茶。下午你想做什么？", "Wǒ xiǎng hē chá. Xiàwǔ nǐ xiǎng zuò shénme?", "Tôi muốn uống trà. Chiều nay bạn muốn làm gì?", "Trạng ngữ thời gian đặt trước hoặc sau chủ ngữ."),
                CourseSentenceSeed("A", "下午我想去商店买一个杯子。", "Xiàwǔ wǒ xiǎng qù shāngdiàn mǎi yí gè bēizi.", "Chiều nay tôi muốn đi cửa hàng mua một chiếc cốc.", "Lượng từ 个 dùng phổ biến nhất."),
                CourseSentenceSeed("B", "你好！这个杯子多少钱？— 二十八块。那个杯子十八块钱。", "Nǐ hǎo! Zhège bēizi duōshao qián? — Èrshíbā kuài. Nàge bēizi shíbā kuài qián.", "Xin chào! Cốc này bao nhiêu tiền? — 28 tệ. Cốc kia 18 tệ.", "多少 hỏi số lượng lớn hơn 10 hoặc hỏi giá tiền.")
            )
        )
    )
}
