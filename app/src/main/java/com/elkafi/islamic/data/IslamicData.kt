package com.elkafi.islamic.data

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.*

data class MuslimCity(val name: String, val lat: Double, val lon: Double, val tzHours: Int)
data class PrayerTimeItem(val name: String, val time: String)
data class PrayerResponse(val prayers: List<PrayerTimeItem>, val hijriDate: String, val source: String)
data class ZekrItem(val text: String, val targetCount: Int)
data class LessonItem(val id: String, val title: String, val scholar: String, val category: String, val mediaUrl: String, val summary: String)
data class HadithItem(val number: Int, val text: String)
data class SurahItem(val number: Int, val name: String, val ayahs: Int, val type: String)
data class DuaCategory(val id: String, val title: String, val items: List<ZekrItem>)
data class AsmaItem(val name: String, val meaning: String)
data class QuizItem(val question: String, val options: List<String>, val correctIndex: Int)

object IslamicData {
    val cities = listOf(
        MuslimCity("مكة المكرمة", 21.4225, 39.8262, 3),
        MuslimCity("المدينة المنورة", 24.4672, 39.6111, 3),
        MuslimCity("القدس", 31.7683, 35.2137, 2),
        MuslimCity("القاهرة", 30.0444, 31.2357, 2),
        MuslimCity("الرياض", 24.7136, 46.6753, 3),
        MuslimCity("دبي", 25.2048, 55.2708, 4),
        MuslimCity("الرباط", 34.0209, -6.8416, 1),
        MuslimCity("الجزائر", 36.7538, 3.0588, 1),
        MuslimCity("تونس", 36.8065, 10.1815, 1),
        MuslimCity("نواكشوط", 18.0735, -15.9582, 0),
        MuslimCity("إسطنبول", 41.0082, 28.9784, 3),
        MuslimCity("كوالالمبور", 3.1390, 101.6869, 8),
        MuslimCity("لندن", 51.5074, -0.1278, 0)
    )

    val morningAzkar = listOf(
        ZekrItem("أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ.", 1),
        ZekrItem("اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ.", 1),
        ZekrItem("سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، عَدَدَ خَلْقِهِ، وَرِضَا نَفْسِهِ، وَزِنَةَ عَرْشِهِ، وَمِدَادَ كَلِمَاتِهِ.", 3)
    )

    val eveningAzkar = listOf(
        ZekrItem("أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ.", 1),
        ZekrItem("أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ.", 3),
        ZekrItem("حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ.", 7)
    )

    val afterPrayerAzkar = listOf(
        ZekrItem("أَسْتَغْفِرُ اللَّهَ (ثلاثاً) اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ.", 1),
        ZekrItem("سُبْحَانَ اللَّهِ (33) • الْحَمْدُ لِلَّهِ (33) • اللَّهُ أَكْبَرُ (33).", 33),
        ZekrItem("قراءة آية الكرسي دبر كل صلاة مكتوبة.", 1)
    )

    val sleepAzkar = listOf(
        ZekrItem("بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي، وَبِكَ أَرْفَعُهُ، فَإِنْ أَمْسَكْتَ نَفْسِي فَارْحَمْهَا.", 1),
        ZekrItem("قراءة المعوذات الثلاث في الكفين ومسح الجسد.", 3)
    )

    val travelAzkar = listOf(
        ZekrItem("سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ.", 1)
    )

    val distressAzkar = listOf(
        ZekrItem("لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ.", 3),
        ZekrItem("حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ.", 7)
    )


