package com.zikri.islamicapp.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Loads the bundled, authenticated Islamic content from assets.
 * Everything here works fully offline. No religious text is generated at runtime.
 */
class ContentRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        explicitNulls = false
    }

    private suspend fun readAsset(name: String): String = withContext(Dispatchers.IO) {
        context.assets.open(name).bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    suspend fun loadAll(): Content = coroutineScope {
        val quran = async { json.decodeFromString<QuranData>(readAsset("quran.json")) }
        val hadiths = async { json.decodeFromString<HadithData>(readAsset("hadiths.json")).hadiths }
        val adhkar = async { json.decodeFromString<AdhkarData>(readAsset("adhkar.json")).adhkar }
        val names = async { json.decodeFromString<NamesData>(readAsset("names.json")).names }
        val moods = async { json.decodeFromString<FeelingsData>(readAsset("feelings.json")).moods }
        val books = async { json.decodeFromString<BooksData>(readAsset("books.json")).books }
        Content(
            quran = quran.await(),
            hadiths = hadiths.await(),
            adhkar = adhkar.await(),
            names = names.await(),
            moods = moods.await(),
            books = books.await()
        )
    }
}
