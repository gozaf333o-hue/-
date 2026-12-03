package com.example.data

import com.example.model.HaramMapPin
import com.example.model.HaramMosque
import com.example.model.MapPointCategory
import com.example.model.SaudiKingExpansionEntry
import com.example.model.ZamzamFactEntry

object HaramainMapsCatalog {

    val masjidNabawiPins: List<HaramMapPin> = listOf(
        // المعالم والروضة الشريفة
        HaramMapPin(
            id = "nabawi_rawdah",
            mosque = HaramMosque.MASJID_NABAWI,
            category = MapPointCategory.SACRED,
            name = "الروضة الشريفة",
            gateOrZoneCode = "بين المنبر والحجرة",
            directionLabel = "جنوب شرق المسجد القديم",
            normX = 0.55f,
            normY = 0.74f,
            summary = "بقعة مباركة تمتد من المنبر النبوي غرباً إلى الحجرة النبوية شرقاً (نحو ٢٢م × ١٥م)، وتُعرف بسجادها الأخضر المميز. قال ﷺ: «مَا بَيْنَ بَيْتِي وَمِنْبَرِي رَوْضَةٌ مِنْ رِيَاضِ الْجَنَّةِ».",
            guidanceNote = "يتم الدخول للروضة الشريفة بتنظيم ومواعيد عبر تطبيق «نسك»، مع مراعاة الهدوء والخشوع وعدم التزاحم. دخول الرجال غالباً من الساحة الجنوبية الشرقية، وللنساء عبر مدخل عثمان رقم ٢٤ في الفترات المخصصة."
        ),
        HaramMapPin(
            id = "nabawi_hujrah",
            mosque = HaramMosque.MASJID_NABAWI,
            category = MapPointCategory.SACRED,
            name = "الحجرة النبوية الشريفة والقبر الشريف",
            gateOrZoneCode = "تحت القبة الخضراء",
            directionLabel = "الركن الجنوبي الشرقي",
            normX = 0.65f,
            normY = 0.76f,
            summary = "الحجرة التي تضم قبر النبي محمد ﷺ وصاحبيه أبي بكر الصديق وعمر بن الخطاب رضي الله عنهما، وتعلوها القبة الخضراء الشهيرة.",
            guidanceNote = "يُدخل للسلام من جهة باب السلام (غرباً) مرورًا بالمواجهة الشريفة باتجاه باب البقيع، فيُسلّم الزائر بأدب وخفض صوت: «السلام عليك يا رسول الله»، ثم على أبي بكر ثم على عمر، ويستقبل القبلة عند الدعاء."
        ),
        HaramMapPin(
            id = "nabawi_mihrab_minbar",
            mosque = HaramMosque.MASJID_NABAWI,
            category = MapPointCategory.SACRED,
            name = "المحراب النبوي والمنبر الشريف",
            gateOrZoneCode = "حد الروضة الغربي والجنوبي",
            directionLabel = "جدار القبلة — جنوباً",
            normX = 0.51f,
            normY = 0.79f,
            summary = "موقع مصلى النبي ﷺ في المحراب النبوي، وإلى يمينه (غرباً) موضع منبره الشريف الذي كان يخطب عليه.",
            guidanceNote = "يُحدد المحراب والمنبر الحد الغربي والجنوبي للروضة الشريفة المباركة."
        ),
        HaramMapPin(
            id = "nabawi_suffah",
            mosque = HaramMosque.MASJID_NABAWI,
            category = MapPointCategory.SACRED,
            name = "دكّة أهل الصُّفّة والأسطوانات المباركة",
            gateOrZoneCode = "شمال الحجرة النبوية",
            directionLabel = "داخل الحرم القديم",
            normX = 0.61f,
            normY = 0.66f,
            summary = "موضع أهل الصفة من فقراء الصحابة والمهاجرين الذين تفرغوا للعلم والعبادة، وبجواره الأسطوانات التاريخية (أسطوانة عائشة، التوبة، المخلّقة، الوفود، السرير، الحرس).",
            guidanceNote = "دكة مرتفعة قليلاً شمال الحجرة الشريفة تُذكّر بسيرة الصحابة الكرام وتاريخ المسجد النبوي الأول."
        ),
        HaramMapPin(
            id = "nabawi_baqi",
            mosque = HaramMosque.MASJID_NABAWI,
            category = MapPointCategory.SACRED,
            name = "بقيع الغرقد",
            gateOrZoneCode = "خارج الساحة الشرقية",
            directionLabel = "شرق المسجد النبوي",
            normX = 0.90f,
            normY = 0.66f,
            summary = "مقبرة أهل المدينة التي تضم الآلاف من الصحابة الكرام وأمهات المؤمنين وبنات النبي ﷺ والتابعين رضي الله عنهم.",
            guidanceNote = "تُفتح للرجال غالباً بعد صلاتي الفجر والعصر للسلام على أهل البقيع والدعاء لهم وفق السنة النبوية."
        ),

        // الأبواب والمداخل
        HaramMapPin(
            id = "nabawi_gate_1",
            mosque = HaramMosque.MASJID_NABAWI,
            category = MapPointCategory.GATE,
            name = "باب السلام",
            gateOrZoneCode = "باب رقم ١",
            directionLabel = "الجهة الجنوبية الغربية",
            normX = 0.39f,
            normY = 0.85f,
            summary = "أشهر الأبواب التاريخية، ومنه يبدأ مسار الزائرين للسلام على النبي ﷺ وصاحبيه رضي الله عنهما.",
            guidanceNote = "يُفضي مباشرة نحو ممر المواجهة الشريفة ثم الخروج نحو باب البقيع شرقاً."
        ),
        HaramMapPin(
            id = "nabawi_gate_2",
            mosque = HaramMosque.MASJID_NABAWI,
            category = MapPointCategory.GATE,
            name = "باب أبي بكر الصديق",
            gateOrZoneCode = "باب رقم ٢",
            directionLabel = "الجهة الغربية الجنوبية",
            normX = 0.17f,
            normY = 0.78f,
            summary = "مدخل غربي قريب من مصلى النبي القديم ومنطقة السلام على المصطفى ﷺ.",
            guidanceNote = "قريب من خدمات الإرشاد ومسارات العربات من الجهة الغربية."
        ),
        HaramMapPin(
            id = "nabawi_gate_3",
            mosque = HaramMosque.MASJID_NABAWI,
            category = MapPointCategory.GATE,
            name = "باب الرحمة",
            gateOrZoneCode = "باب رقم ٣",
            directionLabel = "الجهة الغربية",
            normX = 0.17f,
            normY = 0.66f,
            summary = "من أقدم أبواب المسجد النبوي التاريخية في الجهة الغربية ومقابل للروضة والمحراب.",
            guidanceNote = "يوصل بيسر إلى الجزء الجنوبي والروضة الشريفة والمكتبة."
        ),
        HaramMapPin(
            id = "nabawi_gate_4_5",
            mosque = HaramMosque.MASJID_NABAWI,
            category = MapPointCategory.GATE,
            name = "باب الهجرة وباب قباء",
            gateOrZoneCode = "أبواب ٤ – ٥",
            directionLabel = "الجهة الغربية",
            normX = 0.17f,
            normY = 0.50f,
            summary = "مدخلان رئيسيان بالجهة الغربية يخدمان الفنادق الغربية ومواقف الزوار المتجهين نحو طريق قباء.",
            guidanceNote = "تتوفر عندهما منحدرات لكبار السن ومواقف كراسي متحركة."
        ),
        HaramMapPin(
            id = "nabawi_gate_8_18",
            mosque = HaramMosque.MASJID_NABAWI,
            category = MapPointCategory.GATE,
            name = "باب الملك سعود وباب عمر بن الخطاب",
            gateOrZoneCode = "أبواب ٨ و ١٨",
            directionLabel = "الجهة الشمالية الغربية",
            normX = 0.25f,
            normY = 0.20f,
            summary = "من المداخل الكبرى للتوسعة السعودية الثانية من الناحية الشمالية الغربية.",
            guidanceNote = "قريبان من مصلى النساء الغربي ومن مداخل دورات المياه السفلية."
        ),
        HaramMapPin(
            id = "nabawi_gate_21_22",
            mosque = HaramMosque.MASJID_NABAWI,
            category = MapPointCategory.GATE,
            name = "باب الملك فهد",
            gateOrZoneCode = "بوابة ٢١ – ٢٢",
            directionLabel = "المدخل الشمالي المركزي",
            normX = 0.47f,
            normY = 0.14f,
            summary = "البوابة الرئيسية الوسطى من الجهة الشمالية بمآذنها السامقة وساحاتها الواسعة.",
            guidanceNote = "تؤدي مباشرة إلى وسط التوسعة ومنها نحو المصلى القديم والقبلة."
        ),
        HaramMapPin(
            id = "nabawi_gate_24_29",
            mosque = HaramMosque.MASJID_NABAWI,
            category = MapPointCategory.GATE,
            name = "باب عثمان بن عفان وباب علي بن أبي طالب",
            gateOrZoneCode = "بوابة ٢٤ و ٢٩",
            directionLabel = "الجهة الشمالية الشرقية",
            normX = 0.68f,
            normY = 0.18f,
            summary = "مدخلان بارزان من جهة الشمال الشرقي، وباب عثمان (٢٤) هو المدخل الشهير لمصلى النساء الشرقي ومواعيد النساء للروضة.",
            guidanceNote = "انتبه للوحات الإرشادية عند بوابة ٢٤ و ٢٥ لتنظيم دخول النساء."
        ),
        HaramMapPin(
            id = "nabawi_gate_34",
            mosque = HaramMosque.MASJID_NABAWI,
            category = MapPointCategory.GATE,
            name = "باب الملك عبد العزيز",
            gateOrZoneCode = "باب رقم ٣٤",
            directionLabel = "الجهة الشرقية",
            normX = 0.77f,
            normY = 0.44f,
            summary = "مدخل رئيسي على الساحة الشرقية يخدم التوسعة الشرقية ومواقف الحافلات الشرقية.",
            guidanceNote = "متصل بساحة مظللة واسعة ويسهل الوصول منه لمصلى الرجال والنساء الشرقي."
        ),
        HaramMapPin(
            id = "nabawi_gate_37_38",
            mosque = HaramMosque.MASJID_NABAWI,
            category = MapPointCategory.GATE,
            name = "باب البقيع وباب بلال بن رباح",
            gateOrZoneCode = "أبواب ٣٧ – ٣٨",
            directionLabel = "الجهة الشرقية أمام البقيع",
            normX = 0.77f,
            normY = 0.62f,
            summary = "بوابات شرقية تقابل بقيع الغرقد مباشرة، ومنهما يخرج المشيعون إلى البقيع بعد صلاة الجنازة.",
            guidanceNote = "أقرب مخرج بعد انتهاء السلام على النبي ﷺ نحو البقيع."
        ),
        HaramMapPin(
            id = "nabawi_gate_39_40",
            mosque = HaramMosque.MASJID_NABAWI,
            category = MapPointCategory.GATE,
            name = "باب النساء وباب جبريل عليه السلام",
            gateOrZoneCode = "أبواب ٣٩ – ٤٠",
            directionLabel = "الجهة الشرقية الجنوبية",
            normX = 0.76f,
            normY = 0.77f,
            summary = "أبواب تاريخية في الجدار الشرقي بمحاذاة الحجرة النبوية الشريفة.",
            guidanceNote = "باب جبريل من المواضع التاريخية المجاورة لحجرة النبي ﷺ."
        ),

        // الأقسام والخدمات
        HaramMapPin(
            id = "nabawi_sec_women_east",
            mosque = HaramMosque.MASJID_NABAWI,
            category = MapPointCategory.SECTION,
            name = "مصلى النساء الشرقي",
            gateOrZoneCode = "أبواب ٢٥ – ٢٩",
            directionLabel = "القسم الشمالي الشرقي",
            normX = 0.66f,
            normY = 0.31f,
            summary = "القسم المخصص للنساء في الجهة الشرقية الشمالية بكامل الخدمات والمياه المبردة والتكييف.",
            guidanceNote = "تفتح بوابات ٢٤ و ٢٥ و ٢٩ مباشرة على هذا المصلى."
        ),
        HaramMapPin(
            id = "nabawi_sec_women_west",
            mosque = HaramMosque.MASJID_NABAWI,
            category = MapPointCategory.SECTION,
            name = "مصلى النساء الغربي",
            gateOrZoneCode = "أبواب ١٣ – ١٧",
            directionLabel = "القسم الشمالي الغربي",
            normX = 0.28f,
            normY = 0.34f,
            summary = "القسم المخصص للنساء في الجهة الغربية الشمالية من الحرم النبوي.",
            guidanceNote = "متصل بساحات المظلات ودورات المياه النسائية عبر السلالم الكهربائية والمصاعد."
        ),
        HaramMapPin(
            id = "nabawi_sec_umbrellas",
            mosque = HaramMosque.MASJID_NABAWI,
            category = MapPointCategory.SECTION,
            name = "الساحات الخارجية والمظلات الـ ٢٥٠",
            gateOrZoneCode = "الساحات الأربع",
            directionLabel = "محيط المسجد النبوي",
            normX = 0.47f,
            normY = 0.36f,
            summary = "ساحات مهيأة للصلاة مظللة بـ ٢٥٠ مظلة أوتوماتيكية مزودة بمراوح رذاذ لتلطيف الجو صيفاً، وتضم مداخل المواضئ تحت الأرض.",
            guidanceNote = "تتوزع حافظات مياه زمزم ومراكز العربات والإرشاد على أطراف الساحات."
        ),
        HaramMapPin(
            id = "nabawi_sec_roof_library",
            mosque = HaramMosque.MASJID_NABAWI,
            category = MapPointCategory.SECTION,
            name = "السطح ومكتبة المسجد النبوي والقباب المتحركة",
            gateOrZoneCode = "الدور العلوي والغربي",
            directionLabel = "قلب التوسعة السعودية",
            normX = 0.47f,
            normY = 0.56f,
            summary = "سطح المسجد المجهز للصلاة في المواسم مع ٢٧ قبة متحركة للتهوية والضوء الطبيعي، ومكتبة المسجد النبوي العامرة بالكتب والمخطوطات.",
            guidanceNote = "يُصعد للسطح عبر السلالم الكهربائية عند المآذن الكبرى والأبواب الجانبية."
        )
    )

