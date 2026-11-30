package com.example.data

import com.example.model.LuhaidanFawzanEntry
import com.example.model.LuhaidanFawzanScholar
import com.example.model.ScholarLessonTopic

object LuhaidanFawzanCatalog {

    val entries: List<LuhaidanFawzanEntry> = listOf(
        // ============================================================
        // الشيخ صالح بن محمد اللحيدان رحمه الله
        // ============================================================
        LuhaidanFawzanEntry(
            id = "luh_aqeedah_1",
            scholar = LuhaidanFawzanScholar.AL_LUHAIDAN,
            topic = ScholarLessonTopic.AQEEDAH,
            categoryBadge = "دروس المسجد الحرام",
            title = "تحقيق التوحيد والاعتماد على الله وحده",
            questionOrTopic = "مقتطف من دروس المسجد الحرام في أثر التوحيد على قلب المؤمن",
            contentText = "إن أعظم ما يعتني به المسلم في حياته كلها تصحيح عقيدته وإفراد الله بالعبادة والتوكل والرجاء والخوف؛ فإذا صفا التوحيد في القلب استقامت الجوارح، وامتلأت النفس طمأنينة ويقيناً بأن ما أصاب العبد لم يكن ليخطئه وما أخطأه لم يكن ليصيبه.",
            reference = "دروس المسجد الحرام — الشيخ صالح بن محمد اللحيدان رحمه الله",
            audioTitle = "مقطع: تحقيق التوحيد واليقين بالله",
            audioDurationLabel = "٠٣:٢٥"
        ),
        LuhaidanFawzanEntry(
            id = "luh_prayer_1",
            scholar = LuhaidanFawzanScholar.AL_LUHAIDAN,
            topic = ScholarLessonTopic.PRAYER,
            categoryBadge = "نور على الدرب",
            title = "المحافظة على صلاة الجماعة والخشوع في الحرم",
            questionOrTopic = "ما حكم التهاون في صلاة الجماعة وما أثرها في تزكية النفس؟",
            contentText = "صلاة الجماعة في المساجد من أعظم شعائر الإسلام الظاهرة، وقد أمر الله بإقامتها ورتّب النبي ﷺ عليها الأجور المضاعفة. وينبغي للمؤمن أن يبادر إلى المسجد بسكينة ووقار قبل الإقامة ليُدرك تكبيرة الإحرام ويحضر قلبه بين يدي الله.",
            reference = "فتاوى نور على الدرب — الشيخ صالح اللحيدان رحمه الله",
            audioTitle = "فتوى: فضل المبادرة لصلاة الجماعة",
            audioDurationLabel = "٠٢:٤٨"
        ),
        LuhaidanFawzanEntry(
            id = "luh_fasting_1",
            scholar = LuhaidanFawzanScholar.AL_LUHAIDAN,
            topic = ScholarLessonTopic.FASTING,
            categoryBadge = "دروس المسجد الحرام",
            title = "حفظ اللسان والجوارح في شهر الصيام",
            questionOrTopic = "موعظة في حقيقة الصيام الذي يثمر التقوى",
            contentText = "ليس الصيام مجرد إمساك عن الطعام والشراب فحسب، بل صيام القلوب عن الحقد والحسد، وصيام الألسنة عن الغيبة والنميمة واللغو؛ قال النبي ﷺ: «من لم يدع قول الزور والعمل به فليس لله حاجة في أن يدع طعامه وشرابه».",
            reference = "دروس ومواعظ المسجد الحرام — الشيخ صالح اللحيدان رحمه الله",
            audioTitle = "موعظة: حقيقة الصيام وحفظ الجوارح",
            audioDurationLabel = "٠٤:١٠"
        ),
        LuhaidanFawzanEntry(
            id = "luh_muamalat_1",
            scholar = LuhaidanFawzanScholar.AL_LUHAIDAN,
            topic = ScholarLessonTopic.MUAMALAT,
            categoryBadge = "نور على الدرب",
            title = "تحري الحلال والصدق في البيع والشراء",
            questionOrTopic = "ما ضابط المعاملات المالية المباحة في الإسلام؟",
            contentText = "البيّعان بالخيار ما لم يتفرقا، فإن صدقا وبيّنا بورك لهما في بيعهما، وإن كتما وكذبا مُحقت بركة بيعهما. فالمسلم يتحرى الرزق الحلال الطيب، ويجتنب الربا والغرر والغش والنجش؛ لأن أكل الحرام سبب لرد الدعاء وقسوة القلب.",
            reference = "فتاوى نور على الدرب — الشيخ صالح اللحيدان رحمه الله",
            audioTitle = "فتوى: البركة في البيع والصدق في المعاملة",
            audioDurationLabel = "٠٣:١٥"
        ),
        LuhaidanFawzanEntry(
            id = "luh_muamalat_2",
            scholar = LuhaidanFawzanScholar.AL_LUHAIDAN,
            topic = ScholarLessonTopic.MUAMALAT,
            categoryBadge = "نور على الدرب",
            title = "الحقوق الأسرية وصلة الرحم وأداء الأمانات",
            questionOrTopic = "ما واجب المسلم في أداء الأمانات وحفظ حقوق الأهل والجيران؟",
            contentText = "الدين المعاملة والوفاء؛ فيجب على المسلم أداء الحقوق لأهلها من غير مطل ولا بخس، وبر الوالدين وصلة الأرحام، والرفق بالزوجة والأولاد، والإحسان إلى الجار، فإن ذلك من كمال الإيمان وحسن الخلق.",
            reference = "فتاوى ومواعظ الشيخ صالح اللحيدان رحمه الله",
            audioTitle = "موعظة: أداء الأمانات وصلة الرحم",
            audioDurationLabel = "٠٣:٥٠"
        ),
        LuhaidanFawzanEntry(
            id = "luh_adhkar_1",
            scholar = LuhaidanFawzanScholar.AL_LUHAIDAN,
            topic = ScholarLessonTopic.ADHKAR_ADAB,
            categoryBadge = "مواعظ ورقائق",
            title = "لزوم الاستغفار ومحاسبة النفس قبل فوات الأوان",
            questionOrTopic = "وصية جامعة في الذكر والاستغفار والاستعداد للآخرة",
            contentText = "أكثروا من الاستغفار والتوبة في كل حين؛ فإن الليل والنهار مطيتان تبلّغان إلى الآخرة، والسعيد من حاسب نفسه في الدنيا قبل أن يُحاسب، ولزم ذكر الله سراً وعلانية، وسأل الله الثبات على دينه حتى الممات.",
            reference = "مواعظ المسجد الحرام — الشيخ صالح اللحيدان رحمه الله",
            audioTitle = "موعظة: محاسبة النفس ولزوم الاستغفار",
            audioDurationLabel = "٠٤:٠٥"
        ),

        // ============================================================
        // الشيخ صالح بن فوزان الفوزان حفظه الله
        // ============================================================
        LuhaidanFawzanEntry(
            id = "faw_aqeedah_1",
            scholar = LuhaidanFawzanScholar.AL_FAWZAN,
            topic = ScholarLessonTopic.AQEEDAH,
            categoryBadge = "شروحات العقيدة",
            title = "معنى لا إله إلا الله وشروطها وأركانها",
            questionOrTopic = "شرح أركان شهادة التوحيد من دروس العقيدة",
            contentText = "معنى «لا إله إلا الله»: لا معبود بحق إلا الله. ولها ركنان عظيمان: النفي في قولنا «لا إله» أي نفي استحقاق العبادة عن كل ما سوى الله، والإثبات في قولنا «إلا الله» أي إثبات العبادة لله وحده لا شريك له. ولا تنفع قائلها إلا بالعلم واليقين والقبول والانقياد والصدق والإخلاص والمحبة.",
            reference = "شروحات العقيدة والتوحيد — الشيخ صالح الفوزان حفظه الله",
            audioTitle = "درس: معنى لا إله إلا الله وشروطها",
            audioDurationLabel = "٠٤:٣٠"
        ),
        LuhaidanFawzanEntry(
            id = "faw_aqeedah_2",
            scholar = LuhaidanFawzanScholar.AL_FAWZAN,
            topic = ScholarLessonTopic.AQEEDAH,
            categoryBadge = "شروحات العقيدة",
            title = "خطر الشرك والبدع ولزوم السنة والجماعة",
            questionOrTopic = "لماذا حذر القرآن والسنة أشد التحذير من الشرك والابتداع؟",
            contentText = "التوحيد أصل الأصول وأعظم حقوق الله على العبيد، والشرك يُحبط العمل ويُخلّد صاحبه في النار إذا مات عليه. والعبادة لا تُقبل عند الله إلا بشرطين: الإخلاص لله وحده، والمتابعة لرسول الله ﷺ، فما لم يشرعه الله ورسوله فهو مردود.",
            reference = "شرح الأصول الثلاثة وكتاب التوحيد — الشيخ صالح الفوزان حفظه الله",
            audioTitle = "درس: شرطا قبول العمل الإخلاص والمتابعة",
            audioDurationLabel = "٠٣:٤٠"
        ),
        LuhaidanFawzanEntry(
            id = "faw_prayer_1",
            scholar = LuhaidanFawzanScholar.AL_FAWZAN,
            topic = ScholarLessonTopic.PRAYER,
            categoryBadge = "الملخص الفقهي",
            title = "الفرق بين أركان الصلاة وواجباتها وسننها",
            questionOrTopic = "متى يسجد المصلي للسهو عند ترك ركن أو واجب أو سنة؟",
            contentText = "أركان الصلاة أربعة عشر ركناً لا تسقط عمداً ولا سهواً، مثل تكبيرة الإحرام والفاتحة والركوع والسجود؛ فإذا نسي ركناً وجب الإتيان به وبما بعده ثم سجود السهو. وأما الواجبات فثمانية مثل التشهد الأول والتسبيح في الركوع والسجود؛ إذا نسيها سُقطت وجُبرت بسجود السهو، والسنن لا تبطل الصلاة بتركها.",
            reference = "الملخص الفقهي — الشيخ صالح الفوزان حفظه الله",
            audioTitle = "درس الملخص الفقهي: أركان الصلاة وواجباتها",
            audioDurationLabel = "٠٥:١٢"
        ),
        LuhaidanFawzanEntry(
            id = "faw_fasting_1",
            scholar = LuhaidanFawzanScholar.AL_FAWZAN,
            topic = ScholarLessonTopic.FASTING,
            categoryBadge = "الملخص الفقهي",
            title = "أحكام الصيام والمفطرات وأعذار الفطر",
            questionOrTopic = "من يباح له الفطر في رمضان وما الواجب عليه من قضاء أو إطعام؟",
            contentText = "يباح الفطر في رمضان للمريض الذي يضره الصوم أو يتأخر برؤه، وللمسافر سفراً تُقصر فيه الصلاة، وعليهما القضاء من أيام أخر. وأما الكبير العاجز والمريض مرضاً مزمناً لا يُرجى برؤه فيُطعم عن كل يوم مسكيناً. ولا يفطر الصائم بما يدخل الجسم من غير قصد أو نسياناً.",
            reference = "الملخص الفقهي (كتاب الصيام) — الشيخ صالح الفوزان حفظه الله",
            audioTitle = "درس الملخص الفقهي: أحكام الصيام والأعذار",
            audioDurationLabel = "٠٣:٥٥"
        ),
        LuhaidanFawzanEntry(
            id = "faw_muamalat_1",
            scholar = LuhaidanFawzanScholar.AL_FAWZAN,
            topic = ScholarLessonTopic.MUAMALAT,
            categoryBadge = "فتاوى متنوعة",
            title = "شروط صحة البيع وتحريم الربا والغرر",
            questionOrTopic = "ما الشروط الشرعية التي تصح بها عقود البيع والتجارة؟",
            contentText = "يشترط لصحة البيع التراضي بين المتعاقدين، وأن يكون البائع والمشتري جائزي التصرف، وأن يكون المبيع مباح النفع مملوكاً للبائع مقدوراً على تسليمه معلوماً للطرفين، وأن يخلو العقد من الربا والجهالة والغرر وبيع ما لا يملكه الإنسان.",
            reference = "الملخص الفقهي وفتاوى الشيخ صالح الفوزان حفظه الله",
            audioTitle = "فتوى: ضوابط البيع الصحيح وتجنب الغرر",
            audioDurationLabel = "٠٤:١٨"
        ),
        LuhaidanFawzanEntry(
            id = "faw_adhkar_1",
            scholar = LuhaidanFawzanScholar.AL_FAWZAN,
            topic = ScholarLessonTopic.ADHKAR_ADAB,
            categoryBadge = "فتاوى متنوعة",
            title = "آداب طالب العلم والرفق بالمسلمين وحفظ اللسان",
            questionOrTopic = "ما وصية الشيخ لطلاب العلم وعامة المسلمين في التحلي بالأخلاق؟",
            contentText = "على المسلم وطالب العلم أن يجمع بين العلم النافع والعمل الصالح، وأن يتواضع للحق، ويوقّر العلماء، ويرحم الضعفاء، ويحفظ لسانه من الخوض في الأعراض أو القول على الله بغير علم، وأن يلزم الأذكار الشرعية المأثورة صباحاً ومساءً.",
            reference = "فتاوى وتوجيهات الشيخ صالح الفوزان حفظه الله",
            audioTitle = "توجيه: آداب المسلم وحفظ اللسان",
            audioDurationLabel = "٠٣:٣٠"
        )
    )
}
