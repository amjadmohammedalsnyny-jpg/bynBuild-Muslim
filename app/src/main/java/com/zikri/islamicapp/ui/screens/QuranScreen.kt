package com.zikri.islamicapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zikri.islamicapp.data.Ayah
import com.zikri.islamicapp.data.Content
import com.zikri.islamicapp.data.JuzInfo
import com.zikri.islamicapp.data.Surah
import com.zikri.islamicapp.data.UserState
import com.zikri.islamicapp.ui.bi
import com.zikri.islamicapp.ui.components.EmptyView
import com.zikri.islamicapp.ui.components.IconBadge
import com.zikri.islamicapp.ui.components.Pill
import com.zikri.islamicapp.ui.components.PrimaryButton
import com.zikri.islamicapp.ui.components.TonalButton
import com.zikri.islamicapp.ui.components.ZikriCard
import com.zikri.islamicapp.ui.components.ZikriTopBar
import com.zikri.islamicapp.ui.pick
import com.zikri.islamicapp.ui.theme.Amiri
import com.zikri.islamicapp.ui.theme.GoldSoft
import com.zikri.islamicapp.util.AppUtil
import com.zikri.islamicapp.util.RECITERS
import com.zikri.islamicapp.util.reciterById
import com.zikri.islamicapp.viewmodel.AppViewModel

// ---------------------------------------------------------------------------
// Quran index: surahs + juz + search + resume
// ---------------------------------------------------------------------------