    val masjidHaramPins: List<HaramMapPin> = listOf(
        // المعالم المقدسة
        HaramMapPin(
            id = "haram_kaaba",
            mosque = HaramMosque.MASJID_HARAM,
            category = MapPointCategory.SACRED,
            name = "الكعبة المشرفة",
            gateOrZoneCode = "قبلة المسلمين",
            directionLabel = "قلب صحن المطاف",
            normX = 0.43f,
            normY = 0.54f,
            summary = "بيت الله الحرام وأول بيت وُضع للناس، تكسوها الكسوة السوداء المطرزة بآيات الذهب، وتضم الركن الشرقي (الحجر الأسود) والركن اليماني والملتزم وباب الكعبة.",
            guidanceNote = "يبدأ الطواف من محاذاة الحجر الأسود (الركن الجنوبي الشرقي) جاعلاً الكعبة عن يساره ٧ أشواط."
        ),
        HaramMapPin(
            id = "haram_hijr",
            mosque = HaramMosque.MASJID_HARAM,
            category = MapPointCategory.SACRED,
            name = "حِجْر إسماعيل (الحَطيم)",
            gateOrZoneCode = "الجدار نصف الدائري",
            directionLabel = "شمال غرب الكعبة",
            normX = 0.40f,
            normY = 0.47f,
            summary = "الجزء نصف الدائري المحاط بجدار الرخام الأبيض شمال الكعبة؛ قرابة ثلاثة أمتار منه من داخل الكعبة المشرفة، وتعلوه ميزاب الرحمة.",
            guidanceNote = "يجب أن يكون الطواف خارج الحِجْر لا داخله، لأن الطواف داخله لا يُجزئ عن الطواف حول البيت كله."
        ),
        HaramMapPin(
            id = "haram_maqam",
            mosque = HaramMosque.MASJID_HARAM,
            category = MapPointCategory.SACRED,
            name = "مقام إبراهيم عليه السلام",
            gateOrZoneCode = "شرق باب الكعبة",
            directionLabel = "صحن المطاف شرقاً",
            normX = 0.49f,
            normY = 0.54f,
            summary = "الحجر الذي وقف عليه خليل الرحمن إبراهيم عليه السلام عند رفع قواعد البيت وفيه أثر قدميه داخل المقصورة الزجاجية والذهبية.",
            guidanceNote = "يُسن صلاة ركعتي الطواف خلفه ما تيسر أو في أي موضع بالمسجد الحرام دون مزاحمة الطائفين."
        ),
        HaramMapPin(
            id = "haram_mataf_zamzam",
            mosque = HaramMosque.MASJID_HARAM,
            category = MapPointCategory.SACRED,
            name = "صحن المطاف وموضع بئر زمزم",
            gateOrZoneCode = "الأرضي والأدوار والسطح",
            directionLabel = "محيط الكعبة المشرفة",
            normX = 0.52f,
            normY = 0.59f,
            summary = "الصحن الرخامي الأبيض المبرد المحيط بالكعبة للطواف على أدوار متعددة (الصحن، الأول، الميزانين، والسطح)، وبئر زمزم شرق الكعبة تحت الصحن.",
            guidanceNote = "تنتشر حافظات ماء زمزم المبرد وغير المبرد في جميع أرجاء المطاف والأروقة."
        ),
        HaramMapPin(
            id = "haram_safa",
            mosque = HaramMosque.MASJID_HARAM,
            category = MapPointCategory.SACRED,
            name = "جبل الصفا (بداية السعي)",
            gateOrZoneCode = "جنوب المسعى",
            directionLabel = "الركن الجنوبي الشرقي",
            normX = 0.77f,
            normY = 0.78f,
            summary = "الموضع الذي يبدأ منه الساعي سعي الحج والعمرة بعد الطواف، قال تعالى: ﴿إِنَّ الصَّفَا وَالْمَرْوَةَ مِن شَعَائِرِ اللَّهِ﴾.",
            guidanceNote = "يتجه الساعي نحو الكعبة عند الصفا ويكبّر ويدعو الله، ثم يتجه شمالاً نحو المروة."
        ),
        HaramMapPin(
            id = "haram_masa",
            mosque = HaramMosque.MASJID_HARAM,
            category = MapPointCategory.SACRED,
            name = "المسعى والعَلَمين الأخضرين",
            gateOrZoneCode = "٤ أدوار + مسار العربات",
            directionLabel = "الجهة الشرقية بطول ٣٩٤م",
            normX = 0.77f,
            normY = 0.54f,
            summary = "الرواق الممتد بين الصفا والمروة على أربعة أدوار والقبو، ويضم الإضاءة الخضراء (الميلين الأخضرين) التي يُسن للرجل الإسراع (الرمل/الهرولة) بينهما.",
            guidanceNote = "يوجد مسار أوسط مخصص لكبار السن والعربات الكهربائية في كل دور."
        ),
        HaramMapPin(
            id = "haram_marwa",
            mosque = HaramMosque.MASJID_HARAM,
            category = MapPointCategory.SACRED,
            name = "جبل المروة (نهاية السعي)",
            gateOrZoneCode = "شمال المسعى",
            directionLabel = "الركن الشمالي الشرقي",
            normX = 0.77f,
            normY = 0.30f,
            summary = "الجبل المقابل للصفا في نهاية المسعى شمالاً؛ الذهاب من الصفا إلى المروة شوط والعودة شوط، فينتهي الشوط السابع عند المروة.",
            guidanceNote = "توجد محطات الحلق والتقصير ومنطقة الخروج نحو باب المروة وحي الغزة."
        ),

        // الأبواب والمداخل
        HaramMapPin(
            id = "haram_gate_1",
            mosque = HaramMosque.MASJID_HARAM,
            category = MapPointCategory.GATE,
            name = "باب الملك عبد العزيز",
            gateOrZoneCode = "باب رقم ١",
            directionLabel = "المدخل الجنوبي الرئيسي",
            normX = 0.43f,
            normY = 0.87f,
            summary = "البوابة الجنوبية الرئيسية المواجهة للساحة الجنوبية وأبراج البيت ومواقف كدي وأجياد.",
            guidanceNote = "أقرب مدخل مباشر من جهة الجنوب إلى صحن المطاف والكعبة."
        ),
        HaramMapPin(
            id = "haram_gate_5_8",
            mosque = HaramMosque.MASJID_HARAM,
            category = MapPointCategory.GATE,
            name = "باب أجياد وباب إسماعيل",
            gateOrZoneCode = "أبواب ٥ و ٨",
            directionLabel = "الجهة الجنوبية الشرقية",
            normX = 0.61f,
            normY = 0.84f,
            summary = "بوابات تسهل الدخول نحو صحن المطاف من جهة أجياد وإلى بداية المسعى عند جبل الصفا.",
            guidanceNote = "مثالية للوصول السريع لمنطقة الصفا."
        ),
        HaramMapPin(
            id = "haram_gate_12_safa",
            mosque = HaramMosque.MASJID_HARAM,
            category = MapPointCategory.GATE,
            name = "باب الصفا",
            gateOrZoneCode = "باب رقم ١٢",
            directionLabel = "الجهة الشرقية الجنوبية",
            normX = 0.84f,
            normY = 0.78f,
            summary = "المدخل المباشر إلى جبل الصفا وساحة أجياد الشرقية وركن بداية السعي.",
            guidanceNote = "متصل بجسور المشاة ومداخل العربات الكهربائية."
        ),
        HaramMapPin(
            id = "haram_gate_23_32",
            mosque = HaramMosque.MASJID_HARAM,
            category = MapPointCategory.GATE,
            name = "باب المروة وباب علي",
            gateOrZoneCode = "أبواب ٢٣ و ٣٢",
            directionLabel = "الجهة الشرقية الشمالية",
            normX = 0.84f,
            normY = 0.30f,
            summary = "بوابات الخروج من جبل المروة باتجاه الساحات الشرقية ومواقف الحافلات وجهة منى.",
            guidanceNote = "تسهل خروج المعتمرين بعد إنهاء السعي والتقصير."
        ),
        HaramMapPin(
            id = "haram_gate_45",
            mosque = HaramMosque.MASJID_HARAM,
            category = MapPointCategory.GATE,
            name = "باب الفتح",
            gateOrZoneCode = "باب رقم ٤٥",
            directionLabel = "الجهة الشمالية الشرقية",
            normX = 0.62f,
            normY = 0.19f,
            summary = "أحد الأبواب التاريخية الكبرى بالجهة الشمالية الشرقية بين الرواق وتوسعة الملك عبد الله.",
            guidanceNote = "قريب من باب المروة ومداخل الأدوار العليا."
        ),
        HaramMapPin(
            id = "haram_gate_100",
            mosque = HaramMosque.MASJID_HARAM,
            category = MapPointCategory.GATE,
            name = "باب الملك عبد الله",
            gateOrZoneCode = "بوابة رقم ١٠٠",
            directionLabel = "المدخل الشمالي الرئيسي",
            normX = 0.43f,
            normY = 0.10f,
            summary = "أضخم بوابات المسجد الحرام المعمارية في التوسعة السعودية الثالثة من جهة الشمال.",
            guidanceNote = "تخدم مئات الآلاف من المصلين وتضم مصاعد وسلالم كهربائية واسعة."
        ),
        HaramMapPin(
            id = "haram_gate_62",
            mosque = HaramMosque.MASJID_HARAM,
            category = MapPointCategory.GATE,
            name = "باب العمرة",
            gateOrZoneCode = "باب رقم ٦٢",
            directionLabel = "الجهة الشمالية الغربية",
            normX = 0.21f,
            normY = 0.25f,
            summary = "من الأبواب المشهورة لدخول المعتمرين من الجهة الغربية الشمالية بمحاذاة الركن الشامي.",
            guidanceNote = "يؤدي بانسيابية إلى رواق الطواف ومصليات التوسعة."
        ),
        HaramMapPin(
            id = "haram_gate_79",
            mosque = HaramMosque.MASJID_HARAM,
            category = MapPointCategory.GATE,
            name = "باب الملك فهد",
            gateOrZoneCode = "بوابة رقم ٧٩",
            directionLabel = "المدخل الغربي الرئيسي",
            normX = 0.09f,
            normY = 0.54f,
            summary = "البوابة الغربية الكبرى للتوسعة السعودية الثانية، تقابل الساحة الغربية وطريق جبل عمر.",
            guidanceNote = "أكبر منفذ للمصلين القادمين من فنادق الغرب والشبيكة."
        ),

        // الأقسام والخدمات
        HaramMapPin(
            id = "haram_sec_riwaq",
            mosque = HaramMosque.MASJID_HARAM,
            category = MapPointCategory.SECTION,
            name = "الرواق السعودي والرواق العباسي",
            gateOrZoneCode = "محيط المطاف",
            directionLabel = "الأروقة الداخلية الأربع",
            normX = 0.30f,
            normY = 0.42f,
            summary = "الأروقة التاريخية والسعودية المظللة المحيطة بصحن المطاف ذات القبب البيضاء والعمارة الإسلامية المهيبة.",
            guidanceNote = "توفر مساحات صلاة ظليلة ومكيفة ومطلة على الكعبة المشرفة."
        ),
        HaramMapPin(
            id = "haram_sec_north_exp",
            mosque = HaramMosque.MASJID_HARAM,
            category = MapPointCategory.SECTION,
            name = "التوسعة السعودية الثالثة (توسعة الملك عبد الله)",
            gateOrZoneCode = "٦ طوابق والساحات الشمالية",
            directionLabel = "شمال المسجد الحرام",
            normX = 0.43f,
            normY = 0.22f,
            summary = "توسعة عملاقة تستوعب أكثر من مليون مصلٍّ، مجهزة بأنفاق مشاة ومكيفات وتصاميم إضاءة وقباب سماوية.",
            guidanceNote = "توجد بها مصليات للنساء وأقسام لإرشاد التائهين والسقيا."
        ),
        HaramMapPin(
            id = "haram_sec_fahd_exp",
            mosque = HaramMosque.MASJID_HARAM,
            category = MapPointCategory.SECTION,
            name = "توسعة الملك فهد ومداخل العربات",
            gateOrZoneCode = "الجهة الغربية والجنوبية الغربية",
            directionLabel = "غرب الحرم",
            normX = 0.18f,
            normY = 0.68f,
            summary = "القسم الغربي المجهز بجسور ومنحدرات ومصاعد خاصة لكبار السن وذوي الإعاقة وعربات الطواف الكهربائية.",
            guidanceNote = "اسلك جسور الشبيكة وأجياد للصعود إلى أدوار الطواف والسعي بالعربات."
        )
    )

