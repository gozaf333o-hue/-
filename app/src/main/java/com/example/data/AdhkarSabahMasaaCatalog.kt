package com.example.data

import com.example.model.MorningEveningDhikr

object AdhkarSabahMasaaCatalog {

    val entries: List<MorningEveningDhikr> = listOf(
        MorningEveningDhikr(
            id = "kursi",
            title = "آية الكرسي (سورة البقرة ٢٥٥)",
            morningText = "قراءة آية الكرسي: ﴿اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ...﴾ كاملة بتدبّر.",
            eveningText = "قراءة آية الكرسي: ﴿اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ...﴾ كاملة بتدبّر.",
            repeatCount = 1,
            virtueNote = "من قرأها حين يصبح أُجير من الجن حتى يمسي، ومن قرأها حين يمسي أُجير منهم حتى يصبح.",
            source = "النسائي والطبراني • صححه الألباني"
        ),
        MorningEveningDhikr(
            id = "muawwidhat",
            title = "المعوذات: الإخلاص والفلق والناس",
            morningText = "قراءة سورة الإخلاص وسورة الفلق وسورة الناس ثلاث مرات في الصباح.",
            eveningText = "قراءة سورة الإخلاص وسورة الفلق وسورة الناس ثلاث مرات في المساء.",
            repeatCount = 3,
            virtueNote = "من قرأهن ثلاثاً حين يصبح وحين يمسي كفته من كل شيء.",
            source = "أبو داود والترمذي"
        ),
        MorningEveningDhikr(
            id = "sayyid_istighfar",
            title = "سيد الاستغفار",
            morningText = "اللهم أنت ربي لا إله إلا أنت، خلقتني وأنا عبدك، وأنا على عهدك ووعدك ما استطعت، أعوذ بك من شر ما صنعت، أبوء لك بنعمتك عليّ، وأبوء بذنبي فاغفر لي، فإنه لا يغفر الذنوب إلا أنت.",
            repeatCount = 1,
            virtueNote = "من قالها موقناً بها حين يصبح أو يمسي فمات من يومه أو ليلته دخل الجنة بإذن الله.",
            source = "صحيح البخاري"
        ),
        MorningEveningDhikr(
            id = "asbahna_mulk",
            title = "ذكر دخول الصباح والمساء",
            morningText = "أصبحنا وأصبح الملك لله، والحمد لله، لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير، رب أسألك خير ما في هذا اليوم وخير ما بعده.",
            eveningText = "أمسينا وأمسى الملك لله، والحمد لله، لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير، رب أسألك خير ما في هذه الليلة وخير ما بعدها.",
            repeatCount = 1,
            virtueNote = "استفتاح اليوم والليلة بتوحيد الله وطلب البركة والسلامة من الشر والكسل.",
            source = "صحيح مسلم"
        ),
        MorningEveningDhikr(
            id = "bismillah_protection",
            title = "الحفظ من كل أذى",
            morningText = "بسم الله الذي لا يضر مع اسمه شيء في الأرض ولا في السماء وهو السميع العليم.",
            repeatCount = 3,
            virtueNote = "من قالها ثلاثاً صباحاً ومساءً لم يضره شيء بإذن الله تعالى.",
            source = "أبو داود والترمذي"
        ),
        MorningEveningDhikr(
            id = "kalimat_tammat",
            title = "التعوذ بكلمات الله التامات",
            morningText = "أعوذ بكلمات الله التامات من شر ما خلق.",
            repeatCount = 3,
            virtueNote = "حصن نبوي عظيم يقي العبد من اللسع والأذى والشرور في الليل والنهار.",
            source = "صحيح مسلم"
        ),
        MorningEveningDhikr(
            id = "raditu_billah",
            title = "الرضا بالله وبالإسلام وبمحمد ﷺ",
            morningText = "رضيت بالله رباً، وبالإسلام ديناً، وبمحمد صلى الله عليه وسلم نبياً ورسولاً.",
            repeatCount = 3,
            virtueNote = "كان حقاً على الله أن يرضي قائلها يوم القيامة.",
            source = "أحمد وأبو داود"
        ),
        MorningEveningDhikr(
            id = "hasbiyallah",
            title = "التوكل وتفويض الأمر لله",
            morningText = "حسبي الله لا إله إلا هو عليه توكلت وهو رب العرش العظيم.",
            repeatCount = 7,
            virtueNote = "من قالها سبع مرات صباحاً ومساءً كفاه الله ما أهمّه من أمر الدنيا والآخرة.",
            source = "أبو داود"
        ),
        MorningEveningDhikr(
            id = "afiyah_dua",
            title = "سؤال العافية في الدين والدنيا",
            morningText = "اللهم إني أسألك العفو والعافية في ديني ودنياي وأهلي ومالي، اللهم استر عوراتي وآمن روعاتي واحفظني من بين يدي ومن خلفي وعن يميني وعن شمالي ومن فوقي.",
            repeatCount = 1,
            virtueNote = "دعاء جامع كان النبي ﷺ لا يدعه حين يمسي وحين يصبح.",
            source = "أبو داود وابن ماجه"
        ),
        MorningEveningDhikr(
            id = "subhanallah_wabihamdihi",
            title = "التسبيح المضاعف",
            morningText = "سبحان الله وبحمده: عدد خلقه، ورضا نفسه، وزنة عرشه، ومداد كلماته.",
            repeatCount = 3,
            virtueNote = "كلمات معدودة تعدل ساعات طويلة من الذكر في الأجر والفضل.",
            source = "صحيح مسلم"
        ),
        MorningEveningDhikr(
            id = "tahlil_hundred",
            title = "التوحيد الخالص",
            morningText = "لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير.",
            repeatCount = 10,
            virtueNote = "تُقال عشر مرات (أو مائة مرة في اليوم) فتكون حرزاً من الشيطان ورفعةً في الدرجات.",
            source = "متفق عليه"
        ),
        MorningEveningDhikr(
            id = "subhanallah_hundred",
            title = "غفران الخطايا بالتسبيح",
            morningText = "سبحان الله وبحمده، سبحان الله العظيم.",
            repeatCount = 100,
            virtueNote = "من قال سبحان الله وبحمده مائة مرة حُطّت خطاياه وإن كانت مثل زبد البحر.",
            source = "صحيح البخاري ومسلم"
        ),
        MorningEveningDhikr(
            id = "salawat_prophet",
            title = "الصلاة على النبي ﷺ",
            morningText = "اللهم صلِّ وسلّم على نبينا محمد وعلى آله وصحبه أجمعين.",
            repeatCount = 10,
            virtueNote = "من صلى على النبي ﷺ عشراً حين يصبح وعشراً حين يمسي أدركته شفاعته يوم القيامة.",
            source = "الطبراني"
        )
    )
}
