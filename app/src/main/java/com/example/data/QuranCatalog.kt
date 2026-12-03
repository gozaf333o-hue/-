package com.example.data

import com.example.model.AyahText
import com.example.model.CityCoordinate
import com.example.model.Reciter
import com.example.model.ReminderItem
import com.example.model.SurahMetadata

object QuranCatalog {

    val reciters: List<Reciter> = listOf(
        Reciter(
            id = "dosari",
            name = "ياسر الدوسري",
            title = "الشيخ ياسر بن راشد الدوسري",
            style = "إمام وخطيب المسجد الحرام - تلاوة خاشعة مؤثرة",
            serverBaseUrl = "https://server11.mp3quran.net/yasser/"
        ),
        Reciter(
            id = "fares",
            name = "فارس عباد",
            title = "الشيخ فارس عبد ربه عباد",
            style = "صوت نديّ عذب وأداء خاشع هادئ",
            serverBaseUrl = "https://server8.mp3quran.net/frs_a/"
        ),
        Reciter(
            id = "maher",
            name = "ماهر المعيقلي",
            title = "الشيخ د. ماهر بن حمد المعيقلي",
            style = "إمام وخطيب المسجد الحرام - تلاوة هادئة متقنة",
            serverBaseUrl = "https://server12.mp3quran.net/maher/"
        ),
        Reciter(
            id = "afasy",
            name = "مشاري العفاسي",
            title = "الشيخ مشاري بن راشد العفاسي",
            style = "صوت شجيّ عذب وترتيل متميز",
            serverBaseUrl = "https://server8.mp3quran.net/afs/"
        ),
        Reciter(
            id = "shuraim",
            name = "سعود الشريم",
            title = "الشيخ د. سعود بن إبراهيم الشريم",
            style = "إمام المسجد الحرام سابقاً - ترتيل رصين متقن",
            serverBaseUrl = "https://server7.mp3quran.net/shur/"
        ),
        Reciter(
            id = "sudais",
            name = "عبد الرحمن السديس",
            title = "الشيخ د. عبد الرحمن بن عبد العزيز السديس",
            style = "إمام المسجد الحرام - نبرة حجازية مهيبة",
            serverBaseUrl = "https://server11.mp3quran.net/sds/"
        ),
        Reciter(
            id = "hudhaify",
            name = "علي الحذيفي",
            title = "الشيخ د. علي بن عبد الرحمن الحذيفي",
            style = "إمام وخطيب المسجد النبوي الشريف - تجويد رصين",
            serverBaseUrl = "https://server9.mp3quran.net/hthfi/"
        ),
        Reciter(
            id = "mukhtar_haj",
            name = "مختار الحاج",
            title = "الشيخ مختار الحاج",
            style = "صوت خاشع نقي مؤثر - برواية حفص عن عاصم",
            serverBaseUrl = "https://cdn.mp3quran.net/audio/mukhtar-haj/r1/"
        ),
        Reciter(
            id = "badr_turki",
            name = "بدر التركي",
            title = "الشيخ بدر بن محمد التركي",
            style = "إمام المسجد الحرام - تلاوة ندية خاشعة برواية حفص",
            serverBaseUrl = "https://www.mp3quran.net/audio/badr-turki/r1/"
        ),
        Reciter(
            id = "juhany",
            name = "عبد الله الجهني",
            title = "الشيخ د. عبد الله بن عواد الجهني",
            style = "إمام وخطيب المسجد الحرام - تلاوة حجازية قوية مؤثرة",
            serverBaseUrl = "https://server8.mp3quran.net/jhn/"
        ),
        Reciter(
            id = "idris_abkar",
            name = "إدريس أبكر",
            title = "الشيخ إدريس محمد أبكر",
            style = "صوت خاشع مؤثر وتلاوة روحانية عالية الجودة",
            serverBaseUrl = "https://server6.mp3quran.net/abkr/"
        ),
        Reciter(
            id = "wadi_yamani",
            name = "وديع اليمني",
            title = "الشيخ وديع حمادي اليمني",
            style = "تلاوة عذبة ندية خاشعة مؤثرة",
            serverBaseUrl = "https://server6.mp3quran.net/wdee3/"
        ),
        Reciter(
            id = "khalid_jalil",
            name = "خالد الجليل",
            title = "الشيخ خالد بن فهد الجليل",
            style = "صوت خاشع شجي وتلاوة مؤثرة برواية حفص",
            serverBaseUrl = "https://server10.mp3quran.net/jleel/"
        )
    )