    val duaCategories = listOf(
        DuaCategory("morning", "أذكار الصباح", morningAzkar),
        DuaCategory("evening", "أذكار المساء", eveningAzkar),
        DuaCategory("quran", "أدعية القرآن الكريم", listOf(
            ZekrItem("رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ.", 1),
            ZekrItem("رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِنْ لَدُنْكَ رَحْمَةً.", 1),
            ZekrItem("رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي.", 1),
            ZekrItem("رَبِّ زِدْنِي عِلْمًا.", 3)
        )),
        DuaCategory("distress", "الهم والحزن والكرب", distressAzkar + listOf(
            ZekrItem("اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ.", 1)
        )),
        DuaCategory("ruqyah", "الرقية الشرعية والشفاء", listOf(
            ZekrItem("أَذْهِبِ الْبَأْسَ رَبَّ النَّاسِ، اشْفِ وَأَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ.", 3),
            ZekrItem("بِسْمِ اللَّهِ أَرْقِيكَ مِنْ كُلِّ شَيْءٍ يُؤْذِيكَ، اللَّهُ يَشْفِيكَ.", 3)
        )),
        DuaCategory("rizq", "الرزق والبركة", listOf(
            ZekrItem("اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ.", 3),
            ZekrItem("اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا.", 1)
        )),
        DuaCategory("home", "المنزل والطعام واللباس", listOf(
            ZekrItem("بِسْمِ اللَّهِ وَلَجْنَا، وَبِسْمِ اللَّهِ خَرَجْنَا، وَعَلَى اللَّهِ رَبِّنَا تَوَكَّلْنَا.", 1),
            ZekrItem("الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنِي هَذَا وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ.", 1),
            ZekrItem("الْحَمْدُ لِلَّهِ الَّذِي كَسَانِي هَذَا الثَّوْبَ وَرَزَقَنِيهِ.", 1)
        )),
        DuaCategory("sleep", "النوم والاستيقاظ", sleepAzkar),
        DuaCategory("travel", "السفر والمطر", travelAzkar + listOf(
            ZekrItem("اللَّهُمَّ صَيِّبًا نَافِعًا.", 3)
        )),
        DuaCategory("prayer", "أذكار بعد الصلاة", afterPrayerAzkar)
    )

    val asmaAllah = listOf(
        AsmaItem("الله", "الجامع لصفات الكمال"), AsmaItem("الرحمن", "واسع الرحمة"),
        AsmaItem("الرحيم", "الراحم بعباده"), AsmaItem("الملك", "المالك لكل شيء"),
        AsmaItem("القدوس", "المنزه عن النقائص"), AsmaItem("السلام", "مصدر السلام والأمان"),
        AsmaItem("المؤمن", "المصدق والمؤمّن"), AsmaItem("المهيمن", "الرقيب الحافظ"),
        AsmaItem("العزيز", "الغالب القوي"), AsmaItem("الغفار", "كثير المغفرة"),
        AsmaItem("الرزاق", "المتكفل بالأرزاق"), AsmaItem("الفتاح", "فاتح أبواب الخير"),
        AsmaItem("العليم", "المحيط بكل شيء"), AsmaItem("الحكيم", "المتقن لتدبيره"),
        AsmaItem("الودود", "المحب لأوليائه"), AsmaItem("المجيب", "مجيب الدعاء")
    )

    val quizzes = listOf(
        QuizItem("ما هي أعظم سورة في القرآن الكريم؟", listOf("سورة البقرة", "سورة الفاتحة", "سورة الإخلاص"), 1),
        QuizItem("كم عدد أشواط الطواف حول الكعبة المشرفة؟", listOf("5 أشواط", "7 أشواط", "9 أشواط"), 1),
        QuizItem("ما هي السورة التي تعدل ثلث القرآن الكريم؟", listOf("سورة الإخلاص", "سورة الكوثر", "سورة العصر"), 0),
        QuizItem("ما هو الشهر التاسع في التقويم الهجري؟", listOf("شعبان", "رمضان", "ذو الحجة"), 1)
    )

