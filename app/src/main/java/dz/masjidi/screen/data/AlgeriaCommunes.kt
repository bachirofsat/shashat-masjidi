package dz.masjidi.screen.data

data class CommuneItem(
    val name: String,
    val latitude: Double,
    val longitude: Double
)

data class WilayaItem(
    val code: Int,
    val name: String,
    val communes: List<CommuneItem>
) {
    val codeFormatted: String get() = String.format("%02d", code)
    val directorateTitle: String get() = "مديرية الشؤون الدينية والأوقاف لولاية $name"
}

/**
 * Complete directory of all 58 Algerian Wilayas with major communes and accurate coordinates.
 * Works 100% offline.
 */
object AlgeriaCommunes {
    val wilayas: List<WilayaItem> = listOf(
        WilayaItem(1, "أدرار", listOf(
            CommuneItem("أدرار", 27.8743, -0.2939),
            CommuneItem("رقان", 26.7167, 0.1667),
            CommuneItem("أولف", 26.9667, 1.0833),
            CommuneItem("زاوية كنتة", 27.2167, -0.2000),
            CommuneItem("تسابيت", 28.3500, -0.2167)
        )),
        WilayaItem(2, "الشلف", listOf(
            CommuneItem("الشلف", 36.1652, 1.3345),
            CommuneItem("تنس", 36.5167, 1.3167),
            CommuneItem("وادي الفضة", 36.1833, 1.6167),
            CommuneItem("بوقادير", 36.0667, 1.1333),
            CommuneItem("الشطية", 36.2000, 1.2667)
        )),
        WilayaItem(3, "الأغواط", listOf(
            CommuneItem("الأغواط", 33.8000, 2.8651),
            CommuneItem("أفلو", 34.1128, 2.1023),
            CommuneItem("عين ماضي", 33.7975, 2.3011),
            CommuneItem("حاسي الرمل", 32.9281, 3.2714)
        )),
        WilayaItem(4, "أم البواقي", listOf(
            CommuneItem("أم البواقي", 35.8754, 7.1135),
            CommuneItem("عين البيضاء", 35.7964, 7.3928),
            CommuneItem("عين مليلة", 36.0361, 6.5711),
            CommuneItem("مسكيانة", 35.6306, 7.6661)
        )),
        WilayaItem(5, "باتنة", listOf(
            CommuneItem("باتنة", 35.5559, 6.1741),
            CommuneItem("بريكة", 35.3890, 5.3658),
            CommuneItem("عين التوتة", 35.3767, 5.9000),
            CommuneItem("مروانة", 35.6311, 5.9119),
            CommuneItem("آريس", 35.2588, 6.3494)
        )),
        WilayaItem(6, "بجاية", listOf(
            CommuneItem("بجاية", 36.7525, 5.0556),
            CommuneItem("أقبو", 36.4667, 4.5333),
            CommuneItem("سيدي عيش", 36.6122, 4.6889),
            CommuneItem("خراطة", 36.4928, 5.2775),
            CommuneItem("القصر", 36.6800, 4.8558)
        )),
        WilayaItem(7, "بسكرة", listOf(
            CommuneItem("بسكرة", 34.8481, 5.7248),
            CommuneItem("طولقة", 34.7222, 5.3785),
            CommuneItem("سيدي عقبة", 34.7451, 5.8983),
            CommuneItem("القنطرة", 35.2239, 5.7061),
            CommuneItem("زريبة الوادي", 34.6828, 6.5019)
        )),
        WilayaItem(8, "بشار", listOf(
            CommuneItem("بشار", 31.6167, -2.2167),
            CommuneItem("القنادسة", 31.5689, -2.4239),
            CommuneItem("العبادلة", 31.0167, -2.7333),
            CommuneItem("تاغيت", 30.9167, -2.0333),
            CommuneItem("بني ونيف", 32.0500, -1.2500)
        )),
        WilayaItem(9, "البليدة", listOf(
            CommuneItem("البليدة", 36.4700, 2.8277),
            CommuneItem("بوفاريك", 36.5741, 2.9121),
            CommuneItem("الأربعاء", 36.5647, 3.1543),
            CommuneItem("موزاية", 36.4667, 2.6833),
            CommuneItem("العفرون", 36.4701, 2.6253)
        )),
        WilayaItem(10, "البويرة", listOf(
            CommuneItem("البويرة", 36.3749, 3.9020),
            CommuneItem("الأخضرية", 36.5646, 3.5933),
            CommuneItem("سور الغزلان", 36.1477, 3.6912),
            CommuneItem("مشدالله", 36.3650, 4.2733)
        )),
        WilayaItem(11, "تمنراست", listOf(
            CommuneItem("تمنراست", 22.7850, 5.5228),
            CommuneItem("أبلسة", 22.8933, 4.8350),
            CommuneItem("تاظروك", 23.4214, 6.2658)
        )),
        WilayaItem(12, "تبسة", listOf(
            CommuneItem("تبسة", 35.4042, 8.1242),
            CommuneItem("بئر العاتر", 34.7449, 8.0602),
            CommuneItem("الشريعة", 35.2731, 7.7519),
            CommuneItem("الونزة", 35.9500, 8.1333)
        )),
        WilayaItem(13, "تلمسان", listOf(
            CommuneItem("تلمسان", 34.8783, -1.3150),
            CommuneItem("مغنية", 34.8497, -1.7278),
            CommuneItem("الغزوات", 35.1000, -1.8500),
            CommuneItem("ندرومة", 35.0136, -1.7480),
            CommuneItem("الرمشي", 35.0619, -1.4336)
        )),
        WilayaItem(14, "تيارت", listOf(
            CommuneItem("تيارت", 35.3710, 1.3170),
            CommuneItem("فرندة", 35.0655, 1.0494),
            CommuneItem("السوقر", 35.1857, 1.4961),
            CommuneItem("قصر الشلالة", 35.2122, 2.3189)
        )),
        WilayaItem(15, "تيزي وزو", listOf(
            CommuneItem("تيزي وزو", 36.7118, 4.0459),
            CommuneItem("عزازقة", 36.7447, 4.3722),
            CommuneItem("ذراع بن خدة", 36.7344, 3.9622),
            CommuneItem("الأربعاء ناث إيراثن", 36.6361, 4.2056),
            CommuneItem("تيقزيرت", 36.8936, 4.1244)
        )),
        WilayaItem(16, "الجزائر", listOf(
            CommuneItem("الجزائر الوسطى", 36.7667, 3.0588),
            CommuneItem("المحمدية (جامع الجزائر)", 36.7358, 3.1369),
            CommuneItem("القصبة", 36.7854, 3.0604),
            CommuneItem("باب الوادي", 36.7908, 3.0497),
            CommuneItem("حسين داي", 36.7428, 3.1014),
            CommuneItem("القبة", 36.7278, 3.0844),
            CommuneItem("الحراش", 36.7211, 3.1378),
            CommuneItem("باب الزوار", 36.7261, 3.1829),
            CommuneItem("الدار البيضاء", 36.7133, 3.2125),
            CommuneItem("الرويبة", 36.7383, 3.2808),
            CommuneItem("زرالدة", 36.7117, 2.8425),
            CommuneItem("الشراقة", 36.7678, 2.9592),
            CommuneItem("بئر مراد رايس", 36.7400, 3.0500)
        )),
        WilayaItem(17, "الجلفة", listOf(
            CommuneItem("الجلفة", 34.6728, 3.2630),
            CommuneItem("مسعد", 34.1543, 3.5031),
            CommuneItem("عين وسارة", 35.4489, 2.9044),
            CommuneItem("حاسي بحبح", 35.0750, 3.0250)
        )),
        WilayaItem(18, "جيجل", listOf(
            CommuneItem("جيجل", 36.8205, 5.7667),
            CommuneItem("الطاهير", 36.7719, 5.8975),
            CommuneItem("الميلية", 36.7536, 6.2711)
        )),
        WilayaItem(19, "سطيف", listOf(
            CommuneItem("سطيف", 36.1911, 5.4137),
            CommuneItem("العلمة", 36.1528, 5.6902),
            CommuneItem("عين ولمان", 35.9189, 5.2950),
            CommuneItem("بوقاعة", 36.3328, 5.0886),
            CommuneItem("عين أزال", 35.8433, 5.5219)
        )),
        WilayaItem(20, "سعيدة", listOf(
            CommuneItem("سعيدة", 34.8303, 0.1517),
            CommuneItem("عين الحجر", 34.7583, 0.1453),
            CommuneItem("الحساسنة", 34.7000, 0.2833)
        )),
        WilayaItem(21, "سكيكدة", listOf(
            CommuneItem("سكيكدة", 36.8762, 6.9092),
            CommuneItem("عزابة", 36.7394, 7.1053),
            CommuneItem("القل", 37.0056, 6.5719),
            CommuneItem("تمالوس", 36.8375, 6.6406)
        )),
        WilayaItem(22, "سيدي بلعباس", listOf(
            CommuneItem("سيدي بلعباس", 35.1899, -0.6308),
            CommuneItem("تلاغ", 34.7850, -0.5733),
            CommuneItem("سفيزف", 35.2344, -0.2439),
            CommuneItem("بن باديس", 34.9539, -0.9125)
        )),
        WilayaItem(23, "عنابة", listOf(
            CommuneItem("عنابة", 36.9000, 7.7667),
            CommuneItem("البوني", 36.8442, 7.7525),
            CommuneItem("الحجار", 36.8036, 7.7369),
            CommuneItem("برحال", 36.8353, 7.4533)
        )),
        WilayaItem(24, "قالمة", listOf(
            CommuneItem("قالمة", 36.4621, 7.4261),
            CommuneItem("وادي الزناتي", 36.3156, 7.1636),
            CommuneItem("بوشقوف", 36.4633, 7.7244)
        )),
        WilayaItem(25, "قسنطينة", listOf(
            CommuneItem("قسنطينة", 36.3650, 6.6147),
            CommuneItem("الخروب", 36.2633, 6.6936),
            CommuneItem("علي منجلي", 36.2450, 6.5711),
            CommuneItem("حامة بوزيان", 36.4122, 6.5961),
            CommuneItem("ديدوش مراد", 36.4500, 6.6333)
        )),
        WilayaItem(26, "المدية", listOf(
            CommuneItem("المدية", 36.2675, 2.7500),
            CommuneItem("البرواقية", 36.1353, 2.9108),
            CommuneItem("قصر البخاري", 35.8889, 2.7491),
            CommuneItem("تابلاط", 36.4167, 3.3167)
        )),
        WilayaItem(27, "مستغانم", listOf(
            CommuneItem("مستغانم", 35.9311, 0.0892),
            CommuneItem("عين تادلس", 35.9986, 0.3000),
            CommuneItem("سيدي علي", 36.1000, 0.4167)
        )),
        WilayaItem(28, "المسيلة", listOf(
            CommuneItem("المسيلة", 35.7058, 4.5419),
            CommuneItem("بوسعادة", 35.2092, 4.1794),
            CommuneItem("سيدي عيسى", 35.8856, 3.7722),
            CommuneItem("عين الحجل", 35.6700, 3.8814)
        )),
        WilayaItem(29, "معسكر", listOf(
            CommuneItem("معسكر", 35.3966, 0.1403),
            CommuneItem("سيق", 35.5283, -0.1937),
            CommuneItem("المحمدية", 35.5886, 0.0686),
            CommuneItem("تيغنيف", 35.4172, 0.3297)
        )),
        WilayaItem(30, "ورقلة", listOf(
            CommuneItem("ورقلة", 31.9493, 5.3250),
            CommuneItem("حاسي مسعود", 31.6804, 6.0729),
            CommuneItem("سيدي خويلد", 31.9781, 5.4203)
        )),
        WilayaItem(31, "وهران", listOf(
            CommuneItem("وهران", 35.6969, -0.6331),
            CommuneItem("السانية", 35.6478, -0.6239),
            CommuneItem("بئر الجير", 35.7200, -0.5450),
            CommuneItem("أرزيو", 35.8505, -0.3180),
            CommuneItem("عين الترك", 35.7438, -0.7693)
        )),
        WilayaItem(32, "البيض", listOf(
            CommuneItem("البيض", 33.6832, 1.0193),
            CommuneItem("بوقطب", 34.0414, 0.0897),
            CommuneItem("الأبيض سيدي الشيخ", 32.8989, 0.5483)
        )),
        WilayaItem(33, "إليزي", listOf(
            CommuneItem("إليزي", 26.5050, 8.4823),
            CommuneItem("عين أمناس", 28.0433, 9.5467)
        )),
        WilayaItem(34, "برج بوعريريج", listOf(
            CommuneItem("برج بوعريريج", 36.0732, 4.7611),
            CommuneItem("رأس الوادي", 35.9441, 5.0311),
            CommuneItem("المنصورة", 36.0875, 4.4519)
        )),
        WilayaItem(35, "بومرداس", listOf(
            CommuneItem("بومرداس", 36.7664, 3.4772),
            CommuneItem("بودواو", 36.7272, 3.4097),
            CommuneItem("برج منايل", 36.7417, 3.7233),
            CommuneItem("دلس", 36.9175, 3.9131),
            CommuneItem("الثنية", 36.7253, 3.5567)
        )),
        WilayaItem(36, "الطارف", listOf(
            CommuneItem("الطارف", 36.7672, 8.3138),
            CommuneItem("القالة", 36.8956, 8.4433),
            CommuneItem("الذرعان", 36.6848, 7.7511)
        )),
        WilayaItem(37, "تندوف", listOf(
            CommuneItem("تندوف", 27.6711, -8.1474),
            CommuneItem("أم العسل", 28.7667, -5.8667)
        )),
        WilayaItem(38, "تيسمسيلت", listOf(
            CommuneItem("تيسمسيلت", 35.6072, 1.8108),
            CommuneItem("ثنية الحد", 35.8711, 2.0281),
            CommuneItem("برج بونعامة", 35.8492, 1.6175)
        )),
        WilayaItem(39, "الوادي", listOf(
            CommuneItem("الوادي", 33.3561, 6.8632),
            CommuneItem("قمار", 33.4917, 6.7967),
            CommuneItem("الرباح", 33.2797, 6.9061),
            CommuneItem("البياضة", 33.3317, 6.9189)
        )),
        WilayaItem(40, "خنشلة", listOf(
            CommuneItem("خنشلة", 35.4358, 7.1433),
            CommuneItem("قايس", 35.4911, 6.9272),
            CommuneItem("ششار", 35.0333, 7.0000)
        )),
        WilayaItem(41, "سوق أهراس", listOf(
            CommuneItem("سوق أهراس", 36.2864, 7.9511),
            CommuneItem("سدراتة", 36.1287, 7.5338),
            CommuneItem("مداوروش", 36.0772, 7.8219)
        )),
        WilayaItem(42, "تيبازة", listOf(
            CommuneItem("تيبازة", 36.5897, 2.4475),
            CommuneItem("القليعة", 36.6389, 2.7685),
            CommuneItem("شرشال", 36.6050, 2.1908),
            CommuneItem("حجوط", 36.5126, 2.4138),
            CommuneItem("بوسماعيل", 36.6426, 2.6901)
        )),
        WilayaItem(43, "ميلة", listOf(
            CommuneItem("ميلة", 36.4503, 6.2644),
            CommuneItem("شلغوم العيد", 36.1629, 6.1665),
            CommuneItem("فرجيوة", 36.4083, 5.9450),
            CommuneItem("تاجنانت", 36.1200, 5.9833)
        )),
        WilayaItem(44, "عين الدفلى", listOf(
            CommuneItem("عين الدفلى", 36.2640, 1.9679),
            CommuneItem("خميس مليانة", 36.2610, 2.2202),
            CommuneItem("مليانة", 36.3060, 2.2281),
            CommuneItem("العطاف", 36.2239, 1.6719)
        )),
        WilayaItem(45, "النعامة", listOf(
            CommuneItem("النعامة", 33.2667, -0.3167),
            CommuneItem("المشرية", 33.5472, -0.2828),
            CommuneItem("عين الصفراء", 32.7550, -0.5819)
        )),
        WilayaItem(46, "عين تموشنت", listOf(
            CommuneItem("عين تموشنت", 35.2975, -1.1404),
            CommuneItem("بني صاف", 35.3010, -1.3823),
            CommuneItem("حمام بوحجر", 35.3789, -0.9674)
        )),
        WilayaItem(47, "غرداية", listOf(
            CommuneItem("غرداية", 32.4909, 3.6735),
            CommuneItem("بريان", 32.8265, 3.7669),
            CommuneItem("متليلي", 32.2731, 3.6286),
            CommuneItem("القرارة", 32.7903, 4.4922)
        )),
        WilayaItem(48, "غليزان", listOf(
            CommuneItem("غليزان", 35.7373, 0.5560),
            CommuneItem("وادي رهيو", 35.9614, 0.9189),
            CommuneItem("مازونة", 36.1225, 0.8986)
        )),
        WilayaItem(49, "تيميمون", listOf(
            CommuneItem("تيميمون", 29.2639, 0.2310),
            CommuneItem("شروين", 29.0167, -0.2667)
        )),
        WilayaItem(50, "برج باجي مختار", listOf(
            CommuneItem("برج باجي مختار", 21.3278, 0.9553),
            CommuneItem("تيمياوين", 20.4333, 1.7667)
        )),
        WilayaItem(51, "أولاد جلال", listOf(
            CommuneItem("أولاد جلال", 34.4167, 5.0667),
            CommuneItem("سيدي خالد", 34.3833, 4.9833)
        )),
        WilayaItem(52, "بني عباس", listOf(
            CommuneItem("بني عباس", 30.1333, -2.1667),
            CommuneItem("كرزاز", 29.4500, -1.4167)
        )),
        WilayaItem(53, "عين صالح", listOf(
            CommuneItem("عين صالح", 27.1935, 2.4607),
            CommuneItem("إن غار", 27.1167, 1.9167)
        )),
        WilayaItem(54, "عين قزام", listOf(
            CommuneItem("عين قزام", 19.5686, 5.7722),
            CommuneItem("تين زواتين", 19.9500, 2.9667)
        )),
        WilayaItem(55, "تقرت", listOf(
            CommuneItem("تقرت", 33.1053, 6.0580),
            CommuneItem("تماسين", 33.0167, 6.0167),
            CommuneItem("الطيبات", 33.0667, 6.4000)
        )),
        WilayaItem(56, "جانت", listOf(
            CommuneItem("جانت", 24.5542, 9.4840),
            CommuneItem("برج الحواس", 24.9000, 8.4500)
        )),
        WilayaItem(57, "المغير", listOf(
            CommuneItem("المغير", 33.9506, 5.9242),
            CommuneItem("جامعة", 33.5333, 5.9833)
        )),
        WilayaItem(58, "المنيعة", listOf(
            CommuneItem("المنيعة", 30.5833, 2.8833),
            CommuneItem("حاسي القارة", 30.5667, 2.8833)
        )),
        // التقسيم الإداري الجديد 2026 (القانون 26-06 والمرسوم الرئاسي 26-206)
        WilayaItem(59, "آفلو", listOf(
            CommuneItem("آفلو", 34.1128, 2.1023),
            CommuneItem("سبقاق", 34.0417, 2.1833),
            CommuneItem("قلتة سيدي سعد", 34.2833, 1.9333)
        )),
        WilayaItem(60, "بريكة", listOf(
            CommuneItem("بريكة", 35.3890, 5.3658),
            CommuneItem("بيطام", 35.2917, 5.3750),
            CommuneItem("مدوكال", 35.3167, 5.2167)
        )),
        WilayaItem(61, "القنطرة", listOf(
            CommuneItem("القنطرة", 35.2239, 5.7064),
            CommuneItem("عين زعطوط", 35.1417, 5.8333),
            CommuneItem("الوطاية", 35.0250, 5.6500)
        )),
        WilayaItem(62, "بئر العاتر", listOf(
            CommuneItem("بئر العاتر", 34.7449, 8.0602),
            CommuneItem("العقلة المالحة", 34.9167, 7.8167),
            CommuneItem("نقرين", 34.4833, 7.5167)
        )),
        WilayaItem(63, "العريشة", listOf(
            CommuneItem("العريشة", 34.2225, -1.2586),
            CommuneItem("سبدو", 34.6333, -1.3333),
            CommuneItem("القور", 34.6167, -1.1667)
        )),
        WilayaItem(64, "قصر الشلالة", listOf(
            CommuneItem("قصر الشلالة", 35.2122, 2.3189),
            CommuneItem("سرغين", 35.2500, 2.4833),
            CommuneItem("زمالة الأمير عبد القادر", 34.8833, 2.3167)
        )),
        WilayaItem(65, "عين وسارة", listOf(
            CommuneItem("عين وسارة", 35.4489, 2.9044),
            CommuneItem("قرنيني", 35.4167, 2.7500),
            CommuneItem("البيرين", 35.6333, 3.2250),
            CommuneItem("بنهار", 35.5167, 3.1333),
            CommuneItem("سيدي لعجال", 35.4667, 2.5333),
            CommuneItem("الخميس", 35.5667, 2.6167),
            CommuneItem("حاسي فدول", 35.5333, 2.3833),
            CommuneItem("حد الصحاري", 35.3667, 3.3667),
            CommuneItem("بويرة الأحدب", 35.3167, 3.2333),
            CommuneItem("عين فقة", 35.4333, 3.4500)
        )),
        WilayaItem(66, "مسعد", listOf(
            CommuneItem("مسعد", 34.1543, 3.5031),
            CommuneItem("سد رحال", 33.9500, 3.2667),
            CommuneItem("فيض البطمة", 34.5000, 3.8000),
            CommuneItem("قطارة", 33.8333, 3.6333),
            CommuneItem("سلمانة", 34.1000, 3.7000),
            CommuneItem("أم العظام", 33.4700, 4.4420),
            CommuneItem("دلدول", 34.0500, 3.3667),
            CommuneItem("عمورة", 34.3333, 3.9167)
        )),
        WilayaItem(67, "قصر البخاري", listOf(
            CommuneItem("قصر البخاري", 35.8889, 2.7491),
            CommuneItem("بوغار", 35.9000, 2.7000),
            CommuneItem("الشهبونية", 35.5333, 2.6000)
        )),
        WilayaItem(68, "بوسعادة", listOf(
            CommuneItem("بوسعادة", 35.2092, 4.1794),
            CommuneItem("الهامل", 35.1333, 4.0833),
            CommuneItem("عين الملح", 34.8414, 4.1638),
            CommuneItem("سيدي عامر", 35.0667, 4.1000),
            CommuneItem("عين الريش", 34.6833, 4.1000)
        )),
        WilayaItem(69, "الأبيض سيدي الشيخ", listOf(
            CommuneItem("الأبيض سيدي الشيخ", 32.8930, 0.5484),
            CommuneItem("بوسمغون", 32.8667, 0.0167),
            CommuneItem("بريزينة", 33.1000, 1.2667)
        ))
    )

    fun findWilaya(code: Int): WilayaItem =
        wilayas.firstOrNull { it.code == code } ?: wilayas.first { it.code == 16 }
}