    val cities: List<CityCoordinate> = listOf(
        CityCoordinate("مكة المكرمة", 21.4225, 39.8262, 3.0),
        CityCoordinate("المدينة المنورة", 24.4672, 39.6111, 3.0),
        CityCoordinate("الرياض", 24.7136, 46.6753, 3.0),
        CityCoordinate("جدة", 21.5433, 39.1728, 3.0),
        CityCoordinate("الدمام", 26.4207, 50.0888, 3.0),
        CityCoordinate("أبها", 18.2164, 42.5053, 3.0),
        CityCoordinate("القاهرة", 30.0444, 31.2357, 2.0),
        CityCoordinate("دبي", 25.2048, 55.2708, 4.0),
        CityCoordinate("الكويت", 29.3759, 47.9774, 3.0),
        CityCoordinate("الدوحة", 25.2854, 51.5310, 3.0),
        CityCoordinate("عمّان", 31.9454, 35.9284, 3.0),
        CityCoordinate("مسقط", 23.5880, 58.3829, 4.0),
        CityCoordinate("المنامة", 26.2285, 50.5860, 3.0),
        CityCoordinate("بغداد", 33.3152, 44.3661, 3.0),
        CityCoordinate("الدار البيضاء", 33.5731, -7.5898, 1.0),
        CityCoordinate("تونس", 36.8065, 10.1815, 1.0),
        CityCoordinate("الجزائر", 36.7538, 3.0588, 1.0),
        CityCoordinate("إسطنبول", 41.0082, 28.9784, 3.0),
        CityCoordinate("لندن", 51.5072, -0.1276, 0.0),
        CityCoordinate("باريس", 48.8566, 2.3522, 1.0),
        CityCoordinate("برلين", 52.5200, 13.4050, 1.0),
        CityCoordinate("نيويورك", 40.7128, -74.0060, -5.0),
        CityCoordinate("تورونتو", 43.6532, -79.3832, -5.0),
        CityCoordinate("جاكرتا", -6.2088, 106.8456, 7.0),
        CityCoordinate("كوالالمبور", 3.1390, 101.6869, 8.0),
        CityCoordinate("إسلام آباد", 33.6844, 73.0479, 5.0),
        CityCoordinate("دكا", 23.8103, 90.4125, 6.0),
        CityCoordinate("طشقند", 41.2995, 69.2401, 5.0),
        CityCoordinate("سيدني", -33.8688, 151.2093, 10.0)
    )