    val surahs = listOf(
        SurahItem(1,"الفاتحة",7,"مكية"), SurahItem(2,"البقرة",286,"مدنية"), SurahItem(3,"آل عمران",200,"مدنية"), SurahItem(4,"النساء",176,"مدنية"),
        SurahItem(5,"المائدة",120,"مدنية"), SurahItem(6,"الأنعام",165,"مكية"), SurahItem(7,"الأعراف",206,"مكية"), SurahItem(8,"الأنفال",75,"مدنية"),
        SurahItem(9,"التوبة",129,"مدنية"), SurahItem(10,"يونس",109,"مكية"), SurahItem(11,"هود",123,"مكية"), SurahItem(12,"يوسف",111,"مكية"),
        SurahItem(13,"الرعد",43,"مدنية"), SurahItem(14,"إبراهيم",52,"مكية"), SurahItem(15,"الحجر",99,"مكية"), SurahItem(16,"النحل",128,"مكية"),
        SurahItem(17,"الإسراء",111,"مكية"), SurahItem(18,"الكهف",110,"مكية"), SurahItem(19,"مريم",98,"مكية"), SurahItem(20,"طه",135,"مكية"),
        SurahItem(21,"الأنبياء",112,"مكية"), SurahItem(22,"الحج",78,"مدنية"), SurahItem(23,"المؤمنون",118,"مكية"), SurahItem(24,"النور",64,"مدنية"),
        SurahItem(25,"الفرقان",77,"مكية"), SurahItem(26,"الشعراء",227,"مكية"), SurahItem(27,"النمل",93,"مكية"), SurahItem(28,"القصص",88,"مكية"),
        SurahItem(29,"العنكبوت",69,"مكية"), SurahItem(30,"الروم",60,"مكية"), SurahItem(31,"لقمان",34,"مكية"), SurahItem(32,"السجدة",30,"مكية"),
        SurahItem(33,"الأحزاب",73,"مدنية"), SurahItem(34,"سبأ",54,"مكية"), SurahItem(35,"فاطر",45,"مكية"), SurahItem(36,"يس",83,"مكية"),
        SurahItem(37,"الصافات",182,"مكية"), SurahItem(38,"ص",88,"مكية"), SurahItem(39,"الزمر",75,"مكية"), SurahItem(40,"غافر",85,"مكية"),
        SurahItem(41,"فصلت",54,"مكية"), SurahItem(42,"الشورى",53,"مكية"), SurahItem(43,"الزخرف",89,"مكية"), SurahItem(44,"الدخان",59,"مكية"),
        SurahItem(45,"الجاثية",37,"مكية"), SurahItem(46,"الأحقاف",35,"مكية"), SurahItem(47,"محمد",38,"مدنية"), SurahItem(48,"الفتح",29,"مدنية"),
        SurahItem(49,"الحجرات",18,"مدنية"), SurahItem(50,"ق",45,"مكية"), SurahItem(51,"الذاريات",60,"مكية"), SurahItem(52,"الطور",49,"مكية"),
        SurahItem(53,"النجم",62,"مكية"), SurahItem(54,"القمر",55,"مكية"), SurahItem(55,"الرحمن",78,"مدنية"), SurahItem(56,"الواقعة",96,"مكية"),
        SurahItem(57,"الحديد",29,"مدنية"), SurahItem(58,"المجادلة",22,"مدنية"), SurahItem(59,"الحشر",24,"مدنية"), SurahItem(60,"الممتحنة",13,"مدنية"),
        SurahItem(61,"الصف",14,"مدنية"), SurahItem(62,"الجمعة",11,"مدنية"), SurahItem(63,"المنافقون",11,"مدنية"), SurahItem(64,"التغابن",18,"مدنية"),
        SurahItem(65,"الطلاق",12,"مدنية"), SurahItem(66,"التحريم",12,"مدنية"), SurahItem(67,"الملك",30,"مكية"), SurahItem(68,"القلم",52,"مكية"),
        SurahItem(69,"الحاقة",52,"مكية"), SurahItem(70,"المعارج",44,"مكية"), SurahItem(71,"نوح",28,"مكية"), SurahItem(72,"الجن",28,"مكية"),
        SurahItem(73,"المزمل",20,"مكية"), SurahItem(74,"المدثر",56,"مكية"), SurahItem(75,"القيامة",40,"مكية"), SurahItem(76,"الإنسان",31,"مدنية"),
        SurahItem(77,"المرسلات",50,"مكية"), SurahItem(78,"النبأ",40,"مكية"), SurahItem(79,"النازعات",46,"مكية"), SurahItem(80,"عبس",42,"مكية"),
        SurahItem(81,"التكوير",29,"مكية"), SurahItem(82,"الانفطار",19,"مكية"), SurahItem(83,"المطففين",36,"مكية"), SurahItem(84,"الانشقاق",25,"مكية"),
        SurahItem(85,"البروج",22,"مكية"), SurahItem(86,"الطارق",17,"مكية"), SurahItem(87,"الأعلى",19,"مكية"), SurahItem(88,"الغاشية",26,"مكية"),
        SurahItem(89,"الفجر",30,"مكية"), SurahItem(90,"البلد",20,"مكية"), SurahItem(91,"الشمس",15,"مكية"), SurahItem(92,"الليل",21,"مكية"),
        SurahItem(93,"الضحى",11,"مكية"), SurahItem(94,"الشرح",8,"مكية"), SurahItem(95,"التين",8,"مكية"), SurahItem(96,"العلق",19,"مكية"),
        SurahItem(97,"القدر",5,"مكية"), SurahItem(98,"البينة",8,"مدنية"), SurahItem(99,"الزلزلة",8,"مدنية"), SurahItem(100,"العاديات",11,"مكية"),
        SurahItem(101,"القارعة",11,"مكية"), SurahItem(102,"التكاثر",8,"مكية"), SurahItem(103,"العصر",3,"مكية"), SurahItem(104,"الهمزة",9,"مكية"),
        SurahItem(105,"الفيل",5,"مكية"), SurahItem(106,"قريش",4,"مكية"), SurahItem(107,"الماعون",7,"مكية"), SurahItem(108,"الكوثر",3,"مكية"),
        SurahItem(109,"الكافرون",6,"مكية"), SurahItem(110,"النصر",3,"مدنية"), SurahItem(111,"المسد",5,"مكية"), SurahItem(112,"الإخلاص",4,"مكية"),
        SurahItem(113,"الفلق",5,"مكية"), SurahItem(114,"الناس",6,"مكية")
    )