    fun pinsFor(mosque: HaramMosque): List<HaramMapPin> = when (mosque) {
        HaramMosque.MASJID_NABAWI -> masjidNabawiPins
        HaramMosque.MASJID_HARAM -> masjidHaramPins
    }

    val zamzamWellDetails: List<ZamzamFactEntry> = listOf(
        ZamzamFactEntry(
            id = "zamzam_origin",
            badge = "النشأة والمعجزة التاريخية",
            title = "نبوع بئر زمزم لهاجر وإسماعيل عليهما السلام",
            detail = "لما ترك نبي الله إبراهيم عليه السلام زوجه هاجر وابنه إسماعيل الرضيع في وادي مكة غير ذي زرع تنفيذاً لأمر الله، نفد الماء واشتد العطش، فسعت هاجر بين الصفا والمروة سبعة أشواط تبحث عن غوث، فأرسل الله جبريل عليه السلام فضرب بعقبه (أو جناحه) الأرض ففجر الله بئر زمزم المباركة، وجعلت هاجر تحوط الماء بيدها وتقول: «زَمْزِمْ زَمْزِمْ».",
            evidence = "﴿رَّبَّنَا إِنِّي أَسْكَنتُ مِن ذُرِّيَّتِي بِوَادٍ غَيْرِ ذِي زَرْعٍ عِندَ بَيْتِكَ الْمُحَرَّمِ﴾ — صحيح البخاري (٣٣٦٤)"
        ),
        ZamzamFactEntry(
            id = "zamzam_virtues",
            badge = "الفضائل النبوية والبركة",
            title = "ماء زمزم لما شُرب له وطعام طُعْم وشفاء سُقْم",
            detail = "ماء زمزم أشرف مياه الأرض قاطبة؛ يشربها المؤمن بنية الشفاء أو العلم النافع أو تفريج الهمّ فيُحقق الله له ما رجا بإذنه، وقد عاش الصحابي أبو ذر الغفاري رضي الله عنه بمكة ثلاثين يوماً وليلة لا طعام له إلا ماء زمزم حتى سَمِن.",
            evidence = "قال ﷺ: «مَاءُ زَمْزَمَ لِمَا شُرِبَ لَهُ» (رواه أحمد وابن ماجه) • «إِنَّهَا مُبَارَكَةٌ، إِنَّهَا طَعَامُ طُعْمٍ وَشِفَاءُ سُقْمٍ» (صحيح مسلم وأبو داود الطيالسي)"
        ),
        ZamzamFactEntry(
            id = "zamzam_location_depth",
            badge = "الموقع والعمق والعيون",
            title = "موقع بئر زمزم وتدفقها المستمر تحت صحن المطاف",
            detail = "تقع فوهة البئر شرق الكعبة المشرفة بنحو ٢١ متراً أسفل صحن المطاف، ويبلغ عمقها قرابة ٣٠ متراً تحت الأرض، وتغذيها ثلاث عيون مائية رئيسية تتدفق من تحت الصخور الجبلية وجهة الحجر الأسود والصفا والمروة، ولم ينقطع ماؤها منذ أكثر من أربعة آلاف عام.",
            evidence = "خضعت عبارات البئر ومحيطها لأعمال تأهيل هندسية حديثة لحماية نقاء المياه وتدفقها الآمن للملايين."
        ),
        ZamzamFactEntry(
            id = "zamzam_abdulmuttalib",
            badge = "إعادة الحفر قبل البعثة",
            title = "رؤيا عبد المطلب بن هاشم وإعادة حفر بئر زمزم",
            detail = "اندثرت البئر زمناً في عهد قبيلة جُرهم، حتى أُرِي عبدُ المطلب جدُّ النبي ﷺ في منامه موضعها بين فرث ودم عند إساف ونائلة، فأعاد حفرها واستخرجها، وتولت قريش ثم بنو هاشم والعباس بن عبد المطلب رضي الله عنه سقاية الحجيج، وأقر النبي ﷺ بني العباس على السقاية يوم فتح مكة.",
            evidence = "سيرة ابن هشام وسنن أبي داود: شرب النبي ﷺ من سقاية العباس رضي الله عنه وهو قائم."
        ),
        ZamzamFactEntry(
            id = "zamzam_saudi_care",
            badge = "السقيا الحديثة في الحرمين",
            title = "مشروع الملك عبد الله لسقيا زمزم ونقلها للحرم النبوي",
            detail = "تُسحب مياه زمزم عبر مضخات عملاقة غير قابلة للصدأ إلى محطة كُدي الحديثة حيث تُنقّى وتُعقم بالأشعة فوق البنفسجية دون أي إضافات كيميائية تحفظ خصائصها الطبيعية، ثم تُضخ مبردةً في آلاف الحافظات والنوافير في المسجد الحرام وتُنقل يومياً بصهاريج مبردة معزولة إلى المسجد النبوي بالمدينة المنورة.",
            evidence = "إنتاج يتجاوز ملايين اللترات ومئات الآلاف من العبوات يومياً خلال مواسم رمضان والحج."
        ),
        ZamzamFactEntry(
            id = "zamzam_etiquette",
            badge = "سنن وآداب الشرب",
            title = "آداب الشرب من ماء زمزم والدعاء عنده",
            detail = "يُستحب التسمية قبل الشرب، واستقبال القبلة إن تيسر، واستحضار نية صالحة للدنيا والآخرة (كالهداية والعلم النافع والشفاء وحسن الخاتمة)، والشرب على ثلاث دفعات مع التضلع (الارتواء)، وحمد الله بعده، فقد كان ابن عباس رضي الله عنهما يدعو: «اللهم إني أسألك علماً نافعاً ورزقاً واسعاً وشفاءً من كل داء».",
            evidence = "الصحابة والعلماء كانوا يتضلعون من زمزم ويعظمون الدعاء عند شربها."
        )
    )