    val surahs: List<SurahMetadata> = listOf(
        SurahMetadata(1, "الفاتحة", 7, "مكية"),
        SurahMetadata(2, "البقرة", 286, "مدنية"),
        SurahMetadata(3, "آل عمران", 200, "مدنية"),
        SurahMetadata(4, "النساء", 176, "مدنية"),
        SurahMetadata(5, "المائدة", 120, "مدنية"),
        SurahMetadata(6, "الأنعام", 165, "مكية"),
        SurahMetadata(7, "الأعراف", 206, "مكية"),
        SurahMetadata(8, "الأنفال", 75, "مدنية"),
        SurahMetadata(9, "التوبة", 129, "مدنية"),
        SurahMetadata(10, "يونس", 109, "مكية"),
        SurahMetadata(11, "هود", 123, "مكية"),
        SurahMetadata(12, "يوسف", 111, "مكية"),
        SurahMetadata(13, "الرعد", 43, "مدنية"),
        SurahMetadata(14, "إبراهيم", 52, "مكية"),
        SurahMetadata(15, "الحجر", 99, "مكية"),
        SurahMetadata(16, "النحل", 128, "مكية"),
        SurahMetadata(17, "الإسراء", 111, "مكية"),
        SurahMetadata(18, "الكهف", 110, "مكية"),
        SurahMetadata(19, "مريم", 98, "مكية"),
        SurahMetadata(20, "طه", 135, "مكية"),
        SurahMetadata(21, "الأنبياء", 112, "مكية"),
        SurahMetadata(22, "الحج", 78, "مدنية"),
        SurahMetadata(23, "المؤمنون", 118, "مكية"),
        SurahMetadata(24, "النور", 64, "مدنية"),
        SurahMetadata(25, "الفرقان", 77, "مكية"),
        SurahMetadata(26, "الشعراء", 227, "مكية"),
        SurahMetadata(27, "النمل", 93, "مكية"),
        SurahMetadata(28, "القصص", 88, "مكية"),
        SurahMetadata(29, "العنكبوت", 69, "مكية"),
        SurahMetadata(30, "الروم", 60, "مكية"),
        SurahMetadata(31, "لقمان", 34, "مكية"),
        SurahMetadata(32, "السجدة", 30, "مكية"),
        SurahMetadata(33, "الأحزاب", 73, "مدنية"),
        SurahMetadata(34, "سبأ", 54, "مكية"),
        SurahMetadata(35, "فاطر", 45, "مكية"),
        SurahMetadata(36, "يس", 83, "مكية"),
        SurahMetadata(37, "الصافات", 182, "مكية"),
        SurahMetadata(38, "ص", 88, "مكية"),
        SurahMetadata(39, "الزمر", 75, "مكية"),
        SurahMetadata(40, "غافر", 85, "مكية"),
        SurahMetadata(41, "فصلت", 54, "مكية"),
        SurahMetadata(42, "الشورى", 53, "مكية"),
        SurahMetadata(43, "الزخرف", 89, "مكية"),
        SurahMetadata(44, "الدخان", 59, "مكية"),
        SurahMetadata(45, "الجاثية", 37, "مكية"),
        SurahMetadata(46, "الأحقاف", 35, "مكية"),
        SurahMetadata(47, "محمد", 38, "مدنية"),
        SurahMetadata(48, "الفتح", 29, "مدنية"),
        SurahMetadata(49, "الحجرات", 18, "مدنية"),
        SurahMetadata(50, "ق", 45, "مكية"),
        SurahMetadata(51, "الذاريات", 60, "مكية"),
        SurahMetadata(52, "الطور", 49, "مكية"),
        SurahMetadata(53, "النجم", 62, "مكية"),
        SurahMetadata(54, "القمر", 55, "مكية"),
        SurahMetadata(55, "الرحمن", 78, "مدنية"),
        SurahMetadata(56, "الواقعة", 96, "مكية"),
        SurahMetadata(57, "الحديد", 29, "مدنية"),
        SurahMetadata(58, "المجادلة", 22, "مدنية"),
        SurahMetadata(59, "الحشر", 24, "مدنية"),
        SurahMetadata(60, "الممتحنة", 13, "مدنية"),
        SurahMetadata(61, "الصف", 14, "مدنية"),
        SurahMetadata(62, "الجمعة", 11, "مدنية"),
        SurahMetadata(63, "المنافقون", 11, "مدنية"),
        SurahMetadata(64, "التغابن", 18, "مدنية"),
        SurahMetadata(65, "الطلاق", 12, "مدنية"),
        SurahMetadata(66, "التحريم", 12, "مدنية"),
        SurahMetadata(67, "الملك", 30, "مكية"),
        SurahMetadata(68, "القلم", 52, "مكية"),
        SurahMetadata(69, "الحاقة", 52, "مكية"),
        SurahMetadata(70, "المعارج", 44, "مكية"),
        SurahMetadata(71, "نوح", 28, "مكية"),
        SurahMetadata(72, "الجن", 28, "مكية"),
        SurahMetadata(73, "المزمل", 20, "مكية"),
        SurahMetadata(74, "المدثر", 56, "مكية"),
        SurahMetadata(75, "القيامة", 40, "مكية"),
        SurahMetadata(76, "الإنسان", 31, "مدنية"),
        SurahMetadata(77, "المرسلات", 50, "مكية"),
        SurahMetadata(78, "النبأ", 40, "مكية"),
        SurahMetadata(79, "النازعات", 46, "مكية"),
        SurahMetadata(80, "عبس", 42, "مكية"),
        SurahMetadata(81, "التكوير", 29, "مكية"),
        SurahMetadata(82, "الانفطار", 19, "مكية"),
        SurahMetadata(83, "المطففين", 36, "مكية"),
        SurahMetadata(84, "الانشقاق", 25, "مكية"),
        SurahMetadata(85, "البروج", 22, "مكية"),
        SurahMetadata(86, "الطارق", 17, "مكية"),
        SurahMetadata(87, "الأعلى", 19, "مكية"),
        SurahMetadata(88, "الغاشية", 26, "مكية"),
        SurahMetadata(89, "الفجر", 30, "مكية"),
        SurahMetadata(90, "البلد", 20, "مكية"),
        SurahMetadata(91, "الشمس", 15, "مكية"),
        SurahMetadata(92, "الليل", 21, "مكية"),
        SurahMetadata(93, "الضحى", 11, "مكية"),
        SurahMetadata(94, "الشرح", 8, "مكية"),
        SurahMetadata(95, "التين", 8, "مكية"),
        SurahMetadata(96, "العلق", 19, "مكية"),
        SurahMetadata(97, "القدر", 5, "مكية"),
        SurahMetadata(98, "البينة", 8, "مدنية"),
        SurahMetadata(99, "الزلزلة", 8, "مدنية"),
        SurahMetadata(100, "العاديات", 11, "مكية"),
        SurahMetadata(101, "القارعة", 11, "مكية"),
        SurahMetadata(102, "التكاثر", 8, "مكية"),
        SurahMetadata(103, "العصر", 3, "مكية"),
        SurahMetadata(104, "الهمزة", 9, "مكية"),
        SurahMetadata(105, "الفيل", 5, "مكية"),
        SurahMetadata(106, "قريش", 4, "مكية"),
        SurahMetadata(107, "الماعون", 7, "مكية"),
        SurahMetadata(108, "الكوثر", 3, "مكية"),
        SurahMetadata(109, "الكافرون", 6, "مكية"),
        SurahMetadata(110, "النصر", 3, "مدنية"),
        SurahMetadata(111, "المسد", 5, "مكية"),
        SurahMetadata(112, "الإخلاص", 4, "مكية"),
        SurahMetadata(113, "الفلق", 5, "مكية"),
        SurahMetadata(114, "الناس", 6, "مكية")
    )