    val fallbackLessons = listOf(
        LessonItem("l1", "تفسير سورة الفاتحة ومقاصدها الإيمانية", "فضيلة الشيخ د. عبد الله السالم", "قرآن وتفسير", "", "وقفة تدبرية مع أم الكتاب وبيان معاني الهداية والاستعانة في حياة المسلم اليومية."),
        LessonItem("l2", "فقه الطهارة والوضوء: الفرائض والسنن والمبطلات", "د. محمد الأمين الشنقيطي", "فقه وعبادات", "", "شرح ميسر ومقارن لأحكام الطهارة والوضوء بأسلوب عملي واضح يناسب كل مسلم."),
        LessonItem("l3", "مفاتيح الخشوع في الصلاة وتدبر الأذكار", "الشيخ أحمد بن عمر", "سيرة وتزكية", "", "خطوات عملية لاستحضار القلب في الصلاة وفهم معاني التسبيح والتكبير."),
        LessonItem("l4", "شرح الأربعين النووية: حديث إنما الأعمال بالنيات", "د. صالح بن عبد العزيز", "حديث شريف", "", "تأصيل نبوي لركيزة الإخلاص في العبادات والمعاملات.")
    )

    val fallbackHadiths = listOf(
        HadithItem(1, "عَنْ أَمِيرِ الْمُؤْمِنِينَ عُمَرَ بْنِ الْخَطَّابِ رَضِيَ اللَّهُ عَنْهُ قَالَ: سَمِعْتُ رَسُولَ اللَّهِ ﷺ يَقُولُ: «إِنَّمَا الْأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى...»"),
        HadithItem(2, "عَنْ أَبِي هُرَيْرَةَ رَضِيَ اللَّهُ عَنْهُ قَالَ: قَالَ رَسُولُ اللَّهِ ﷺ: «مِنْ حُسْنِ إِسْلَامِ الْمَرْءِ تَرْكُهُ مَا لَا يَعْنِيهِ»."),
        HadithItem(3, "عَنْ أَنَسٍ رَضِيَ اللَّهُ عَنْهُ عَنِ النَّبِيِّ ﷺ قَالَ: «لَا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ».")
    )

