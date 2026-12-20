package com.zikri.islamicapp.data

data class Formula(
    val id: String,
    val ar: String,
    val en: String,
    val target: Int,
    val kind: String, // tasbih | istighfar | salawat
    val src: String,
    val noteAr: String = "",
    val noteEn: String = ""
)

object Formulas {

    val all: List<Formula> = listOf(
        // --- Tasbih & general dhikr ---
        Formula("subhan_allah", "سُبْحَانَ اللَّهِ", "Subhan Allah — Glory be to Allah", 33, "tasbih", "صحيح مسلم",
            "يُقال بعد الصلاة ثلاثًا وثلاثين", "Said 33 times after prayer"),
        Formula("alhamdulillah", "الْحَمْدُ لِلَّهِ", "Alhamdulillah — All praise is for Allah", 33, "tasbih", "صحيح مسلم",
            "يُقال بعد الصلاة ثلاثًا وثلاثين", "Said 33 times after prayer"),
        Formula("allahu_akbar", "اللَّهُ أَكْبَرُ", "Allahu Akbar — Allah is the Greatest", 34, "tasbih", "صحيح مسلم",
            "يُقال بعد الصلاة أربعًا وثلاثين", "Said 34 times after prayer"),
        Formula("la_ilaha", "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            "La ilaha illa Allah wahdahu la sharika lah…", 100, "tasbih", "متفق عليه",
            "من قالها مائة مرة كانت له عدل عشر رقاب", "Whoever says it 100 times gets the reward of freeing ten slaves"),
        Formula("subhan_bihamdih", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", "Subhan Allahi wa bihamdih", 100, "tasbih", "متفق عليه",
            "من قالها مائة مرة حُطّت خطاياه وإن كانت مثل زبد البحر", "Whoever says it 100 times, his sins are forgiven even if like the foam of the sea"),
        Formula("subhan_azim", "سُبْحَانَ اللَّهِ الْعَظِيمِ", "Subhan Allahil-Azim", 33, "tasbih", "متفق عليه",
            "كلمتان خفيفتان على اللسان، ثقيلتان في الميزان", "Two words light on the tongue, heavy on the scales"),
        Formula("hawqala", "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ", "La hawla wa la quwwata illa billah", 100, "tasbih", "متفق عليه",
            "كنز من كنوز الجنة", "A treasure from the treasures of Paradise"),
        Formula("subhan_bihamdihi_subhan_azim", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ", "Subhan Allahi wa bihamdih, Subhan Allahil-Azim", 100, "tasbih", "متفق عليه"),
        Formula("astaghfirullah", "أَسْتَغْفِرُ اللَّهَ", "Astaghfirullah — I seek Allah's forgiveness", 100, "istighfar", "متفق عليه",
            "من لزم الاستغفار جعل الله له من كل هم فرجًا", "Whoever persists in istighfar, Allah makes a way out of every worry"),
        Formula("astaghfirullah_tawbah", "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ", "Astaghfirullah wa atubu ilayh", 100, "istighfar", "متفق عليه",
            "كان النبي ﷺ يقولها في المجلس الواحد مائة مرة", "The Prophet ﷺ said it 100 times in one sitting"),
        Formula("salawat", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ", "Allahumma salli ala Muhammad", 100, "salawat", "صحيح مسلم",
            "من صلى عليّ صلاة صلى الله عليه بها عشرًا", "Whoever sends one blessing on me, Allah sends ten upon him"),
        Formula("salawat_ibrahim", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ",
            "Allahumma salli ala Muhammad wa ala ali Muhammad…", 10, "salawat", "متفق عليه",
            "الصلاة الإبراهيمية في التشهد", "The Abrahamic blessing recited in the tashahhud"),
        Formula("salawat_salam", "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ", "Allahumma salli wa sallim ala nabiyyina Muhammad", 10, "salawat", "حديث صحيح",
            "صيغة جامعة للصلاة والسلام على النبي ﷺ", "A comprehensive formula of blessings and peace upon the Prophet ﷺ")
    )

    val istighfar: List<Formula> = listOf(
        Formula("astaghfirullah", "أَسْتَغْفِرُ اللَّهَ", "Astaghfirullah — I seek Allah's forgiveness", 100, "istighfar", "متفق عليه",
            "أفضل صيغ الاستغفار وأجمعها، ويُقال ثلاثًا بعد الصلاة", "The simplest and most comprehensive form; said 3 times after prayer"),
        Formula("astaghfirullah_3", "أَسْتَغْفِرُ اللَّهَ (ثلاثًا)", "Astaghfirullah (three times)", 3, "istighfar", "صحيح مسلم",
            "كان النبي ﷺ إذا انصرف من صلاته استغفر ثلاثًا", "The Prophet ﷺ would seek forgiveness three times after prayer"),
        Formula("astaghfirullah_tawbah", "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ", "Astaghfirullah wa atubu ilayh", 100, "istighfar", "متفق عليه",
            "كان النبي ﷺ يقولها في المجلس الواحد مائة مرة", "The Prophet ﷺ said it 100 times in a single sitting"),
        Formula("sayyid", "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي، فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            "Sayyid al-Istighfar (The Master of Seeking Forgiveness)", 1, "istighfar", "صحيح البخاري",
            "سيد الاستغفار: من قالها موقنًا بها حين يمسي فمات دخل الجنة", "Whoever says it with certainty in the evening and dies that night enters Paradise"),
        Formula("rabbighfirli", "رَبِّ اغْفِرْ لِي وَتُبْ عَلَيَّ إِنَّكَ أَنْتَ التَّوَّابُ الرَّحِيمُ", "Rabbighfir li wa tub alayya innaka Antat-Tawwabur-Rahim", 100, "istighfar", "سنن أبي داود والترمذي — صحيح",
            "كان النبي ﷺ يكثر من قولها في المجلس", "The Prophet ﷺ frequently said it in gatherings"),
        Formula("astaghfir_azim", "أَسْتَغْفِرُ اللَّهَ الَّذِي لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ وَأَتُوبُ إِلَيْهِ", "Astaghfirullah alladhi la ilaha illa Huwal-Hayyul-Qayyum wa atubu ilayh", 3, "istighfar", "سنن أبي داود والترمذي",
            "حسّنه بعض أهل العلم، ويُقال ثلاثًا", "Graded hasan by some scholars; said three times"),
        Formula("allahumma_ghfirli", "اللَّهُمَّ اغْفِرْ لِي وَارْحَمْنِي وَاهْدِنِي وَعَافِنِي وَارْزُقْنِي", "Allahumma ghfir li warhamni wahdini wa afini warzuqni", 1, "istighfar", "صحيح مسلم",
            "دعاء جامع يشمل خيري الدنيا والآخرة", "A comprehensive dua encompassing the best of both worlds"),
        Formula("zulm", "اللَّهُمَّ إِنِّي ظَلَمْتُ نَفْسِي ظُلْمًا كَثِيرًا، وَلَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ، فَاغْفِرْ لِي مَغْفِرَةً مِنْ عِنْدِكَ، وَارْحَمْنِي إِنَّكَ أَنْتَ الْغَفُورُ الرَّحِيمُ",
            "Allahumma inni zalamtu nafsi zulman kathira…", 1, "istighfar", "متفق عليه",
            "دعاء أبي بكر الصديق رضي الله عنه الذي علّمه النبي ﷺ", "The dua taught by the Prophet ﷺ to Abu Bakr as-Siddiq"),
        Formula("subhanallah_astaghfir", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ", "Subhan Allahi wa bihamdih, Astaghfirullah wa atubu ilayh", 100, "istighfar", "صحيح مسلم",
            "جمع بين التسبيح والاستغفار اقتداءً بالنبي ﷺ", "Combines tasbih and istighfar following the Prophet ﷺ"),
        Formula("afw", "اللَّهُمَّ إِنَّكَ عَفُوٌّ كَرِيمٌ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي", "Allahumma innaka Afuwwun Karimun tuhibbul-afwa fa'fu anni", 3, "istighfar", "سنن الترمذي — صحيح",
            "دعاء ليلة القدر، ويُقال في كل وقت", "The dua of Laylat al-Qadr; may be said at any time")
    )

    fun byId(id: String, custom: List<CustomDhikr> = emptyList()): Formula? {
        all.firstOrNull { it.id == id }?.let { return it }
        istighfar.firstOrNull { it.id == id }?.let { return it }
        if (id.startsWith("custom:")) {
            val cid = id.removePrefix("custom:")
            custom.firstOrNull { it.id == cid }?.let {
                return Formula("custom:${it.id}", it.text, it.text, it.target, "tasbih", "ذكر مخصص", "ذكر مخصص أضافه المستخدم", "Custom dhikr added by the user")
            }
        }
        return null
    }
}