@Composable
fun QuranScreen(vm: AppViewModel, content: Content, state: UserState, lang: String, onOpen: (String) -> Unit) {
    val isEn = lang == "en"
    var query by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf("surahs") }
    val lastRead = state.quran.lastRead
    val khatma = state.quran.khatma

    val surahResults = remember(content, query, lang) {
        if (query.isBlank()) content.quran.surahs
        else content.quran.surahs.filter { s ->
            AppUtil.matches("${s.name} ${s.full} ${s.en} ${s.ent} ${s.n}", query)
        }
    }
    val ayahResults = remember(content, query) {
        if (query.trim().length < 3) emptyList()
        else {
            val out = ArrayList<Triple<Surah, Ayah, String>>()
            for (s in content.quran.surahs) {
                for (a in s.ayahs) {
                    if (AppUtil.matches(a.t, query) || AppUtil.matches(a.e, query)) {
                        out.add(Triple(s, a, a.t))
                        if (out.size >= 40) break
                    }
                }
                if (out.size >= 40) break
            }
            out
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp).padding(top = 14.dp)) {
            Text(bi(lang, "المصحف الشريف", "The Holy Quran"), style = MaterialTheme.typography.headlineMedium)
            Text(
                bi(lang, "114 سورة • 6236 آية • الرسم العثماني • التفسير الميسر وترجمة المعاني دون إنترنت", "114 surahs • 6236 ayahs • Uthmani script • Tafsir & translation offline"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(bi(lang, "ابحث عن سورة أو آية…", "Search a surah or ayah…")) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )
        }

        if (query.isBlank()) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Pill(bi(lang, "السور", "Surahs"), tab == "surahs", { tab = "surahs" })
                Pill(bi(lang, "الأجزاء (30)", "Juz (30)"), tab == "juz", { tab = "juz" })
            }
        }

        if (query.isBlank() && lastRead != null) {
            val s = content.surah(lastRead.surah)
            if (s != null) {
                ZikriCard(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    onClick = { onOpen("surah/${lastRead.surah}?ayah=${lastRead.ayah}") },
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Rounded.MenuBook, MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bi(lang, "متابعة القراءة", "Continue reading"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(
                                bi(lang, "سورة ${s.name} — الآية ${lastRead.ayah}", "Surah ${s.en} — Ayah ${lastRead.ayah}"),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        if (query.isNotBlank()) {
            if (surahResults.isEmpty() && ayahResults.isEmpty()) {
                EmptyView("🔍", bi(lang, "لا توجد نتائج", "No results"), bi(lang, "جرّب كلمة أخرى.", "Try another term."))
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (surahResults.isNotEmpty()) {
                        item { Text(bi(lang, "السور", "Surahs"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary) }
                        items(surahResults, key = { "s${it.n}" }) { s -> SurahRow(s, lang) { onOpen("surah/${s.n}") } }
                    }
                    if (ayahResults.isNotEmpty()) {
                        item { Text(bi(lang, "الآيات", "Ayahs"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary) }
                        items(ayahResults, key = { "a${it.second.g}" }) { (s, a, _) ->
                            ZikriCard(onClick = { onOpen("surah/${s.n}?ayah=${a.n}") }, contentPadding = PaddingValues(12.dp)) {
                                Text(
                                    text = "﴿ ${a.t} ﴾",
                                    fontFamily = Amiri,
                                    fontSize = 18.sp,
                                    lineHeight = 30.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    bi(lang, "سورة ${s.name} — الآية ${a.n}", "Surah ${s.en} — Ayah ${a.n}"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        } else if (tab == "surahs") {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(content.quran.surahs, key = { it.n }) { s ->
                    SurahRow(s, lang) { onOpen("surah/${s.n}") }
                }
            }
        } else {
            val frac = if (khatma != null) vm.khatmaFraction(khatma, content) else 0f
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    ZikriCard(onClick = { onOpen("khatma") }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(bi(lang, "نظام الختمة", "Khatma system"), style = MaterialTheme.typography.titleMedium)
                                Text(
                                    if (khatma != null) bi(lang, "ختمتك: ${khatma.name}", "Your khatma: ${khatma.name}")
                                    else bi(lang, "ابدأ ختمة جديدة بخطة 30 أو 60 أو 90 يومًا", "Start a new khatma with a 30, 60 or 90-day plan"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text("${(frac * 100).toInt()}%", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { frac },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }
                items(content.quran.juz, key = { "j${it.n}" }) { j ->
                    JuzRow(j = j, content = content, khatma = khatma, lang = lang) {
                        if (khatma != null) {
                            vm.setKhatmaMode(j.n)
                            onOpen("surah/${j.s}?ayah=${j.sa}&juz=${j.n}")
                        } else {
                            onOpen("surah/${j.s}?ayah=${j.sa}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahRow(s: Surah, lang: String, onClick: () -> Unit) {
    val isEn = lang == "en"
    ZikriCard(onClick = onClick, contentPadding = PaddingValues(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = AppUtil.arabicIndic(s.n),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(s.name, fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp)
                Text(
                    text = "${s.en}${if (s.ent.isNotBlank()) " • ${s.ent}" else ""}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = bi(
                        lang,
                        "${if (s.rev == "M") "مكية" else "مدنية"} • ${s.count} آية",
                        "${if (s.rev == "M") "Meccan" else "Medinan"} • ${s.count} ayahs"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun JuzRow(j: JuzInfo, content: Content, khatma: com.zikri.islamicapp.data.KhatmaState?, lang: String, onClick: () -> Unit) {
    val isEn = lang == "en"
    val s1 = content.surah(j.s)
    val s2 = content.surah(j.e)
    val done = khatma != null && j.n in khatma.juzDone
    val last = khatma?.juzLast?.get(j.n)
    val startG = content.juzStartGlobal(j.n)
    val endG = content.juzEndGlobal(j.n)
    val frac = when {
        done -> 1f
        last != null && endG >= startG -> ((last - startG + 1).toFloat() / (endG - startG + 1).toFloat()).coerceIn(0f, 1f)
        else -> 0f
    }
    ZikriCard(onClick = onClick, contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = AppUtil.arabicIndic(j.n),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (done) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(bi(lang, "الجزء ${j.n}", "Juz ${j.n}"), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = bi(
                        lang,
                        "من ${s1?.name ?: ""} ${j.sa} إلى ${s2?.name ?: ""} ${j.ea}",
                        "From ${s1?.en ?: ""} ${j.sa} to ${s2?.en ?: ""} ${j.ea}"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (khatma != null) {
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { frac },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                color = when {
                    done -> MaterialTheme.colorScheme.primaryContainer
                    frac > 0f -> MaterialTheme.colorScheme.secondaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                },
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = when {
                        done -> bi(lang, "مكتمل", "Completed")
                        frac > 0f -> "${(frac * 100).toInt()}%"
                        else -> bi(lang, "لم يبدأ", "Not started")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        done -> MaterialTheme.colorScheme.onPrimaryContainer
                        frac > 0f -> MaterialTheme.colorScheme.onSecondaryContainer
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Surah reader with audio, tafsir, bookmarks and khatma tracking
// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahScreen(
    vm: AppViewModel,
    content: Content,
    state: UserState,
    surahNo: Int,
    ayahNo: Int,
    juzNo: Int,
    lang: String,
    onBack: () -> Unit,
    onOpen: (String) -> Unit
) {
    val isEn = lang == "en"
    val ctx = LocalContext.current
    val surah = content.surah(surahNo)
    val audioState by vm.audio.state.collectAsStateWithLifecycle()
    val downloads by vm.downloads.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    var sheetAyah by remember { mutableStateOf<Ayah?>(null) }
    var showSettings by remember { mutableStateOf(false) }
    var showBookmarks by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val khatma = state.quran.khatma
    val khatmaJuz: Int? = if (juzNo > 0 && khatma != null) juzNo else null
    val juzInfo = if (khatmaJuz != null) content.juzInfo(khatmaJuz) else null
    val juzStart = if (khatmaJuz != null) content.juzStartGlobal(khatmaJuz) else 0
    val juzEnd = if (khatmaJuz != null) content.juzEndGlobal(khatmaJuz) else 0

    val initialAyahIdx = remember(surahNo, ayahNo, juzNo, surah) {
        if (surah == null) 0
        else {
            val target = when {
                juzInfo != null && juzInfo.s == surahNo -> juzInfo.sa
                ayahNo > 0 -> ayahNo
                else -> 1
            }
            surah.ayahs.indexOfFirst { it.n == target }.coerceAtLeast(0)
        }
    }

    LaunchedEffect(surahNo, juzNo) {
        if (surah != null) {
            listState.scrollToItem(initialAyahIdx + 1)
        }
    }
    LaunchedEffect(surahNo) { vm.markSurahRead() }

    val night = state.settings.quranNight
    val bg = if (night) Color(0xFF080D0A) else MaterialTheme.colorScheme.background
    val fg = if (night) Color(0xFFEDE6D3) else MaterialTheme.colorScheme.onBackground
    val accent = if (night) GoldSoft else MaterialTheme.colorScheme.primary
    val cardBg = if (night) Color(0xFF121B15) else MaterialTheme.colorScheme.surface
    val cardBorder = if (night) Color(0xFF24352B) else MaterialTheme.colorScheme.outlineVariant
    val qScale = state.settings.quranFontScale * state.settings.fontScale

    if (surah == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            ZikriTopBar(title = bi(lang, "المصحف", "Quran"), onBack = onBack)
            EmptyView("📖", bi(lang, "السورة غير موجودة", "Surah not found"), "")
        }
        return
    }

    // Track reading progress as the user scrolls
    var maxReached by remember(surahNo, juzNo) { mutableIntStateOf(initialAyahIdx) }
    LaunchedEffect(surahNo, juzNo) {
        snapshotFlow { listState.firstVisibleItemIndex }.collect { idx ->
            val ai = (idx - 1).coerceIn(0, surah.ayahs.lastIndex)
            val a = surah.ayahs[ai]
            if (ai > maxReached) {
                vm.addAyatRead(ai - maxReached)
                maxReached = ai
            }
            vm.setLastRead(surahNo, a.n)
            val jz = khatmaJuz
            if (jz != null && a.g in juzStart..juzEnd) {
                vm.updateKhatmaProgress(jz, a.g, content)
            }
        }
    }

    val playingGlobal: Int? = remember(audioState.sourceKey) {
        val parts = audioState.sourceKey.split(":")
        if (parts.size == 3 && parts[0] == "ayah" && parts[1] == surahNo.toString()) parts[2].toIntOrNull() else null
    }
    val surahPlaying = remember(audioState.sourceKey) {
        val parts = audioState.sourceKey.split(":")
        parts.size >= 2 && parts[1] == surahNo.toString()
    }

    Column(modifier = Modifier.fillMaxSize().background(bg)) {
        ZikriTopBar(
            title = bi(lang, "سورة ${surah.name}", "Surah ${surah.en}"),
            onBack = onBack,
            actions = {
                IconButton(onClick = { showBookmarks = true }) {
                    Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = accent)
                }
                IconButton(onClick = { showSettings = true }) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, tint = accent)
                }
            }
        )

        // Audio mini player
        if (surahPlaying) {
            val reciter = reciterById(state.settings.reciterId)
            ZikriCard(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                containerColor = cardBg,
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { vm.audio.toggle() }) {
                        Icon(
                            if (audioState.playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = audioState.title.ifBlank { reciter.ar },
                            style = MaterialTheme.typography.labelLarge,
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (audioState.loading) bi(lang, "جارٍ التحميل…", "Loading…")
                            else "${AppUtil.formatClock(audioState.position.toLong())} / ${AppUtil.formatClock(audioState.duration.toLong())}",
                            style = MaterialTheme.typography.labelSmall,
                            color = fg.copy(alpha = 0.7f)
                        )
                    }
                    IconButton(onClick = { vm.stopAudio() }) {
                        Icon(Icons.Rounded.Stop, contentDescription = null, tint = fg.copy(alpha = 0.8f))
                    }
                }
                val dur = audioState.duration.coerceAtLeast(1)
                LinearProgressIndicator(
                    progress = { (audioState.position.toFloat() / dur.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(50)),
                    color = accent,
                    trackColor = fg.copy(alpha = 0.15f)
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // Surah header
            item(key = "header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (khatmaJuz != null) {
                        Surface(color = accent.copy(alpha = 0.18f), shape = RoundedCornerShape(50)) {
                            Text(
                                bi(lang, "الختمة • الجزء ${khatmaJuz}", "Khatma • Juz ${khatmaJuz}"),
                                style = MaterialTheme.typography.labelLarge,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    Text(
                        text = surah.full.ifBlank { surah.name },
                        fontFamily = Amiri,
                        fontWeight = FontWeight.Bold,
                        fontSize = (30 * state.settings.fontScale).sp,
                        color = accent,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = bi(
                            lang,
                            "${if (surah.rev == "M") "مكية" else "مدنية"} • ${surah.count} آية • ترتيبها ${surah.n}",
                            "${if (surah.rev == "M") "Meccan" else "Medinan"} • ${surah.count} ayahs • Surah ${surah.n}"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = fg.copy(alpha = 0.7f)
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        PrimaryButton(
                            text = bi(lang, "تشغيل السورة", "Play surah"),
                            icon = Icons.Rounded.PlayArrow,
                            onClick = { vm.playSurah(surahNo, content) }
                        )
                        val key = "${state.settings.reciterId}:$surahNo"
                        val downloaded = key in state.quran.downloaded
                        val progress = downloads[key]
                        TonalButton(
                            text = when {
                                downloaded -> bi(lang, "محفوظة", "Saved")
                                progress != null -> "$progress%"
                                else -> bi(lang, "تنزيل", "Download")
                            },
                            icon = if (downloaded) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                            onClick = {
                                if (downloaded) vm.deleteDownload(surahNo) else vm.downloadSurah(surahNo)
                            }
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = bi(lang, "القارئ: ", "Reciter: ") + pick(lang, reciterById(state.settings.reciterId).ar, reciterById(state.settings.reciterId).en),
                        style = MaterialTheme.typography.labelSmall,
                        color = fg.copy(alpha = 0.65f)
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(cardBorder))
                }
            }

            // Ayahs
            items(surah.ayahs, key = { it.g }) { ayah ->
                val bookmarked = state.quran.bookmarks.any { it.surah == surahNo && it.ayah == ayah.n }
                val fav = state.quran.favAyahs.any { it.surah == surahNo && it.ayah == ayah.n }
                val isPlaying = playingGlobal == ayah.n && audioState.playing
                val inJuz = khatmaJuz == null || ayah.g in juzStart..juzEnd
                AyahItem(
                    ayah = ayah,
                    lang = lang,
                    isEn = isEn,
                    fontScale = qScale,
                    night = night,
                    fg = fg,
                    accent = accent,
                    cardBg = cardBg,
                    cardBorder = cardBorder,
                    playing = isPlaying,
                    bookmarked = bookmarked,
                    fav = fav,
                    dimmed = !inJuz,
                    onPlay = {
                        if (playingGlobal == ayah.n && audioState.playing) vm.audio.toggle() else vm.playAyah(surahNo, ayah.n, content)
                    },
                    onBookmark = { vm.toggleBookmark(surahNo, ayah.n) },
                    onFav = { vm.toggleFavAyah(surahNo, ayah.n) },
                    onDetails = { sheetAyah = ayah },
                    onCopy = {
                        AppUtil.copyText(
                            ctx,
                            "${ayah.t}\n﴿سورة ${surah.name}: ${ayah.n}﴾\n" + (if (isEn) ayah.e else ""),
                            bi(lang, "تم نسخ الآية", "Ayah copied")
                        )
                    },
                    onShare = {
                        AppUtil.shareText(
                            ctx,
                            "﴿ ${ayah.t} ﴾\nسورة ${surah.name} — الآية ${ayah.n}\n" +
                                (if (isEn) ayah.e + "\n" else "") + "— من تطبيق ذِكري"
                        )
                    }
                )
            }

            // Footer: next surah / continue juz
            item(key = "footer") {
                val nextJuzSurah = if (khatmaJuz != null && juzInfo != null && juzInfo.e > surahNo) juzInfo.e else null
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (nextJuzSurah != null) {
                        val ns = content.surah(nextJuzSurah)
                        val targetAyah = if (juzInfo?.e == nextJuzSurah) juzInfo.ea else 1
                        PrimaryButton(
                            text = bi(lang, "متابعة الجزء في سورة ${ns?.name ?: ""}", "Continue the juz in Surah ${ns?.en ?: ""}"),
                            onClick = { onOpen("surah/$nextJuzSurah?ayah=$targetAyah&juz=$khatmaJuz") }
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                    if (surahNo < 114) {
                        TonalButton(
                            text = bi(lang, "السورة التالية", "Next surah"),
                            onClick = { onOpen("surah/${surahNo + 1}${if (khatmaJuz != null) "?juz=$khatmaJuz" else ""}") }
                        )
                    }
                    if (surahNo > 1) {
                        Spacer(Modifier.height(6.dp))
                        TonalButton(
                            text = bi(lang, "السورة السابقة", "Previous surah"),
                            onClick = { onOpen("surah/${surahNo - 1}${if (khatmaJuz != null) "?juz=$khatmaJuz" else ""}") }
                        )
                    }
                }
            }
        }
    }

    // Ayah details bottom sheet (tafsir + translation)
    val sa = sheetAyah
    if (sa != null) {
        ModalBottomSheet(
            onDismissRequest = { sheetAyah = null },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(
                    bi(lang, "سورة ${surah.name} — الآية ${sa.n}", "Surah ${surah.en} — Ayah ${sa.n}"),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "﴿ ${sa.t} ﴾",
                    fontFamily = Amiri,
                    fontSize = (23 * state.settings.fontScale).sp,
                    lineHeight = (40 * state.settings.fontScale).sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TonalButton(
                        text = bi(lang, "استماع", "Listen"),
                        icon = Icons.Rounded.PlayArrow,
                        onClick = { vm.playAyah(surahNo, sa.n, content) },
                        modifier = Modifier.weight(1f)
                    )
                    TonalButton(
                        text = bi(lang, "نسخ", "Copy"),
                        icon = Icons.Rounded.ContentCopy,
                        onClick = {
                            AppUtil.copyText(ctx, "${sa.t}\n${sa.e}\n${sa.f}", bi(lang, "تم النسخ", "Copied"))
                        },
                        modifier = Modifier.weight(1f)
                    )
                    TonalButton(
                        text = bi(lang, "مشاركة", "Share"),
                        icon = Icons.Rounded.Share,
                        onClick = { AppUtil.shareText(ctx, "﴿ ${sa.t} ﴾\n${sa.e}\n— سورة ${surah.name}: ${sa.n}") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(bi(lang, "التفسير الميسر", "Al-Muyassar Tafsir"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                Text(sa.f, style = MaterialTheme.typography.bodyMedium, lineHeight = 26.sp)
                if (sa.e.isNotBlank()) {
                    Spacer(Modifier.height(14.dp))
                    Text(bi(lang, "ترجمة المعاني (Saheeh International)", "Translation of meanings (Saheeh International)"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    Text(sa.e, style = MaterialTheme.typography.bodyMedium, lineHeight = 24.sp)
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    bi(lang, "التفسير والترجمة محفوظان داخل التطبيق ويعملان دون إنترنت.", "Tafsir and translation are bundled and work offline."),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    // Audio & reading settings sheet
    if (showSettings) {
        ModalBottomSheet(onDismissRequest = { showSettings = false }, sheetState = sheetState) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(bi(lang, "إعدادات التلاوة والقراءة", "Recitation & reading settings"), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(12.dp))
                Text(bi(lang, "القارئ", "Reciter"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(RECITERS) { r ->
                        Pill(pick(lang, r.ar, r.en), state.settings.reciterId == r.id, { vm.setReciter(r.id) })
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(bi(lang, "التكرار", "Repeat"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(bi(lang, "بدون", "Off"), state.settings.repeatMode == "none", { vm.setRepeatMode("none") })
                    Pill(bi(lang, "تكرار الآية", "Repeat ayah"), state.settings.repeatMode == "ayah", { vm.setRepeatMode("ayah") })
                    Pill(bi(lang, "تكرار السورة", "Repeat surah"), state.settings.repeatMode == "surah", { vm.setRepeatMode("surah") })
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    "${bi(lang, "سرعة التلاوة", "Playback speed")}: ${"%.2f".format(state.settings.speed)}×",
                    style = MaterialTheme.typography.titleSmall
                )
                Slider(
                    value = state.settings.speed,
                    onValueChange = { vm.setSpeed(it) },
                    valueRange = 0.5f..2f,
                    steps = 5
                )
                Text(
                    "${bi(lang, "حجم خط المصحف", "Quran font size")}: ${(state.settings.quranFontScale * 100).toInt()}%",
                    style = MaterialTheme.typography.titleSmall
                )
                Slider(
                    value = state.settings.quranFontScale,
                    onValueChange = { vm.setQuranFontScale(it) },
                    valueRange = 0.8f..1.8f,
                    steps = 9
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(bi(lang, "الوضع الليلي للمصحف", "Mushaf night mode"), style = MaterialTheme.typography.titleSmall)
                        Text(
                            bi(lang, "خلفية داكنة وخط ذهبي هادئ", "Dark background with calm gold text"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = state.settings.quranNight, onCheckedChange = { vm.setQuranNight(it) })
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    bi(
                        lang,
                        "التلاوات تُبث عبر الإنترنت من Islamic Network وEveryAyah، ويمكن تنزيل السورة كاملة للاستماع دون إنترنت. القراءة والتفسير والترجمة تعمل دون إنترنت دائمًا.",
                        "Recitations stream from Islamic Network and EveryAyah; you can download a full surah for offline listening. Reading, tafsir and translation always work offline."
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    // Bookmarks dialog
    if (showBookmarks) {
        AlertDialog(
            onDismissRequest = { showBookmarks = false },
            title = { Text(bi(lang, "العلامات المرجعية", "Bookmarks")) },
            text = {
                val marks = state.quran.bookmarks
                if (marks.isEmpty()) {
                    Text(bi(lang, "لا توجد علامات بعد. اضغط أيقونة العلامة بجانب أي آية.", "No bookmarks yet. Tap the bookmark icon next to any ayah."))
                } else {
                    LazyColumn(modifier = Modifier.height(300.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(marks.reversed(), key = { "${it.surah}:${it.ayah}" }) { b ->
                            val s = content.surah(b.surah)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        showBookmarks = false
                                        onOpen("surah/${b.surah}?ayah=${b.ayah}")
                                    }
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    bi(lang, "سورة ${s?.name ?: ""} — الآية ${b.ayah}", "Surah ${s?.en ?: ""} — Ayah ${b.ayah}"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showBookmarks = false }) { Text(bi(lang, "إغلاق", "Close")) } }
        )
    }
}

@Composable
private fun AyahItem(
    ayah: Ayah,
    lang: String,
    isEn: Boolean,
    fontScale: Float,
    night: Boolean,
    fg: Color,
    accent: Color,
    cardBg: Color,
    cardBorder: Color,
    playing: Boolean,
    bookmarked: Boolean,
    fav: Boolean,
    dimmed: Boolean,
    onPlay: () -> Unit,
    onBookmark: () -> Unit,
    onFav: () -> Unit,
    onDetails: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    val alpha = if (dimmed) 0.35f else 1f
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (playing) accent.copy(alpha = 0.14f) else cardBg)
            .border(1.dp, if (playing) accent.copy(alpha = 0.5f) else cardBorder, RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = AppUtil.arabicIndic(ayah.n),
                    style = MaterialTheme.typography.labelLarge,
                    color = accent
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = bi(lang, "الجزء ${ayah.j} • صفحة ${ayah.p}", "Juz ${ayah.j} • Page ${ayah.p}"),
                style = MaterialTheme.typography.labelSmall,
                color = fg.copy(alpha = 0.55f * alpha)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = ayah.t,
            fontFamily = Amiri,
            fontSize = (25 * fontScale).sp,
            lineHeight = (46 * fontScale).sp,
            color = fg.copy(alpha = alpha),
            textAlign = TextAlign.Start,
            modifier = Modifier.fillMaxWidth()
        )
        if (isEn && ayah.e.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = ayah.e,
                style = MaterialTheme.typography.bodySmall,
                color = fg.copy(alpha = 0.7f * alpha),
                lineHeight = 20.sp
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPlay, modifier = Modifier.size(38.dp)) {
                Icon(
                    if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            IconButton(onClick = onDetails, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = fg.copy(alpha = 0.75f), modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onBookmark, modifier = Modifier.size(38.dp)) {
                Icon(
                    if (bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = null,
                    tint = if (bookmarked) accent else fg.copy(alpha = 0.75f),
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(onClick = onFav, modifier = Modifier.size(38.dp)) {
                Icon(
                    if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = null,
                    tint = if (fav) Color(0xFFE57373) else fg.copy(alpha = 0.75f),
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onCopy, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = fg.copy(alpha = 0.75f), modifier = Modifier.size(19.dp))
            }
            IconButton(onClick = onShare, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = fg.copy(alpha = 0.75f), modifier = Modifier.size(19.dp))
            }
        }
    }
}
