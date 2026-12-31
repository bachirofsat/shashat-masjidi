package dz.masjidi.screen.data

enum class QuizLevel(val arabicLabel: String) {
    KIDS("أطفال وفتيان"),
    ADULTS("كبار وشباب")
}

data class QuizQuestion(
    val id: Int,
    val level: QuizLevel,
    val category: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class QuranContestTrack(
    val id: String,
    val title: String,
    val subtitle: String,
    val totalUnits: Int,
    val unitLabel: String,
    val startPageWarsh: Int
)

object RamadanQuizBank {

    val quranTracks: List<QuranContestTrack> = listOf(
        QuranContestTrack(
            id = "juz_amma",
            title = "مسار جزء عمّ (الأشبال والفتيان)",
            subtitle = "37 سورة قصيرة — من سورة النبأ إلى الناس",
            totalUnits = 37,
            unitLabel = "سورة",
            startPageWarsh = 582
        ),
        QuranContestTrack(
            id = "five_hizbs",
            title = "مسار 5 أحزاب (المستوى المتوسط)",
            subtitle = "من الحزب 56 إلى الحزب 60 برواية ورش",
            totalUnits = 5,
            unitLabel = "حزب",
            startPageWarsh = 542
        ),
        QuranContestTrack(
            id = "rub_yasin",
            title = "مسار ربع يس (15 حزباً)",
            subtitle = "من سورة يس إلى نهاية المصحف الشريف",
            totalUnits = 15,
            unitLabel = "حزب",
            startPageWarsh = 440
        ),
        QuranContestTrack(
            id = "khatma_ramadan",
            title = "ختمة رمضان الكاملة (60 حزباً)",
            subtitle = "حزبان يومياً (ورد التراويح والمراجعة)",
            totalUnits = 60,
            unitLabel = "حزب",
            startPageWarsh = 2
        )
    )

    val questions: List<QuizQuestion> = listOf(
        // ==================== مستوى الأطفال والفتيان ====================
        QuizQuestion(
            id = 101, level = QuizLevel.KIDS, category = "رمضان",
            question = "في أي شهر هجري أنزل الله القرآن الكريم؟",
            options = listOf("شهر رجب", "شهر شعبان", "شهر رمضان", "شهر ذي الحجة"),
            correctIndex = 2,
            explanation = "قال تعالى: {شَهْرُ رَمَضَانَ الَّذِي أُنزِلَ فِيهِ الْقُرْآنُ}."
        ),
        QuizQuestion(
            id = 102, level = QuizLevel.KIDS, category = "القرآن الكريم",
            question = "ما هي أطول سورة في القرآن الكريم؟",
            options = listOf("سورة آل عمران", "سورة البقرة", "سورة النساء", "سورة الكهف"),
            correctIndex = 1,
            explanation = "سورة البقرة هي أطول سورة في القرآن الكريم."
        ),
        QuizQuestion(
            id = 103, level = QuizLevel.KIDS, category = "القرآن الكريم",
            question = "ما هي السورة التي تُسمى «أم الكتاب» ونقرؤها في كل ركعة؟",
            options = listOf("سورة الإخلاص", "سورة الفلق", "سورة الفاتحة", "سورة الناس"),
            correctIndex = 2,
            explanation = "سورة الفاتحة هي السبع المثاني وأم الكتاب ولا تصح الصلاة إلا بها."
        ),
        QuizQuestion(
            id = 104, level = QuizLevel.KIDS, category = "الصلاة",
            question = "كم عدد الصلوات المفروضة في اليوم والليلة؟",
            options = listOf("3 صلوات", "4 صلوات", "5 صلوات", "6 صلوات"),
            correctIndex = 2,
            explanation = "الصلوات المفروضة خمس: الفجر، الظهر، العصر، المغرب، والعشاء."
        ),
        QuizQuestion(
            id = 105, level = QuizLevel.KIDS, category = "الصلاة",
            question = "ما هي الصلاة التي يُقال في أذانها «الصلاة خير من النوم»؟",
            options = listOf("صلاة الفجر", "صلاة الظهر", "صلاة المغرب", "صلاة العشاء"),
            correctIndex = 0,
            explanation = "التثويب «الصلاة خير من النوم» خاص بأذان صلاة الفجر."
        ),
        QuizQuestion(
            id = 106, level = QuizLevel.KIDS, category = "رمضان",
            question = "ما اسم الوجبة المباركة التي نأكلها قبل أذان الفجر في رمضان؟",
            options = listOf("الغداء", "السحور", "الإفطار", "العشاء"),
            correctIndex = 1,
            explanation = "قال النبي ﷺ: «تسحروا فإن في السحور بركة»."
        ),
        QuizQuestion(
            id = 107, level = QuizLevel.KIDS, category = "رمضان",
            question = "ما هي الليلة التي هي خير من ألف شهر؟",
            options = listOf("ليلة الجمعة", "ليلة العيد", "ليلة القدر", "ليلة النصف من شعبان"),
            correctIndex = 2,
            explanation = "قال تعالى: {لَيْلَةُ الْقَدْرِ خَيْرٌ مِّنْ أَلْفِ شَهْرٍ}."
        ),
        QuizQuestion(
            id = 108, level = QuizLevel.KIDS, category = "السيرة النبوية",
            question = "في أي مدينة وُلد نبينا محمد ﷺ؟",
            options = listOf("المدينة المنورة", "مكة المكرمة", "القدس", "الطائف"),
            correctIndex = 1,
            explanation = "وُلد النبي محمد ﷺ في مكة المكرمة عام الفيل."
        ),
        QuizQuestion(
            id = 109, level = QuizLevel.KIDS, category = "القرآن الكريم",
            question = "كم عدد أجزاء القرآن الكريم؟",
            options = listOf("20 جزءاً", "30 جزءاً", "40 جزءاً", "60 جزءاً"),
            correctIndex = 1,
            explanation = "يتكون القرآن الكريم من 30 جزءاً و60 حزباً."
        ),
        QuizQuestion(
            id = 110, level = QuizLevel.KIDS, category = "آداب المسجد",
            question = "ماذا نقول عند الدخول إلى المسجد بالقدم اليمنى؟",
            options = listOf(
                "اللهم افتح لي أبواب رحمتك",
                "اللهم إني أسألك من فضلك",
                "الحمد لله الذي أطعمني",
                "باسمك ربي وضعت جنبي"
            ),
            correctIndex = 0,
            explanation = "عند دخول المسجد نقدم اليمنى ونقول: «اللهم افتح لي أبواب رحمتك»."
        ),
        QuizQuestion(
            id = 111, level = QuizLevel.KIDS, category = "القرآن الكريم",
            question = "ما هي السورة التي تعدل ثلث القرآن الكريم؟",
            options = listOf("سورة الكوثر", "سورة الإخلاص", "سورة العصر", "سورة قريش"),
            correctIndex = 1,
            explanation = "أخبر النبي ﷺ أن {قُلْ هُوَ اللَّهُ أَحَدٌ} تعدل ثلث القرآن."
        ),
        QuizQuestion(
            id = 112, level = QuizLevel.KIDS, category = "الجزائر",
            question = "بأي رواية يُقرأ القرآن الكريم في مساجد الجزائر والمغرب العربي؟",
            options = listOf("رواية ورش عن نافع", "رواية الدوري", "رواية شعبة", "رواية السوسي"),
            correctIndex = 0,
            explanation = "يعتمد أهل الجزائر والمغرب العربي رواية الإمام ورش عن نافع المدني."
        ),

        // ==================== مستوى الكبار والشباب ====================
        QuizQuestion(
            id = 201, level = QuizLevel.ADULTS, category = "فقه الصيام (مالكي)",
            question = "ما حكم تبييت النية لصيام شهر رمضان في المذهب المالكي؟",
            options = listOf(
                "تجوز النية بعد الظهر",
                "تكفي نية واحدة في أول ليلة لكل الشهر ما لم ينقطع الصوم بعذر",
                "لا تُشترط النية أصلاً",
                "تُشترط النية عند أذان المغرب"
            ),
            correctIndex = 1,
            explanation = "في المذهب المالكي تكفي نية واحدة في أول رمضان لما تتابع وجوبه، وتُجدد إن انقطع بعذر كسفر أو مرض."
        ),
        QuizQuestion(
            id = 202, level = QuizLevel.ADULTS, category = "فقه الزكاة (مالكي)",
            question = "ما هو وقت وجوب إخراج زكاة الفطر المستحب قبل صلاة العيد؟",
            options = listOf(
                "في أول يوم من رمضان",
                "من ليلة العيد حتى قبيل صلاة العيد (ويجوز تقديمها بيوم أو يومين)",
                "بعد صلاة عيد الأضحى",
                "في منتصف شعبان"
            ),
            correctIndex = 1,
            explanation = "الأفضل إخراجها قبل الخروج لصلاة العيد، وأجاز المالكية تقديمها بيوم أو يومين."
        ),
        QuizQuestion(
            id = 203, level = QuizLevel.ADULTS, category = "علوم القرآن (ورش)",
            question = "ما اسم الإمام الذي روى عنه الإمام ورش قراءته في المدينة المنورة؟",
            options = listOf("الإمام عاصم", "الإمام نافع بن عبد الرحمن المدني", "الإمام الكسائي", "الإمام أبو عمرو"),
            correctIndex = 1,
            explanation = "ورش هو عثمان بن سعيد المصري، رحل إلى المدينة وقرأ على الإمام نافع المدني."
        ),
        QuizQuestion(
            id = 204, level = QuizLevel.ADULTS, category = "تاريخ الجزائر الإسلامي",
            question = "من هو العالم الجزائري مؤسس جمعية العلماء المسلمين الجزائريين سنة 1931م؟",
            options = listOf(
                "الإمام عبد الحميد بن باديس",
                "الإمام محمد القندوسي",
                "سيدي عبد الرحمن الثعالبي",
                "الأمير عبد القادر"
            ),
            correctIndex = 0,
            explanation = "تأسست جمعية العلماء المسلمين الجزائريين بنادي الترقي بالجزائر بقيادة الإمام ابن باديس رحمه الله."
        ),
        QuizQuestion(
            id = 205, level = QuizLevel.ADULTS, category = "تاريخ الجزائر الإسلامي",
            question = "إلى أي ولاية جزائرية ينتسب الخطاط الكبير أبو عبد الله محمد بن القاسم القندوسي؟",
            options = listOf("ولاية تلمسان", "ولاية قسنطينة", "ولاية بشار (القنادسة)", "ولاية غرداية"),
            correctIndex = 2,
            explanation = "الإمام القندوسي ابن القنادسة بولاية بشار، وهو صاحب الخط المغاربي القندوسي الشهير."
        ),
        QuizQuestion(
            id = 206, level = QuizLevel.ADULTS, category = "السيرة النبوية",
            question = "في أي سنة هجرية وقعت غزوة بدر الكبرى في 17 رمضان؟",
            options = listOf("السنة الأولى للهجرة", "السنة الثانية للهجرة", "السنة الخامسة للهجرة", "السنة الثامنة للهجرة"),
            correctIndex = 1,
            explanation = "وقعت غزوة بدر الكبرى يوم 17 رمضان من السنة الثانية للهجرة."
        ),
        QuizQuestion(
            id = 207, level = QuizLevel.ADULTS, category = "رمضان",
            question = "في أي سنة هجرية كان فتح مكة المكرمة في شهر رمضان؟",
            options = listOf("السنة الرابعة", "السنة السادسة", "السنة الثامنة", "السنة العاشرة"),
            correctIndex = 2,
            explanation = "كان الفتح الأعظم لمكة المكرمة في 20 رمضان من السنة الثامنة للهجرة."
        ),
        QuizQuestion(
            id = 208, level = QuizLevel.ADULTS, category = "العبادات",
            question = "كم عدد الأيام المذكورة في فضل إدراك تكبيرة الإحرام مع الجماعة لبراءتين؟",
            options = listOf("7 أيام", "15 يوماً", "30 يوماً", "40 يوماً"),
            correctIndex = 3,
            explanation = "ورد في الحديث: «من صلى لله أربعين يوماً في جماعة يدرك التكبيرة الأولى كُتبت له براءتان: براءة من النار وبراءة من النفاق»."
        ),
        QuizQuestion(
            id = 209, level = QuizLevel.ADULTS, category = "علوم القرآن (ورش)",
            question = "كم حركة يُمد «المد المتصل» و«المد المنفصل» في رواية ورش عن نافع من طريق الأزرق؟",
            options = listOf("حركتان", "4 حركات", "6 حركات (الإشباع)", "3 حركات"),
            correctIndex = 2,
            explanation = "يمد ورش من طريق الأزرق المد المتصل والمنفصل ست حركات (إشباعاً)."
        ),
        QuizQuestion(
            id = 210, level = QuizLevel.ADULTS, category = "فقه الصلاة",
            question = "ما هي الصلاة التي تفضل صلاة الفذ بسبع وعشرين درجة؟",
            options = listOf("صلاة الضحى", "صلاة الجماعة في المسجد", "صلاة الاستخارة", "تحية المسجد"),
            correctIndex = 1,
            explanation = "قال النبي ﷺ: «صلاة الجماعة تفضل صلاة الفذ بسبع وعشرين درجة»."
        ),
        QuizQuestion(
            id = 211, level = QuizLevel.ADULTS, category = "فقه الزكاة",
            question = "ما هي النسبة الشرعية لزكاة المال (النقود وعروض التجارة) إذا بلغت النصاب وحال عليها الحول؟",
            options = listOf("1%", "2.5% (ربع العشر)", "5%", "10%"),
            correctIndex = 1,
            explanation = "نسبة زكاة المال هي ربع العشر أي 2.5% (قسمة المبلغ على 40)."
        ),
        QuizQuestion(
            id = 212, level = QuizLevel.ADULTS, category = "القرآن الكريم",
            question = "ما هي السورة التي تسمى «عروس القرآن» أو ذُكرت فيها {فَبِأَيِّ آلَاءِ رَبِّكُمَا تُكَذِّبَانِ}؟",
            options = listOf("سورة الواقعة", "سورة الرحمن", "سورة الملك", "سورة الحديد"),
            correctIndex = 1,
            explanation = "سورة الرحمن تكررت فيها الآية الكريمة 31 مرة تذكيراً بنعم الله."
        ),
        QuizQuestion(
            id = 213, level = QuizLevel.ADULTS, category = "فقه الصيام (مالكي)",
            question = "ما حكم من أكل أو شرب ناسياً في نهار رمضان عند المالكية؟",
            options = listOf(
                "عليه كفارة كبرى",
                "يتم صومه وصومه صحيح (وعند المالكية يُستحب أو يُقضى في الفرض احتياطاً دون إثم ولا كفارة)",
                "يفطر بقية اليوم",
                "لا يجوز له الصلاة"
            ),
            correctIndex = 1,
            explanation = "من أكل ناسياً لا إثم عليه ولا كفارة ويتم صومه، وفي مشهور المذهب المالكي يقضي يوماً في الفرض فقط."
        ),
        QuizQuestion(
            id = 214, level = QuizLevel.ADULTS, category = "السيرة النبوية",
            question = "من هو الصحابي الذي أُطلق عليه لقب «أمين هذه الأمة»؟",
            options = listOf("أبو عبيدة بن الجراح", "خالد بن الوليد", "سعد بن أبي وقاص", "طلحة بن عبيد الله"),
            correctIndex = 0,
            explanation = "قال النبي ﷺ: «لكل أمة أمين، وأمين هذه الأمة أبو عبيدة بن الجراح»."
        ),
        QuizQuestion(
            id = 215, level = QuizLevel.ADULTS, category = "المساجد",
            question = "من السبعة الذين يظلهم الله في ظله يوم لا ظل إلا ظله والمرتبط بالمسجد؟",
            options = listOf(
                "رجل قلبه معلق في المساجد",
                "رجل كثير السفر",
                "رجل كثير التجارة",
                "رجل يسكن بجوار السوق"
            ),
            correctIndex = 0,
            explanation = "«ورجل قلبه معلق في المساجد» — وهم حمائم المسجد الذين يحبون بيوت الله ويواظبون عليها."
        )
    )

    fun questionsForLevel(level: QuizLevel): List<QuizQuestion> =
        questions.filter { it.level == level }
}