    val preloadedSurahTexts: Map<Int, List<AyahText>> = mapOf(
        1 to listOf(
            AyahText(1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"),
            AyahText(2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ"),
            AyahText(3, "الرَّحْمَٰنِ الرَّحِيمِ"),
            AyahText(4, "مَالِكِ يَوْمِ الدِّينِ"),
            AyahText(5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ"),
            AyahText(6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ"),
            AyahText(7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ")
        ),
        87 to listOf(
            AyahText(1, "سَبِّحِ اسْمَ رَبِّكَ الْأَعْلَى"),
            AyahText(2, "الَّذِي خَلَقَ فَسَوَّىٰ"),
            AyahText(3, "وَالَّذِي قَدَّرَ فَهَدَىٰ"),
            AyahText(4, "وَالَّذِي أَخْرَجَ الْمَرْعَىٰ"),
            AyahText(5, "فَجَعَلَهُ غُثَاءً أَحْوَىٰ"),
            AyahText(6, "سَنُقْرِئُكَ فَلَا تَنسَىٰ"),
            AyahText(7, "إِلَّا مَا شَاءَ اللَّهُ ۚ إِنَّهُ يَعْلَمُ الْجَهْرَ وَمَا يَخْفَىٰ"),
            AyahText(8, "وَنُيَسِّرُكَ لِلْيُسْرَىٰ"),
            AyahText(9, "فَذَكِّرْ إِن نَّفَعَتِ الذِّكْرَىٰ"),
            AyahText(10, "سَيَذَّكَّرُ مَن يَخْشَىٰ"),
            AyahText(11, "وَيَتَجَنَّبُهَا الْأَشْقَى"),
            AyahText(12, "الَّذِي يَصْلَى النَّارَ الْكُبْرَىٰ"),
            AyahText(13, "ثُمَّ لَا يَمُوتُ فِيهَا وَلَا يَحْيَىٰ"),
            AyahText(14, "قَدْ أَفْلَحَ مَن تَزَكَّىٰ"),
            AyahText(15, "وَذَكَرَ اسْمَ رَبِّهِ فَصَلَّىٰ"),
            AyahText(16, "بَلْ تُؤْثِرُونَ الْحَيَاةَ الدُّنْيَا"),
            AyahText(17, "وَالْآخِرَةُ خَيْرٌ وَأَبْقَىٰ"),
            AyahText(18, "إِنَّ هَٰذَا لَفِي الصُّحُفِ الْأُولَىٰ"),
            AyahText(19, "صُحُفِ إِبْرَاهِيمَ وَمُوسَىٰ")
        ),
        93 to listOf(
            AyahText(1, "وَالضُّحَىٰ"),
            AyahText(2, "وَاللَّيْلِ إِذَا سَجَىٰ"),
            AyahText(3, "مَا وَدَّعَكَ رَبُّكَ وَمَا قَلَىٰ"),
            AyahText(4, "وَلَلْآخِرَةُ خَيْرٌ لَّكَ مِنَ الْأُولَىٰ"),
            AyahText(5, "وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ"),
            AyahText(6, "أَلَمْ يَجِدْكَ يَتِيمًا فَآوَىٰ"),
            AyahText(7, "وَوَجَدَكَ ضَالًّا فَهَدَىٰ"),
            AyahText(8, "وَوَجَدَكَ عَائِلًا فَأَغْنَىٰ"),
            AyahText(9, "فَأَمَّا الْيَتِيمَ فَلَا تَقْهَرْ"),
            AyahText(10, "وَأَمَّا السَّائِلَ فَلَا تَنْهَرْ"),
            AyahText(11, "وَأَمَّا بِنِعْمَةِ رَبِّكَ فَحَدِّثْ")
        ),
        94 to listOf(
            AyahText(1, "أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ"),
            AyahText(2, "وَوَضَعْنَا عَنكَ وِزْرَكَ"),
            AyahText(3, "الَّذِي أَنقَضَ ظَهْرَكَ"),
            AyahText(4, "وَرَفَعْنَا لَكَ ذِكْرَكَ"),
            AyahText(5, "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا"),
            AyahText(6, "إِنَّ مَعَ الْعُسْرِ يُسْرًا"),
            AyahText(7, "فَإِذَا فَرَغْتَ فَانصَبْ"),
            AyahText(8, "وَإِلَىٰ رَبِّكَ فَارْغَب")
        ),
        97 to listOf(
            AyahText(1, "إِنَّا أَنزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ"),
            AyahText(2, "وَمَا أَدْرَاكَ مَا لَيْلَةُ الْقَدْرِ"),
            AyahText(3, "لَيْلَةُ الْقَدْرِ خَيْرٌ مِّنْ أَلْفِ شَهْرٍ"),
            AyahText(4, "تَنَزَّلُ الْمَلَائِكَةُ وَالرُّوحُ فِيهَا بِإِذْنِ رَبِّهِم مِّن كُلِّ أَمْرٍ"),
            AyahText(5, "سَلَامٌ هِيَ حَتَّىٰ مَطْلَعِ الْفَجْرِ")
        ),
        103 to listOf(
            AyahText(1, "وَالْعَصْرِ"),
            AyahText(2, "إِنَّ الْإِنسَانَ لَفِي خُسْرٍ"),
            AyahText(3, "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ")
        ),
        108 to listOf(
            AyahText(1, "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ"),
            AyahText(2, "فَصَلِّ لِرَبِّكَ وَانْحَرْ"),
            AyahText(3, "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ")
        ),
        109 to listOf(
            AyahText(1, "قُلْ يَا أَيُّهَا الْكَافِرُونَ"),
            AyahText(2, "لَا أَعْبُدُ مَا تَعْبُدُونَ"),
            AyahText(3, "وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ"),
            AyahText(4, "وَلَا أَنَا عَابِدٌ مَّا عَبَدتُّمْ"),
            AyahText(5, "وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ"),
            AyahText(6, "لَكُمْ دِينُكُمْ وَلِيَ دِينِ")
        ),
        110 to listOf(
            AyahText(1, "إِذَا جَاءَ نَصْرُ اللَّهِ وَالْفَتْحُ"),
            AyahText(2, "وَرَأَيْتَ النَّاسَ يَدْخُلُونَ فِي دِينِ اللَّهِ أَفْوَاجًا"),
            AyahText(3, "فَسَبِّحْ بِحَمْدِ رَبِّكَ وَاسْتَغْفِرْهُ ۚ إِنَّهُ كَانَ تَوَّابًا")
        ),
        112 to listOf(
            AyahText(1, "قُلْ هُوَ اللَّهُ أَحَدٌ"),
            AyahText(2, "اللَّهُ الصَّمَدُ"),
            AyahText(3, "لَمْ يَلِدْ وَلَمْ يُولَدْ"),
            AyahText(4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ")
        ),
        113 to listOf(
            AyahText(1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ"),
            AyahText(2, "مِن شَرِّ مَا خَلَقَ"),
            AyahText(3, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ"),
            AyahText(4, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ"),
            AyahText(5, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ")
        ),
        114 to listOf(
            AyahText(1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ"),
            AyahText(2, "مَلِكِ النَّاسِ"),
            AyahText(3, "إِلَٰهِ النَّاسِ"),
            AyahText(4, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ"),
            AyahText(5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ"),
            AyahText(6, "مِنَ الْجِنَّةِ وَالنَّاسِ")
        )
    )

    val ayahsForNotifications: List<ReminderItem> = listOf(
        ReminderItem(
            title = "آية قرآنية",
            body = "﴿أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ﴾",
            source = "سورة الرعد - الآية ٢٨",
            isHadith = false
        ),
        ReminderItem(
            title = "آية قرآنية",
            body = "﴿فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ﴾",
            source = "سورة البقرة - الآية ١٥٢",
            isHadith = false
        ),
        ReminderItem(
            title = "آية قرآنية",
            body = "﴿إِنَّ مَعَ الْعُسْرِ يُسْرًا﴾",
            source = "سورة الشرح - الآية ٦",
            isHadith = false
        ),
        ReminderItem(
            title = "آية قرآنية",
            body = "﴿وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ﴾",
            source = "سورة الطلاق - الآية ٣",
            isHadith = false
        ),
        ReminderItem(
            title = "آية قرآنية",
            body = "﴿رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ﴾",
            source = "سورة البقرة - الآية ٢٠١",
            isHadith = false
        ),
        ReminderItem(
            title = "آية قرآنية",
            body = "﴿وَقُل رَّبِّ زِدْنِي عِلْمًا﴾",
            source = "سورة طه - الآية ١١٤",
            isHadith = false
        ),
        ReminderItem(
            title = "آية قرآنية",
            body = "﴿إِنَّ اللَّهَ وَمَلَائِكَتَهُ يُصَلُّونَ عَلَى النَّبِيِّ ۚ يَا أَيُّهَا الَّذِينَ آمَنُوا صَلُّوا عَلَيْهِ وَسَلِّمُوا تَسْلِيمًا﴾",
            source = "سورة الأحزاب - الآية ٥٦",
            isHadith = false
        ),
        ReminderItem(
            title = "آية قرآنية",
            body = "﴿ادْعُونِي أَسْتَجِبْ لَكُمْ﴾",
            source = "سورة غافر - الآية ٦٠",
            isHadith = false
        )
    )

    val hadithsForNotifications: List<ReminderItem> = listOf(
        ReminderItem(
            title = "حديث شريف",
            body = "قال رسول الله ﷺ: «خَيْرُكُمْ مَنْ تَعَلَّمَ القُرْآنَ وَعَلَّمَهُ»",
            source = "رواه البخاري",
            isHadith = true
        ),
        ReminderItem(
            title = "حديث شريف",
            body = "قال رسول الله ﷺ: «اقْرَءُوا القُرْآنَ فإنَّه يَأْتي يَومَ القِيامَةِ شَفِيعًا لأَصْحابِهِ»",
            source = "رواه مسلم",
            isHadith = true
        ),
        ReminderItem(
            title = "حديث شريف",
            body = "قال رسول الله ﷺ: «كَلِمَتانِ خَفِيفَتانِ على اللِّسانِ، ثَقِيلَتانِ في المِيزانِ، حَبِيبَتانِ إلى الرَّحْمَنِ: سُبْحانَ اللَّهِ وبِحَمْدِهِ، سُبْحانَ اللَّهِ العَظِيمِ»",
            source = "متفق عليه",
            isHadith = true
        ),
        ReminderItem(
            title = "حديث شريف",
            body = "قال رسول الله ﷺ: «مَنْ صَلَّى عَلَيَّ صَلَاةً صَلَّى اللَّهُ عَلَيْهِ بِهَا عَشْرًا»",
            source = "رواه مسلم",
            isHadith = true
        ),
        ReminderItem(
            title = "حديث شريف",
            body = "قال رسول الله ﷺ: «إِذَا مَاتَ الإِنْسَانُ انْقَطَعَ عَمَلُهُ إِلَّا مِنْ ثَلَاثٍ: إِلَّا مِنْ صَدَقَةٍ جَارِيَةٍ، أَوْ عِلْمٍ يُنْتَفَعُ بِهِ، أَوْ وَلَدٍ صَالِحٍ يَدْعُو لَهُ»",
            source = "رواه مسلم",
            isHadith = true
        ),
        ReminderItem(
            title = "حديث شريف",
            body = "قال رسول الله ﷺ: «أَحَبُّ الأَعْمَالِ إِلَى اللَّهِ أَدْوَمُهَا وَإِنْ قَلَّ»",
            source = "متفق عليه",
            isHadith = true
        ),
        ReminderItem(
            title = "حديث شريف",
            body = "قال رسول الله ﷺ: «مَثَلُ الَّذِي يَذْكُرُ رَبَّهُ وَالَّذِي لَا يَذْكُرُ رَبَّهُ مَثَلُ الحَيِّ وَالمَيِّتِ»",
            source = "رواه البخاري",
            isHadith = true
        )
    )

    val scholarBenefitsForNotifications: List<ReminderItem> = listOf(
        ReminderItem(
            title = "فائدة: الشيخ ابن باز رحمه الله",
            body = "«القرآن هو حبل الله المتين، من قرأه وتدبر معانيه وعمل به فاز بسعادة الدنيا والآخرة، والمؤمن يكثر من تلاوته ليلاً ونهاراً».",
            source = "مجموع فتاوى ومقالات ابن باز",
            isHadith = false
        ),
        ReminderItem(
            title = "فائدة: الشيخ ابن عثيمين رحمه الله",
            body = "«أعظم ما يُصلح به القلب كثرة ذكر الله عز وجل وتلاوة كتابه الكريم بتدبر وخشوع؛ فإن الذكر حياة القلوب».",
            source = "شرح رياض الصالحين - ابن عثيمين",
            isHadith = false
        ),
        ReminderItem(
            title = "فائدة: الشيخ ابن باز رحمه الله",
            body = "«المحافظة على الصلوات الخمس في أوقاتها مع الطمأنينة والخشوع هي عمود الدين وأعظم أسباب النجاة وتفريج الكربات».",
            source = "نور على الدرب - ابن باز",
            isHadith = false
        ),
        ReminderItem(
            title = "فائدة: الشيخ ابن عثيمين رحمه الله",
            body = "«ينبغي للمؤمن أن يجعل له ورداً ثابتاً من الاستغفار والصلاة على النبي ﷺ كل يوم، فبذلك تنشرح الصدور وتُغفر الذنوب».",
            source = "فتاوى نور على الدرب - ابن عثيمين",
            isHadith = false
        ),
        ReminderItem(
            title = "فائدة: الشيخ ابن باز رحمه الله",
            body = "«الصدقة الجارية والعلم النافع والدعاء الصالح من أعظم ما يبقى للإنسان ووالديه بعد الممات؛ فأحسنوا العمل واخلصوا النية».",
            source = "فتاوى ابن باز رحمه الله",
            isHadith = false
        ),
        ReminderItem(
            title = "فائدة: الشيخ ابن عثيمين رحمه الله",
            body = "«ليس المقصود من قراءة القرآن مجرد الهذّ وسرعة الختم فقط، بل المقصود الأهم هو التدبر والعمل بما فيه».",
            source = "لقاء الباب المفتوح - ابن عثيمين",
            isHadith = false
        )
    )

    val adhanPreHadiths: List<String> = listOf(
        "قال رسول الله صلى الله عليه وسلم: إذا سمعتم المؤذن فقولوا مثل ما يقول، ثم صلوا علي، فإنه من صلى علي صلاة صلى الله عليه بها عشرا.",
        "قال رسول الله صلى الله عليه وسلم: أقم الصلاة يا بلال، أرحنا بها.",
        "قال رسول الله صلى الله عليه وسلم: المؤذنون أطول الناس أعناقا يوم القيامة.",
        "قال رسول الله صلى الله عليه وسلم: لا يرد الدعاء بين الأذان والإقامة.",
        "قال رسول الله صلى الله عليه وسلم: لو يعلم الناس ما في النداء والصف الأول ثم لم يجدوا إلا أن يستهموا عليه لاستهموا."
    )

    fun toArabicDigits(number: Int): String {
        val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return number.toString().map { ch ->
            if (ch in '0'..'9') arabicDigits[ch - '0'] else ch
        }.joinToString("")
    }
}