    val saudiKingsExpansions: List<SaudiKingExpansionEntry> = listOf(
        SaudiKingExpansionEntry(
            id = "king_abdulaziz",
            kingName = "الملك عبد العزيز بن عبد الرحمن آل سعود",
            reignPeriod = "١٣٤٣ – ١٣٧٣هـ (١٩٢٤ – ١٩٥٣م)",
            expansionTitle = "التأسيس والعناية الأولى بالحرمين والمشاعر",
            makkahAchievements = listOf(
                "إنشاء مصنع كسوة الكعبة المشرفة بأم الجود في مكة المكرمة عام ١٣٤٦هـ.",
                "تبليط المسعى بالحجر ورصف صحن المطاف وتركيب أول مظلات لتظليل الطائفين والمصلين.",
                "إدخال الإضاءة الكهربائية لأول مرة في تاريخ المسجد الحرام وتجديد باب الكعبة وتطوير بئر زمزم."
            ),
            madinahAchievements = listOf(
                "ترميم الأروقة العثمانية القديمة في المسجد النبوي وإقامة أولى مراحل الصيانة الشاملة.",
                "رصف الساحات وتحسين الطرق المؤدية للحرم النبوي وإنشاء إدارة متخصصة لشؤون المسجد النبوي."
            ),
            notableLegacy = "وضع الأساس المؤسسي لخدمة الحرمين، وأمر بالبدء في إعداد المخططات الهندسية للتوسعة السعودية الأولى."
        ),
        SaudiKingExpansionEntry(
            id = "king_saud",
            kingName = "الملك سعود بن عبد العزيز آل سعود",
            reignPeriod = "١٣٧٣ – ١٣٨٤هـ (١٩٥٣ – ١٩٦٤م)",
            expansionTitle = "التوسعة السعودية الأولى الكبرى",
            makkahAchievements = listOf(
                "إطلاق وتنفيذ التوسعة السعودية الأولى للمسجد الحرام لترتفع مساحته من ٢٨ ألف م² إلى نحو ١٩٣ ألف م².",
                "بناء المسعى بين الصفا والمروة من طابقين مسقوفين مع إنشاء مسار عربات لذوي الأعذار وكبار السن.",
                "إنشاء شبكة تصريف لمياه الأمطار والسيول بعيداً عن صحن الكعبة وتوسيع صحن المطاف."
            ),
            madinahAchievements = listOf(
                "تنفيذ التوسعة السعودية الأولى للمسجد النبوي لترتفع مساحته إلى نحو ١٦,٣٢٧ م².",
                "تشييد مئذنتين شامختين بارتفاع ٧٠ متراً في الجهة الشمالية وتجديد الأعمدة والرخام."
            ),
            notableLegacy = "أضخم تحول معماري في العصر الحديث أدخل الطوابق المتعددة لأول مرة إلى المسعى والمسجد الحرام."
        ),
        SaudiKingExpansionEntry(
            id = "king_faisal",
            kingName = "الملك فيصل بن عبد العزيز آل سعود",
            reignPeriod = "١٣٨٤ – ١٣٩٥هـ (١٩٦٤ – ١٩٧٥م)",
            expansionTitle = "استكمال التوسعة الأولى وتطوير الساحات والمكتبة",
            makkahAchievements = listOf(
                "متابعة وإتمام المراحل النهائية للتوسعة السعودية الأولى للمسجد الحرام والمآذن والواجهات.",
                "تجديد مقصورة مقام إبراهيم عليه السلام بغطاء بلوري مذهب لتوسيع مساحة المطاف حول الكعبة.",
                "بناء مبنى مكتبة الحرم المكي وتطوير مرافق منى وعرفات وتنظيم مؤسسات الطوافة."
            ),
            madinahAchievements = listOf(
                "إضافة ساحات ومصليات مظللة جديدة غرب المسجد النبوي بمساحة ٣٥ ألف م² لاستيعاب الزوار.",
                "تعزيز خدمات السقيا والتظليل في المدينة المنورة وتنظيم طرق الحجيج بين مكة والمدينة."
            ),
            notableLegacy = "عزّز التنظيم الإداري للحرمين وأسس رئاسة شؤون الحرمين الشريفين بصورتها الحديثة."
        ),
        SaudiKingExpansionEntry(
            id = "king_khalid",
            kingName = "الملك خالد بن عبد العزيز آل سعود",
            reignPeriod = "١٣٩٥ – ١٤٠٢هـ (١٩٧٥ – ١٩٨٢م)",
            expansionTitle = "كسوة الذهب لباب الكعبة والرخام البارد",
            makkahAchievements = listOf(
                "توجيه بصناعة باب الكعبة المشرفة من الذهب الخالص (نحو ٢٨٠ كجم من الذهب عيار ٩٩٩.٩).",
                "فرش صحن المطاف لأول مرة برخام «التاسوس» الأبيض العاكس للحرارة ليظل بارداً تحت أقدام الطائفين.",
                "تطوير مآخذ بئر زمزم وتحديث مصنع كسوة الكعبة بأحدث أنوال النسيج اليدوي والآلي."
            ),
            madinahAchievements = listOf(
                "إضافة مساحة واسعة للجهة الجنوبية الغربية والشمالية وتجهيز ساحات خارجية للصلاة في المواسم.",
                "تأسيس وتوسيع شبكات الخدمات والإنارة والتهوية داخل المسجد النبوي."
            ),
            notableLegacy = "أدخل الرخام البارد الشهير لصحن المطاف وصنع باب الكعبة الذهبي القائم حتى اليوم."
        ),
        SaudiKingExpansionEntry(
            id = "king_fahd",
            kingName = "خادم الحرمين الشريفين الملك فهد بن عبد العزيز آل سعود",
            reignPeriod = "١٤٠٢ – ١٤٢٦هـ (١٩٨٢ – ٢٠٠٥م)",
            expansionTitle = "التوسعة السعودية الثانية العملاقة والمصحف الشريف",
            makkahAchievements = listOf(
                "تنفيذ التوسعة السعودية الثانية في المسجد الحرام لترتفع المساحة الإجمالية إلى ٣٥٦ ألف م².",
                "إنشاء بوابة الملك فهد (٧٩) والمئذنتين الجديدتين وتوسعة الساحات الرخامية المظللة وتكييف الحرم عبر محطات تبريد عملاقة.",
                "تجهيز سطح المسجد الحرام بالكامل للصلاة مع سلالم كهربائية وممرات للسلالم الآلية."
            ),
            madinahAchievements = listOf(
                "توسعة تاريخية غير مسبوقة للمسجد النبوي رفعت المساحة من ١٦ ألف م² إلى نحو ٤٠٠ ألف م² بمجموع طاقته (يتسع لأكثر من مليون مصلٍّ مع الساحات).",
                "بناء ٢٧ قبة متحركة آلياً للتهوية والإضاءة و٦ مآذن جديدة بارتفاع ١٠٤م، مع باب الملك فهد (٢١–٢٢).",
                "تأسيس مجمع الملك فهد لطباعة المصحف الشريف بالمدينة المنورة وإنتاج مئات الملايين من المصاحف مجاناً للمسلمين."
            ),
            notableLegacy = "أول من اتخذ لقب «خادم الحرمين الشريفين»، وأكبر مضاعفة للمسجد النبوي وطباعة المصحف في التاريخ."
        ),
        SaudiKingExpansionEntry(
            id = "king_abdullah",
            kingName = "خادم الحرمين الشريفين الملك عبد الله بن عبد العزيز آل سعود",
            reignPeriod = "١٤٢٦ – ١٤٣٦هـ (٢٠٠٥ – ٢٠١٥م)",
            expansionTitle = "التوسعة السعودية الثالثة ومشروع سقيا زمزم والمظلات",
            makkahAchievements = listOf(
                "إطلاق التوسعة السعودية الثالثة الكبرى للمسجد الحرام شمالاً (بوابة الملك عبد الله ١٠٠) لرفع الطاقة الاستيعابية لما يتجاوز ١.٨ مليون مصلٍّ.",
                "إعادة بناء المسعى إلى ٤ أدوار بعرض ٤٠ متراً، والبدء بتوسعة صحن المطاف ورفع طاقته للطائفين.",
                "إنشاء جسر الجمرات الحديث بـ٥ طوابق وقطار المشاعر المقدسة ومشروع الملك عبد الله لسقيا زمزم بكُدي."
            ),
            madinahAchievements = listOf(
                "تركيب مشروع الـ ٢٥٠ مظلة أوتوماتيكية في ساحات المسجد النبوي المزودة بمراوح الرذاذ لتلطيف حرارة الصيف.",
                "إطلاق المخطط الرئيسي للتوسعة الشرقية والغربية الكبرى للمسجد النبوي الشريف."
            ),
            notableLegacy = "صاحب أضخم توسعة للمسجد الحرام في التاريخ ومشروع المظلات الأيقوني في المسجد النبوي."
        ),
        SaudiKingExpansionEntry(
            id = "king_salman",
            kingName = "خادم الحرمين الشريفين الملك سلمان بن عبد العزيز آل سعود وولي عهده الأمير محمد بن سلمان حفظهما الله",
            reignPeriod = "١٤٣٦هـ – الحاضر (٢٠١٥ – الآن)",
            expansionTitle = "إتمام التوسعة الثالثة والرواق السعودي والتحول الرقمي",
            makkahAchievements = listOf(
                "افتتاح واستكمال مراحل التوسعة السعودية الثالثة والرواق السعودي المحيط بالمطاف بـ٣ أدوار ليتسع لأكثر من ١٠٧ آلاف طائف في الساعة.",
                "تنفيذ مشروع تأهيل وتطوير بئر زمزم وعباراتها الهندسية، وتوسيع صحن المطاف وإزالة الجسر المؤقت.",
                "إطلاق مشروع «مسار» وقطار الحرمين السريع (٣٠٠ كم/ساعة بين مكة والمدينة وجدة) ومنصة «نسك» لخدمة ضيوف الرحمن."
            ),
            madinahAchievements = listOf(
                "استكمال مشاريع البنية التحتية بالمسجد النبوي، وتأهيل الساحات والقباب والمصليات وتنظيم دخول الروضة الشريفة رقمياً عبر «نسك».",
                "تطوير طريق الهجرة ومواقع التاريخ الإسلامي ومعرض السيرة النبوية بالمدينة المنورة وجبل أحد وقباء ضمن رؤية ٢٠٣٠."
            ),
            notableLegacy = "الجمع بين أضخم بنية معمارية في تاريخ الحرمين وأحدث منظومة نقل وخدمات ذكية لضيوف الرحمن من كل بقاع الأرض."
        )
    )
}
