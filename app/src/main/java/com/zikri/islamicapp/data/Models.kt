package com.zikri.islamicapp.data

import kotlinx.serialization.Serializable

@Serializable
data class Ayah(
    val n: Int,
    val g: Int,
    val j: Int = 1,
    val p: Int = 1,
    val t: String,
    val e: String = "",
    val f: String = ""
)

@Serializable
data class Surah(
    val n: Int,
    val name: String,
    val full: String = "",
    val en: String = "",
    val ent: String = "",
    val rev: String = "M",
    val count: Int = 0,
    val ayahs: List<Ayah> = emptyList()
)

@Serializable
data class JuzInfo(
    val n: Int,
    val s: Int,
    val sa: Int,
    val e: Int,
    val ea: Int,
    val c: Int = 0
)

@Serializable
data class QuranData(
    val surahs: List<Surah> = emptyList(),
    val juz: List<JuzInfo> = emptyList()
)

@Serializable
data class Hadith(
    val id: String,
    val t: String,
    val e: String = "",
    val ti: String = "",
    val tei: String = "",
    val nar: String = "",
    val nae: String = "",
    val g: String = "",
    val ge: String = "",
    val a: String = "",
    val ae: String = "",
    val x: String = "",
    val xe: String = "",
    val h: List<String> = emptyList(),
    val he: List<String> = emptyList(),
    val c: String = "0",
    val ca: String = "",
    val ce: String = ""
)

@Serializable
data class HadithData(val hadiths: List<Hadith> = emptyList())

@Serializable
data class Dhikr(
    val id: String,
    val cat: String = "",
    val catEn: String = "",
    val t: String,
    val e: String = "",
    val tr: String = "",
    val n: Int = 1,
    val r: String = "",
    val g: String = "",
    val ge: String = "",
    val x: String = "",
    val xe: String = "",
    val src: String = "",
    val hid: String = ""
)

@Serializable
data class AdhkarData(val adhkar: List<Dhikr> = emptyList())

@Serializable
data class Name99(
    val n: Int,
    val ar: String,
    val tr: String = "",
    val arM: String = "",
    val arD: String = "",
    val en: String = "",
    val enD: String = "",
    val ev: String = ""
)

@Serializable
data class NamesData(val names: List<Name99> = emptyList())

@Serializable
data class BookChapter(
    val title: String,
    val titleEn: String = "",
    val body: String,
    val en: String = "",
    val hid: String = ""
)

@Serializable
data class Book(
    val id: String,
    val title: String,
    val titleEn: String = "",
    val author: String = "",
    val authorEn: String = "",
    val cat: String = "",
    val catEn: String = "",
    val desc: String = "",
    val descEn: String = "",
    val license: String = "",
    val chapters: List<BookChapter> = emptyList()
)

@Serializable
data class BooksData(val books: List<Book> = emptyList())

@Serializable
data class FeelingAyah(
    val s: Int,
    val sn: String,
    val a: Int,
    val t: String,
    val e: String = "",
    val f: String = ""
)

@Serializable
data class DuaItem(val ar: String, val en: String = "", val src: String = "")

@Serializable
data class DhikrItem(val ar: String, val en: String = "")

@Serializable
data class Mood(
    val id: String,
    val ar: String,
    val en: String = "",
    val emo: String = "",
    val msgAr: String = "",
    val msgEn: String = "",
    val ayahs: List<FeelingAyah> = emptyList(),
    val duas: List<DuaItem> = emptyList(),
    val adhkar: List<DhikrItem> = emptyList(),
    val hadiths: List<Hadith> = emptyList(),
    val expAr: String = "",
    val expEn: String = ""
)

@Serializable
data class FeelingsData(val moods: List<Mood> = emptyList())

/** All content bundled in assets, loaded once in the background. */
data class Content(
    val quran: QuranData,
    val hadiths: List<Hadith>,
    val adhkar: List<Dhikr>,
    val names: List<Name99>,
    val moods: List<Mood>,
    val books: List<Book>
) {
    private val surahByNo: Map<Int, Surah> by lazy { quran.surahs.associateBy { it.n } }
    private val hadithById: Map<String, Hadith> by lazy { hadiths.associateBy { it.id } }
    private val adhkarById: Map<String, Dhikr> by lazy { adhkar.associateBy { it.id } }
    private val nameByNo: Map<Int, Name99> by lazy { names.associateBy { it.n } }
    private val moodById: Map<String, Mood> by lazy { moods.associateBy { it.id } }
    private val bookById: Map<String, Book> by lazy { books.associateBy { it.id } }

    fun surah(n: Int): Surah? = surahByNo[n]
    fun hadith(id: String): Hadith? = hadithById[id]
    fun dhikr(id: String): Dhikr? = adhkarById[id]
    fun name(n: Int): Name99? = nameByNo[n]
    fun mood(id: String): Mood? = moodById[id]
    fun book(id: String): Book? = bookById[id]

    fun juzInfo(n: Int): JuzInfo? = quran.juz.firstOrNull { it.n == n }

    /** Global ayah number of the first ayah of a juz. */
    fun juzStartGlobal(n: Int): Int {
        val j = juzInfo(n) ?: return 1
        return surah(j.s)?.ayahs?.firstOrNull { it.n == j.sa }?.g ?: 1
    }

    /** Global ayah number of the last ayah of a juz. */
    fun juzEndGlobal(n: Int): Int {
        val j = juzInfo(n) ?: return 6236
        return surah(j.e)?.ayahs?.firstOrNull { it.n == j.ea }?.g ?: 6236
    }

    fun ayahByGlobal(g: Int): Pair<Surah, Ayah>? {
        for (s in quran.surahs) {
            if (s.ayahs.isEmpty()) continue
            val first = s.ayahs.first().g
            val last = s.ayahs.last().g
            if (g in first..last) {
                s.ayahs.firstOrNull { it.g == g }?.let { return s to it }
            }
        }
        return null
    }

    fun ayah(surah: Int, ayah: Int): Pair<Surah, Ayah>? {
        val s = surah(surah) ?: return null
        val a = s.ayahs.firstOrNull { it.n == ayah } ?: return null
        return s to a
    }

    fun adhkarCategories(lang: String): List<String> =
        adhkar.map { if (lang == "en") it.catEn.ifBlank { it.cat } else it.cat }.distinct()

    fun hadithTopics(lang: String): List<String> =
        hadiths.map { if (lang == "en") it.ce.ifBlank { it.ca } else it.ca }.filter { it.isNotBlank() }.distinct()
}

sealed class ContentState {
    data object Loading : ContentState()
    data class Ready(val content: Content) : ContentState()
    data class Error(val message: String) : ContentState()
}