    fun localTzHours(): Int = TimeZone.getDefault().rawOffset / 3600000

    fun calculatePrayersFromCoords(lat: Double, lon: Double, tzHours: Int): List<PrayerTimeItem> {
        val cal = Calendar.getInstance()
        val day = cal.get(Calendar.DAY_OF_YEAR)
        val rad = Math.PI / 180.0
        val deg = 180.0 / Math.PI
        val decl = 23.45 * sin(rad * (360.0 / 365.0) * (day - 81))
        val b = rad * (360.0 / 365.0) * (day - 81)
        val eot = 9.87 * sin(2 * b) - 7.53 * cos(b) - 1.5 * sin(b)
        val solarNoon = 12.0 + tzHours - lon / 15.0 - eot / 60.0

        fun hourAngle(angle: Double): Double {
            val cosH = (sin(rad * angle) - sin(rad * lat) * sin(rad * decl)) /
                (cos(rad * lat) * cos(rad * decl))
            return if (cosH < -1.0 || cosH > 1.0) 6.0 else acos(cosH) * deg / 15.0
        }

        val asrAngle = atan(1.0 / (1.0 + tan(abs(rad * (lat - decl))))) * deg
        fun fmt(h: Double): String {
            val tot = (((h % 24.0) + 24.0) % 24.0 * 60.0).roundToInt()
            val hh = (tot / 60) % 24
            val mm = tot % 60
            return "%02d:%02d".format(hh, mm)
        }

        return listOf(
            PrayerTimeItem("الفجر", fmt(solarNoon - hourAngle(-18.0))),
            PrayerTimeItem("الشروق", fmt(solarNoon - hourAngle(-0.833))),
            PrayerTimeItem("الظهر", fmt(solarNoon)),
            PrayerTimeItem("العصر", fmt(solarNoon + hourAngle(asrAngle))),
            PrayerTimeItem("المغرب", fmt(solarNoon + hourAngle(-0.833))),
            PrayerTimeItem("العشاء", fmt(solarNoon + hourAngle(-17.0)))
        )
    }

    fun calculateQiblaFromCoords(lat: Double, lon: Double): Int {
        val makkahLat = Math.toRadians(21.4225)
        val makkahLon = Math.toRadians(39.8262)
        val lat1 = Math.toRadians(lat)
        val dLon = makkahLon - Math.toRadians(lon)
        val y = sin(dLon) * cos(makkahLat)
        val x = cos(lat1) * sin(makkahLat) - sin(lat1) * cos(makkahLat) * cos(dLon)
        val brng = (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
        return brng.roundToInt()
    }

    fun distanceToKaabaKm(lat: Double, lon: Double): Int {
        val mLat = Math.toRadians(21.4225)
        val mLon = Math.toRadians(39.8262)
        val lat1 = Math.toRadians(lat)
        val lon1 = Math.toRadians(lon)
        val a = sin((mLat - lat1) / 2).pow(2) + cos(lat1) * cos(mLat) * sin((mLon - lon1) / 2).pow(2)
        return (6371.0 * 2.0 * atan2(sqrt(a), sqrt(1.0 - a))).roundToInt()
    }
}
