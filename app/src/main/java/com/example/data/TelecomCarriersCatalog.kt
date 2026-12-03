package com.example.data

import com.example.model.TelecomCarrierEntry
import com.example.model.TelecomCarrierRegion

object TelecomCarriersCatalog {

    val entries: List<TelecomCarrierEntry> = listOf(
        // السعودية والحرمين الشريفين
        TelecomCarrierEntry(
            id = "sa_stc_sawa",
            region = TelecomCarrierRegion.SAUDI,
            name = "STC سوا (stc السعودية)",
            countryName = "المملكة العربية السعودية",
            badge = "الأوسع تغطية بالحرمين",
            officialWebsiteUrl = "https://www.stc.com.sa/content/stc/sa/ar/personal/home.html",
            simPackagesOrEsimUrl = "https://www.stc.com.sa/content/stc/sa/ar/personal/mobile/packages/sawa.html",
            customerCareShortCode = "900 • فحص الرصيد: *166#",
            description = "باقات سوا مسبقة الدفع، وشرائح الزوار والمعتمرين والحجاج، وتفعيل eSIM وشحن الرصيد مباشرة عبر الموقع الرسمي."
        ),
        TelecomCarrierEntry(
            id = "sa_mobily",
            region = TelecomCarrierRegion.SAUDI,
            name = "موبايلي (Mobily)",
            countryName = "المملكة العربية السعودية",
            badge = "باقات مسبقة الدفع و eSIM",
            officialWebsiteUrl = "https://www.mobily.com.sa/wps/portal/personal/home",
            simPackagesOrEsimUrl = "https://www.mobily.com.sa/wps/portal/personal/mobile/prepaid",
            customerCareShortCode = "1100 • فحص الرصيد: *1411#",
            description = "شرائح موبايلي للبيانات والمكالمات، وباقات الزوار والإنترنت اللامحدود داخل مكة والمدينة، وتفعيل الشرائح الإلكترونية."
        ),
        TelecomCarrierEntry(
            id = "sa_zain",
            region = TelecomCarrierRegion.SAUDI,
            name = "زين السعودية (Zain KSA)",
            countryName = "المملكة العربية السعودية",
            badge = "شبكة 5G وباقات الحجاج",
            officialWebsiteUrl = "https://sa.zain.com/ar",
            simPackagesOrEsimUrl = "https://sa.zain.com/ar/personal/prepaid",
            customerCareShortCode = "959 • فحص الرصيد: *142#",
            description = "باقات شباب ومسبق الدفع وتجوال الحجاج وشرائح البيانات eSIM من زين السعودية."
        ),
        TelecomCarrierEntry(
            id = "sa_jawwy",
            region = TelecomCarrierRegion.SAUDI,
            name = "جوي من stc (Jawwy)",
            countryName = "المملكة العربية السعودية",
            badge = "إدارة رقمية كاملة + eSIM",
            officialWebsiteUrl = "https://www.jawwy.sa/ar",
            simPackagesOrEsimUrl = "https://www.jawwy.sa/ar/content/plans",
            customerCareShortCode = "خدمة إلكترونية فورية ٢٤/٧",
            description = "باقات مرنة تتيح مشاركة الدقائق والبيانات والتحكم في الشريحة الإلكترونية eSIM وتجديدها عبر الموقع."
        ),
        TelecomCarrierEntry(
            id = "sa_yaqoot",
            region = TelecomCarrierRegion.SAUDI,
            name = "ياقوت (Yaqoot)",
            countryName = "المملكة العربية السعودية",
            badge = "باقات تطبيقات مفتوحة",
            officialWebsiteUrl = "https://yaqoot.sa/ar",
            simPackagesOrEsimUrl = "https://yaqoot.sa/ar/packages",
            customerCareShortCode = "توصيل وتفعيل فوري eSIM",
            description = "شرائح رقمية ومادية من شبكة زين مع استخدام غير محدود لعدة تطبيقات وإهداء باقات."
        ),
        TelecomCarrierEntry(
            id = "sa_virgin",
            region = TelecomCarrierRegion.SAUDI,
            name = "فيرجن موبايل السعودية (Virgin)",
            countryName = "المملكة العربية السعودية",
            badge = "شرائح الزوار والاتصال الدولي",
            officialWebsiteUrl = "https://www.virginmobile.sa/ar/",
            simPackagesOrEsimUrl = "https://www.virginmobile.sa/ar/plans/",
            customerCareShortCode = "1789 • دعم متعدد اللغات",
            description = "باقات مخصصة للمعتمرين والمسافرين مع أسعار اتصال دولي مخفضة ودعم عدة لغات."
        ),
        TelecomCarrierEntry(
            id = "sa_lebara",
            region = TelecomCarrierRegion.SAUDI,
            name = "ليبارا السعودية (Lebara)",
            countryName = "المملكة العربية السعودية",
            badge = "اتصال دولي بأسعار مخفضة",
            officialWebsiteUrl = "https://www.lebara.sa/ar/",
            simPackagesOrEsimUrl = "https://www.lebara.sa/ar/plans",
            customerCareShortCode = "1755 • الرصيد: *110#",
            description = "شرائح مخصصة للمكالمات الدولية والإنترنت للمعتمرين والحجاج والمقيمين من مختلف دول العالم."
        ),
        TelecomCarrierEntry(
            id = "sa_friendi",
            region = TelecomCarrierRegion.SAUDI,
            name = "فريندي موبايل (FRiENDi)",
            countryName = "المملكة العربية السعودية",
            badge = "مكالمات دولية ودقائق",
            officialWebsiteUrl = "https://www.friendimobile.sa/ar/",
            simPackagesOrEsimUrl = "https://www.friendimobile.sa/ar/bundles",
            customerCareShortCode = "166000 • الرصيد: *102#",
            description = "باقات إنترنت ودقائق دولية متعددة اللغات للشرائح مسبقة الدفع."
        ),

        // الخليج والعالم العربي
        TelecomCarrierEntry(
            id = "ae_etisalat",
            region = TelecomCarrierRegion.ARAB_GULF,
            name = "e& الإمارات (اتصالات)",
            countryName = "الإمارات العربية المتحدة",
            badge = "شرائح الزوار والتجوال",
            officialWebsiteUrl = "https://www.etisalat.ae",
            simPackagesOrEsimUrl = "https://www.etisalat.ae/en/c/mobile/plans/visitor-line.html",
            customerCareShortCode = "101 • إدارة الشريحة والتجوال",
            description = "الموقع الرسمي لشركة اتصالات e& لتفعيل التجوال الدولي وشرائح الزوار."
        ),
        TelecomCarrierEntry(
            id = "ae_du",
            region = TelecomCarrierRegion.ARAB_GULF,
            name = "دو الإمارات (du)",
            countryName = "الإمارات العربية المتحدة",
            badge = "باقات دولية وeSIM",
            officialWebsiteUrl = "https://www.du.ae/ar/personal",
            simPackagesOrEsimUrl = "https://www.du.ae/personal/mobile/prepaid-plans",
            customerCareShortCode = "155 • شحن وتجوال دولي",
            description = "خدمات الخطوط مسبقة الدفع وشرائح السفر الدولية وباقات الحج والعمرة."
        ),
        TelecomCarrierEntry(
            id = "gulf_ooredoo",
            region = TelecomCarrierRegion.ARAB_GULF,
            name = "أوريدو (Ooredoo)",
            countryName = "قطر • الكويت • عُمان • الجزائر • تونس",
            badge = "تغطية عربية شاملة",
            officialWebsiteUrl = "https://www.ooredoo.com",
            simPackagesOrEsimUrl = "https://www.ooredoo.qa/web/ar/personal/mobile/prepaid/hala/",
            customerCareShortCode = "بوابة أوريدو الرسمية والتجوال",
            description = "الدخول المباشر لخدمات أوريدو، شحن الرصيد، وتفعيل باقات تجوال السعودية."
        ),
        TelecomCarrierEntry(
            id = "eg_vodafone",
            region = TelecomCarrierRegion.ARAB_GULF,
            name = "فودافون مصر (Vodafone EG)",
            countryName = "مصر وأوروبا",
            badge = "باقات تجوال العمرة والحج",
            officialWebsiteUrl = "https://web.vodafone.com.eg",
            simPackagesOrEsimUrl = "https://web.vodafone.com.eg/en/roaming",
            customerCareShortCode = "888 • إدارة فليكس والتجوال",
            description = "تفعيل باقات التجوال أثناء العمرة والحج والشحن الإلكتروني لأرقام فودافون."
        ),
        TelecomCarrierEntry(
            id = "eg_orange",
            region = TelecomCarrierRegion.ARAB_GULF,
            name = "أورانج (Orange)",
            countryName = "مصر • الأردن • فرنسا • أفريقيا",
            badge = "شبكة عربية وأوروبية",
            officialWebsiteUrl = "https://www.orange.eg",
            simPackagesOrEsimUrl = "https://www.orange.jo/ar",
            customerCareShortCode = "110 • خدمات الخطوط والتجوال",
            description = "المواقع الرسمية لشركة أورانج لباقات المسافرين والشرائح في مصر والأردن وأوروبا."
        ),
        TelecomCarrierEntry(
            id = "ma_iam",
            region = TelecomCarrierRegion.ARAB_GULF,
            name = "اتصالات المغرب (Maroc Telecom)",
            countryName = "المملكة المغربية",
            badge = "شرائح التجوال الدولي",
            officialWebsiteUrl = "https://www.iam.ma",
            simPackagesOrEsimUrl = "https://www.iam.ma/particulier/mobile/roaming",
            customerCareShortCode = "888 / 555",
            description = "بوابة اتصالات المغرب الرسمية للرصيد وباقات السفر إلى البقاع المقدسة."
        ),

        // شركات الاتصالات وشرائح السفر العالمية (تعمل في كل دول العالم)
        TelecomCarrierEntry(
            id = "global_airalo",
            region = TelecomCarrierRegion.GLOBAL_ESIM,
            name = "Airalo — شرائح eSIM العالمية",
            countryName = "أكثر من ٢٠٠ دولة ومنطقة بالعالم",
            badge = "تفعيل فوري بأي بلد",
            officialWebsiteUrl = "https://www.airalo.com",
            simPackagesOrEsimUrl = "https://www.airalo.com/saudi-arabia-esim",
            customerCareShortCode = "شريحة إلكترونية رقمية eSIM",
            description = "شراء وتفعيل شريحة إنترنت دولية eSIM للسعودية أو لأي دولة في العالم فوراً دون تبديل الشريحة."
        ),
        TelecomCarrierEntry(
            id = "global_holafly",
            region = TelecomCarrierRegion.GLOBAL_ESIM,
            name = "Holafly — إنترنت دولي غير محدود",
            countryName = "عالمي (أكثر من ١٩٠ وجهة)",
            badge = "بيانات لا محدودة للمسافر",
            officialWebsiteUrl = "https://esim.holafly.com",
            simPackagesOrEsimUrl = "https://esim.holafly.com/esim-saudi-arabia/",
            customerCareShortCode = "دعم دولي متواصل",
            description = "باقات eSIM ببيانات مفتوحة للمسافرين والحجاج والمعتمرين في جميع أنحاء العالم."
        ),
        TelecomCarrierEntry(
            id = "tr_turkcell",
            region = TelecomCarrierRegion.GLOBAL_ESIM,
            name = "توركسل (Turkcell)",
            countryName = "الجمهورية التركية",
            badge = "تركيا وتجوال الحجاج",
            officialWebsiteUrl = "https://www.turkcell.com.tr",
            simPackagesOrEsimUrl = "https://www.turkcell.com.tr/yurt-disi",
            customerCareShortCode = "532 • باقات الحج والعمرة",
            description = "الموقع الرسمي لشركة توركسل لخدمات الشرائح والتجوال الدولي للحجاج الأتراك."
        ),
        TelecomCarrierEntry(
            id = "id_telkomsel",
            region = TelecomCarrierRegion.GLOBAL_ESIM,
            name = "تلكومسل (Telkomsel RoaMAX)",
            countryName = "إندونيسيا",
            badge = "إندونيسيا وتجوال الحجاج",
            officialWebsiteUrl = "https://www.telkomsel.com",
            simPackagesOrEsimUrl = "https://www.telkomsel.com/roaming/paket-haji-umroh",
            customerCareShortCode = "*266# • باقات الحج والعمرة",
            description = "باقات التجوال الرسمية RoaMAX للحجاج والمعتمرين من إندونيسيا."
        ),
        TelecomCarrierEntry(
            id = "pk_jazz",
            region = TelecomCarrierRegion.GLOBAL_ESIM,
            name = "جاز (Jazz Pakistan)",
            countryName = "باكستان",
            badge = "باقات السعودية والعمرة",
            officialWebsiteUrl = "https://jazz.com.pk",
            simPackagesOrEsimUrl = "https://jazz.com.pk/prepaid-roaming",
            customerCareShortCode = "111 • باقات التجوال",
            description = "الموقع الرسمي لشركة جاز الباكستانية لتفعيل التجوال الدولي وشحن الشريحة."
        ),
        TelecomCarrierEntry(
            id = "my_celcomdigi",
            region = TelecomCarrierRegion.GLOBAL_ESIM,
            name = "سيلكوم ديجي (CelcomDigi)",
            countryName = "ماليزيا",
            badge = "ماليزيا وتجوال عالمي",
            officialWebsiteUrl = "https://www.celcomdigi.com",
            simPackagesOrEsimUrl = "https://www.celcomdigi.com/roaming",
            customerCareShortCode = "*118# • باقات المسافرين",
            description = "بوابة سيلكوم ديجي لخدمات الشرائح مسبقة الدفع وتجوال العمرة والحج."
        )
    )
}
