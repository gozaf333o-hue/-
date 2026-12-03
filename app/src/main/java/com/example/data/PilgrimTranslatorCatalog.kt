package com.example.data

import com.example.model.TranslatorLanguage

data class PilgrimPhraseEntry(
    val id: String,
    val category: String,
    val translations: Map<TranslatorLanguage, String>
) {
    fun textFor(language: TranslatorLanguage): String {
        return translations[language] ?: translations[TranslatorLanguage.EN].orEmpty()
    }
}

object PilgrimTranslatorCatalog {

    val phrases: List<PilgrimPhraseEntry> = listOf(
        PilgrimPhraseEntry(
            id = "lost_help",
            category = "الطوارئ والإرشاد",
            translations = mapOf(
                TranslatorLanguage.AR to "أنا تائه، من فضلك ساعدني",
                TranslatorLanguage.EN to "I am lost, please help me",
                TranslatorLanguage.UR to "میں راستہ بھول گیا ہوں، براہ کرم میری مدد کریں",
                TranslatorLanguage.ID to "Saya tersesat, tolong bantu saya",
                TranslatorLanguage.TR to "Kayboldum, lütfen bana yardım edin",
                TranslatorLanguage.FA to "من گم شده‌ام، لطفاً به من کمک کنید",
                TranslatorLanguage.FR to "Je suis perdu, aidez-moi s'il vous plaît",
                TranslatorLanguage.BN to "আমি পথ হারিয়ে ফেলেছি, দয়া করে আমাকে সাহায্য করুন",
                TranslatorLanguage.MS to "Saya sesat, tolong bantu saya",
                TranslatorLanguage.UZ to "Men adashib qoldim, iltimos menga yordam bering"
            )
        ),
        PilgrimPhraseEntry(
            id = "where_hotel",
            category = "الفندق والسكن",
            translations = mapOf(
                TranslatorLanguage.AR to "أين موقع هذا الفندق؟",
                TranslatorLanguage.EN to "Where is this hotel located?",
                TranslatorLanguage.UR to "یہ ہوٹل کہاں واقع ہے؟",
                TranslatorLanguage.ID to "Di mana lokasi hotel ini?",
                TranslatorLanguage.TR to "Bu otel nerede bulunuyor?",
                TranslatorLanguage.FA to "این هتل کجا قرار دارد؟",
                TranslatorLanguage.FR to "Où se trouve cet hôtel ?",
                TranslatorLanguage.BN to "এই হোটেলটি কোথায় অবস্থিত?",
                TranslatorLanguage.MS to "Di manakah lokasi hotel ini?",
                TranslatorLanguage.UZ to "Bu mehmonxona qayerda joylashgan?"
            )
        ),
        PilgrimPhraseEntry(
            id = "take_me_hotel",
            category = "الفندق والسكن",
            translations = mapOf(
                TranslatorLanguage.AR to "من فضلك أوصلني إلى الفندق",
                TranslatorLanguage.EN to "Please take me to my hotel",
                TranslatorLanguage.UR to "براہ کرم مجھے میرے ہوٹل پہنچا دیں",
                TranslatorLanguage.ID to "Tolong antar saya ke hotel saya",
                TranslatorLanguage.TR to "Lütfen beni otelime götürün",
                TranslatorLanguage.FA to "لطفاً مرا به هتلم برسانید",
                TranslatorLanguage.FR to "Veuillez m'emmener à mon hôtel",
                TranslatorLanguage.BN to "দয়া করে আমাকে আমার হোটেলে নিয়ে চলুন",
                TranslatorLanguage.MS to "Tolong bawa saya ke hotel saya",
                TranslatorLanguage.UZ to "Iltimos, meni mehmonxonamga olib boring"
            )
        ),
        PilgrimPhraseEntry(
            id = "where_haram",
            category = "المسجد الحرام والنبوي",
            translations = mapOf(
                TranslatorLanguage.AR to "أين الطريق إلى المسجد الحرام؟",
                TranslatorLanguage.EN to "Where is the way to Al-Masjid Al-Haram?",
                TranslatorLanguage.UR to "مسجد الحرام کا راستہ کدھر ہے؟",
                TranslatorLanguage.ID to "Di mana jalan menuju Masjidil Haram?",
                TranslatorLanguage.TR to "Mescid-i Haram'a giden yol nerede?",
                TranslatorLanguage.FA to "راه مسجدالحرام کجاست؟",
                TranslatorLanguage.FR to "Où est le chemin vers Al-Masjid Al-Haram ?",
                TranslatorLanguage.BN to "মসজিদুল হারামে যাওয়ার রাস্তা কোন দিকে?",
                TranslatorLanguage.MS to "Di manakah jalan ke Masjidil Haram?",
                TranslatorLanguage.UZ to "Masjidul Haramga boradigan yo'l qayerda?"
            )
        ),
        PilgrimPhraseEntry(
            id = "where_nabawi",
            category = "المسجد الحرام والنبوي",
            translations = mapOf(
                TranslatorLanguage.AR to "أين باب السلام في المسجد النبوي؟",
                TranslatorLanguage.EN to "Where is Bab Al-Salam at the Prophet's Mosque?",
                TranslatorLanguage.UR to "مسجد نبوی میں باب السلام کہاں ہے؟",
                TranslatorLanguage.ID to "Di mana Pintu Babussalam di Masjid Nabawi?",
                TranslatorLanguage.TR to "Mescid-i Nebevi'de Babüsselam kapısı nerede?",
                TranslatorLanguage.FA to "باب‌السلام در مسجدالنبی کجاست؟",
                TranslatorLanguage.FR to "Où est Bab Al-Salam à la Mosquée du Prophète ?",
                TranslatorLanguage.BN to "মসজিদে নববীতে বাবুস সালাম কোথায়?",
                TranslatorLanguage.MS to "Di manakah Pintu Babussalam di Masjid Nabawi?",
                TranslatorLanguage.UZ to "Masjidun Nabaviydagi Bobus-Salom eshigi qayerda?"
            )
        ),
        PilgrimPhraseEntry(
            id = "where_zamzam",
            category = "الخدمات والسقيا",
            translations = mapOf(
                TranslatorLanguage.AR to "أين ماء زمزم البارد؟",
                TranslatorLanguage.EN to "Where is the cold Zamzam water?",
                TranslatorLanguage.UR to "ٹھنڈا آبِ زمزم کہاں ہے؟",
                TranslatorLanguage.ID to "Di mana air Zamzam yang dingin?",
                TranslatorLanguage.TR to "Soğuk Zemzem suyu nerede?",
                TranslatorLanguage.FA to "آب زمزم خنک کجاست؟",
                TranslatorLanguage.FR to "Où est l'eau fraîche de Zamzam ?",
                TranslatorLanguage.BN to "ঠান্ডা জমজমের পানি কোথায়?",
                TranslatorLanguage.MS to "Di manakah air Zamzam sejuk?",
                TranslatorLanguage.UZ to "Sovuq Zamzam suvi qayerda?"
            )
        ),
        PilgrimPhraseEntry(
            id = "need_doctor",
            category = "الطوارئ والإرشاد",
            translations = mapOf(
                TranslatorLanguage.AR to "أحتاج إلى طبيب أو إسعاف فوراً",
                TranslatorLanguage.EN to "I need a doctor or ambulance urgently",
                TranslatorLanguage.UR to "مجھے فوراً ڈاکٹر یا ایمبولینس کی ضرورت ہے",
                TranslatorLanguage.ID to "Saya butuh dokter atau ambulans segera",
                TranslatorLanguage.TR to "Acilen doktora veya ambulansa ihtiyacım var",
                TranslatorLanguage.FA to "من فوراً به پزشک یا آمبولانس نیاز دارم",
                TranslatorLanguage.FR to "J'ai besoin d'un médecin ou d'une ambulance d'urgence",
                TranslatorLanguage.BN to "আমার জরুরি ডাক্তার বা অ্যাম্বুলেন্স দরকার",
                TranslatorLanguage.MS to "Saya perlukan doktor atau ambulans segera",
                TranslatorLanguage.UZ to "Menga zudlik bilan shifokor yoki tez yordam kerak"
            )
        ),
        PilgrimPhraseEntry(
            id = "need_wheelchair",
            category = "الخدمات والسقيا",
            translations = mapOf(
                TranslatorLanguage.AR to "أين موقف العربات والكراسي المتحركة؟",
                TranslatorLanguage.EN to "Where is the wheelchair and cart station?",
                TranslatorLanguage.UR to "وہیل چیئر اور گاڑیوں کا اسٹیشن کہاں ہے؟",
                TranslatorLanguage.ID to "Di mana tempat kursi roda dan skuter?",
                TranslatorLanguage.TR to "Tekerlekli sandalye ve araba durağı nerede?",
                TranslatorLanguage.FA to "ایستگاه ویلچر و ماشین برقی کجاست؟",
                TranslatorLanguage.FR to "Où se trouve la station de fauteuils roulants ?",
                TranslatorLanguage.BN to "হুইলচেয়ার ও গাড়ির স্টেশন কোথায়?",
                TranslatorLanguage.MS to "Di manakah stesen kerusi roda?",
                TranslatorLanguage.UZ to "Nogironlar aravachasi bekati qayerda?"
            )
        ),
        PilgrimPhraseEntry(
            id = "where_wudu",
            category = "المسجد الحرام والنبوي",
            translations = mapOf(
                TranslatorLanguage.AR to "أين دورات المياه وأماكن الوضوء؟",
                TranslatorLanguage.EN to "Where are the restrooms and Wudu area?",
                TranslatorLanguage.UR to "بیت الخلاء اور وضو خانہ کہاں ہے؟",
                TranslatorLanguage.ID to "Di mana toilet dan tempat wudhu?",
                TranslatorLanguage.TR to "Tuvaletler ve abdest alma yeri nerede?",
                TranslatorLanguage.FA to "سرویس بهداشتی و وضوخانه کجاست؟",
                TranslatorLanguage.FR to "Où sont les toilettes et l'espace d'ablutions ?",
                TranslatorLanguage.BN to "টয়লেট এবং ওযুখানা কোথায়?",
                TranslatorLanguage.MS to "Di manakah tandas dan tempat wuduk?",
                TranslatorLanguage.UZ to "Tahoratxona va hojatxona qayerda?"
            )
        ),
        PilgrimPhraseEntry(
            id = "call_family",
            category = "التواصل والهاتف",
            translations = mapOf(
                TranslatorLanguage.AR to "هل يمكنني الاتصال بعائلتي أو مجموعتي؟",
                TranslatorLanguage.EN to "Can I call my family or my group?",
                TranslatorLanguage.UR to "کیا میں اپنے خاندان یا قافلے کو فون کر سکتا ہوں؟",
                TranslatorLanguage.ID to "Bolehkah saya menelepon keluarga atau rombongan saya?",
                TranslatorLanguage.TR to "Ailemi veya grubumu arayabilir miyim?",
                TranslatorLanguage.FA to "آیا می‌توانم با خانواده یا کاروانم تماس بگیرم؟",
                TranslatorLanguage.FR to "Puis-je appeler ma famille ou mon groupe ?",
                TranslatorLanguage.BN to "আমি কি আমার পরিবার বা দলকে ফোন করতে পারি?",
                TranslatorLanguage.MS to "Bolehkah saya hubungi keluarga atau kumpulan saya?",
                TranslatorLanguage.UZ to "Oila a'zolarimga yoki guruhimga qo'ng'iroq qilsam bo'ladimi?"
            )
        ),
        PilgrimPhraseEntry(
            id = "need_sim_internet",
            category = "التواصل والهاتف",
            translations = mapOf(
                TranslatorLanguage.AR to "أريد تفعيل شريحة اتصال وإنترنت",
                TranslatorLanguage.EN to "I want to activate a SIM card and internet",
                TranslatorLanguage.UR to "میں سم کارڈ اور انٹرنیٹ فعال کرنا چاہتا ہوں",
                TranslatorLanguage.ID to "Saya ingin mengaktifkan kartu SIM dan internet",
                TranslatorLanguage.TR to "SIM kart ve internet paketi açtırmak istiyorum",
                TranslatorLanguage.FA to "می‌خواهم سیم‌کارت و اینترنت را فعال کنم",
                TranslatorLanguage.FR to "Je veux activer une carte SIM et internet",
                TranslatorLanguage.BN to "আমি সিম কার্ড ও ইন্টারনেট চালু করতে চাই",
                TranslatorLanguage.MS to "Saya mahu aktifkan kad SIM dan internet",
                TranslatorLanguage.UZ to "SIM karta va internetni faollashtirmoqchiman"
            )
        ),
        PilgrimPhraseEntry(
            id = "tawaf_start",
            category = "العمرة والحج",
            translations = mapOf(
                TranslatorLanguage.AR to "من أين يبدأ الطواف ومن أين السعي؟",
                TranslatorLanguage.EN to "Where do Tawaf and Sa'i start?",
                TranslatorLanguage.UR to "طواف اور سعی کہاں سے شروع ہوتے ہیں؟",
                TranslatorLanguage.ID to "Dari mana Tawaf dan Sa'i dimulai?",
                TranslatorLanguage.TR to "Tavaf ve Sa'y nereden başlar?",
                TranslatorLanguage.FA to "طواف و سعی از کجا شروع می‌شوند؟",
                TranslatorLanguage.FR to "Où commencent le Tawaf et le Sa'i ?",
                TranslatorLanguage.BN to "তাওয়াফ ও সাঈ কোথা থেকে শুরু হয়?",
                TranslatorLanguage.MS to "Dari manakah Tawaf dan Sa'i bermula?",
                TranslatorLanguage.UZ to "Tavof va Sa'y qayerdan boshlanadi?"
            )
        ),
        PilgrimPhraseEntry(
            id = "how_much",
            category = "المشتريات والمواصلات",
            translations = mapOf(
                TranslatorLanguage.AR to "كم سعر هذا؟ من فضلك",
                TranslatorLanguage.EN to "How much is this, please?",
                TranslatorLanguage.UR to "براہ کرم اس کی قیمت کتنی ہے؟",
                TranslatorLanguage.ID to "Berapa harganya ini?",
                TranslatorLanguage.TR to "Bunun fiyatı ne kadar?",
                TranslatorLanguage.FA to "قیمت این چقدر است؟",
                TranslatorLanguage.FR to "Combien coûte ceci, s'il vous plaît ?",
                TranslatorLanguage.BN to "দয়া করে এটার দাম কত?",
                TranslatorLanguage.MS to "Berapakah harga ini?",
                TranslatorLanguage.UZ to "Buning narxi qancha?"
            )
        ),
        PilgrimPhraseEntry(
            id = "train_station",
            category = "المشتريات والمواصلات",
            translations = mapOf(
                TranslatorLanguage.AR to "أين محطة قطار الحرمين أو الحافلات؟",
                TranslatorLanguage.EN to "Where is the Haramain train or bus station?",
                TranslatorLanguage.UR to "حرمین ٹرین یا بس اسٹیشن کہاں ہے؟",
                TranslatorLanguage.ID to "Di mana stasiun kereta Haramain atau bus?",
                TranslatorLanguage.TR to "Haremeyn tren veya otobüs istasyonu nerede?",
                TranslatorLanguage.FA to "ایستگاه قطار حرمین یا اتوبوس کجاست؟",
                TranslatorLanguage.FR to "Où est la gare du train Haramain ou des bus ?",
                TranslatorLanguage.BN to "হারামাইন ট্রেন বা বাস স্টেশন কোথায়?",
                TranslatorLanguage.MS to "Di manakah stesen kereta api Haramain atau bas?",
                TranslatorLanguage.UZ to "Haramayn poyezd yoki avtobus bekati qayerda?"
            )
        ),
        PilgrimPhraseEntry(
            id = "jazakallah",
            category = "التحية والدعاء",
            translations = mapOf(
                TranslatorLanguage.AR to "جزاك الله خيراً وتقبل الله طاعتكم",
                TranslatorLanguage.EN to "May Allah reward you well and accept your worship",
                TranslatorLanguage.UR to "جزاک اللہ خیراً، اللہ آپ کی عبادت قبول فرمائے",
                TranslatorLanguage.ID to "Jazakallahu khairan, semoga Allah menerima ibadah Anda",
                TranslatorLanguage.TR to "Allah sizden razı olsun ve ibadetinizi kabul etsin",
                TranslatorLanguage.FA to "جزاکم الله خیراً، خداوند طاعات شما را قبول فرماید",
                TranslatorLanguage.FR to "Qu'Allah vous récompense et accepte vos adorations",
                TranslatorLanguage.BN to "জাযাকাল্লাহু খাইরান, আল্লাহ আপনার ইবাদত কবুল করুন",
                TranslatorLanguage.MS to "Jazakallahu khairan, semoga Allah menerima ibadah anda",
                TranslatorLanguage.UZ to "Jazakallohu xoyron, Alloh ibodatingizni qabul qilsin"
            )
        ),
        PilgrimPhraseEntry(
            id = "prayer_time",
            category = "المسجد الحرام والنبوي",
            translations = mapOf(
                TranslatorLanguage.AR to "كم بقي على أذان الصلاة القادمة؟",
                TranslatorLanguage.EN to "How much time is left until the next prayer Adhan?",
                TranslatorLanguage.UR to "اگلی نماز کی اذان میں کتنا وقت باقی ہے؟",
                TranslatorLanguage.ID to "Berapa lama lagi waktu adzan shalat berikutnya?",
                TranslatorLanguage.TR to "Bir sonraki namaz ezanına ne kadar kaldı?",
                TranslatorLanguage.FA to "چقدر به اذان نماز بعدی باقی مانده است؟",
                TranslatorLanguage.FR to "Combien de temps reste-t-il avant le prochain Adhan ?",
                TranslatorLanguage.BN to "পরবর্তী নামাজের আজান হতে আর কতক্ষণ বাকি?",
                TranslatorLanguage.MS to "Berapa lama lagi sebelum azan solat seterusnya?",
                TranslatorLanguage.UZ to "Keyingi namoz azonigacha qancha vaqt qoldi?"
            )
        )
    )

    fun translateOfflineOrNull(
        input: String,
        source: TranslatorLanguage,
        target: TranslatorLanguage
    ): String? {
        val cleaned = normalizeText(input)
        if (cleaned.isBlank()) return null
        if (source == target) return input.trim()

        val exactOrClose = phrases.firstOrNull { entry ->
            val srcText = normalizeText(entry.translations[source].orEmpty())
            val anyMatch = srcText.isNotBlank() && (srcText == cleaned || cleaned == srcText)
            anyMatch
        } ?: phrases.firstOrNull { entry ->
            // Secondary lookup: if speaker said the phrase in any known language and target differs
            entry.translations.values.any { normalizeText(it) == cleaned }
        }

        return exactOrClose?.translations?.get(target)
    }

    private fun normalizeText(raw: String): String {
        val noDiacritics = raw.replace(Regex("[\u064B-\u065F\u0670\u0640]"), "")
        return noDiacritics
            .replace("أ", "ا")
            .replace("إ", "ا")
            .replace("آ", "ا")
            .replace("؟", "")
            .replace("?", "")
            .replace("،", "")
            .replace(",", "")
            .trim()
            .lowercase()
    }
}
