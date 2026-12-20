package com.zikri.islamicapp.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zikri.islamicapp.data.Content
import com.zikri.islamicapp.data.DayStat
import com.zikri.islamicapp.data.UserState
import com.zikri.islamicapp.ui.bi
import com.zikri.islamicapp.ui.components.BarChart
import com.zikri.islamicapp.ui.components.EmptyView
import com.zikri.islamicapp.ui.components.IconBadge
import com.zikri.islamicapp.ui.components.Pill
import com.zikri.islamicapp.ui.components.SectionHeader
import com.zikri.islamicapp.ui.components.StatBox
import com.zikri.islamicapp.ui.components.ZikriCard
import com.zikri.islamicapp.ui.components.ZikriTopBar
import com.zikri.islamicapp.ui.pick
import com.zikri.islamicapp.ui.theme.Amiri
import com.zikri.islamicapp.util.AppUtil
import com.zikri.islamicapp.util.StatsUtil
import com.zikri.islamicapp.viewmodel.AppViewModel

@Composable
fun StatsScreen(vm: AppViewModel, state: UserState, lang: String, onBack: () -> Unit) {
    val isEn = lang == "en"
    val totalAyat = state.stats.values.sumOf { it.ayat }
    val totalSurahs = state.stats.values.sumOf { it.surahs }
    val totalJuz = state.stats.values.sumOf { it.juz }
    val totalAdhkar = state.stats.values.sumOf { it.adhkar }
    val totalTasbih = state.stats.values.sumOf { it.tasbih }
    val totalIstighfar = state.stats.values.sumOf { it.istighfar }
    val activeDays = state.stats.count { it.value.tasbih + it.value.istighfar + it.value.adhkar + it.value.ayat > 0 }
    val streak = StatsUtil.streakDays(state) { it.tasbih + it.istighfar + it.adhkar + it.ayat }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ZikriTopBar(title = bi(lang, "إحصائياتي", "My Statistics"), onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
        ) {
            ZikriCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.Lock, MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(bi(lang, "خصوصية إحصائياتك", "Your stats are private"), style = MaterialTheme.typography.titleSmall)
                        Text(
                            bi(lang, "لا تُعرض للآخرين إلا بموافقتك الصريحة", "Never shown to others without your explicit consent"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = state.settings.shareStats, onCheckedChange = { vm.setShareStats(it) })
                }
            }

            Spacer(Modifier.height(14.dp))
            SectionHeader(bi(lang, "ملخص سريع", "Quick summary"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                StatBox("$activeDays", bi(lang, "أيام النشاط", "Active days"), Modifier.weight(1f))
                StatBox("$streak", bi(lang, "أيام متتالية", "Day streak"), Modifier.weight(1f))
                StatBox("${state.readHadiths.size}", bi(lang, "أحاديث مقروءة", "Hadiths read"), Modifier.weight(1f))
                StatBox("${state.quran.khatmaHistory.size}", bi(lang, "ختمات مكتملة", "Khatmas done"), Modifier.weight(1f))
            }

            Spacer(Modifier.height(16.dp))
            SectionHeader(bi(lang, "التسبيح والاستغفار", "Tasbih & Istighfar"))
            ZikriCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    StatBox("${StatsUtil.today(state) { it.tasbih }}", bi(lang, "تسبيح اليوم", "Tasbih today"), Modifier.weight(1f))
                    StatBox("${StatsUtil.weekTotal(state) { it.tasbih }}", bi(lang, "تسبيح الأسبوع", "Tasbih week"), Modifier.weight(1f))
                    StatBox("$totalTasbih", bi(lang, "إجمالي التسبيح", "Total tasbih"), Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Text(bi(lang, "التسبيح — آخر 7 أيام", "Tasbih — last 7 days"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                BarChart(data = StatsUtil.lastDays(state, 7) { it.tasbih }, height = 130)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    StatBox("${StatsUtil.today(state) { it.istighfar }}", bi(lang, "استغفار اليوم", "Istighfar today"), Modifier.weight(1f))
                    StatBox("${StatsUtil.weekTotal(state) { it.istighfar }}", bi(lang, "استغفار الأسبوع", "Istighfar week"), Modifier.weight(1f))
                    StatBox("$totalIstighfar", bi(lang, "إجمالي الاستغفار", "Total istighfar"), Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Text(bi(lang, "الاستغفار — آخر 7 أيام", "Istighfar — last 7 days"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                BarChart(data = StatsUtil.lastDays(state, 7) { it.istighfar }, barColor = MaterialTheme.colorScheme.secondary, height = 130)
            }

            Spacer(Modifier.height(16.dp))
            SectionHeader(bi(lang, "القراءة والأذكار", "Reading & Adhkar"))
            ZikriCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    StatBox("${StatsUtil.today(state) { it.ayat }}", bi(lang, "آيات اليوم", "Ayahs today"), Modifier.weight(1f))
                    StatBox("${StatsUtil.weekTotal(state) { it.ayat }}", bi(lang, "آيات الأسبوع", "Ayahs week"), Modifier.weight(1f))
                    StatBox("$totalAyat", bi(lang, "إجمالي الآيات", "Total ayahs"), Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Text(bi(lang, "الآيات — آخر 30 يومًا (كل 5 أيام)", "Ayahs — last 30 days (5-day buckets)"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                BarChart(data = StatsUtil.monthBuckets(state) { it.ayat }, barColor = MaterialTheme.colorScheme.tertiary, height = 130)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    StatBox("${StatsUtil.today(state) { it.juz }}", bi(lang, "أجزاء اليوم", "Juz today"), Modifier.weight(1f))
                    StatBox("$totalJuz", bi(lang, "إجمالي الأجزاء", "Total juz"), Modifier.weight(1f))
                    StatBox("$totalSurahs", bi(lang, "سور مقروءة", "Surahs read"), Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    StatBox("${StatsUtil.today(state) { it.adhkar }}", bi(lang, "أذكار اليوم", "Adhkar today"), Modifier.weight(1f))
                    StatBox("${StatsUtil.monthTotal(state) { it.adhkar }}", bi(lang, "أذكار الشهر", "Adhkar month"), Modifier.weight(1f))
                    StatBox("$totalAdhkar", bi(lang, "إجمالي الأذكار", "Total adhkar"), Modifier.weight(1f))
                }
            }

            Spacer(Modifier.height(16.dp))
            SectionHeader(bi(lang, "المحتوى المحفوظ", "Saved content"))
            ZikriCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    StatBox("${state.fav.adhkar.size}", bi(lang, "أذكار مفضلة", "Favorite adhkar"), Modifier.weight(1f))
                    StatBox("${state.fav.hadiths.size}", bi(lang, "أحاديث مفضلة", "Favorite hadiths"), Modifier.weight(1f))
                    StatBox("${state.quran.favAyahs.size}", bi(lang, "آيات مفضلة", "Favorite ayahs"), Modifier.weight(1f))
                    StatBox("${state.quran.bookmarks.size}", bi(lang, "علامات", "Bookmarks"), Modifier.weight(1f))
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                bi(
                    lang,
                    "تُحسب الإحصائيات محليًا على جهازك وتُحفظ مع بياناتك الخاصة. اليوم: ${AppUtil.gregorianDate(lang)} — ${AppUtil.hijriDate(lang)}",
                    "Statistics are computed locally on your device and stored with your private data. Today: ${AppUtil.gregorianDate(lang)} — ${AppUtil.hijriDate(lang)}"
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

data class Achievement(val title: String, val desc: String, val icon: ImageVector, val progress: Int, val target: Int) {
    val unlocked: Boolean get() = progress >= target
}

@Composable
fun AchievementsScreen(vm: AppViewModel, state: UserState, lang: String, onBack: () -> Unit) {
    val isEn = lang == "en"
    val totalTasbih = state.stats.values.sumOf { it.tasbih }
    val totalIstighfar = state.stats.values.sumOf { it.istighfar }
    val totalAyat = state.stats.values.sumOf { it.ayat }
    val totalJuz = state.stats.values.sumOf { it.juz }
    val totalSurahs = state.stats.values.sumOf { it.surahs }
    val totalAdhkar = state.stats.values.sumOf { it.adhkar }
    val streak = StatsUtil.streakDays(state) { it.tasbih + it.istighfar + it.adhkar + it.ayat }

    val list = listOf(
        Achievement(bi(lang, "البداية المباركة", "Blessed beginning"), bi(lang, "أول تسبيحة", "Your first tasbih"), Icons.Rounded.SelfImprovement, totalTasbih, 1),
        Achievement(bi(lang, "مئة تسبيحة", "100 tasbih"), bi(lang, "حافظ على 100 تسبيحة", "Reach 100 tasbih"), Icons.Rounded.SelfImprovement, totalTasbih, 100),
        Achievement(bi(lang, "ألف تسبيحة", "1,000 tasbih"), bi(lang, "حافظ على 1000 تسبيحة", "Reach 1,000 tasbih"), Icons.Rounded.SelfImprovement, totalTasbih, 1000),
        Achievement(bi(lang, "عشرة آلاف تسبيحة", "10,000 tasbih"), bi(lang, "واصل الذكر", "Keep remembering Allah"), Icons.Rounded.SelfImprovement, totalTasbih, 10000),
        Achievement(bi(lang, "المستغفرون", "Those who seek forgiveness"), bi(lang, "أول استغفار", "Your first istighfar"), Icons.Rounded.VolunteerActivism, totalIstighfar, 1),
        Achievement(bi(lang, "مئة استغفار", "100 istighfar"), bi(lang, "حافظ على 100 استغفار", "Reach 100 istighfar"), Icons.Rounded.VolunteerActivism, totalIstighfar, 100),
        Achievement(bi(lang, "ألف استغفار", "1,000 istighfar"), bi(lang, "حافظ على 1000 استغفار", "Reach 1,000 istighfar"), Icons.Rounded.VolunteerActivism, totalIstighfar, 1000),
        Achievement(bi(lang, "أول آية", "First ayah"), bi(lang, "اقرأ أول آية", "Read your first ayah"), Icons.Rounded.MenuBook, totalAyat, 1),
        Achievement(bi(lang, "مئة آية", "100 ayahs"), bi(lang, "اقرأ 100 آية", "Read 100 ayahs"), Icons.Rounded.MenuBook, totalAyat, 100),
        Achievement(bi(lang, "ألف آية", "1,000 ayahs"), bi(lang, "اقرأ 1000 آية", "Read 1,000 ayahs"), Icons.Rounded.MenuBook, totalAyat, 1000),
        Achievement(bi(lang, "أول جزء", "First juz"), bi(lang, "أتمم جزءًا من الختمة", "Complete a juz"), Icons.Rounded.Bookmark, totalJuz, 1),
        Achievement(bi(lang, "عشر سور", "Ten surahs"), bi(lang, "اقرأ 10 سور", "Read 10 surahs"), Icons.Rounded.MenuBook, totalSurahs, 10),
        Achievement(bi(lang, "أول ختمة", "First khatma"), bi(lang, "أتمم ختمة كاملة", "Complete a full khatma"), Icons.Rounded.EmojiEvents, state.quran.khatmaHistory.size, 1),
        Achievement(bi(lang, "ثلاث ختمات", "Three khatmas"), bi(lang, "أتمم 3 ختمات", "Complete 3 khatmas"), Icons.Rounded.EmojiEvents, state.quran.khatmaHistory.size, 3),
        Achievement(bi(lang, "عشرة أحاديث", "Ten hadiths"), bi(lang, "اقرأ 10 أحاديث", "Read 10 hadiths"), Icons.Rounded.FormatQuote, state.readHadiths.size, 10),
        Achievement(bi(lang, "خمسون حديثًا", "Fifty hadiths"), bi(lang, "اقرأ 50 حديثًا", "Read 50 hadiths"), Icons.Rounded.FormatQuote, state.readHadiths.size, 50),
        Achievement(bi(lang, "عشرة أذكار", "Ten adhkar"), bi(lang, "اقرأ 10 أذكار", "Complete 10 adhkar"), Icons.Rounded.Spa, totalAdhkar, 10),
        Achievement(bi(lang, "سبعة أيام", "Seven days"), bi(lang, "7 أيام متتالية من الذكر", "7-day streak of remembrance"), Icons.Rounded.BarChart, streak, 7),
        Achievement(bi(lang, "ثلاثون يومًا", "Thirty days"), bi(lang, "30 يومًا متتالية من الذكر", "30-day streak of remembrance"), Icons.Rounded.BarChart, streak, 30)
    )
    val unlocked = list.count { it.unlocked }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ZikriTopBar(title = bi(lang, "الإنجازات", "Achievements"), onBack = onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                ZikriCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Rounded.EmojiEvents, MaterialTheme.colorScheme.secondary, size = 48)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bi(lang, "أنجزت $unlocked من ${list.size} شارة", "Unlocked $unlocked of ${list.size} badges"), style = MaterialTheme.typography.titleMedium)
                            Text(
                                bi(lang, "الإنجازات خاصة بك ولا تُعرض للآخرين إلا بموافقتك. اجعلها دافعًا للإخلاص لا للرياء.", "Achievements are private unless you opt in. Let them motivate sincerity, not showing off."),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            items(list, key = { it.title }) { a ->
                val frac = (a.progress.toFloat() / a.target.toFloat()).coerceIn(0f, 1f)
                ZikriCard(containerColor = if (a.unlocked) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(
                            a.icon,
                            if (a.unlocked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                            size = 44
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(a.title, style = MaterialTheme.typography.titleMedium)
                            Text(a.desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { frac },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (a.unlocked) bi(lang, "مكتمل ✓", "Unlocked ✓")
                                else bi(lang, "${a.progress.coerceAtMost(a.target)} / ${a.target}", "${a.progress.coerceAtMost(a.target)} / ${a.target}"),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (a.unlocked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FavoritesScreen(vm: AppViewModel, content: Content, state: UserState, lang: String, onBack: () -> Unit, onOpen: (String) -> Unit) {
    val isEn = lang == "en"
    var tab by remember { mutableStateOf("adhkar") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ZikriTopBar(title = bi(lang, "المفضلة", "Favorites"), onBack = onBack)
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { Pill(bi(lang, "أذكار (${state.fav.adhkar.size})", "Adhkar (${state.fav.adhkar.size})"), tab == "adhkar", { tab = "adhkar" }) }
            item { Pill(bi(lang, "أحاديث (${state.fav.hadiths.size})", "Hadiths (${state.fav.hadiths.size})"), tab == "hadiths", { tab = "hadiths" }) }
            item { Pill(bi(lang, "آيات (${state.quran.favAyahs.size})", "Ayahs (${state.quran.favAyahs.size})"), tab == "ayahs", { tab = "ayahs" }) }
            item { Pill(bi(lang, "أسماء (${state.fav.names.size})", "Names (${state.fav.names.size})"), tab == "names", { tab = "names" }) }
            item { Pill(bi(lang, "كتب (${state.fav.books.size})", "Books (${state.fav.books.size})"), tab == "books", { tab = "books" }) }
            item { Pill(bi(lang, "حالات (${state.fav.moods.size})", "States (${state.fav.moods.size})"), tab == "moods", { tab = "moods" }) }
            item { Pill(bi(lang, "منشورات (${state.fav.posts.size})", "Posts (${state.fav.posts.size})"), tab == "posts", { tab = "posts" }) }
        }
        Spacer(Modifier.height(8.dp))
        val isEmpty = when (tab) {
            "adhkar" -> state.fav.adhkar.isEmpty()
            "hadiths" -> state.fav.hadiths.isEmpty()
            "ayahs" -> state.quran.favAyahs.isEmpty()
            "names" -> state.fav.names.isEmpty()
            "books" -> state.fav.books.isEmpty()
            "moods" -> state.fav.moods.isEmpty()
            else -> state.fav.posts.isEmpty()
        }
        if (isEmpty) {
            EmptyView("⭐", bi(lang, "لا توجد عناصر مفضلة هنا", "Nothing saved here yet"), bi(lang, "اضغط أيقونة القلب أو الحفظ لإضافة عناصر.", "Tap the heart or save icon to add items."))
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when (tab) {
                    "adhkar" -> items(state.fav.adhkar) { id ->
                        val d = content.dhikr(id)
                        if (d != null) FavRow(
                            title = pick(lang, d.cat, d.catEn),
                            body = d.t,
                            amiri = true,
                            onClick = { onOpen("adhkar/$id") },
                            onRemove = { vm.toggleFavAdhkar(id) }
                        )
                    }
                    "hadiths" -> items(state.fav.hadiths) { id ->
                        val h = content.hadith(id)
                        if (h != null) FavRow(
                            title = pick(lang, h.g, h.ge) + " • " + pick(lang, h.a, h.ae),
                            body = pick(lang, h.t, h.e),
                            amiri = true,
                            onClick = { onOpen("hadith/$id") },
                            onRemove = { vm.toggleFavHadith(id) }
                        )
                    }
                    "ayahs" -> items(state.quran.favAyahs, key = { "${it.surah}:${it.ayah}" }) { b ->
                        val pair = content.ayah(b.surah, b.ayah)
                        if (pair != null) FavRow(
                            title = bi(lang, "سورة ${pair.first.name} — الآية ${b.ayah}", "Surah ${pair.first.en} — Ayah ${b.ayah}"),
                            body = pair.second.t,
                            amiri = true,
                            onClick = { onOpen("surah/${b.surah}?ayah=${b.ayah}") },
                            onRemove = { vm.toggleFavAyah(b.surah, b.ayah) }
                        )
                    }
                    "names" -> items(state.fav.names) { n ->
                        val name = content.name(n)
                        if (name != null) FavRow(
                            title = "${name.ar} — ${name.tr}",
                            body = pick(lang, name.arM, name.en),
                            amiri = false,
                            onClick = { onOpen("name/$n") },
                            onRemove = { vm.toggleFavName(n) }
                        )
                    }
                    "books" -> items(state.fav.books) { id ->
                        val b = content.book(id)
                        if (b != null) FavRow(
                            title = pick(lang, b.title, b.titleEn),
                            body = pick(lang, b.author, b.authorEn),
                            amiri = false,
                            onClick = { onOpen("book/$id") },
                            onRemove = { vm.toggleFavBook(id) }
                        )
                    }
                    "moods" -> items(state.fav.moods) { id ->
                        val m = content.mood(id)
                        if (m != null) FavRow(
                            title = "${m.emo} ${pick(lang, m.ar, m.en)}",
                            body = pick(lang, m.msgAr, m.msgEn),
                            amiri = false,
                            onClick = { onOpen("feeling/$id") },
                            onRemove = { vm.toggleFavMood(id) }
                        )
                    }
                    else -> items(state.fav.posts) { id ->
                        val p = state.community.posts.firstOrNull { it.id == id }
                        if (p != null) FavRow(
                            title = "${p.authorName} • ${postTypeLabel(p.type, lang)}",
                            body = p.refBody.ifBlank { p.text },
                            amiri = p.refBody.isNotBlank(),
                            onClick = { onOpen("community") },
                            onRemove = { vm.toggleFavPost(id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FavRow(title: String, body: String, amiri: Boolean, onClick: () -> Unit, onRemove: () -> Unit) {
    ZikriCard(onClick = onClick, contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = body,
                    fontFamily = if (amiri) Amiri else null,
                    fontSize = if (amiri) 18.sp else 15.sp,
                    lineHeight = if (amiri) 30.sp else 22.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun SearchScreen(vm: AppViewModel, content: Content, state: UserState, lang: String, onBack: () -> Unit, onOpen: (String) -> Unit) {
    val isEn = lang == "en"
    var query by remember { mutableStateOf("") }
    val q = query.trim()
    val active = q.length >= 2

    val surahHits = remember(q, lang) {
        if (!active) emptyList() else content.quran.surahs.filter { AppUtil.matches("${it.name} ${it.en} ${it.ent} ${it.n}", q) }.take(8)
    }
    val ayahHits = remember(q) {
        if (!active) emptyList() else {
            val out = ArrayList<Pair<Int, Int>>()
            for (s in content.quran.surahs) {
                for (a in s.ayahs) {
                    if (AppUtil.matches(a.t, q) || AppUtil.matches(a.e, q)) {
                        out.add(s.n to a.n)
                        if (out.size >= 15) break
                    }
                }
                if (out.size >= 15) break
            }
            out
        }
    }
    val adhkarHits = remember(q) {
        if (!active) emptyList() else content.adhkar.filter { AppUtil.matches("${it.t} ${it.e} ${it.cat} ${it.catEn} ${it.r} ${it.x}", q) }.take(15)
    }
    val hadithHits = remember(q) {
        if (!active) emptyList() else content.hadiths.filter { AppUtil.matches("${it.t} ${it.e} ${it.nar} ${it.nae} ${it.g} ${it.a} ${it.ae} ${it.ca} ${it.ce} ${it.x}", q) }.take(15)
    }
    val nameHits = remember(q, lang) {
        if (!active) emptyList() else content.names.filter { AppUtil.matches("${it.ar} ${it.tr} ${it.en} ${it.arM} ${it.en} ${it.arD} ${it.enD}", q) }.take(10)
    }
    val bookHits = remember(q, lang) {
        if (!active) emptyList() else content.books.filter { AppUtil.matches("${it.title} ${it.titleEn} ${it.author} ${it.authorEn} ${it.desc} ${it.descEn}", q) }.take(8)
    }
    val moodHits = remember(q, lang) {
        if (!active) emptyList() else content.moods.filter { AppUtil.matches("${it.ar} ${it.en} ${it.msgAr} ${it.msgEn}", q) }.take(8)
    }
    val totalHits = surahHits.size + ayahHits.size + adhkarHits.size + hadithHits.size + nameHits.size + bookHits.size + moodHits.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ZikriTopBar(title = bi(lang, "بحث شامل", "Unified Search"), onBack = onBack)
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(bi(lang, "ابحث بالعربية أو الإنجليزية في كل الأقسام…", "Search in Arabic or English across all sections…")) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (!active) bi(lang, "اكتب حرفين على الأقل للبحث في القرآن والأذكار والأحاديث والأسماء والكتب والحالات.", "Type at least two characters to search the Quran, adhkar, hadiths, names, books and states.")
                else bi(lang, "$totalHits نتيجة", "$totalHits results"),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(6.dp))
        if (!active) {
            EmptyView("🔎", bi(lang, "بحث موحد", "One search"), bi(lang, "يبحث في السور والآيات والأذكار والأحاديث وأسماء الله والكتب وحالات القلب.", "Searches surahs, ayahs, adhkar, hadiths, Names of Allah, books and feelings."))
        } else if (totalHits == 0) {
            EmptyView("🔍", bi(lang, "لا توجد نتائج", "No results"), bi(lang, "جرّب كلمات أخرى.", "Try other keywords."))
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (surahHits.isNotEmpty()) {
                    item { SearchHeader(bi(lang, "السور", "Surahs")) }
                    items(surahHits, key = { "s${it.n}" }) { s ->
                        SearchRow(s.name, "${s.en} • ${s.count} ${bi(lang, "آية", "ayahs")}") { onOpen("surah/${s.n}") }
                    }
                }
                if (ayahHits.isNotEmpty()) {
                    item { SearchHeader(bi(lang, "الآيات", "Ayahs")) }
                    items(ayahHits, key = { "a${it.first}:${it.second}" }) { (sn, an) ->
                        val pair = content.ayah(sn, an)
                        if (pair != null) SearchRow(
                            "﴿ ${pair.second.t.take(90)} ﴾",
                            bi(lang, "سورة ${pair.first.name} — الآية $an", "Surah ${pair.first.en} — Ayah $an"),
                            amiri = true
                        ) { onOpen("surah/$sn?ayah=$an") }
                    }
                }
                if (adhkarHits.isNotEmpty()) {
                    item { SearchHeader(bi(lang, "الأذكار والأدعية", "Adhkar & Duas")) }
                    items(adhkarHits, key = { "d${it.id}" }) { d ->
                        SearchRow(d.t.take(100), pick(lang, d.cat, d.catEn), amiri = true) { onOpen("adhkar/${d.id}") }
                    }
                }
                if (hadithHits.isNotEmpty()) {
                    item { SearchHeader(bi(lang, "الأحاديث", "Hadiths")) }
                    items(hadithHits, key = { "h${it.id}" }) { h ->
                        SearchRow(pick(lang, h.t, h.e).take(100), "${pick(lang, h.g, h.ge)} • ${pick(lang, h.a, h.ae)}", amiri = true) { onOpen("hadith/${h.id}") }
                    }
                }
                if (nameHits.isNotEmpty()) {
                    item { SearchHeader(bi(lang, "أسماء الله الحسنى", "Names of Allah")) }
                    items(nameHits, key = { "n${it.n}" }) { n ->
                        SearchRow("${n.ar} — ${n.tr}", pick(lang, n.arM, n.en)) { onOpen("name/${n.n}") }
                    }
                }
                if (bookHits.isNotEmpty()) {
                    item { SearchHeader(bi(lang, "الكتب", "Books")) }
                    items(bookHits, key = { "b${it.id}" }) { b ->
                        SearchRow(pick(lang, b.title, b.titleEn), pick(lang, b.author, b.authorEn)) { onOpen("book/${b.id}") }
                    }
                }
                if (moodHits.isNotEmpty()) {
                    item { SearchHeader(bi(lang, "ماذا أشعر؟", "How do I feel?")) }
                    items(moodHits, key = { "m${it.id}" }) { m ->
                        SearchRow("${m.emo} ${pick(lang, m.ar, m.en)}", pick(lang, m.msgAr, m.msgEn).take(90)) { onOpen("feeling/${m.id}") }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchHeader(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp, bottom = 2.dp))
}

@Composable
private fun SearchRow(title: String, subtitle: String, amiri: Boolean = false, onClick: () -> Unit) {
    ZikriCard(onClick = onClick, contentPadding = PaddingValues(12.dp)) {
        Text(
            text = title,
            fontFamily = if (amiri) Amiri else null,
            fontSize = if (amiri) 18.sp else 16.sp,
            lineHeight = if (amiri) 30.sp else 22.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
